# CalmTask — Changelog

All notable changes to CalmTask are recorded chronologically by development phase.

---

## [Phase 11] — Final Production Readiness Audit

### Audited & Cleaned Up
- **Dead Resource & Manifest Hygiene (`strings.xml`, `colors.xml`, `AndroidManifest.xml`)**:
  - Removed 37 unused Phase 1 preview/placeholder string resources (`shell_*` except active `shell_loading_label`, and `placeholder_*`).
  - Removed 7 unused default Android template entries from `res/values/colors.xml`.
  - Removed redundant `android:label="@string/app_name"` on `MainActivity` in `AndroidManifest.xml` (resolving Android Lint `RedundantLabel`).
- **Full Audit Across Architecture, UI, UX, Performance, Accessibility, Security & Play Policy**:
  - Confirmed zero exposed secrets, zero unnecessary permissions, zero `java.time.*` API 26+ hazards, zero hardcoded hex colors outside `ui/theme/`, stable `LazyColumn`/`LazyRow` item keys across all lists, WCAG AA contrast across Light & Dark themes, and full Play Policy compliance.

### Verified
- Added `FinalUserJourneyRobolectricTest` automating the full 15-step production journey (`Launch → Today → Create → Edit → Complete → Upcoming → Lists → Search → Filter → Completed → Restore → Settings → Dark Theme → Cold Restart → Verify Persistence`) against real Room SQLite and DataStore Preferences.
- Verified clean compilation (`compile_applet`), full Android Lint (`lint_applet`), and 100% passing unit & Robolectric test suite (`gradle :app:testDebugUnitTest`).

---

## [Phase 10] — Data Integrity + Edge-Case QA

### Fixed
- **Foreign-Key Crash Safety on Undo Restore & Reassignment (`TaskListDao.kt`, `TaskRepository.kt`, `CalmTaskAppContainer.kt`)**:
  - Added `TaskListDao.existsById(listId)` and wired `TaskListDao` into `RoomTaskRepository` so `upsertTask` and `moveTaskToList` automatically sanitize stale or deleted `listId` references to `null` (Unassigned) instead of throwing `SQLiteConstraintException` when undoing a task deletion after its list was removed.
- **Stale List Filter Sanitization (`CompletedViewModel.kt`)**:
  - Automatically clears `filterState.listId` to `null` when a filtered custom list is deleted, preventing broken `"Unassigned"` chip labels and zero-result traps.
- **Rapid Completion Toggle Race Protection (`TaskDetailViewModel.kt`)**:
  - Serialized `toggleCompletion()` with a `Mutex` and read the latest task state from `taskRepository.observeTaskById(taskId).first()` so rapid back-to-back taps never drop state changes.
- **Duplicate Collector Leak Prevention on Retry (`TodayViewModel.kt`, `UpcomingViewModel.kt`, `ListsViewModel.kt`, `ListDetailViewModel.kt`, `CompletedViewModel.kt`, `TaskDetailViewModel.kt`)**:
  - Tracked and cancelled prior observation `Job`s before relaunching repository Flow collection in `retry()`.

### Verified
- Added `DataIntegrityEdgeCaseRobolectricTest` (8 comprehensive suites covering all 23 Phase 10 scenarios): 0/1/10/125 task scaling without duplicates, extreme long titles/multiline descriptions/SQL & emoji characters, deleted-list FK undo/move & stale filter recovery, edit/delete timestamp invariants, 22 rapid consecutive completion/reopen toggles, leap-year/year-rollover/UTC DatePicker date-time boundaries, search/filter/sort accuracy on 126 mixed tasks, and full simulated cold-restart persistence across Room and DataStore.

---

## [Phase 9] — Accessibility + Responsive QA

### Improved
- **WCAG AA Color Contrast (`Color.kt`)**:
  - Refined `LightTextSecondary`, `LightTextMuted`, `LightPrimary`, `LightWarning`/`LightDanger`, `DarkTextMuted`, `DarkPrimary`, and `DarkHighlight` so every semantic foreground/background pair across both Light and Dark themes (including subtle chips and elevated surfaces) meets or exceeds WCAG AA (`>= 4.5:1`), verified programmatically via W3C relative luminance math.
