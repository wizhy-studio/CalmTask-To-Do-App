# CalmTask — Known Issues, Limitations & Future Enhancements

This document distinguishes genuine **Known Issues & Release Blockers** from **Intentional V1 Limitations** and **Future Enhancements (V2)**.

---

## 1. Known Issues & Pre-Release Blockers

### Critical / Major Runtime Defects
- **None.** Zero critical or major runtime/data-integrity defects remain in V1 application code (verified via `compile_applet`, Android Lint with 0 errors, and 55/55 passing unit & Robolectric tests).

### Release Configuration & Store-Submission Blockers (Before Google Play Upload)
1. **Privacy Policy Placeholder Copy (`app/src/main/res/values/strings.xml`)**:
   - `settings_privacy_dialog_body` currently states: *"A full published policy link will accompany store distribution."*
   - **Action needed before Play release**: Publish a hosted Privacy Policy URL and link it in both Google Play Console and the Settings Privacy dialog.
2. **Release Signing Not Provisioned for External Distribution (`app/build.gradle.kts`)**:
   - The `release` signing config reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` from environment variables (defaulting to `${rootDir}/my-upload-key.jks`), which is not present in the repository.
   - **Action needed before Play release**: Provision a production upload keystore outside source control and enroll in Play App Signing.
3. **R8 Minification & Resource Shrinking Disabled (`app/build.gradle.kts`)**:
   - `buildTypes.release` currently has `isMinifyEnabled = false` and does not enable `isShrinkResources`.
   - **Action needed before Play release**: Enable R8 minification + resource shrinking, verify `proguard-rules.pro` rules for Room/DataStore/Compose, and test the release build end-to-end.
4. **Physical-Device / Instrumented Verification Pending**:
   - All 55 automated tests run on JVM and Robolectric (`app/src/test/`); the AI Studio cloud environment has no physical device or ADB access, so physical-device install, upgrade install, uninstall/reinstall, TalkBack manual walkthrough, and real-hardware cold-start profiling have not yet been executed.

### AI Studio / Template Leftovers & Minor Hygiene Items
1. **Debug Signing Key Artifact (`debug.keystore.base64` and gitignored `debug.keystore`)**:
   - Present because Google AI Studio uses `debug.keystore` / `debug.keystore.base64` and `signingConfigs.debugConfig` (standard `"android"` debug password) to build and update preview APKs consistently.
   - **Important**: Do **not** modify these inside AI Studio; never reuse this debug keystore for production Google Play releases.
2. **Application ID & Namespace (`app/build.gradle.kts`)**:
   - `applicationId` is `com.aistudio.calmtask.lvqpxn` and `namespace` is `com.example`. Confirm whether to switch `applicationId` to your final publisher domain before the very first Play Store upload.
3. **Template Plugins & Files**:
   - `app/build.gradle.kts` still applies the `secrets` and `google-services` Gradle plugins (with `MissingGoogleServicesStrategy.WARN`), `metadata.json` preserves `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API` as required by AI Studio, `.env.example` keeps a commented-out `GEMINI_API_KEY` template placeholder, and `public/assets/aistudio/` contains the original specification attachment. None of these package secrets or affect runtime behavior.
4. **Template XML Theme Name (`res/values/themes.xml` & `AndroidManifest.xml`)**:
   - The XML activity theme style is still named `Theme.MyApplication` (internal resource name only; all user-facing labels show `"CalmTask"`).
5. **Default Backup Rules (`res/xml/backup_rules.xml`, `res/xml/data_extraction_rules.xml`)**:
   - `AndroidManifest.xml` has `android:allowBackup="true"` pointing to unmodified template XML rule files (including a template comment `TODO` in `data_extraction_rules.xml`).
6. **String Pluralization (`PluralsCandidate` Android Lint info)**:
   - Nine count strings (e.g., `"%1$d lists"`, `"%1$d completed"`, `"%2$d task(s)"`) use `<string>` rather than Android `<plurals>`, which is fine in English V1 but should be migrated to `<plurals>` before multi-language localization.
7. **Screen File Size Technical Debt**:
   - Six Compose screen files exceed the 500-line modularity guideline (`SettingsScreen.kt` 779 lines, `ListDetailScreen.kt` 642, `TaskDetailScreen.kt` 638, `UpcomingScreen.kt` 630, `TaskEditorSheet.kt` 544, `ListsScreen.kt` 530).
8. **Room Schema Export Disabled (`CalmTaskDatabase.kt`)**:
   - `@Database(..., exportSchema = false)` is fine for `version = 1`, but should be switched to `exportSchema = true` before introducing `version = 2` migrations.
9. **No Gradle Wrapper Script (`./gradlew`)**:
   - The AI Studio environment uses system `gradle` directly and does not bundle `gradlew` / `gradle-wrapper.jar`; external CI or Android Studio checkouts may wish to generate the wrapper via `gradle wrapper`.

### UI & Accessibility Issues
- **No known UI or WCAG AA accessibility defects** in tested viewports (`320dp`–`840dp`, `640×360dp` landscape, `1.6x` font scale, Light & Dark modes, TalkBack semantics, reduced motion). Manual testing with physical TalkBack and `2.0x` system font scale on real hardware is still recommended prior to Play Store launch.

---

## 2. Intentional V1 Limitations (By Design)

These are **not bugs** — they are explicitly excluded from CalmTask V1 scope (see [`docs/PROJECT_RULES.md`](docs/PROJECT_RULES.md)):

- **Local-Only Persistence**: All tasks, lists, and settings are stored strictly on-device in Room SQLite and DataStore Preferences. There is no user login, cloud sync, or multi-device backup.
- **No Notifications or Reminders**: `dueDate` and `dueTime` are scheduling metadata only; V1 does not schedule alarms or request `POST_NOTIFICATIONS`.
- **No Subtasks or Recurring Tasks**: Tasks are single-level items without recurrence rules.
- **No Tags, Attachments, or Calendar Integration**: Organization is handled via Lists, Priority, Due Date/Time, Search, Filter, and Sort.
- **No Home-Screen Widgets, AI Features, or Collaboration**: Intentionally omitted to keep V1 minimal and focused.
- **`Start of week` Preference Scope**: Persisted in DataStore (`Monday` / `Sunday`) and surfaced in Settings for weekly rhythm consistency; Android's Material 3 `DatePicker` follows the device locale's calendar week start.

---

## 3. Future Enhancements (Potential V2 Roadmap)

- Subtasks / checklists (`subtasks` table with `ON DELETE CASCADE`)
- Recurring tasks (`recurrenceRule` column via Room `Migration(1, 2)`)
- Local notification reminders (`POST_NOTIFICATIONS` + WorkManager / AlarmManager)
- Tags & rich note/file attachments
- Android Glance home-screen widget for Today's focus
- Optional Google Sign-In + Firebase Firestore multi-device sync & cloud backup
- Google Calendar integration
- Optional AI-assisted natural-language task entry / task breakdown
- Engineering improvements: extract sub-sheets from >500-line screens, migrate to `<plurals>`, enable Room schema export, migrate Navigation Compose string routes to `@Serializable` type-safe routes, and add R8 release verification.
