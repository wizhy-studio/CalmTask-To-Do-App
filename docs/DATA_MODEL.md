# CalmTask — Data Model & Local Persistence Specification

## 1. Persistence Strategy (V1 Local-First)

CalmTask V1 uses strictly device-local persistence with zero cloud dependencies, accounts, or network requirements:

1. **Room SQLite Database (`calmtask.db`)** — Structured, relational, reactive storage for **Tasks** and **Lists** via KSP (`androidx.room` `2.7.0`).
   - All read queries expose `Flow<T>` for automatic reactive updates across screens.
   - All writes (`insert`, `update`, `delete`) are `suspend` functions executed off the main thread.
2. **Jetpack DataStore Preferences (`calmtask_preferences`)** — Lightweight, crash-safe asynchronous key-value storage (`androidx.datastore:datastore-preferences:1.1.7`) for user settings (`themeMode`, `defaultListId`, `startOfWeek`, `confirmBeforeDelete`).

---

## 2. Core Domain Models

### 2.1 `Priority` Enum

```kotlin
enum class Priority(val sortWeight: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3)
}
```

- Stored in Room as `Int` (`sortWeight`) or `String` (stored as `Int` `1/2/3` enables direct SQL `ORDER BY priority DESC` sorting without string-case bugs). Default priority: `Priority.MEDIUM`.

### 2.2 `Task` Domain Model

| Field | Kotlin Type | Nullable | Description |
|-------|-------------|----------|-------------|
| `id` | `String` | No | UUID v4 string (`UUID.randomUUID().toString()`) — sync-ready for V2, zero auto-increment collision risk |
| `title` | `String` | No | Trimmed task title (required, 1–200 chars) |
| `description` | `String` | No | Optional multi-line notes (defaults to `""`, up to 2,000 chars) |
| `completed` | `Boolean` | No | Completion flag (`false` by default) |
| `completedAt` | `Long?` | Yes | Epoch millis when completed (`null` when active; aids Completed screen ordering) |
| `dueDate` | `String?` | Yes | ISO-8601 local calendar date `"YYYY-MM-DD"` (e.g. `"2026-11-27"`), or `null` for No-Date tasks |
| `dueTime` | `String?` | Yes | 24-hour local time `"HH:mm"` (e.g. `"14:30"`), or `null` when untimed |
| `priority` | `Priority` | No | `LOW`, `MEDIUM`, or `HIGH` (default `MEDIUM`) |
| `listId` | `String?` | Yes | Foreign key referencing `TaskList.id`, or `null` (Unassigned / Inbox) |
| `createdAt` | `Long` | No | Creation timestamp in epoch millis (`System.currentTimeMillis()`) |
| `updatedAt` | `Long` | No | Last modification timestamp in epoch millis |

> **Why ISO-8601 Strings for `dueDate` & `dueTime`?**
> 1. `minSdk = 24`: Android API 24–25 does not include `java.time.*` without core library desugaring.
> 2. **Timezone Safety**: A task due `"2026-11-27"` stays on November 27 even if the user travels across timezones (unlike epoch midnight timestamps).
> 3. **SQLite Performance**: `"YYYY-MM-DD"` and `"HH:mm"` sort chronologically using native SQLite lexicographical indexing (`WHERE dueDate = :today`, `WHERE dueDate > :today ORDER BY dueDate ASC, dueTime ASC`).

### 2.3 `TaskList` Domain Model

| Field | Kotlin Type | Nullable | Description |
|-------|-------------|----------|-------------|
| `id` | `String` | No | UUID string (or deterministic stable IDs for initial seeded lists: `"list_personal"`, `"list_work"`, `"list_health"`, `"list_shopping"`) |
| `name` | `String` | No | Trimmed list title (required, 1–50 chars) |
| `iconKey` | `String` | No | Key mapped to a curated Material Rounded icon (e.g., `"person"`, `"work"`, `"favorite"`, `"shopping_bag"`, `"home"`, `"star"`, `"book"`, `"leaf"`) |
| `accentKey` | `String` | No | Key mapped to a curated CalmTask pastel token (`"lavender"`, `"mint"`, `"blush"`, `"peach"`, `"sky"`, `"sage"`) — automatically adapts to Light & Dark modes |
| `sortOrder` | `Int` | No | Display order in Lists screen |
| `createdAt` | `Long` | No | Creation epoch millis |
| `updatedAt` | `Long` | No | Last updated epoch millis |

