# CalmTask — Navigation & UX Flow Specification

## 1. Navigation Architecture

CalmTask uses **Jetpack Navigation Compose** (`androidx.navigation:navigation-compose`) with centralized route constants in `CalmTaskRoutes.kt` and adaptive chrome driven by viewport width (`BoxWithConstraints`):

- **Compact Screens (`width < 600.dp`, Smartphones)**:
  - Persistent bottom `CalmBottomNavBar` on the 5 top-level destinations.
  - Hidden on focused secondary routes (`Task Detail`, `List Detail`, `Create/Edit Task`).
  - Explicitly respects `WindowInsets.navigationBars`.
- **Medium / Expanded Screens (`width >= 600.dp`, Foldables & Tablets)**:
  - Replaces bottom navigation with a persistent side `CalmNavigationRail`.
  - Constrains primary reading columns to `Modifier.widthIn(max = 720.dp)` centered horizontally so cards and forms stay balanced and readable.

### 1.1 Primary Top-Level Destinations (5 Tabs)

| Order | Destination | Route Constant | Icon (`Rounded` Selected / `Outlined` Unselected) | Role |
|-------|-------------|----------------|---------------------------------------------------|------|
| 1 | **Today** *(Start)* | `today` | `Today` | Daily focus, progress, overdue + today tasks, quick task creation |
| 2 | **Upcoming** | `upcoming` | `CalendarMonth` | 14-day date strip, calendar picker, Tomorrow/Future/No-date groups |
| 3 | **Lists** | `lists` | `Folder` | Default & custom lists with counts, progress, and Unassigned summary |
| 4 | **Completed** | `completed` | `CheckCircle` | Completed archive + unified Search, Filters & Sorting |
| 5 | **Settings** | `settings` | `Settings` | Appearance (Light/Dark/System), General preferences, About & Privacy |

### 1.2 Secondary Routes & Modal Sheets

| Surface | Route / Presentation | Back Behavior |
|---------|----------------------|---------------|
| **List Detail** | NavHost route `lists/{listId}` (and `lists/__unassigned__`) | Pops back to `Lists` |
| **Task Detail** | NavHost route `task/{taskId}` | Pops back to originating tab/screen |
| **Create / Edit Task** | Shared `TaskEditorSheet` (`ModalBottomSheet` hosted in context on Today, Upcoming, List Detail, Completed, Task Detail) | Prompts *"Discard changes?"* if unsaved edits exist |
| **Create / Edit List** | `ListEditorSheet` (`ModalBottomSheet` on Lists & List Detail) | Dismisses cleanly or submits on `ImeAction.Done` |
| **Filter & Sort** | `TaskFilterSortSheet` (`ModalBottomSheet` on Completed) | Applies live filters with one-tap Reset / Done |

### 1.3 Bottom-Tab Backstack Rules
- Switching top-level tabs uses `launchSingleTop = true`, `restoreState = true`, and `popUpTo(graph.findStartDestination().id) { saveState = true }`.
- Non-action Snackbars dismiss when switching top-level tabs; Undo Snackbars remain available across tab switches.
- Pressing system Back on any non-Today top-level tab returns to `Today`; pressing Back on `Today` exits the app cleanly.

---

## 2. Core User Journeys

### Journey A: Quick Task Creation (Phase 2 & 6)
1. User taps `+` FAB on Today (or Upcoming / List Detail).
2. Task Editor opens with Title field ready, default Due Date contextual to current screen (e.g., Today on Today screen; selected date on Upcoming; selected list on List Detail), default Priority (`Medium`), and Default List from Settings.
3. User enters Title (required), optional Description, picks Date via native Material 3 `DatePickerDialog`, picks Time via Material 3 `TimePicker`, taps Priority chip, and selects List pill.
4. Tapping **Save** validates non-empty title -> writes to Room -> closes editor -> shows brief subtle Snackbar (`"Task added"`).
5. Tapping **Cancel** or system Back with unsaved edits asks *"Discard unsaved changes?"* to prevent accidental data loss.