- **Screen Reader (TalkBack) & Semantics**:
  - Added `Modifier.semantics { heading() }` to `CalmTopBar`, `CalmBottomSheet`, and section headers across **Today**, **Upcoming**, **List Detail**, **Task Detail**, and **Settings**.
  - Upgraded `CalmTaskCheckbox` from `clickable` to `Modifier.toggleable(value = checked, role = Role.Checkbox, ...)` for native checked/unchecked TalkBack announcements.
  - Eliminated the duplicate nested switch focus target on **Settings → Confirm before deleting** by merging the row into a single `toggleable(role = Role.Switch)` control (`Switch(onCheckedChange = null)`).
  - Wrapped segmented and picker option groups (`CalmThemeModeSelector`, `StartOfWeekSelector`, `DefaultListPickerSheet`, `MoveTaskToListSheet`, `ListEditorSheet` icon & accent pickers, and `UpcomingDateStrip`) in `Modifier.selectableGroup()` with `Modifier.selectable(...)` and descriptive TalkBack labels on date strip pills.
- **Reduced Motion & Keyboard Usability**:
  - Updated remaining `AnimatedVisibility` transitions in `CompletedScreen` and `TaskEditorSheet` to respect `CalmTaskTheme.isReducedMotion`.
  - Added `ImeAction.Search` (with automatic focus clear on submit) to `CalmSearchField` and `ImeAction.Done` (with form submission) to `ListEditorSheet`.
- **Responsive Layout & Large Font Scale Resilience**:
  - Made `CalmNavigationRail` vertically scrollable for compact landscape viewports (`w640dp-h360dp`) and added `TextOverflow.Ellipsis` to rail labels, `CalmPriorityBadge`, `CalmThemeModeSelector`, and `StartOfWeekSelector`.
  - Enforced explicit `48.dp x 48.dp` (`CalmDimensions.minTouchTarget`) bounds across all `IconButton` controls (`CalmTopBar`, `CalmTaskRow`, `CalmInputs`, `ListsScreen`, `ListDetailScreen`, `UpcomingScreen`, and `TaskDetailScreen`).
  - Added a `widthIn(max = 132.dp)` cap on `SettingsNavigationRow` trailing value pills so long list names never squeeze row titles on `320dp` screens or at large font scales.
- **Automated Verification**:
  - Added `AccessibilityResponsiveRobolectricTest` verifying WCAG AA contrast ratios, `320dp` small phone, `480dp` large phone, `840dp` tablet rail, `640x360dp` compact landscape, `1.6x` font scale, TalkBack headings/roles/single-switch focus, and reduced-motion execution.

---

## [Phase 8] — Complete UI/UX Polish

### Polished
- **Component Geometry & States**:
  - Unified rectangular button corner radii (`CalmRadius.md` / `16.dp`) across `CalmPrimaryButton`, `CalmSecondaryButton`, `CalmTonalButton`, and `CalmDestructiveButton` for harmonious side-by-side button pairs in sheets and detail views.
  - Added full disabled-state token coverage across `CalmInteractiveCard`, `CalmTaskCheckbox`, `CalmFilterChip`, and `CalmTextField` in both Light and Dark themes.
  - Upgraded `CalmFilterChip` selected borders to `CalmBorder.focused` (`1.5.dp`) for unmistakable selection feedback in both themes.
  - Harmonized `CalmThemeModeSelector` and `StartOfWeekSelector` active pill borders (`CalmBorder.thin` primary outline) and elevation.
- **Dark Mode Surface Hierarchy & Contrast**:
  - Refined `CalmCard`, `CalmElevatedCard`, `CalmInteractiveCard`, and `UpcomingScreen` date strip pills to rely on crisp surface stepping and hairline borders rather than dark drop shadows in Dark Mode.
  - Removed unintended Material 3 `tonalElevation` wash on `CalmConfirmDialog`, `CalmBottomSheet`, `TaskEditorSheet` TimePicker dialog, and `SettingsInfoDialog` so `surfaceElevated` remains true to the CalmTask Dark palette (`#2C2939`).
  - Added subtle Dark Mode border definition to `CalmSnackbarHost` and `CalmMetadataChip`, boosted `CalmTaskCheckbox` unchecked border visibility on dark cards, and improved unselected navigation icon contrast on `CalmBottomNavBar` and `CalmNavigationRail`.
- **Visual Hierarchy, Iconography & Purposeful Motion**:
  - Added subtle reduced-motion-aware completion color transitions (`container`, `border`, `title`) and gentle metadata recession on completed task rows in `CalmTaskRow`.
  - Aligned `ListsScreen` and `ListDetailScreen` progress animations to respect `CalmTaskTheme.isReducedMotion` (`CalmMotion.GentleMs` / `snap()`), and harmonized 100%-complete badge contrast across **Today**, **Lists**, and **List Detail**.
  - Aligned section header typography (`titleSmall`) between **Today** and **List Detail**, and aligned **Filter & Sort** sheet Priority and List chip icons with `TaskEditorSheet` and `CalmListStyle`.

---

