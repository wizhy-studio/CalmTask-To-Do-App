# CalmTask

**CalmTask** is a calm, minimal, local-first Android To-Do and daily task planner built with Kotlin, Jetpack Compose, and Material Design 3. Designed around **Calm Productivity**, it pairs soft pastel lavender aesthetics with intentional Light and Dark themes, crisp WCAG AA legibility, and dependable on-device storage.

---

## Project Status

- **Current Phase**: Phases 0–11 completed (V1 implementation, QA, and production readiness audit complete).
- **Automated Verification**: `compile_applet` passes, Android Lint (`gradle lint`) passes with 0 errors, and `gradle :app:testDebugUnitTest` passes **55 / 55 tests** across 16 unit and Robolectric test suites.
- **Production Readiness Status**: Application code is V1 feature-complete with zero critical or major defects; external Google Play release still requires completing store-release items (final production `applicationId`, Play App Signing / upload keystore, R8 minification verification, real-device QA, hosted Privacy Policy URL, and Play Store listing assets). See [`RELEASE_CHECKLIST.md`](RELEASE_CHECKLIST.md) and [`KNOWN_ISSUES.md`](KNOWN_ISSUES.md).

---

## Implemented V1 Features

- **Today**: Time-aware greeting, formatted date header, daily progress bar and completion percentage, active and completed task sections (including overdue active tasks), `+` FAB quick creation, inline complete/reopen, edit, and delete with confirmation + Undo Snackbar.
- **Upcoming**: Interactive 14-day horizontal date strip with active-task dot indicators, Material 3 `DatePickerDialog` for arbitrary date selection, chronological grouping (Tomorrow, Future dates, No due date), completed-task visibility toggle, and inline task actions.
- **Lists / Projects**: Four default seeded lists (**Personal**, **Work**, **Health**, **Shopping**) plus custom list creation, editing/renaming, curated icons and pastel accents, per-list completion progress, dedicated **List Detail** view, **Move to list** action, and safe non-destructive list deletion (moving remaining tasks to **Unassigned** via SQLite `ON DELETE SET NULL`).
- **Completed, Search, Filters & Sorting**: Completed task archive with one-tap restore, case-insensitive search across task title, description, and list name (including Unassigned), combined Status (`Completed` / `All` / `Active`), Priority, and List filters, deterministic sorting (`Due date`, `Created date`, `Priority`), and clear empty/no-results states.
- **Task Detail & Editor**: Full non-truncated detail view with animated status badge (`Active` / `Completed` / `Overdue`), metadata, activity timestamps (`Created`, `Last updated`, `Completed on`), and shared `TaskEditorSheet` modal with quick date/time presets, native Material 3 DatePicker/TimePicker, required-title validation, and unsaved-changes discard guard.
- **Settings & Theme Management**: Live **Light** (default), **Dark**, and **System** theme switching persisted across restarts; **Default list** selector; **Start of week** (`Monday` / `Sunday`); **Confirm before deleting** toggle respected across all screens; About and local Privacy dialogs.

### Intentionally Excluded from V1 (Deferred to V2)

- User accounts, login, and authentication
- Cloud database, cloud backup, and multi-device synchronization
- Subtasks and recurring tasks
- Reminders and push notifications
- Tags, standalone notes, and file attachments
- Calendar / Google Calendar integration
- Home-screen widgets
- AI task entry, task breakdown, or productivity insights
- Sharing and multi-user collaboration

---

## Technology Stack & Android Configuration

| Property | Value |
|----------|-------|
| **Application ID** | `com.aistudio.calmtask.lvqpxn` |
| **Namespace** | `com.example` |
| **Version** | `versionName = "1.0"`, `versionCode = 1` |
| **Android SDK** | `compileSdk = 36` (minorApiLevel 1), `targetSdk = 36`, `minSdk = 24` |
| **Language** | Kotlin `2.4.21` (Java 11 source/target) |
| **Build System** | Gradle Kotlin DSL (`AGP 9.1.1`, `KSP 2.3.5`) |
| **UI** | Jetpack Compose BOM `2024.09.00`, Material 3, Material Icons Extended |
| **Navigation** | `androidx.navigation:navigation-compose:2.8.9` |
| **Local Database** | Room `2.7.0` (`room-runtime`, `room-ktx`, `room-compiler`) |
| **Preferences** | Jetpack DataStore Preferences `1.1.7` |
| **Concurrency / Lifecycle** | Kotlin Coroutines `1.10.2`, Lifecycle Compose `2.8.7` |
| **Fonts** | Locally bundled `Outfit` and `Plus Jakarta Sans` (`app/src/main/res/font/`) |
| **Testing** | JUnit `4.13.2`, Robolectric `4.16.1`, Coroutines Test `1.10.2`, Compose UI Test |

Unused network, Firebase, CameraX, location, and image-loading dependencies are commented out in `app/build.gradle.kts`.

---

## Architecture & Persistence

CalmTask follows **Clean MVVM with Unidirectional Data Flow (UDF)** and manual constructor injection (`CalmTaskAppContainer` initialized in `CalmTaskApplication`):

