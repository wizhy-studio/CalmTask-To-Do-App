# CalmTask — Product Specification & Architecture

## 1. Product Vision

**CalmTask** is a calm, minimal, mobile-first To-Do and task planner Android application built around the philosophy of **Calm Productivity**. Every layout, color relationship, micro-interaction, and workflow is crafted to lower cognitive load, make daily priorities effortless to scan, and provide dependable local-first task management.

- **Brand Personality**: Calm, elegant, minimal, modern, friendly, focused, uncluttered.
- **Visual Direction**: Soft pastel lavender aesthetic inspired by serene pastel task planners (original CalmTask interface, no copied assets or layouts), with an intentionally crafted Light Mode (default) and Deep Twilight Lavender Dark Mode.

---

## 2. Environment & Technology Stack Audit (Phase 0)

Audited from `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, and `gradle.properties`:

| Layer | Technology / Version | Notes |
|-------|----------------------|-------|
| **Platform** | Android (`compileSdk 36`, `targetSdk 36`, `minSdk 24`) | Java 11 source/target compatibility |
| **Language** | Kotlin `2.4.21` (AGP `9.1.1` built-in Kotlin support) | 100% Kotlin |
| **UI Framework** | Jetpack Compose BOM `2024.09.00` + Material 3 | Edge-to-edge enabled, `material-icons-extended` included |
| **Navigation** | `androidx.navigation:navigation-compose:2.8.9` | Enabled for Phase 1+ shell & multi-screen routing |
| **Local Database** | Room `2.7.0` (`room-runtime`, `room-ktx`, `room-compiler` via KSP `2.3.5`) | Primary structured store for Tasks & Lists |
| **Preferences** | `androidx.datastore:datastore-preferences:1.1.7` | Theme mode (`Light`/`Dark`/`System`) & Settings persistence |
| **Concurrency** | Kotlin Coroutines `1.10.2` (`coroutines-core`, `coroutines-android`) | Reactive `Flow` / `StateFlow` pipeline |
| **Lifecycle / MVVM** | `lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose` `2.8.7` | `collectAsStateWithLifecycle()` |
| **Testing** | JUnit 4 `4.13.2`, Robolectric `4.16.1`, Coroutines Test `1.10.2`, Compose UI Test | Fast local JVM & Robolectric verification |
| **APK Hygiene** | Unused Firebase, Retrofit, Moshi, OkHttp dependencies commented out | Lean APK, faster incremental builds, zero unused network SDKs |
| **App Identity** | `applicationId = "com.aistudio.calmtask.lvqpxn"`, `namespace = "com.example"` | Custom CalmTask adaptive launcher icon configured |

---

## 3. Application Architecture (Clean MVVM)

CalmTask uses a lightweight, maintainable **Unidirectional Data Flow (UDF) MVVM** architecture with clear separation of concerns across 4 layers:

```
┌──────────────────────────────────────────────────────────┐
│  UI Layer (Jetpack Compose Screens + Reusable Components) │
│  - Stateless/hoisted composables + StateFlow collectors  │
│  - Consumes UiState, emits explicit User Events          │
├──────────────────────────────────────────────────────────┤
│  Presentation Layer (ViewModels + UI State Models)       │
│  - Holds StateFlow<ScreenUiState> & one-shot UiEvents    │
│  - Coordinates repositories, validation, undo buffers    │
├──────────────────────────────────────────────────────────┤
│  Domain Layer (Pure Kotlin Models, Rules, Utilities)     │
│  - Task, TaskList, Priority, ThemeMode, Filter/Sort      │
│  - CalmDateUtils, validation rules, progress calculators │
├──────────────────────────────────────────────────────────┤
│  Data Layer (Repositories + Room + DataStore)            │
│  - TaskRepository, ListRepository, SettingsRepository    │
│  - CalmTaskDatabase (TaskDao, TaskListDao)               │
│  - UserPreferencesDataStore                              │
└──────────────────────────────────────────────────────────┘
```

### Dependency Injection Strategy
- **Manual Constructor Injection** via `CalmTaskAppContainer` (created once in `CalmTaskApplication` / application context singleton).
- ViewModels receive repository interfaces via lightweight `ViewModelProvider.Factory` helpers.
- Avoids Hilt/Dagger build-time overhead while remaining 100% testable with fake/in-memory repositories.

---

## 4. Implemented Project Structure

Namespace remains `com.example` per Android template constraints; all CalmTask packages are cleanly organized under `app/src/main/java/com/example/`:

```
app/src/main/java/com/example/
├── MainActivity.kt                      # Single-Activity host, edge-to-edge, theme binding
├── CalmTaskApplication.kt               # Initializes CalmTaskAppContainer
├── di/
│   └── CalmTaskAppContainer.kt          # Constructor-injected repositories & DB holder
├── domain/
│   ├── model/
│   │   ├── Task.kt                      # Core domain model
│   │   ├── TaskList.kt                  # List/Project domain model + default seeded lists
│   │   ├── Priority.kt                  # LOW, MEDIUM, HIGH enum
│   │   ├── ThemeMode.kt                 # LIGHT (default), DARK, SYSTEM
│   │   ├── UserPreferences.kt           # UserPreferences & StartOfWeek models
│   │   └── TaskQueryModels.kt           # Filter, Sort, Search models & TaskQueryEngine
│   └── util/
│       └── CalmDateUtils.kt             # API 24+ safe ISO-8601 date/time helpers
├── data/
│   ├── local/
│   │   ├── CalmTaskDatabase.kt          # Room database (version 1)
│   │   ├── entity/
│   │   │   ├── TaskEntity.kt
│   │   │   └── TaskListEntity.kt
│   │   ├── dao/
│   │   │   ├── TaskDao.kt
│   │   │   └── TaskListDao.kt
│   │   └── preferences/
│   │       └── UserPreferencesStore.kt  # DataStore Preferences for theme & settings
│   └── repository/
│       ├── TaskRepository.kt            # Interface + RoomTaskRepository
│       ├── TaskListRepository.kt        # Interface + RoomTaskListRepository
│       └── SettingsRepository.kt        # Interface + DataStoreSettingsRepository + InMemory
└── ui/
    ├── ThemeViewModel.kt                # Root theme & preferences ViewModel
    ├── theme/
    │   ├── Color.kt                     # Raw WCAG AA Light, Dark & List palette constants
    │   ├── CalmTaskColors.kt            # Semantic CompositionLocal color tokens
    │   ├── CalmListStyle.kt             # Curated pastel list accent & rounded icon registry
    │   ├── Tokens.kt                    # Spacing, Radius, Borders, Elevation, Icon sizes, Motion
    │   ├── Type.kt                      # Bundled Google Fonts (Outfit + Plus Jakarta Sans)
    │   └── Theme.kt                     # CalmTaskTheme (Light default, Dark, System)
    ├── components/
    │   ├── CalmButtons.kt               # Primary, Secondary, Tonal, Text, Destructive, FAB
    │   ├── CalmCards.kt                 # Surface, Elevated, Interactive cards
    │   ├── CalmInputs.kt                # Text field, Multiline notes field, Search bar
    │   ├── CalmCheckbox.kt              # Custom animated circular completion control
    │   ├── CalmChips.kt                 # Priority, Date, List, Filter chips
    │   ├── CalmTaskRow.kt               # Canonical reusable task item row & actions wrapper
    │   ├── CalmTopBar.kt                # Screen header / top app bar
    │   ├── CalmNavigation.kt            # Bottom NavigationBar + Tablet NavigationRail
    │   ├── CalmDialogsAndSheets.kt      # Confirmation modal + ModalBottomSheet wrapper
    │   └── CalmStateFeedback.kt         # Snackbar/Toast, Loading, Empty, Error, Theme selector
    ├── navigation/
    │   ├── CalmTaskRoutes.kt            # Centralized route constants & argument helpers
    │   └── CalmTaskApp.kt               # Adaptive app shell + NavHost wiring
    └── screens/
        ├── today/                       # TodayScreen, TodayViewModel
        ├── upcoming/                    # UpcomingScreen, UpcomingViewModel
        ├── lists/                       # ListsScreen, ListsViewModel, ListEditorSheet, ListDetailScreen, ListDetailViewModel
        ├── completed/                   # CompletedScreen, CompletedViewModel, TaskFilterSortSheet
        ├── taskdetail/                  # TaskDetailScreen, TaskDetailViewModel
        ├── taskeditor/                  # Shared Create/Edit TaskEditorSheet
        └── settings/                    # SettingsScreen, SettingsViewModel