### Journey B: Complete / Reopen Task
1. User taps the `48.dp` `CalmTaskCheckbox` on any task row.
2. Spring animation (`<= 250ms`, instant if reduced motion is active) fills checkbox with mint `success` and applies muted strikethrough to title.
3. Room updates `completed = true` and `completedAt = now`; Today progress bar smoothly animates to the new completion ratio.
4. Tapping again immediately reopens the task (`completed = false`, `completedAt = null`).

### Journey C: Delete Task with Safety
1. User taps Delete in Task Detail (or row overflow menu).
2. If `confirmBeforeDelete` is enabled in Settings (default `true`), `CalmConfirmDialog` confirms deletion.
3. Upon confirmation, task is deleted from Room and a Snackbar appears (`"Task deleted"`) with an **Undo** action (`5s` window).
4. Tapping **Undo** re-inserts the exact task (same `id`, `createdAt`, list, due date) seamlessly.

### Journey D: Upcoming Schedule Planning (Phase 3)
1. User views Upcoming grouped chronologically: **Tomorrow**, upcoming dated sections (e.g., *Sat, Nov 29*), and **No Due Date** (plus optional toggle for completed future tasks).
2. User can jump directly to any date via an interactive horizontal date strip or calendar date picker.

### Journey E: List / Project Management (Phase 4)
1. Lists screen shows seeded lists (Personal, Work, Health, Shopping) and custom lists as calm cards with Icon, Accent pill, Task count, and Progress bar.
2. User can create a list (Name + curated Icon + curated Pastel Accent), rename/edit a list, or delete a list (tasks safely moved to Unassigned).

### Journey F: Completed Archive, Search, Filter & Sort (Phase 5)
1. Completed screen lists finished tasks with quick Restore (reopen) and Delete actions.
2. Unified Search + Filter + Sort bar searches across **Task title**, **Description**, and **List name**; filters by **Status** (`All` / `Active` / `Completed`), **Priority**, and **List**; sorts by **Due date**, **Created date**, or **Priority**.
3. Active filter chips show a clear count and one-tap **Reset filters** action when zero results match.

### Journey G: Appearance & Settings (Phase 7)
1. User navigates to Settings -> selects **Light**, **Dark**, or **System**.
2. Theme updates instantaneously across the entire app (including system bar icon colors) and persists in DataStore across app restarts.

---

## 3. State & Feedback Matrix

| Situation | UX Pattern | Copy Tone |
|-----------|------------|-----------|
| **Initial Load** | `CalmLoadingState` (subtle progress ring) | No jarring flicker; fast Room emission |
| **Today Empty** | `CalmEmptyState` with sunrise/check emblem + `"Add a task"` CTA | *"Your day is clear. Add a task to plan your focus."* |
| **Upcoming Empty** | `CalmEmptyState` with calendar emblem + `"Schedule a task"` CTA | *"Nothing scheduled ahead yet."* |
| **List Empty** | `CalmEmptyState` with folder emblem + `"Add task to <List>"` CTA | *"No tasks in this list yet."* |
| **Completed Empty** | `CalmEmptyState` with calm check emblem | *"Completed tasks will rest here once you check them off."* |
| **No Search / Filter Matches** | `CalmEmptyState` with search emblem + `"Clear filters"` CTA | *"No tasks match your current search or filters."* |
| **Validation Error** | Inline error border + human-readable supporting text under field | *"Please enter a task title."* |
| **Persistence / Unexpected Error** | `CalmErrorState` or Error Snackbar (never raw stack traces) | *"Couldn't save your task. Please try again."* |
| **Success Feedback** | Subtle non-blocking Snackbar | *"Task added"*, *"Task updated"*, *"Task restored"* |

---

## 4. Motion & Reduced-Motion Principles

- **Purposeful & Fast**: All transitions `150ms–280ms` using `spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)` or `tween(200, FastOutSlowInEasing)`.
- **Animations Included**: Checkbox completion fill, progress bar width interpolation, `AnimatedVisibility` for filter chips/banners, subtle screen crossfade, modal sheet slide.
- **Reduced Motion**: Respect Android system animator duration scale (`Settings.Global.ANIMATOR_DURATION_SCALE == 0f`) via a centralized `LocalCalmReducedMotion` helper so animations collapse gracefully to instant/near-instant transitions for motion-sensitive users.
