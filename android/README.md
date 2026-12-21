# Metabolic Quest — Android wrapper

This is the native Android build of the `metabolic-quest-v5` PWA. It is a small, offline WebView shell:
the six PWA files stay at the repository root and are copied into `app/src/main/assets/` by
Gradle on every build.

- App ID: `com.aceville.metabolicquest`
- Label: `Metabolic Quest`
- Version: `5.9.0` (version code 509)
- Minimum Android: 8.0 (API 26)
- Target: Android 15 (API 35)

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
`icon-192.png` and `icon-512.png` from the repository root. Do not edit the copies inside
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
- Applies system-bar and display-cutout insets on Android 15 edge-to-edge.
- Handles Android back: closes an open modal first, then leaves the app.
- Opens non-local links in the device browser.
- Supports JS alert/confirm dialogs used by the app (for example Reset).
- Reads today’s Health Connect step total and last night’s sleep sessions (read-only).

The PWA files remain the source of truth.


## Native build notes

- The WebView URL is `https://appassets.androidplatform.net/index.html?native=android`.
  That local-only query flag makes the web UI skip service-worker registration and treat
  the screen as an installed app. All six web files are inside the APK, so there is no
  network dependency.
- Debug builds enable WebView DevTools (`chrome://inspect` or an `adb forward` to
  `webview_devtools_remote_<pid>`). Release builds leave DevTools off.
- The back button closes an open bottom-sheet/modal before leaving the app.
- Android 15 edge-to-edge is supported with real system-bar and display-cutout insets.

## Health Connect (read-only)

The app declares only `android.permission.health.READ_STEPS` and
`android.permission.health.READ_SLEEP`. It never writes to Health Connect.

- Tapping **Connect steps & sleep** opens the official Health Connect permission sheet.
  Access can be denied, and revoked at any time in Health Connect settings. The in-app
  privacy-rationale screen handles the Health Connect privacy link.
- On every app open, resume, and manual **Sync now**, the bridge reads:
  - steps aggregated from local midnight to now for today;
  - sleep sessions between 18:00 yesterday and today’s midday (or now if earlier).
    Overlapping/duplicate sessions are merged before summing their duration.
- A valid snapshot is stored locally in `state.health[date]`:
  `{ steps, sleepMinutes, sleepStart, sleepEnd, syncedAt, sleepAwarded }`. Steps also appear
  in the Activity card. If last night has at least 7 hours of sleep, the existing daily
  sleep habit is counted once for that date (`sleepAwarded` prevents re-awarding after a
  manual untick). Health data is included in backup/restore and never uploaded.
- If Health Connect is unavailable or needs an update, the card explains that. The
  **Health settings** button opens the system Health Connect screen.
- Health sync is foreground-only (app open/resume or Sync now); there is no background
  health read permission and no claim of continuous background sync.
- For Play Store distribution, declare the two read data types in Play Console and supply
  the same privacy policy at a public URL.

## Test APK

A debug-signed test build is checked in at `dist/MetabolicQuest-5.9.0-test.apk`.
It is for direct Android testing only, not Play Store distribution.

```text
SHA-256 2191e0f7f35ef42aabffbced4d716a711acdc353d31c7f859524841a037f6f8a
```

Install it with `adb install -r android/dist/MetabolicQuest-5.9.0-test.apk`.

## Emulator smoke test

Tested on the installed `stepup` AVD (Android 15 / API 35, arm64, 411dp × 914dp):

- Onboarding, 7-day plan, planned meal, shopping list and WhatsApp clipboard read-back
- Force-stop/relaunch — profile, meal, shopping tick, health snapshot and sleep-habit flag survived
- Overnight diary rollover to today after reopen, plus live rollover when returning on a new day
- Airplane mode with network unreachable, reload — app still loaded from local assets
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