#### Initial Seeded Lists (Inserted Once on First DB Creation)
1. **Personal** (`iconKey = "person"`, `accentKey = "lavender"`)
2. **Work** (`iconKey = "work"`, `accentKey = "sky"`)
3. **Health** (`iconKey = "favorite"`, `accentKey = "mint"`)
4. **Shopping** (`iconKey = "shopping_bag"`, `accentKey = "blush"`)

---

## 3. Room Relational Schema (`version = 1`)

### Table: `task_lists`
- **Primary Key**: `id: String`
- **Columns**: `id`, `name`, `iconKey`, `accentKey`, `sortOrder`, `createdAt`, `updatedAt`
- **Indices**: `index_task_lists_sortOrder (sortOrder)`

### Table: `tasks`
- **Primary Key**: `id: String`
- **Foreign Key**: `listId` -> `task_lists(id)` with **`onDelete = ForeignKey.SET_NULL`**
- **Columns**: `id`, `title`, `description`, `completed`, `completedAt`, `dueDate`, `dueTime`, `priorityWeight`, `listId`, `createdAt`, `updatedAt`
- **Indices**:
  - `index_tasks_listId (listId)` — fast list detail & foreign-key lookup
  - `index_tasks_dueDate (dueDate)` — fast Today & Upcoming range queries
  - `index_tasks_completed (completed)` — fast Active vs Completed filtering
  - `index_tasks_priority (priorityWeight)` — fast priority sorting/filtering

### List Deletion Behavior (Sensible & Non-Destructive)
When a user deletes a List that contains tasks:
- The confirmation dialog clearly states how many tasks will be kept and moved to **Unassigned**.
- Because the foreign key uses `ON DELETE SET NULL`, **zero user tasks are ever lost** when deleting a list.
- If the deleted list was saved as `defaultListId` in Settings, `SettingsViewModel`, `TodayScreen`, and `UpcomingScreen` resolve `defaultListId` against active lists and fall back cleanly to `None` (`null`).
- `RoomTaskRepository` checks `taskListDao.existsById(listId)` before `upsertTask` and `moveTaskToList`, automatically sanitizing stale deleted `listId` values to `null` (e.g., when tapping **Undo** after deleting a task and then deleting its list) to prevent `SQLiteConstraintException`.

---

## 4. DataStore Preferences Schema (`UserPreferences`)

| Key | Type | Default | Description |
|-----|------|---------|-------------|
| `theme_mode` | `String` (`LIGHT` \| `DARK` \| `SYSTEM`) | `LIGHT` | Light Mode is explicitly default per product spec |
| `default_list_id` | `String?` | `null` | Optional pre-selected list when creating a new task |
| `start_of_week` | `String` (`MONDAY` \| `SUNDAY`) | `MONDAY` | Calendar week start preference for Upcoming & date pickers |
| `confirm_before_delete` | `Boolean` | `true` | Whether deleting a task prompts a confirmation dialog |

---

## 5. Implemented Repository Contracts

- **`TaskRepository`** (`RoomTaskRepository(taskDao, taskListDao)`):
  - `observeTodayTasks(todayIso: String): Flow<List<Task>>` *(tasks due today + overdue active tasks; excludes overdue completed tasks)*
  - `observeAllTasks(): Flow<List<Task>>`
  - `observeTasksByList(listId: String): Flow<List<Task>>`
  - `observeUnassignedTasks(): Flow<List<Task>>`
  - `observeTaskById(taskId: String): Flow<Task?>`
  - `upsertTask(task: Task)` *(sanitizes stale/deleted `listId` to `null` via `TaskListDao.existsById`)*
  - `setTaskCompleted(taskId: String, completed: Boolean, timestamp: Long)`
  - `moveTaskToList(taskId: String, listId: String?, timestamp: Long)` *(sanitizes stale/deleted `listId` to `null`)*
  - `deleteTask(taskId: String)`