```

---

## 5. Core Screen Inventory (8 Screens Total)

1. **Today** *(Primary Tab 1 — Default Start Destination)*: Greeting, current date, today's task count & progress bar, today's tasks (incomplete + completed), quick add FAB.
2. **Upcoming** *(Primary Tab 2)*: Date strip/picker, grouped schedule (Tomorrow, Future dates, No-date tasks), task counts, inline actions.
3. **Lists** *(Primary Tab 3 + List Detail sub-route)*: Default lists (Personal, Work, Health, Shopping) + custom lists with icon, accent, counts, progress, and per-list task view.
4. **Completed** *(Primary Tab 4)*: Completed history with restore/delete, integrated Search, Filter, and Sort controls.
5. **Settings** *(Primary Tab 5)*: Appearance (Light / Dark / System), General (Default list, Start of week, Delete confirmation), About & Privacy placeholder.
6. **Task Detail** *(Secondary Route)*: Full read view of title, description, status, due date/time, priority, list, created/updated timestamps, plus Edit/Complete/Reopen/Delete actions.
7. **Create Task** *(Modal Bottom Sheet / Focused Route)*: Title, description, date picker, time picker, priority selector, list selector, Save/Cancel with validation and discard guard.
8. **Edit Task** *(Shared Editor Component pre-populated with existing task)*: Same accessible form controls as Create Task, with dirty-state protection.

---

## 6. State Management Strategy

- **Screen State**: Immutable `data class` or `sealed interface` (e.g., `Loading`, `Success`, `Error`) exposed via `StateFlow`.
- **One-Shot UI Feedback** (Snackbars, Undo Delete actions, Navigation pops): Emitted via buffered `Channel<UiEffect>` exposed as `Flow<UiEffect>` so events are never lost or replayed on rotation.
- **Global Theme & Preferences**: Collected at the root `MainActivity` from `SettingsRepository.preferencesFlow` (`StateFlow` with `ThemeMode.LIGHT` initial value until DataStore emits, preventing dark-flash on default light startup while restoring saved Dark/System mode smoothly).
- **Undo Deletion**: Soft-hold deleted task object in ViewModel during Snackbar duration (or re-insert with original ID/timestamps upon Undo) so accidental taps never cause permanent loss.

---

## 7. Technical Risks & Scalability Considerations

### Identified Technical Risks (V1)
1. **API 24–25 Date/Time Compatibility**: `minSdk = 24` lacks `java.time.LocalDate`/`LocalTime` (API 26+) unless core library desugaring is enabled.
   - *Mitigation*: Store ISO-8601 date strings (`YYYY-MM-DD`) and 24-hour time strings (`HH:mm`) and handle all date math in `CalmDateUtils` backed by `java.util.Calendar`.
2. **Contrast Ratio of Pastel Accents**: Pastel lavender `#B4B1CB`, mint `#BBE3E3`, and blush `#E3BBBD` have high luminance in Light Mode; placing white text directly on them fails WCAG AA contrast.
   - *Mitigation*: Always pair pastel containers with deep plum primary text (`#342F40`) in Light Mode and define darker accessible foreground variants (`primaryAction` / `successForeground` / `dangerForeground`) for text/icon ink on light surfaces.