- **`domain/`**: Pure Kotlin models (`Task`, `TaskList`, `Priority`, `ThemeMode`, `UserPreferences`, `TaskQueryModels`/`TaskQueryEngine`) and API 24+ safe date/time helpers (`CalmDateUtils` backed by `java.util.Calendar` and ISO-8601 `"YYYY-MM-DD"` / `"HH:mm"` strings).
- **`data/`**:
  - **Room SQLite (`calmtask.db`, version 1)**: `tasks` and `task_lists` tables with indices on `listId`, `dueDate`, `completed`, `priorityWeight`, and `sortOrder`, plus `ForeignKey(onDelete = SET_NULL)` from `tasks.listId` to `task_lists.id`.
  - **DataStore Preferences (`calmtask_preferences`)**: Persists `theme_mode`, `default_list_id`, `start_of_week`, and `confirm_before_delete`.
  - **Repositories**: `RoomTaskRepository` (with stale `listId` foreign-key sanitization on restore/move), `RoomTaskListRepository` (mutex-guarded default list seeding), and `DataStoreSettingsRepository`.
- **`ui/`**: Centralized design tokens (`ui/theme/`), reusable Material 3 components (`ui/components/`), adaptive navigation shell (`ui/navigation/CalmTaskApp.kt`), and feature screens + ViewModels (`ui/screens/`).

---

## Navigation, Theming & Accessibility

- **Adaptive Navigation**: 5 primary destinations (`today`, `upcoming`, `lists`, `completed`, `settings`) plus secondary routes (`lists/{listId}`, `task/{taskId}`). Uses `CalmBottomNavBar` below `600.dp` width and switches to a vertically scrollable `CalmNavigationRail` with centered `720.dp` max reading width at `>= 600.dp`. Task creation and editing use an in-context `TaskEditorSheet` modal bottom sheet.
- **Theme Support**: Intentional **Light** (soft lavender mist `#F0EEF6` / `#FFFFFF`), **Dark** (deep twilight slate `#181722` / `#242230` / `#2C2939`), and **System** modes with edge-to-edge system bar icon synchronization.
- **Accessibility**: WCAG AA (`>= 4.5:1`) contrast across Light and Dark semantic token pairs (verified programmatically), `>= 48.dp × 48.dp` touch targets, `heading()` semantics on titles/sections, `Role.Checkbox` and single-focus `Role.Switch` controls, `selectableGroup()` pickers, keyboard IME actions, `1.6x` font-scale testing, and system reduced-motion support (`LocalCalmReducedMotion`).

---

## Building & Testing

### Build Requirements

- JDK 17+ (project compiles with Java 11 bytecode compatibility; verified on JDK 21)
- Android SDK Platform 36 (`ANDROID_SDK_ROOT` configured)
- Gradle 9.x (installed in environment; note this repository does not bundle `./gradlew` wrapper scripts)

### Common Commands

```bash
# Build debug APK
gradle :app:assembleDebug

# Run all 55 local JVM unit & Robolectric UI/persistence tests
gradle :app:testDebugUnitTest

# Run Android Lint checks
gradle lint

# Generate release APK / Android App Bundle (requires release keystore env vars)
KEYSTORE_PATH=/path/to/upload-key.jks \
STORE_PASSWORD=... \
KEY_PASSWORD=... \
gradle :app:bundleRelease
```

### Automated Test Suite (16 Test Classes, 55 Tests)

- **Unit Tests**: `CalmDateUtilsTest`, `TaskQueryEngineTest`, `ThemePreferencesTest`, `ExampleUnitTest`
- **Robolectric UI & Persistence Tests**: `CalmTaskShellRobolectricTest`, `TodayScreenRobolectricTest`, `UpcomingScreenRobolectricTest`, `ListsScreenRobolectricTest`, `CompletedScreenRobolectricTest`, `TaskDetailScreenRobolectricTest`, `SettingsScreenRobolectricTest`, `TaskPersistenceRobolectricTest`, `AccessibilityResponsiveRobolectricTest`, `DataIntegrityEdgeCaseRobolectricTest`, `FinalUserJourneyRobolectricTest`, `ExampleRobolectricTest`

---

## Project Documentation

- [`CHANGELOG.md`](CHANGELOG.md) — Chronological phase-by-phase changelog (Phases 0–11)
- [`RELEASE_CHECKLIST.md`](RELEASE_CHECKLIST.md) — Practical pre-release and Google Play publishing checklist
- [`KNOWN_ISSUES.md`](KNOWN_ISSUES.md) — Genuine known issues, template artifacts, intentional V1 limits, and V2 roadmap
- [`docs/PROJECT_RULES.md`](docs/PROJECT_RULES.md) — Phased execution governance and engineering standards
- [`docs/PRODUCT_SPEC.md`](docs/PRODUCT_SPEC.md) — Architecture, stack audit, and module structure
- [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md) — Light/Dark semantic tokens, typography, spacing, and components
- [`docs/DATA_MODEL.md`](docs/DATA_MODEL.md) — Room schema, DataStore preferences, repositories, ViewModels, and integrity rules
- [`docs/UX_FLOW.md`](docs/UX_FLOW.md) — Navigation architecture, core user journeys, and state feedback matrix
