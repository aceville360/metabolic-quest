# Google Play submission checklist

Checked against Google Play / Android developer guidance on **22 December 2026**.
This is a practical checklist, not legal advice. Confirm current requirements in Play Console
at submission time.

## Current state of the repo

| Item | State |
| --- | --- |
| App ID | `com.aceville.metabolicquest` |
| Version | `5.9.1` (version code `510`) |
| SDK | compile/target **36**, min 26 |
| Health Connect permissions | `READ_STEPS`, `READ_SLEEP` only |
| Android network permission | **removed** — the APK has no `INTERNET` permission |
| Backup | cloud backup and device-transfer disabled in the manifest/XML rules |
| Privacy policy | [`privacy.html`](../privacy.html) at the repo root — **needs a live URL** |
| Upload signing | `bundleRelease` is unsigned until `android/keystore.properties` exists |
| Store copy | [`store/listing.md`](store/listing.md) |
| Store graphic | [`store/feature-graphic.png`](store/feature-graphic.png) (1024×500) |
| Store screenshots | [`store/screenshots/`](store/screenshots/) |
| Test build | `dist/MetabolicQuest-5.9.1-test.apk` (debug-signed; never upload this) |

> The current live GitHub Pages site is older and `https://aceville360.github.io/metabolic-quest/privacy.html`
> returned 404 when checked. Publish `privacy.html` first and verify the URL returns 200 before
> entering it in Play Console.

## 1. Developer account and verification

- [ ] Create a Google Play Console developer account. There is a **US$25 one-time**
  registration fee; expect identity verification and a government ID check.
  An organisation account also needs a D-U-N-S number (allow up to ~28 days). See
  [Get started with Play Console](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en).