## [Phase 7] — Settings + Theme Management

### Added
- Created `StartOfWeek` (`MONDAY`, `SUNDAY`) and `UserPreferences` domain models (`domain/model/UserPreferences.kt`).
- Extended `UserPreferencesStore` and `SettingsRepository` (`DataStoreSettingsRepository` + `InMemorySettingsRepository`) to persist `themeMode`, `defaultListId`, `startOfWeek`, and `confirmBeforeDelete` locally across app restarts.
- Extended `ThemeViewModel` to expose the full `UserPreferences` flow cleanly at the root.
- Built `SettingsViewModel` and `SettingsScreen` (`ui/screens/settings/`) with three clean, scannable sections:
  - **Appearance**: Light (default), Dark, and System theme selector with live updates, instant persistence, and descriptive subtitles.
  - **General**: Default list picker bottom sheet (`None` + all available lists with icons and pastel accents), Start of week segmented selector (`Monday` / `Sunday`), and Confirm before deleting tasks toggle switch.
  - **About**: App identity (`CalmTask`), version (`BuildConfig.VERSION_NAME`), About CalmTask modal dialog, and Privacy Policy placeholder modal dialog.
- Connected General settings across the app:
  - **Default list** pre-selects the configured list when creating new tasks on **Today** and **Upcoming** (falling back gracefully if that list is deleted).
  - **Confirm before deleting** is respected across **Today**, **Upcoming**, **List Detail**, **Completed**, and **Task Detail**, while preserving Undo Snackbar restoration.
- Audited all UI components for Dark Mode consistency and applied explicit CalmTask Light/Dark `DatePickerDefaults.colors(...)` to Material 3 DatePickers in `TaskEditorSheet` and `UpcomingScreen`.
- Removed the obsolete Phase 1 settings shell (`Phase1ShellScreens.kt`).
- Expanded `ThemePreferencesTest` (including simulated app-restart DataStore persistence) and added `SettingsScreenRobolectricTest`.

---

## [Phase 6] — Task Detail + Advanced Task UX

### Added
- Extended `CalmDateUtils` with `formatDetailDate` and `formatTimestamp` for human-readable detail dates and Created / Updated / Completed timestamps (API 24+ safe).
- Built `TaskDetailViewModel` and `TaskDetailScreen`:
  - Displays full non-truncated Title & Description (with calm fallback when optional fields are absent), animated Status badge (`Active` / `Completed` / `Overdue`), Due date, Due time, Priority badge, List medallion, and Activity timestamps (`Created`, `Last updated`, `Completed on`).
  - Full interactive actions: **Mark complete / Reopen task**, **Edit**, and **Delete** (with confirmation dialog, smooth pop-back navigation, and persistent Undo Snackbar restoration).
  - Graceful `NotFound` and `Error` fallbacks.
- Enhanced `TaskEditorSheet` UX:
  - Added quick **Next week** date preset and **Morning (9:00 AM)**, **Afternoon (2:00 PM)**, and **Evening (6:00 PM)** time presets alongside native Material 3 DatePicker/TimePicker controls.
  - Added priority icons, custom list icons from `CalmListStyle`, long-title character count indicator, `ImeAction.Next` keyboard flow, and reduced-motion-aware size/visibility animations.
- Connected task row tap across **Today**, **Upcoming**, **List Detail**, and **Completed** to open `TaskDetailScreen`, with smooth reduced-motion-aware `NavHost` transitions in `CalmTaskApp`.
- Added `TaskDetailScreenRobolectricTest` and updated `TodayScreenRobolectricTest` and `UpcomingScreenRobolectricTest`.

---

## [Phase 5] — Completed Tasks + Search + Filters + Sorting

### Added
- Created pure domain query engine (`TaskQueryModels.kt`: `TaskStatusFilter`, `TaskSortOption`, `TaskFilterState`, `TaskQueryEngine`) supporting case-insensitive search across **task title**, **description**, and **list name** (including Unassigned), combined **Status** (`Completed` / `All` / `Active`), **Priority**, and **List** filters, and deterministic sorting by **Due date**, **Created date**, and **Priority**.
- Extended `CalmTaskItemWithActions` with an explicit **Restore task** overflow menu option for completed tasks alongside one-tap checkbox reopening.
- Built `CompletedViewModel`, `CompletedScreen`, and `TaskFilterSortSheet`:
  - Completed task archive with quick Restore, Edit, and Delete (with confirmation dialog & Undo Snackbar).
  - Calm, uncluttered search bar + single horizontal control row (Status chips, Filters sheet trigger with active count badge, and 1-tap Sort dropdown) plus conditional active secondary filter chips and one-tap Reset.
  - Distinct intentional empty states for no completed tasks vs. no search/filter matches (with `"Clear filters"` recovery CTA).