3. **Theme Flicker on App Cold Start**: Reading DataStore asynchronously can momentarily flash Light Mode before applying saved Dark Mode.
   - *Mitigation*: Keep `UserPreferencesStore` fast and pre-warmed; sync Android status/navigation bar icon colors with `WindowCompat` inside `SideEffect` on theme resolution.
4. **List Deletion Orphaned Tasks**: Deleting a list that still contains tasks could either silently delete user tasks (destructive surprise) or leave dangling `listId` references.
   - *Mitigation*: Use a foreign key with `ON DELETE SET NULL` (tasks gracefully become "Unassigned" / Inbox) and display an explicit confirmation dialog informing the user that their tasks will be preserved as unassigned.
5. **Large List Performance (100+ tasks)**: Filtering, sorting, and computing per-list progress on every recomposition can cause jank.
   - *Mitigation*: Push indexed filtering/sorting into Room SQL queries where possible, use stable `key = { it.id }` in `LazyColumn`, and derive aggregated counts in Flow/ViewModel off the main thread.
6. **Edge-to-Edge & Keyboard (IME) Overlap**: Create/Edit Task forms in bottom sheets or screens can get obscured by the soft keyboard or system gesture bar.
   - *Mitigation*: Apply `imePadding()` and `navigationBarsPadding()` explicitly on sheets, navigation bars, and scrollable form containers.

