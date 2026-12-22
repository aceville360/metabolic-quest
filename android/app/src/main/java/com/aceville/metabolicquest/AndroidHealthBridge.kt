package com.aceville.metabolicquest

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.webkit.JavaScriptReplyProxy
import androidx.webkit.WebMessageCompat
import androidx.webkit.WebViewCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Reads only today's steps and last night's sleep from Health Connect and passes a
 * tiny JSON snapshot to the local web app. All processing stays on the device.
 */
class AndroidHealthBridge(private val activity: MainActivity) : WebViewCompat.WebMessageListener {
    private val readPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile private var availability: String = availabilityNow()
    @Volatile private var granted = false
    @Volatile private var checked = false
    @Volatile private var busy = false
    @Volatile private var lastSyncedAt: Long? = null
    @Volatile private var lastError: String? = null
    @Volatile private var pageReady = false

    private fun availabilityNow(): String {
        return try {
            when (HealthConnectClient.getSdkStatus(activity)) {
                HealthConnectClient.SDK_AVAILABLE -> "available"
                HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> "update_required"
                else -> "unavailable"
            }
        } catch (e: Exception) {
            "unavailable"
        }
    }

    private fun stateJson(): JSONObject = JSONObject()
        .put("available", availability == "available")
        .put("availability", availability)
        .put("granted", granted)
        .put("checked", checked)
        .put("busy", busy)
        .put("lastSyncedAt", lastSyncedAt ?: JSONObject.NULL)
        .put("error", lastError ?: JSONObject.NULL)

    private fun send(data: JSONObject? = null) {
        val payload = JSONObject().put("state", stateJson())
        if (data != null) payload.put("data", data)
        val script = "window.mqAndroidHealthUpdate && window.mqAndroidHealthUpdate(" +
            JSONObject.quote(payload.toString()) + ");"
        activity.runHealthScript(script)
    }

    /** Only same-origin, top-level messages from the bundled app are accepted. */
    override fun onPostMessage(
        view: WebView,
        message: WebMessageCompat,
        sourceOrigin: Uri,
        isMainFrame: Boolean,
        replyProxy: JavaScriptReplyProxy
    ) {
        if (!isMainFrame) return
        if (sourceOrigin.scheme != "https" || sourceOrigin.host != "appassets.androidplatform.net") return
        if (message.type != WebMessageCompat.TYPE_STRING) return
        when (message.data) {
            "getState" -> activity.runOnUiThread { scheduleRefresh() }
            "requestAccess" -> requestAccess()
            "syncNow" -> syncNow()
            "openSettings" -> openSettings()
        }
    }

    /** User tapped Connect: show the official Health Connect read-permission sheet. */
    fun requestAccess() {
        activity.runOnUiThread {
            availability = availabilityNow()
            lastError = null
            if (availability != "available") { send(); return@runOnUiThread }
            if (granted) { scheduleRefresh(); return@runOnUiThread }
            try {
                activity.requestHealthPermissions(readPermissions)
            } catch (e: Exception) {
                lastError = "Could not open Health Connect permissions."
                send()
            }
        }
    }

    fun syncNow() {
        activity.runOnUiThread { scheduleRefresh() }
    }

    fun openSettings() {
        activity.runOnUiThread {
            try {
                activity.startActivity(Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS))
            } catch (e: Exception) {
                lastError = "Could not open Health Connect settings."
                send()
            }
        }
    }

    fun onPageReady() {
        pageReady = true
        scheduleRefresh()
    }

    fun onResume() {
        if (pageReady) scheduleRefresh()
    }

    fun onPermissionResult(returned: Set<String>) {
        if (!returned.containsAll(readPermissions)) {
            granted = false
            lastError = "Health Connect access was not granted."
        } else {
            lastError = null
        }
        scheduleRefresh()
    }

    private fun scheduleRefresh() {
        scope.launch {
            if (busy) return@launch
            availability = availabilityNow()
            if (availability != "available") { send(); return@launch }
            busy = true
            send()
            var snapshot: JSONObject? = null
            try {
                val client = withContext(Dispatchers.IO) { HealthConnectClient.getOrCreate(activity) }
                val grantedNow = withContext(Dispatchers.IO) {
                    client.permissionController.getGrantedPermissions()
                }
                granted = grantedNow.containsAll(readPermissions)
                checked = true
                if (!granted) return@launch
                snapshot = withContext(Dispatchers.IO) { readSnapshot(client) }
                lastSyncedAt = snapshot.optLong("syncedAt")
                lastError = null
            } catch (e: Exception) {
                checked = true
                lastError = "Could not read Health Connect: " + (e.message ?: e.javaClass.simpleName)
            } finally {
                busy = false
                if (availability == "available") send(snapshot)
            }
        }
    }

    private suspend fun readSnapshot(client: HealthConnectClient): JSONObject {
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val today = LocalDate.now(zone)

        val stepRequest = AggregateRequest(
            metrics = setOf(StepsRecord.COUNT_TOTAL),
            timeRangeFilter = TimeRangeFilter.between(today.atStartOfDay(zone).toInstant(), now)
        )
        val stepResult = client.aggregate(stepRequest)
        val steps: Long? = stepResult[StepsRecord.COUNT_TOTAL]

        // "Last night" = yesterday evening through today's midday (or now, whichever is first).
        val sleepFrom = today.minusDays(1).atTime(18, 0).atZone(zone).toInstant()
        val noon = today.atTime(12, 0).atZone(zone).toInstant()
        val sleepTo = if (noon.isAfter(now)) now else noon
        val sleepResponse = client.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(sleepFrom, sleepTo)
            )
        )
        val intervals = sleepResponse.records.mapNotNull { record ->
            val start = if (record.startTime.isBefore(sleepFrom)) sleepFrom else record.startTime
            val end = if (record.endTime.isAfter(sleepTo)) sleepTo else record.endTime
            if (end.isAfter(start)) start to end else null
        }.sortedBy { it.first }

        // Merge duplicate/overlapping sessions before adding their minutes.
        val merged = mutableListOf<Pair<Instant, Instant>>()
        for (interval in intervals) {
            if (merged.isEmpty() || !interval.first.isBefore(merged.last().second)) {
                merged.add(interval)
            } else {
                val last = merged.removeAt(merged.lastIndex)
                merged.add(last.first to (if (interval.second.isAfter(last.second)) interval.second else last.second))
            }
        }

        val sleepMinutes: Long? = if (merged.isEmpty()) null else
            merged.sumOf { Duration.between(it.first, it.second).toMinutes() }
        val sleepStart: Long? = merged.firstOrNull()?.first?.toEpochMilli()
        val sleepEnd: Long? = merged.lastOrNull()?.second?.toEpochMilli()
        return JSONObject()
            .put("date", today.toString())
            .put("steps", steps ?: JSONObject.NULL)
            .put("sleepMinutes", sleepMinutes ?: JSONObject.NULL)
            .put("sleepStart", sleepStart ?: JSONObject.NULL)
            .put("sleepEnd", sleepEnd ?: JSONObject.NULL)
            .put("syncedAt", System.currentTimeMillis())
    }

    fun dispose() {
        scope.cancel()
    }
}