- Wired `CompletedScreen` into `CalmTaskApp`.
- Added `TaskQueryEngineTest` and `CompletedScreenRobolectricTest`, and updated `CalmTaskShellRobolectricTest`.

---

## [Phase 4] — Lists / Projects

### Added
- Extended `TaskListDao`, `TaskDao`, `TaskListRepository`, and `TaskRepository` with `observeListById`, `getMaxSortOrder`, `createList`, `updateList`, `deleteList`, `observeTasksByList`, `observeUnassignedTasks`, and `moveTaskToList`.
- Added curated Light/Dark pastel list accent and rounded icon registry (`CalmListStyle.kt`) and parameterized list detail route (`CalmTaskRoutes.listDetailRoute` + `UNASSIGNED_LIST_ID`).
- Enhanced reusable `TaskEditorSheet` with `defaultListId` pre-selection and `CalmTaskItemWithActions` with optional `Move to list` overflow menu action.
- Built `ListsViewModel`, `ListsScreen`, `ListEditorSheet`, `ListDetailViewModel`, and `ListDetailScreen`:
  - Overview of all default (`Personal`, `Work`, `Health`, `Shopping`) and custom lists with pastel icon medallions, task counts, animated progress bars, and completion percentages.
  - Create, rename, and customize list icon/accent via `ListEditorSheet` with required-name validation.
  - Safe list deletion confirmation clearly informing the user when tasks will be preserved and moved to **Unassigned** (backed by Room `ForeignKey.SET_NULL`), plus an automatic **Unassigned** summary card when unassigned tasks exist.
  - Full `ListDetailScreen` with active/completed sections, direct task creation pre-assigned to the list, quick `Move to list` bottom sheet, list rename action, and task deletion with Undo Snackbar.
- Wired `ListsScreen` and `ListDetailScreen` into `CalmTaskApp`.
- Added `ListsScreenRobolectricTest` and expanded `TaskPersistenceRobolectricTest` and `CalmTaskShellRobolectricTest`.

---

## [Phase 3] — Upcoming Tasks

### Added
- Extended `CalmDateUtils` with `DateStripItem`, `buildUpcomingDateStrip`, `isFutureDate`, and `formatUpcomingSectionHeader` (handling month, year, and leap-year boundaries safely on API 24+).
- Extracted reusable `CalmTaskItemWithActions` in `CalmTaskRow.kt` and refactored `TodayScreen` to share it without code duplication.
- Built `UpcomingViewModel` and `UpcomingScreen` supporting:
  - Interactive 14-day horizontal date strip (`All`, `Today`, `Tomorrow`, and future dates with active-task dot indicators) plus a native Material 3 Calendar `DatePickerDialog` for picking any date.
  - Chronological grouping for **Tomorrow**, **Future dates**, and **No due date**, with per-group task counts and active upcoming count subtitle.
  - Completed future tasks visibility toggle (`Completed (N)`), inline task completion/reopen, editing, deletion with confirmation & Undo Snackbar, and contextual empty states.
- Wired `UpcomingScreen` into `CalmTaskApp` navigation graph.
- Expanded `CalmDateUtilsTest` and added `UpcomingScreenRobolectricTest`.

---

## [Phase 2] — Today Screen & Core Task Management

### Added
- Implemented core domain models (`Task`, `TaskList` with initial seeded lists: Personal, Work, Health, Shopping) and API 24+ safe `CalmDateUtils`.
- Implemented local Room SQLite persistence (`CalmTaskDatabase`, `TaskEntity`, `TaskListEntity`, `TaskDao`, `TaskListDao`, `RoomTaskRepository`, `RoomTaskListRepository`) wired into `CalmTaskAppContainer`.
- Built reusable `TaskEditorSheet` (Create & Edit Task modal bottom sheet) supporting Title (with validation), Description, Due Date (`Today`, `Tomorrow`, Material 3 `DatePickerDialog`, `No date`), Due Time (Material 3 `TimePicker`, `Clear`), Priority, List selection, Save/Cancel, and unsaved-changes discard confirmation.
- Built `TodayScreen` and `TodayViewModel` featuring time-aware greeting, current date header, Today's task count & animated progress card, Active & Completed sections, priority/list/due-time badges, intentional Empty state, Loading/Error states, `+` FAB, task completion/reopen, tap-to-edit, Delete confirmation dialog, and Undo Snackbar restoration.
- Added automated unit & Robolectric tests (`CalmDateUtilsTest`, `TaskPersistenceRobolectricTest`, `TodayScreenRobolectricTest`) and updated `CalmTaskShellRobolectricTest`.