### Future Scalability (V2 Readiness)
- **Subtasks**: Add a `subtasks` table referencing `tasks(id)` with `ON DELETE CASCADE` (no breaking change to `tasks`).
- **Recurring Tasks & Reminders**: Add nullable `recurrenceRule: String?` and `reminderAt: Long?` columns via Room `Migration(1, 2)` without altering existing rows.
- **Tags**: Add `tags` + `task_tags` many-to-many join table.
- **Attachments & Notes**: Add `attachments` table with URI metadata; `description` already supports rich multi-line notes.
- **Cloud Sync (Future V2)**: Using UUID strings (`String` primary keys) instead of auto-increment `Int` IDs eliminates primary key collisions if multi-device sync is ever added later, and `createdAt`/`updatedAt` timestamps already support conflict resolution.

---

## 8. Phased Roadmap (V1 Completed)

- **Phase 0** *(Completed)*: Project Audit, Architecture, Design System, Data Model, UX Flow, Project Setup & Documentation.
- **Phase 1** *(Completed)*: Visual Foundation & App Shell (Theme, Light/Dark/System + DataStore persistence, bundled fonts, design tokens, all reusable UI components, adaptive BottomBar/NavigationRail shell).
- **Phase 2** *(Completed)*: Today Screen & Core Task Management (Room DB, CRUD, Complete/Reopen, Delete + Confirmation + Undo, Persistence).
- **Phase 3** *(Completed)*: Upcoming Tasks (Date strip/picker, Tomorrow/Future/No-date grouping, completed future tasks).
- **Phase 4** *(Completed)*: Lists / Projects (Default seeded lists, Create/Rename/Delete lists, task assignment, per-list view & progress).
- **Phase 5** *(Completed)*: Completed Screen + Search + Filters + Sorting.
- **Phase 6** *(Completed)*: Task Detail Screen + Polished Create/Edit Task Form UX & micro-interactions.
- **Phase 7** *(Completed)*: Settings Screen & Full Theme / Preferences Management.
- **Phase 8** *(Completed)*: Complete UI/UX Visual Polish Pass (Light & Dark audit).
- **Phase 9** *(Completed)*: Accessibility & Responsive QA (WCAG AA contrast, TalkBack semantics, Small/Standard/Large phones & Tablets).
- **Phase 10** *(Completed)*: Data Integrity & Edge-Case QA (0 to 125+ tasks, FK undo safety, rapid toggles, cold restarts).
- **Phase 11** *(Completed)*: Final Production Readiness Audit & End-to-End Journey Verification (55/55 automated tests passing, 0 Android Lint errors).
