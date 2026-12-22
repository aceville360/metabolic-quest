# Metabolic Quest — Android wrapper

This is the native Android build of the v5 Metabolic Quest PWA. It is a small, offline WebView shell:
the web files stay at the repository root and are copied into `app/src/main/assets/` by
Gradle on every build.

- App ID: `com.aceville.metabolicquest`
- Label: `Metabolic Quest`
- Version: `5.9.2` (version code 511)
- Minimum Android: 8.0 (API 26)
- Target: Android 16 (API 36)

## Build

Requirements: Android SDK platform 36, build-tools 36, and a JDK 17+ (Android Studio's
bundled JBR is fine). Point Gradle at your SDK with `ANDROID_HOME` or put
`sdk.dir=/path/to/android-sdk` in `android/local.properties`.

```bash
cd android
./gradlew assembleDebug
```

The APK is written to:

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

The `syncWebAssets` Gradle task copies `index.html`, `manifest.json`, `sw.js`, `icon.svg`,
`icon-192.png`, `icon-512.png` and `privacy.html` from the repository root. Do not edit the copies inside
`app/src/main/assets/`; edit the web app at the root and rebuild.

## Install and launch

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.aceville.metabolicquest/.MainActivity
```

Debug builds enable WebView remote debugging; release builds do not.

## What the wrapper handles

- Serves the PWA from a secure `https://appassets.androidplatform.net/index.html` origin
  through AndroidX `WebViewAssetLoader`, so localStorage and `navigator.clipboard` work offline.
- Applies system-bar and display-cutout insets for edge-to-edge screens.
- Handles Android back: goes back from the in-app privacy page, closes an open modal first,
  then leaves the app.
- Opens non-local links in the device browser.
- Supports JS alert/confirm dialogs used by the app (for example Reset).
- Reads today’s Health Connect step total and last night’s sleep sessions (read-only).
- Has no `INTERNET` permission and disables Android cloud backup/device transfer, so
  diary and health data stay on the device unless the user manually exports a backup.

The PWA files remain the source of truth.


## Native build notes

- The WebView URL is `https://appassets.androidplatform.net/index.html?native=android`.
  That local-only query flag makes the web UI skip service-worker registration and treat
  the screen as an installed app. All web files are inside the APK, so there is no
  network dependency and the APK has no `INTERNET` permission.
- Debug builds enable WebView DevTools (`chrome://inspect` or an `adb forward` to
  `webview_devtools_remote_<pid>`). Release builds leave DevTools off.
- The back button closes an open bottom-sheet/modal before leaving the app.
- Android 15 edge-to-edge is supported with real system-bar and display-cutout insets.

## Health Connect (read-only)

The app declares only `android.permission.health.READ_STEPS` and
`android.permission.health.READ_SLEEP`. It never writes to Health Connect.

- Tapping **Connect steps & sleep** opens the official Health Connect permission sheet.
  Access can be denied, and revoked at any time in Health Connect settings. The footer links
  to the local privacy policy, and the declared rationale activity covers Health Connect's
  privacy link.
- On every app open, resume, and manual **Sync now**, the bridge reads:
  - steps aggregated from local midnight to now for today;
  - sleep sessions between 18:00 yesterday and today’s midday (or now if earlier).
    Overlapping/duplicate sessions are merged before summing their duration.
- A valid snapshot is stored locally in `state.health[date]`:
  `{ steps, sleepMinutes, sleepStart, sleepEnd, syncedAt, sleepAwarded }`. Steps also appear
  in the Activity card. If last night has at least 7 hours of sleep, the existing daily
  sleep habit is counted once for that date (`sleepAwarded` prevents re-awarding after a
  manual untick). Health data is included in a manual backup/restore and never uploaded.
- If Health Connect is unavailable or needs an update, the card explains that. The
  **Health settings** button opens the system Health Connect screen.
- Health sync is foreground-only (app open/resume or Sync now); there is no background
  health read permission and no claim of continuous background sync.
- For Play Store distribution, follow [`PLAY_STORE.md`](PLAY_STORE.md): declare the two read
  data types in Play Console and supply the same privacy policy at a public URL.

## Test APK

A debug-signed test build is checked in at `dist/MetabolicQuest-5.9.2-test.apk`.
It is for direct Android testing only, not Play Store distribution.

```text
SHA-256 68d1a0e98c0481376ffad7020e50e767259a9c178514f1464d533b455e527a61
```

Install it with `adb install -r android/dist/MetabolicQuest-5.9.2-test.apk`.

The Play upload is a **release AAB**, built with your own upload key and uploaded under
Play App Signing. See [`PLAY_STORE.md`](PLAY_STORE.md) for the account, signing, Health
Connect declaration, Data-safety and closed-testing steps. Store copy and graphics live in
[`store/`](store/).

## Emulator smoke test

Tested on the installed `stepup` AVD (Android 15 / API 35, arm64, 411dp × 914dp):

- Onboarding, 7-day plan, planned meal, shopping list and WhatsApp clipboard read-back
- Force-stop/relaunch — profile, meal, shopping tick, health snapshot and sleep-habit flag survived
- Overnight diary rollover to today after reopen, plus live rollover when returning on a new day
- Airplane mode with network unreachable, reload — app still loaded from local assets
- Target 36 debug build: no crash, health sync still works, privacy page opens and Back returns
- No `INTERNET` permission: a page fetch fails; `bmgr backupnow` reports "Backup is not allowed"
- Back closed the shopping sheet and kept the app foregrounded
- Health Connect read-only permission granted for Steps + Sleep; test records from the
  official Health Connect Toolbox (7,842 steps, 7h 30m sleep) synced to the Diary UI
- Disabling Health permissions leaves the card at “Not connected”; no crash
- Android animations at 1×: tab fade 0.15s, walker travel 0.38s, scroll reset is instant
- No WebView console errors; `./gradlew lintDebug` passes with 0 errors
- Android 15 / API 35 emulator, 1080×2400 (411dp wide); 320dp web layout also checked

## Screenshots from the emulator

| Home | Weekly shopping list |
| --- | --- |
| ![Metabolic Quest on Android](screenshots/home.jpg) | ![Weekly shopping list on Android](screenshots/shopping-list.jpg) |

![Health Connect steps and sleep card](screenshots/health-sync.jpg)

## Security analysis

A CodeQL workflow at [`../.github/workflows/codeql.yml`](../.github/workflows/codeql.yml) runs
security-extended JavaScript/TypeScript and Java/Kotlin analysis on pushes, pull requests,
and a weekly schedule. Findings appear under the repository **Security → Code scanning** tab.
The 22 December 2026 audit and remediation notes are in [`../SECURITY.md`](../SECURITY.md):
two alerts were fixed and the one intentional JavaScript-enabled warning was reviewed and
dismissed; **0 open alerts** remain.

- Diary/profile state is encrypted at rest with AES-GCM. The non-extractable key is held in
  IndexedDB on the same device; legacy plaintext state is encrypted on the first load.
  Manual user-exported backups remain plain JSON and are labelled as such in the privacy page.
- The health bridge uses `WebViewCompat.addWebMessageListener`, limited to the
  `https://appassets.androidplatform.net` origin and top-level frames. It no longer exposes
  a broad `addJavascriptInterface` object to page script.
- WebView file/content access and network loads are disabled. Navigation allows the local
  asset origin; external links must be `http(s)` and leave to the device browser. JavaScript
  is intentionally enabled for the bundled app and is documented for this trusted local origin.