- [ ] Complete Play Console identity verification. In 2026 this is also the
  [Android developer verification](https://developer.android.com/developer-verification) path
  for Play developers. Existing Play-verified identity normally carries over.
- [ ] Accept the Developer Distribution Agreement and keep the developer contact email,
  website and address current.

## 2. Signing and the release bundle

Do **not** upload the debug APK. Generate an upload key once, keep it backed up and offline,
and never commit it.

```bash
cd android
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
keytool -genkeypair -v -keystore upload-keystore.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
cp keystore.properties.example keystore.properties
# Fill in storeFile, storePassword, keyAlias and keyPassword.
./gradlew clean bundleRelease
```

- The upload key files (`keystore.properties`, `*.jks`, `*.keystore`) are already ignored
  by Git. Keep a separate back-up of the key and passwords.
- Output: `android/app/build/outputs/bundle/release/app-release.aab`.
- In Play Console, enrol in **Play App Signing** when creating the app. The key above is
  your upload key; Google holds the app-signing key. Losing the upload key without a
  back-up can complicate future releases.
- Do not use the same keystore password as any personal account. Keep the key outside
  the repo.
- Google's target-API rule: **from 31 August 2026**, new apps and updates must target
  **Android 16 (API 36)**. This build now does. See
  [Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en).
- Test the **AAB** itself (not only the debug APK) through an internal Play track. Also
  smoke-test on an Android 16 device/emulator; the development AVD is Android 15.

## 3. App content declarations in Play Console

Complete every section under **Policy → App content**:

- [ ] **Privacy policy URL** — publish [`privacy.html`](../privacy.html) and paste the public
  URL. It must also be the same policy surfaced by the Health Connect rationale. Do not use
  a local file or the private repo branch URL as the final listing URL.
- [ ] **App access** — no login, accounts or paywall. All screens are reachable without
  credentials. Add reviewer instructions: enter any first name and body estimates, tap
  through onboarding, and skip the optional Health Connect step.
- [ ] **Ads** — No (app contains no ad SDK and no ad ID).
- [ ] **Health apps** — declare the health features the app supports. The relevant
  Health Connect areas are **Activity and fitness** (steps) and **Sleep management** (sleep).
  The diary also supports nutrition and weight tracking, so answer the form consistently.
- [ ] **Health Connect data types declaration** — declare **Steps** and **Sleep** only.
  This is required before a release can be sent for review. See
  [Publish your health app](https://developer.android.com/health-and-fitness/health-connect/publish.md.txt).
  Use concrete, user-facing explanations:

  > **Steps** — We aggregate today's step count from local midnight to the current time and
  > show it beside the user's movement and activity summary. The user opts in from the Diary
  > and can revoke access in Health Connect settings. The app only reads; it never writes,
  > sells or shares step data, and does not use it for advertising.
  >
  > **Sleep** — We read the user's last-night sleep sessions (between 18:00 the previous day
  > and midday today), merge overlaps, and show duration and the sleep window in the Diary.
  > A night of at least seven hours can credit the existing sleep habit once. It is read-only
  > and remains on-device unless the user manually exports a backup.

- [ ] **Data safety** — Play defines “collect” as transmitting data off the device.
  This release has no Internet permission, no ads SDK, no analytics SDK and no account
  system. Local diary, weight and Health Connect data is processed on-device only, so the
  accurate answer is **no data collected and no data shared**. Do not claim encryption in
  transit for data that never leaves the device. If any network feature is added later,
  update this form. See the
  [Data safety guidance](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en).
- [ ] **Content rating** — complete the IARC questionnaire honestly. Likely outcome is an
  Everyone / 3+ type rating, but use the rating Play assigns. No ads, gambling, violence,
  user-generated content or social features.
- [ ] **Target audience** — 18+ / adults. Do not opt into the Families programme; this app
  includes weight and health guidance and is not designed for children.
- [ ] **Data deletion** — no accounts exist, so there is no server-side account deletion.
  Explain that local data is removed by the in-app reset or Android's “Clear storage” /
  uninstall; Health Connect records are managed in Health Connect itself.

## 4. Store listing

Files: [`store/listing.md`](store/listing.md) has the short and full descriptions.
Use the 512×512 [`icon-512.png`](../icon-512.png) as the app icon and upload
[`store/feature-graphic.png`](store/feature-graphic.png) (exactly 1024×500, RGB PNG).

- [ ] App name: **Metabolic Quest**
- [ ] Short description and full description — copy from `store/listing.md`; keep health
  wording general (estimates and habits, not diagnosis or a cure).
- [ ] **2–8 phone screenshots** — use [`store/screenshots/`](store/screenshots/)
  (1080×2400, 20:9; Play allows up to 2.3:1). At least two are required.
- [ ] App category: **Health & Fitness**. Tags: nutrition, meal planning, habits, fitness.
- [ ] Developer contact email — enter a monitored address (not currently recorded in repo).
- [ ] Privacy policy URL — the live policy URL from step 3.
- [ ] Release notes for 5.9.1 — “Focus paths, faster navigation, optional Health Connect
  steps and sleep sync, privacy-first local storage.”

## 5. Testing and rollout

- [ ] Create the app in Play Console, upload the AAB to **Internal testing** first.
  Add yourself and a small group, install from the Play link, complete onboarding, grant
  and revoke Health Connect access, lock the screen and reopen the app, and test offline.
- [ ] Run the **Pre-launch report**. Check crashes, accessibility, and screenshot/device
  compatibility. `./gradlew lintDebug` is currently 0 errors (3 non-blocking version warnings).
- [ ] **New personal accounts** (created after 13 Nov 2023) must first run a **closed test
  with at least 12 testers opted in continuously for at least 14 days**, then apply for
  production access from the Dashboard. Organisation accounts and older personal accounts
  are not subject to that rule. See
  [App testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en).
- [ ] Apply for production access if required. Submit the app for review.
- [ ] Use a staged rollout and watch Android vitals / crash reports for the first days.

## 6. Privacy and health-claim checks before tapping Publish

- [ ] The live privacy policy matches the one linked from Health Connect.
- [ ] The in-app Health Connect rationale still says only steps and sleep, read-only,
  stored on-device, never uploaded and revocable.
- [ ] “Not medical advice / not a medical device” disclaimer remains visible in the footer.
- [ ] No other health data type is requested. A new data type or network feature needs a
  new declaration, policy update and Data-safety update.
- [ ] No Competitor, Life Score, Meta Quest or other third-party logos/names appear in shipping
  UI (the developer branch name is not shipped in the APK).
- [ ] The build has no `INTERNET` permission and backup/device-transfer is disabled; verify
  this after any manifest change with `aapt2 dump badging` / Play's app bundle explorer.

## 7. Originality and naming

Read [`ORIGINALITY.md`](ORIGINALITY.md). The app has a distinct product voice and feature
set, and no competitor names or assets are present in the shipping UI. A quick Play Store
search did not return an exact “Metabolic Quest” app, but this is **not** a trademark search
or legal opinion. Meta has `META QUEST` / `QUEST` filings covering software/fitness areas
and an unrelated `METABOQUEST` pharmaceutical mark exists. Before paying for a launch or
filing a trademark, get a formal clearance search for your country/classes, or pick a coined
name that avoids “Quest”. Only counsel can confirm the name is clear.

## Useful sources

- [Play Console setup and fee](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en)
- [Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [App testing for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Publish a Health Connect app](https://developer.android.com/health-and-fitness/health-connect/publish.md.txt)
- [Data safety form](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)
- [Store listing assets](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
