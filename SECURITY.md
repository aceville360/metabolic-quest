# Security Policy

## Reporting a vulnerability

Please do **not** open a public issue for a security bug. Use the repository's
**Security → Report a vulnerability** form (GitHub private vulnerability reporting).

Never attach real diary data, Health Connect records, backups or credentials. A minimal
reproduction with a fictional profile is enough.

## Threat model and controls

Metabolic Quest is a local-first app. It has no account system, no server, no ads, no
analytics, and the Android build has no `INTERNET` permission.

- **At rest:** diary/profile state is encrypted with AES-GCM. The non-extractable key is
  stored in IndexedDB on the same device. Legacy plaintext state is encrypted before the
  next save; the encrypted format is versioned (`mqenc1:`).
- **Android Health Connect:** only steps and sleep are requested, only after an explicit
  user action, and the app only reads. The bridge uses `WebViewCompat.addWebMessageListener`
  restricted to the local `https://appassets.androidplatform.net` origin and top-level
  frames. The old broad `addJavascriptInterface` object has been removed.
- **WebView:** network loads, file access and content access are disabled. JavaScript is
  required for the bundled offline UI and is restricted to bundled assets. External
  navigation is limited to `http(s)` URLs opened by the device browser. Cloud backup and
  device-to-device transfer are disabled in the manifest/data-extraction rules.
- **Health data deletion:** clearing app storage/uninstalling removes the local archive.
  Health Connect records are controlled in Health Connect itself.

Manual backups/export files are intentionally portable plain JSON and are not encrypted;
the privacy policy warns users to store them privately.

## CodeQL

The repository runs the GitHub CodeQL workflow at
[`.github/workflows/codeql.yml`](.github/workflows/codeql.yml) on pushes, pull requests
to `main`, and a weekly schedule. It uses `security-extended` queries for:

- `javascript-typescript`
- `java-kotlin` (built with the Android Gradle task)

### Audit result — 22 December 2026

The first run on `metabolic-quest-v5` reported three alerts.

| Rule | Result |
| --- | --- |
| `js/clear-text-storage-of-sensitive-data` | **Fixed.** Local state is now AES-GCM encrypted with a non-extractable IndexedDB-held key; legacy plaintext is migrated. |
| `java/android/webview-addjavascriptinterface` | **Fixed.** Removed `addJavascriptInterface`; the health bridge now uses an origin-scoped WebMessage listener. |
| `java/android/websettings-javascript-enabled` | **Reviewed and dismissed as “won't fix.”** JavaScript is essential to the bundled offline PWA. Mitigations: WebViewAssetLoader-only content, no file/content access, blocked network loads, no INTERNET permission, restricted external navigation, and an origin-scoped health message bridge. |

After the fixes, the CodeQL run on commit `1671565` reported one remaining alert — the
reviewed JavaScript-enabled warning. It was dismissed with that rationale in GitHub code
scanning. Open CodeQL alerts: **0**.

The scan covers JavaScript/TypeScript extraction and Java/Kotlin Android sources. It does
not replace a manual review of the native bridge, Health Connect policy compliance, or the
Play Console forms.