- **`TaskListRepository`** (`RoomTaskListRepository(taskListDao)`):
  - `observeAllLists(): Flow<List<TaskList>>`
  - `observeListById(listId: String): Flow<TaskList?>`
  - `ensureDefaultListsSeeded()` *(mutex-guarded, idempotent first-run seeding)*
  - `createList(name: String, iconKey: String, accentKey: String, now: Long): TaskList`
  - `updateList(list: TaskList)`
  - `deleteList(listId: String)`
- **`SettingsRepository`** (`DataStoreSettingsRepository` + `InMemorySettingsRepository`):
  - `preferencesFlow: Flow<UserPreferences>`
  - `themeModeFlow: Flow<ThemeMode>`
  - `setThemeMode(mode: ThemeMode)`
  - `setDefaultListId(listId: String?)`
  - `setStartOfWeek(startOfWeek: StartOfWeek)`
  - `setConfirmBeforeDelete(confirm: Boolean)`

---

## 6. ViewModels & Data-Integrity Rules

| ViewModel | Responsibility |
|-----------|----------------|
| `ThemeViewModel` | Root `themeMode` and `userPreferences` `StateFlow` bound in `MainActivity` |
| `TodayViewModel` | Today + overdue active tasks, daily completion progress, CRUD, Undo delete buffer |
| `UpcomingViewModel` | 14-day date strip counts, chronological grouping (Tomorrow, Future dates, No due date), completed future toggle |
| `ListsViewModel` | List overview summaries with per-list counts/progress, unassigned summary, create/edit/delete lists |
| `ListDetailViewModel` | Single list (or `__unassigned__`) task sections, inline CRUD, list rename, move-to-list |
| `CompletedViewModel` | Completed archive + unified `TaskQueryEngine` search, status/priority/list filtering, sorting, restore |
| `TaskDetailViewModel` | Full single-task observation, `Mutex`-serialized rapid completion toggle, edit & delete |
| `SettingsViewModel` | Live Appearance, Default list (gracefully resolved), Start of week, Confirm-before-delete preferences |

### Enforced Data-Integrity Invariants (Verified in Phase 10)
1. **Zero FK Crashes on Undo/Move**: `RoomTaskRepository` validates non-null `listId` against `TaskListDao.existsById()` before writing.
2. **No Stale List Filters**: `CompletedViewModel` automatically resets `filterState.listId` to `null` if a currently filtered list is deleted.
3. **Deterministic Rapid Toggles**: `TaskDetailViewModel.toggleCompletion()` uses a `Mutex` and reads fresh Room state (`observeTaskById(taskId).first()`) so rapid taps never drop state changes.
4. **No Duplicate Flow Collectors on Retry**: All 6 data ViewModels cancel any active observation `Job` before restarting collection in `retry()`.
5. **Immutable Identity & Timestamps**: Task edits preserve `id` and `createdAt` while advancing `updatedAt`; reopening clears `completedAt` to `null`.

---

## 7. V2 Schema Extensibility Plan (Do Not Implement in V1)

The V1 schema is explicitly designed so future V2 features require only additive Room migrations (`Migration(1, 2)`):
- **Subtasks**: New `subtasks(id, taskId FK CASCADE, title, completed, sortOrder)` table.
- **Recurring Tasks**: Add nullable `recurrenceRule TEXT` column to `tasks`.
- **Reminders / Notifications**: Add nullable `reminderEpochMillis INTEGER` column to `tasks`.
- **Tags**: New `tags(id, name, colorKey)` and `task_tags(taskId, tagId)` join table.
- **Attachments**: New `attachments(id, taskId FK CASCADE, uri, mimeType, fileName)` table.
- **Cloud Sync**: UUID primary keys + `updatedAt` already exist; add nullable `deletedAt` tombstone & `syncStatus` columns in V2.
