# CalmTask — Release Checklist (Google Play Preparation)

Status key:
- `[x]` Completed and verified
- `[ ]` Pending
- `[!]` Needs review / action before external Google Play submission

---

## 1. App / Code

- `[!]` **Production application ID**: Currently `com.aistudio.calmtask.lvqpxn` (unique for AI Studio / dev installs). Decide whether to retain or set a final reverse-domain publisher ID prior to first Google Play upload (cannot be changed after publishing).
- `[!]` **Namespace**: Currently `com.example` (kept unchanged for AI Studio template compatibility; safe internally, optional to rename before long-term external distribution).
- `[x]` **versionName**: Set to `"1.0"` in `app/build.gradle.kts`.
- `[x]` **versionCode**: Set to `1` in `app/build.gradle.kts` (increment on every Play Store upload).
- `[ ]` **Release build (`bundleRelease` / `assembleRelease`)**: Not yet built/signed with a production Play upload keystore (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`).
- `[x]` **Debug code removed**: No temporary Phase 1 shell screens, dead preview strings, or debug-only UI gates remain in production source.
- `[x]` **Logging review**: Zero `Log.*` or `println()` calls exist in `app/src/main/`.
- `[x]` **Secrets / API key review**: Zero hardcoded secrets, zero `.env` file, zero API keys packaged (`.env.example` contains only a commented-out template line).
- `[x]` **Dependency review**: Unused Firebase, Retrofit, OkHttp, CameraX, Coil, Moshi, and Location libraries are commented out in `app/build.gradle.kts`.
- `[!]` **Build plugins review**: `secrets` and `google-services` plugins remain applied in `app/build.gradle.kts` from the AI Studio template (harmless with `MissingGoogleServicesStrategy.WARN`, review if stripping template plugins outside AI Studio).
- `[!]` **R8 / minification review**: `isMinifyEnabled = false` in `app/build.gradle.kts` `release` build type. Enable `isMinifyEnabled = true`, add/verify `proguard-rules.pro` for Room/DataStore/Compose, and smoke-test a minified release build before Play upload.
- `[ ]` **Resource shrinking review**: `isShrinkResources` is not enabled yet; enable alongside `isMinifyEnabled = true` and verify icons/fonts are retained.

---

## 2. Android Platform & Policy

- `[x]` **Target SDK**: `targetSdk = 36` (`compileSdk = 36`, minorApiLevel 1) — meets current Google Play target API requirements.
- `[x]` **Min SDK**: `minSdk = 24` — zero `java.time.*` API 26+ calls; API compatibility verified via Android Lint (`0` errors).
- `[x]` **Adaptive launcher icon**: Custom CalmTask adaptive icon (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `mipmap-anydpi-v26`) plus `mdpi`–`xxxhdpi` PNGs configured.
- `[x]` **App label**: `"CalmTask"` in `res/values/strings.xml`, `settings.gradle.kts`, and `metadata.json` (8 chars, compliant with Play metadata rules).
- `[x]` **Permissions**: Zero `<uses-permission>` entries declared in `AndroidManifest.xml` (no unnecessary or dangerous permissions).
- `[x]` **Android Manifest**: Single exported launcher activity (`MainActivity`), redundant activity `android:label` removed, `android:supportsRtl="true"`, Android Lint passes with 0 errors.
- `[!]` **Backup / data extraction rules**: `android:allowBackup="true"` currently references default template `backup_rules.xml` and `data_extraction_rules.xml`; review explicit include/exclude rules for `calmtask.db` and `calmtask_preferences`.
- `[x]` **Supported screen sizes**: Verified via Robolectric at `320dp` small phone, `412dp`/`480dp` phones, `840dp` tablet (`NavigationRail` + `720.dp` max reading width), and `640×360dp` compact landscape.
- `[x]` **Accessibility**: WCAG AA (`>= 4.5:1`) contrast in Light & Dark modes, `>= 48.dp × 48.dp` touch targets, TalkBack headings/roles/single-focus switches, keyboard IME actions, `1.6x` font scale, and reduced-motion support verified in `AccessibilityResponsiveRobolectricTest`.
- `[x]` **Dark / Light / System theme**: Light (default), Dark, and System modes implemented with synced edge-to-edge system bar icon polarity and DataStore persistence.

---

## 3. Testing & QA

- `[x]` **Unit tests**: Pure JVM suites (`CalmDateUtilsTest`, `TaskQueryEngineTest`, `ThemePreferencesTest`, `ExampleUnitTest`) passing.
- `[x]` **Robolectric tests**: 12 Robolectric suites passing (total **55 / 55** tests passing via `gradle :app:testDebugUnitTest`).
- `[x]` **Compose UI testing (Robolectric)**: End-to-end screen flows verified across Today, Upcoming, Lists, List Detail, Completed, Task Detail, Settings, Accessibility, and `FinalUserJourneyRobolectricTest`.
- `[ ]` **Real device / physical emulator QA — Fresh install**: Pending verification on physical Android hardware (API 24+ and latest Android).
- `[ ]` **Real device QA — Upgrade install**: Pending verification upgrading from versionCode N to N+1 with existing Room data.
- `[ ]` **Real device QA — Uninstall / reinstall**: Pending verification on physical device (including Auto Backup behavior).
- `[x]` **Cold start & database persistence**: Verified via Robolectric DB close/reopen and DataStore reload (`TaskPersistenceRobolectricTest`, `DataIntegrityEdgeCaseRobolectricTest`, `FinalUserJourneyRobolectricTest`); pending real-device cold-start timing check.
- `[x]` **Edge cases**: 0/1/10/125+ tasks, long text/Unicode/SQL characters, deleted-list FK undo sanitization, rapid toggles, leap-year/year-rollover dates verified in `DataIntegrityEdgeCaseRobolectricTest`.
- `[x]` **Different font scales**: `1.6x` font scale verified in `AccessibilityResponsiveRobolectricTest` (physical device TalkBack & `2.0x` manual check still recommended).
- `[x]` **Different screen sizes**: `320dp`, `412dp`, `480dp`, `840dp`, and `640×360dp` verified in Robolectric.
- `[x]` **Light / Dark / System theme**: Verified across Robolectric tests and DataStore restart tests.

---

## 4. Google Play Publishing

- `[ ]` **Android App Bundle (`.aab`)**: Build signed release `.aab` via `gradle :app:bundleRelease` using production upload key.
- `[ ]` **Play App Signing**: Enroll app in Google Play App Signing and generate dedicated upload keystore (do **not** use `debug.keystore` / `debug.keystore.base64`).
- `[ ]` **Store listing**: Finalize Google Play Console store listing metadata.
- `[ ]` **Screenshots**: Capture clean phone and tablet screenshots (Light & Dark themes).
- `[ ]` **Feature graphic**: Create `1024 × 500` px Play Store feature graphic.
- `[ ]` **High-res store icon**: Export `512 × 512` px PNG store icon matching CalmTask's adaptive icon.
- `[ ]` **Short description**: Draft `<= 80` character Play Store short description (no buzzwords/ALL CAPS).
- `[ ]` **Full description**: Draft accurate full description reflecting V1 local-only features.
- `[ ]` **Category**: Select **Productivity**.
- `[ ]` **Content rating**: Complete IARC content rating questionnaire in Play Console.
- `[ ]` **Data Safety form**: Declare accurately (no data collected or shared with third parties; all tasks/preferences remain on-device).
- `[!]` **Privacy Policy**: Publish a hosted public Privacy Policy URL and update the in-app placeholder text in `Settings → Privacy` (`strings.xml`: `settings_privacy_dialog_body`) with the live URL before store submission.
- `[ ]` **Developer / contact information**: Configure verified developer email/website in Play Console.
- `[ ]` **Testing & release tracks**: Upload to Internal Testing -> Closed Testing -> Production rollout track.