---

## [Phase 1] — Visual Foundation & Application Shell

### Added
- Bundled local Google Fonts (`Outfit` and `Plus Jakarta Sans`) in `app/src/main/res/font/` via `font-util`.
- Implemented domain models `ThemeMode` (`LIGHT` default, `DARK`, `SYSTEM`) and `Priority` (`LOW`, `MEDIUM`, `HIGH`).
- Implemented DataStore Preferences persistence (`UserPreferencesStore`, `SettingsRepository`, `ThemeViewModel`, `CalmTaskAppContainer`, `CalmTaskApplication`).
- Implemented centralized CalmTask Theme & Design Token system:
  - `Color.kt`, `CalmTaskColors.kt`, `Tokens.kt` (`CalmSpacing`, `CalmRadius`, `CalmBorder`, `CalmElevation`, `CalmIconSize`, `CalmDimensions`, `CalmMotion`, `LocalCalmReducedMotion`), `Type.kt`, `Theme.kt`.
- Built complete reusable component library under `ui/components/`:
  - Buttons & FAB (`CalmButtons.kt`)
  - Cards (`CalmCards.kt`)
  - Inputs & Search bar (`CalmInputs.kt`)
  - Animated circular Task Checkbox (`CalmCheckbox.kt`)
  - Filter Chips, Priority Badges, Metadata Chips (`CalmChips.kt`)
  - Canonical Task Row (`CalmTaskRow.kt`)
  - Edge-to-edge Top App Bar (`CalmTopBar.kt`)
  - Adaptive Bottom Navigation Bar & Tablet Navigation Rail (`CalmNavigation.kt`)
  - Confirmation Modal Dialog & Modal Bottom Sheet (`CalmDialogsAndSheets.kt`)
  - Snackbar/Toast Host, Loading, Empty, Error, Success Banner & Theme Mode Selector (`CalmStateFeedback.kt`)
- Implemented adaptive 5-tab `CalmTaskApp` navigation shell (`Today`, `Upcoming`, `Lists`, `Completed`, `Settings`) with Phase 1 visual foundation preview and working persisted Light/Dark/System theme switching.
- Added automated unit & Robolectric UI tests (`ThemePreferencesTest.kt`, `CalmTaskShellRobolectricTest.kt`).

---

## [Phase 0] — Project Audit, Product Architecture & Design System

### Added
- Created core architecture and product documentation suite in `/docs/`:
  - `docs/PROJECT_RULES.md` — Phased execution governance, coding standards, Compose/accessibility rules, and V1/V2 scope boundaries.
  - `docs/PRODUCT_SPEC.md` — Environment/stack audit, Clean MVVM architecture, target package structure, technical risks, scalability plan, and 11-phase roadmap.
  - `docs/DESIGN_SYSTEM.md` — Complete CalmTask Light & Dark semantic color tokens, `Outfit` + `Plus Jakarta Sans` typography scale, 8dp spacing scale, corner radii, borders, subtle elevation, iconography, and reusable component specs.
  - `docs/DATA_MODEL.md` — Room SQLite schema (`tasks`, `task_lists`), ISO-8601 date/time storage strategy for API 24+, DataStore Preferences schema, repository contracts, and V2 migration readiness.
  - `docs/UX_FLOW.md` — Adaptive 5-tab navigation architecture (`BottomNavBar` / `NavigationRail`), 8-screen inventory, core user journeys, empty/loading/error feedback matrix, and reduced-motion rules.
  - `docs/CHANGELOG.md` — Phase-by-phase changelog initialized.
- Configured custom CalmTask adaptive launcher icon (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`) and raster PNG mipmaps (`mdpi`–`xxxhdpi` square + circular round icons), removing default Android template `.webp` launcher assets.

### Changed
- Set application identity to **CalmTask** across `metadata.json`, `settings.gradle.kts`, and `app/src/main/res/values/strings.xml`.
- Assigned unique `applicationId = "com.aistudio.calmtask.lvqpxn"` in `app/build.gradle.kts` (preserving `namespace = "com.example"`).
- Enabled core V1 dependencies (`androidx.datastore:datastore-preferences` and `androidx.navigation:navigation-compose`) and commented out unused Firebase/network/Moshi dependencies in `app/build.gradle.kts` for lean builds.
- Updated `ExampleRobolectricTest.kt` to verify `"CalmTask"` app name resource.

### Verified
- Build compilation (`compile_applet`) and JVM/Robolectric unit tests (`gradle :app:testDebugUnitTest`).
