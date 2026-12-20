# Metabolic Quest — Android wrapper

This is the native Android build of the `metabolic-quest-v5` PWA. It is a small, offline WebView shell:
the six PWA files stay at the repository root and are copied into `app/src/main/assets/` by
Gradle on every build.

- App ID: `com.aceville.metabolicquest`
- Label: `Metabolic Quest`
- Version: `5.8.0` (version code 508)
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

The PWA files remain the source of truth. A consumer-grade native build would need a native
Health Connect/HealthKit bridge; this wrapper does not request health permissions.


## Native build notes

- The WebView URL is `https://appassets.androidplatform.net/index.html?native=android`.
  That local-only query flag makes the web UI skip service-worker registration and treat
  the screen as an installed app. All six web files are inside the APK, so there is no
  network dependency.
- Debug builds enable WebView DevTools (`chrome://inspect` or an `adb forward` to
  `webview_devtools_remote_<pid>`). Release builds leave DevTools off.
- The back button closes an open bottom-sheet/modal before leaving the app.
- Android 15 edge-to-edge is supported with real system-bar and display-cutout insets.
- The app does **not** request health permissions. Android Health Connect access is a
  separate native integration, not part of this WebView wrapper.

## Test APK

A debug-signed test build is checked in at `dist/MetabolicQuest-5.8.0-test.apk`.
It is for direct Android testing only, not Play Store distribution.

```text
SHA-256 6c38689f26f2c0c9aa071bf4add166afab215e2908167b9390374ae84cbdd3ff
```

Install it with `adb install -r android/dist/MetabolicQuest-5.8.0-test.apk`.

## Emulator smoke test

Tested on the installed `stepup` AVD (Android 15 / API 35, arm64, 411dp × 914dp):

- clean install + onboarding
- 7-day plan generated and a planned meal followed
- 7-day shopping list (22 items, 4 groups), tick, WhatsApp copy and clipboard read-back
- Force-stop/relaunch — meal, tick and profile survived
- Airplane mode with network unreachable, reload — app still loaded from local assets
- Back closed the shopping sheet and kept the app foregrounded
- No WebView console errors; `./gradlew lintDebug` passes with 0 errors

## Screenshots from the emulator

| Home | Weekly shopping list |
| --- | --- |
| ![Metabolic Quest on Android](screenshots/home.jpg) | ![Weekly shopping list on Android](screenshots/shopping-list.jpg) |
