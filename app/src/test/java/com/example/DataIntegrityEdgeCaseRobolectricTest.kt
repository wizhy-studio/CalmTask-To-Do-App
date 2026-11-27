package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalmTaskDatabase
import com.example.data.local.preferences.UserPreferencesStore
import com.example.data.repository.DataStoreSettingsRepository
import com.example.data.repository.RoomTaskListRepository
import com.example.data.repository.RoomTaskRepository
import com.example.domain.model.Priority
import com.example.domain.model.StartOfWeek
import com.example.domain.model.Task
import com.example.domain.model.TaskFilterState
import com.example.domain.model.TaskList
import com.example.domain.model.TaskQueryEngine
import com.example.domain.model.TaskSortOption
import com.example.domain.model.TaskStatusFilter
import com.example.domain.model.ThemeMode
import com.example.domain.util.CalmDateUtils
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.navigation.CalmTaskRoutes
import com.example.ui.screens.completed.CompletedUiState
import com.example.ui.screens.completed.CompletedViewModel
import com.example.ui.screens.taskdetail.TaskDetailUiState
import com.example.ui.screens.taskdetail.TaskDetailViewModel
import com.example.ui.theme.CalmTaskTheme
import java.io.File
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h892dp")
class DataIntegrityEdgeCaseRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun openTestDatabase(context: Context, dbName: String): CalmTaskDatabase =
        Room.databaseBuilder(context, CalmTaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()

    private fun drainMainLooperUntil(
        maxIterations: Int = 60,
        condition: () -> Boolean
    ) {
        repeat(maxIterations) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            Thread.sleep(15)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `zero one ten and 120 plus tasks scale cleanly without duplicates across queries and UI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_scale_test_${System.nanoTime()}.db"
        val today = CalmDateUtils.todayIso()
        val tomorrow = CalmDateUtils.tomorrowIso(today)
        val yesterday = CalmDateUtils.addDays(today, -1)

        val db = openTestDatabase(context, dbName)
        try {
            val listRepo = RoomTaskListRepository(db.taskListDao())
            val taskRepo = RoomTaskRepository(db.taskDao(), db.taskListDao())

            runBlocking {
                listRepo.ensureDefaultListsSeeded()
                val customList = listRepo.createList("Deep Focus", "target", "lavender")

                // 0 tasks
                assertEquals(0, taskRepo.observeAllTasks().first().size)
                assertEquals(0, taskRepo.observeTodayTasks(today).first().size)
                assertEquals(0, taskRepo.observeUnassignedTasks().first().size)

                // 1 task
                taskRepo.upsertTask(
                    Task(
                        id = "scale_0",
                        title = "Single seed task",
                        dueDate = today,
                        dueTime = "09:00",
                        priority = Priority.HIGH,
                        listId = TaskList.ID_PERSONAL
                    )
                )
                assertEquals(1, taskRepo.observeAllTasks().first().size)
                assertEquals(1, taskRepo.observeTodayTasks(today).first().size)

                // Scale to 10 tasks
                for (i in 1 until 10) {
                    taskRepo.upsertTask(
                        Task(
                            id = "scale_$i",
                            title = "Task #$i",
                            dueDate = if (i % 2 == 0) today else tomorrow,
                            priority = Priority.entries[i % Priority.entries.size],
                            listId = if (i % 3 == 0) customList.id else TaskList.ID_WORK
                        )
                    )
                }
                assertEquals(10, taskRepo.observeAllTasks().first().size)

                // Scale to 125 tasks across lists, unassigned, overdue, today, future, undated, completed/active
                val allListIds = listOf(
                    TaskList.ID_PERSONAL,
                    TaskList.ID_WORK,
                    TaskList.ID_HEALTH,
                    TaskList.ID_SHOPPING,
                    customList.id,
                    null
                )
                val baseTime = 1_700_000_000_000L
                for (i in 10 until 125) {
                    val dueDate = when (i % 5) {
                        0 -> today
                        1 -> tomorrow
                        2 -> CalmDateUtils.addDays(today, 3 + (i % 10))
                        3 -> yesterday
                        else -> null
                    }
                    val dueTime = if (i % 2 == 0) CalmDateUtils.formatTime24h(8 + (i % 12), (i * 5) % 60) else null
                    val completed = i % 4 == 0
                    taskRepo.upsertTask(
                        Task(
                            id = "scale_$i",
                            title = "Calm task item #$i",
                            description = "Details for item #$i",
                            dueDate = dueDate,
                            dueTime = dueTime,
                            priority = Priority.entries[i % Priority.entries.size],
                            listId = allListIds[i % allListIds.size],
                            completed = completed,
                            createdAt = baseTime + i * 1_000L,
                            updatedAt = baseTime + i * 1_000L,
                            completedAt = if (completed) baseTime + i * 2_000L else null
                        )
                    )
                }

                val allTasks = taskRepo.observeAllTasks().first()
                assertEquals(125, allTasks.size)
                assertEquals(125, allTasks.map { it.id }.toSet().size)

                // Today query includes all due today + overdue active, and excludes overdue completed
                val todayTasks = taskRepo.observeTodayTasks(today).first()
                assertEquals(todayTasks.size, todayTasks.map { it.id }.toSet().size)
                assertTrue(todayTasks.all { it.dueDate == today || (it.dueDate != null && it.dueDate < today && !it.completed) })
                assertFalse(todayTasks.any { it.dueDate != null && it.dueDate < today && it.completed })

                // Unassigned and per-list partitions sum cleanly without overlap
                val unassigned = taskRepo.observeUnassignedTasks().first()
                assertTrue(unassigned.isNotEmpty())
                assertTrue(unassigned.all { it.listId == null })
                val customTasks = taskRepo.observeTasksByList(customList.id).first()
                assertTrue(customTasks.isNotEmpty())
                assertTrue(customTasks.all { it.listId == customList.id })
            }

            // Verify Compose TodayScreen renders cleanly with 125 persisted tasks
            composeTestRule.setContent {
                CalmTaskTheme(themeMode = ThemeMode.LIGHT) {
                    CalmTaskApp(
                        themeMode = ThemeMode.LIGHT,
                        onSelectThemeMode = {},
                        taskRepository = taskRepo,
                        taskListRepository = listRepo
                    )
                }
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("today_progress_card").assertIsDisplayed()
            composeTestRule.onNodeWithTag("today_add_task_fab").assertIsDisplayed()
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `long titles multiline descriptions special SQL chars and emoji persist and render cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_text_edge_test_${System.nanoTime()}.db"
        val today = CalmDateUtils.todayIso()

        val extremeTitle = "🌿 Quarterly Strategy & Calm Planning — 'Quotes', \"Double\", ; DROP TABLE tasks; -- 100% _wildcard_ " +
            "A".repeat(240)
        val extremeDescription = buildString {
            appendLine("Line 1: 日本語 • العربية • Ελληνικά • Emoji 🎯✨🧘‍♂️")
            appendLine("Line 2: SQL chars ' OR '1'='1; -- % _ \\ / <>&")
            repeat(25) { idx ->
                appendLine("Paragraph $idx: Calmly review notes and keep breathing steady across every milestone.")
            }
        }

        val db1 = openTestDatabase(context, dbName)
        val db2: CalmTaskDatabase
        try {
            runBlocking {
                val listRepo = RoomTaskListRepository(db1.taskListDao())
                val taskRepo = RoomTaskRepository(db1.taskDao(), db1.taskListDao())
                listRepo.ensureDefaultListsSeeded()
                taskRepo.upsertTask(
                    Task(
                        id = "edge_text_1",
                        title = extremeTitle,
                        description = extremeDescription,
                        dueDate = today,
                        dueTime = "18:30",
                        priority = Priority.HIGH,
                        listId = TaskList.ID_PERSONAL
                    )
                )
            }
            db1.close()

            db2 = openTestDatabase(context, dbName)
            try {
                val listRepo2 = RoomTaskListRepository(db2.taskListDao())
                val taskRepo2 = RoomTaskRepository(db2.taskDao(), db2.taskListDao())
                val restored = runBlocking { taskRepo2.observeTaskById("edge_text_1").first() }
                assertNotNull(restored)
                assertEquals(extremeTitle, restored!!.title)
                assertEquals(extremeDescription, restored.description)

                composeTestRule.setContent {
                    CalmTaskTheme(themeMode = ThemeMode.DARK) {
                        CalmTaskApp(
                            themeMode = ThemeMode.DARK,
                            onSelectThemeMode = {},
                            taskRepository = taskRepo2,
                            taskListRepository = listRepo2
                        )
                    }
                }
                composeTestRule.waitForIdle()
                composeTestRule.onNodeWithTag("task_row_edge_text_1").assertIsDisplayed()
            } finally {
                db2.close()
            }
        } finally {
            if (db1.isOpen) db1.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `deleted list preserves tasks sanitizes undo restore and move and clears stale completed filter`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_deleted_list_fk_test_${System.nanoTime()}.db"
        val db = openTestDatabase(context, dbName)
        try {
            val listRepo = RoomTaskListRepository(db.taskListDao())
            val taskRepo = RoomTaskRepository(db.taskDao(), db.taskListDao())

            val deletedListId: String
            val deletedTaskSnapshot: Task
            val survivingTaskId = "task_survive_list_delete"

            runBlocking {
                listRepo.ensureDefaultListsSeeded()
                val readingList = listRepo.createList("Reading", "book", "sage")
                deletedListId = readingList.id

                deletedTaskSnapshot = Task(
                    id = "task_deleted_then_undone",
                    title = "Finish book chapter",
                    listId = deletedListId,
                    completed = true,
                    completedAt = 1_700_000_500_000L
                )
                val survivingTask = Task(
                    id = survivingTaskId,
                    title = "Summarize book notes",
                    listId = deletedListId,
                    completed = true,
                    completedAt = 1_700_000_600_000L
                )
                taskRepo.upsertTask(deletedTaskSnapshot)
                taskRepo.upsertTask(survivingTask)

                // Start CompletedViewModel filtered to the custom list
                val completedVm = CompletedViewModel(taskRepo, listRepo)
                completedVm.onSelectList(deletedListId)
                drainMainLooperUntil {
                    val state = completedVm.uiState.value as? CompletedUiState.Ready
                    state != null && state.filterState.listId == deletedListId && state.filteredTasks.size == 2
                }
                val beforeDeleteState = completedVm.uiState.value as CompletedUiState.Ready
                assertEquals(deletedListId, beforeDeleteState.filterState.listId)
                assertEquals(2, beforeDeleteState.filteredTasks.size)

                // Delete one task, then delete the list itself
                taskRepo.deleteTask(deletedTaskSnapshot.id)
                listRepo.deleteList(deletedListId)

                // Surviving task was preserved with listId = null via ForeignKey.SET_NULL
                val survivingAfterDelete = taskRepo.observeTaskById(survivingTaskId).first()
                assertNotNull(survivingAfterDelete)
                assertNull(survivingAfterDelete!!.listId)

                // Undo restore with stale deleted listId MUST NOT throw SQLiteConstraintException
                // and must sanitize listId -> null (Unassigned)
                taskRepo.upsertTask(deletedTaskSnapshot)
                val undoneTask = taskRepo.observeTaskById(deletedTaskSnapshot.id).first()
                assertNotNull(undoneTask)
                assertEquals("Finish book chapter", undoneTask!!.title)
                assertNull(undoneTask.listId)

                // Moving a task to a non-existent / deleted listId also safely sanitizes to null
                taskRepo.moveTaskToList(survivingTaskId, deletedListId)
                assertNull(taskRepo.observeTaskById(survivingTaskId).first()!!.listId)

                // CompletedViewModel automatically clears the stale deleted listId filter
                // so the user never gets stuck seeing 0 results with a broken chip
                drainMainLooperUntil {
                    val state = completedVm.uiState.value as? CompletedUiState.Ready
                    state != null && state.filterState.listId == null && state.filteredTasks.size == 2
                }
                val afterDeleteState = completedVm.uiState.value as CompletedUiState.Ready
                assertNull(afterDeleteState.filterState.listId)
                assertEquals(2, afterDeleteState.filteredTasks.size)
                assertTrue(afterDeleteState.hasUnassignedTasks)
            }
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `editing and deleting tasks preserves id and createdAt advances updatedAt and prevents duplicates`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_edit_delete_test_${System.nanoTime()}.db"
        val db = openTestDatabase(context, dbName)
        try {
            val listRepo = RoomTaskListRepository(db.taskListDao())
            val taskRepo = RoomTaskRepository(db.taskDao(), db.taskListDao())

            runBlocking {
                listRepo.ensureDefaultListsSeeded()
                val originalCreatedAt = 1_700_000_000_000L
                val initial = Task(
                    id = "edit_task_1",
                    title = "Draft agenda",
                    description = "Initial notes",
                    dueDate = "2026-11-27",
                    dueTime = "10:00",
                    priority = Priority.LOW,
                    listId = TaskList.ID_WORK,
                    createdAt = originalCreatedAt,
                    updatedAt = originalCreatedAt
                )
                taskRepo.upsertTask(initial)

                // Edit all mutable fields
                val editedUpdatedAt = originalCreatedAt + 60_000L
                val edited = initial.copy(
                    title = "Finalize Q4 agenda",
                    description = "Added budget and milestones",
                    dueDate = "2026-11-29",
                    dueTime = "14:30",
                    priority = Priority.HIGH,
                    listId = TaskList.ID_PERSONAL,
                    updatedAt = editedUpdatedAt
                )
                taskRepo.upsertTask(edited)

                val allAfterEdit = taskRepo.observeAllTasks().first()
                assertEquals(1, allAfterEdit.size)
                val stored = allAfterEdit.first()
                assertEquals("edit_task_1", stored.id)
                assertEquals(originalCreatedAt, stored.createdAt)
                assertEquals(editedUpdatedAt, stored.updatedAt)
                assertEquals("Finalize Q4 agenda", stored.title)
                assertEquals("Added budget and milestones", stored.description)
                assertEquals("2026-11-29", stored.dueDate)
                assertEquals("14:30", stored.dueTime)
                assertEquals(Priority.HIGH, stored.priority)
                assertEquals(TaskList.ID_PERSONAL, stored.listId)

                // Delete then undo restore
                taskRepo.deleteTask(stored.id)
                assertTrue(taskRepo.observeAllTasks().first().isEmpty())

                taskRepo.upsertTask(stored)
                val restored = taskRepo.observeAllTasks().first()
                assertEquals(1, restored.size)
                assertEquals(stored, restored.first())
            }
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `rapid consecutive completion and reopening toggles remain strictly deterministic`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_rapid_toggle_test_${System.nanoTime()}.db"
        val db = openTestDatabase(context, dbName)
        try {
            val listRepo = RoomTaskListRepository(db.taskListDao())
            val taskRepo = RoomTaskRepository(db.taskDao(), db.taskListDao())

            var fakeClock = 1_700_000_000_000L
            runBlocking {
                listRepo.ensureDefaultListsSeeded()
                taskRepo.upsertTask(
                    Task(
                        id = "rapid_1",
                        title = "Rapid toggle stress test",
                        completed = false,
                        createdAt = fakeClock,
                        updatedAt = fakeClock
                    )
                )
            }

            val detailVm = TaskDetailViewModel(
                taskId = "rapid_1",
                taskRepository = taskRepo,
                taskListRepository = listRepo,
                clockMillisProvider = {
                    fakeClock += 1_000L
                    fakeClock
                }
            )
            drainMainLooperUntil { detailVm.uiState.value is TaskDetailUiState.Ready }

            // Fire 11 rapid consecutive toggles (odd count: false -> true)
            repeat(11) {
                detailVm.toggleCompletion()
            }
            drainMainLooperUntil {
                val state = detailVm.uiState.value as? TaskDetailUiState.Ready
                state != null && state.task.completed && state.task.updatedAt >= 1_700_000_011_000L
            }

            val afterOdd = runBlocking { taskRepo.observeTaskById("rapid_1").first() }!!
            assertTrue("11 toggles from false must end completed", afterOdd.completed)
            assertNotNull("Completed task must have non-null completedAt", afterOdd.completedAt)

            // Fire 10 more rapid consecutive toggles (even count: true -> true)
            repeat(10) {
                detailVm.toggleCompletion()
            }
            drainMainLooperUntil {
                val state = detailVm.uiState.value as? TaskDetailUiState.Ready
                state != null && state.task.completed && state.task.updatedAt >= 1_700_000_021_000L
            }

            val afterEven = runBlocking { taskRepo.observeTaskById("rapid_1").first() }!!
            assertTrue("10 toggles from true must remain completed", afterEven.completed)
            assertNotNull(afterEven.completedAt)

            // Fire 1 more toggle -> false, completedAt cleared
            detailVm.toggleCompletion()
            drainMainLooperUntil {
                val state = detailVm.uiState.value as? TaskDetailUiState.Ready
                state != null && !state.task.completed
            }
            val afterReopen = runBlocking { taskRepo.observeTaskById("rapid_1").first() }!!
            assertFalse(afterReopen.completed)
            assertNull("Reopened task must clear completedAt", afterReopen.completedAt)
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun `dates times overdue exclusion leap year year rollover and UTC DatePicker boundaries behave accurately`() {
        // Leap year 2028 boundary
        assertEquals("2028-02-29", CalmDateUtils.addDays("2028-02-28", 1))
        assertEquals("2028-03-01", CalmDateUtils.addDays("2028-02-29", 1))
        assertEquals("2028-02-28", CalmDateUtils.addDays("2028-02-29", -1))

        // Non-leap year 2027 boundary
        assertEquals("2027-03-01", CalmDateUtils.addDays("2027-02-28", 1))

        // Year rollover boundary
        assertEquals("2027-01-01", CalmDateUtils.addDays("2026-12-31", 1))
        assertEquals("2026-12-31", CalmDateUtils.addDays("2027-01-01", -1))

        // DatePicker UTC midnight round-trip across leap day and year rollover
        listOf("2026-12-31", "2027-01-01", "2028-02-29", "2028-03-01").forEach { iso ->
            val utcMillis = CalmDateUtils.isoDateToUtcMidnightMillis(iso)
            assertNotNull("Expected non-null UTC millis for $iso", utcMillis)
            assertEquals(iso, CalmDateUtils.utcMidnightMillisToIsoDate(utcMillis!!))
        }

        // Date/time formatting combinations: date+time, date-only, time-only, neither
        val today = "2026-12-31"
        assertEquals(
            "Today, 9:05 AM",
            CalmDateUtils.formatDueLabel("2026-12-31", "09:05", todayIso = today, includeTodayDateWord = true, locale = Locale.US)
        )
        assertEquals(
            "9:05 AM",
            CalmDateUtils.formatDueLabel("2026-12-31", "09:05", todayIso = today, includeTodayDateWord = false, locale = Locale.US)
        )
        assertEquals(
            "Tomorrow",
            CalmDateUtils.formatDueLabel("2027-01-01", null, todayIso = today, locale = Locale.US)
        )
        assertEquals(
            "6:45 PM",
            CalmDateUtils.formatDueLabel(null, "18:45", todayIso = today, locale = Locale.US)
        )
        assertNull(CalmDateUtils.formatDueLabel(null, null, todayIso = today, locale = Locale.US))
        assertNull(CalmDateUtils.parseTime("25:99"))
        assertNull(CalmDateUtils.parseTime("invalid"))

        // Overdue vs Today vs Future classification
        assertTrue(CalmDateUtils.isOverdue("2026-12-30", today))
        assertFalse(CalmDateUtils.isOverdue("2026-12-31", today))
        assertFalse(CalmDateUtils.isOverdue(null, today))
        assertTrue(CalmDateUtils.isFutureDate("2027-01-01", today))
        assertFalse(CalmDateUtils.isFutureDate("2026-12-31", today))
        assertFalse(CalmDateUtils.isFutureDate(null, today))

        // Different-year section header includes explicit year
        val nextYearHeader = CalmDateUtils.formatUpcomingSectionHeader("2027-01-05", todayIso = today, locale = Locale.US)
        assertTrue("Header for another year should contain 2027: $nextYearHeader", nextYearHeader.contains("2027"))
    }

    @Test
    fun `search filtering and sorting across 120 plus tasks stays accurate with deterministic tie breaking`() {
        val listNames = mapOf(
            TaskList.ID_PERSONAL to "Personal",
            TaskList.ID_WORK to "Work",
            TaskList.ID_HEALTH to "Health",
            TaskList.ID_SHOPPING to "Shopping",
            "custom_zen" to "Zen Garden"
        )
        val listIds = listOf(TaskList.ID_PERSONAL, TaskList.ID_WORK, TaskList.ID_HEALTH, TaskList.ID_SHOPPING, "custom_zen", null)
        val baseCreated = 1_700_000_000_000L

        val dataset = (0 until 126).map { i ->
            val dueDate = when {
                i % 6 == 0 -> null
                else -> CalmDateUtils.addDays("2026-11-20", i % 20)
            }
            val dueTime = if (i % 3 == 0) CalmDateUtils.formatTime24h(8 + (i % 10), (i * 7) % 60) else null
            val completed = i % 2 == 0
            Task(
                id = "q_$i",
                title = if (i == 42) "Special [regex]+ (match)? #42" else "Routine item $i",
                description = if (i == 77) "Hidden mindfulness note inside description" else "Standard note $i",
                dueDate = dueDate,
                dueTime = dueTime,
                priority = Priority.entries[i % 3],
                listId = listIds[i % listIds.size],
                completed = completed,
                createdAt = baseCreated + i * 1_000L,
                updatedAt = baseCreated + i * 1_000L,
                completedAt = if (completed) baseCreated + i * 2_000L else null
            )
        }

        // 1. Search by special regex characters in title (no regex crash, exact match)
        val specialResult = TaskQueryEngine.apply(
            tasks = dataset,
            listNamesById = listNames,
            filterState = TaskFilterState(query = "  [regex]+ (match)?  ", status = TaskStatusFilter.ALL)
        )
        assertEquals(listOf("q_42"), specialResult.map { it.id })

        // 2. Search by description content
        val descResult = TaskQueryEngine.apply(
            tasks = dataset,
            listNamesById = listNames,
            filterState = TaskFilterState(query = "MINDFULNESS", status = TaskStatusFilter.ALL)
        )
        assertEquals(listOf("q_77"), descResult.map { it.id })

        // 3. Search by custom list name
        val listNameResult = TaskQueryEngine.apply(
            tasks = dataset,
            listNamesById = listNames,
            filterState = TaskFilterState(query = "zen garden", status = TaskStatusFilter.ALL)
        )
        assertEquals(21, listNameResult.size)
        assertTrue(listNameResult.all { it.listId == "custom_zen" })

        // 4. Filter by Unassigned + Active + High Priority
        val combinedResult = TaskQueryEngine.apply(
            tasks = dataset,
            listNamesById = listNames,
            filterState = TaskFilterState(
                status = TaskStatusFilter.ACTIVE,
                priority = Priority.HIGH,
                listId = CalmTaskRoutes.UNASSIGNED_LIST_ID,
                sortBy = TaskSortOption.DUE_DATE
            )
        )
        assertTrue(combinedResult.isNotEmpty())
        assertEquals(combinedResult.size, combinedResult.map { it.id }.toSet().size)
        assertTrue(combinedResult.all { !it.completed && it.priority == Priority.HIGH && it.listId == null })

        // 5. Sort by DUE_DATE places dated tasks before undated tasks in ascending ISO order
        val byDueDate = TaskQueryEngine.apply(
            tasks = dataset,
            listNamesById = listNames,
            filterState = TaskFilterState(status = TaskStatusFilter.ALL, sortBy = TaskSortOption.DUE_DATE)
        )
        assertEquals(126, byDueDate.size)
        val firstNullIdx = byDueDate.indexOfFirst { it.dueDate == null }
        assertTrue(firstNullIdx > 0)
        assertTrue(byDueDate.subList(firstNullIdx, byDueDate.size).all { it.dueDate == null })
        val datedSlice = byDueDate.subList(0, firstNullIdx)
        for (idx in 0 until datedSlice.lastIndex) {
            assertTrue(datedSlice[idx].dueDate!! <= datedSlice[idx + 1].dueDate!!)
        }

        // 6. Sort by PRIORITY orders HIGH -> MEDIUM -> LOW with zero duplicates
        val byPriority = TaskQueryEngine.apply(
            tasks = dataset,
            listNamesById = listNames,
            filterState = TaskFilterState(status = TaskStatusFilter.ALL, sortBy = TaskSortOption.PRIORITY)
        )
        assertEquals(126, byPriority.size)
        assertEquals(126, byPriority.map { it.id }.toSet().size)
        for (idx in 0 until byPriority.lastIndex) {
            assertTrue(byPriority[idx].priority.sortWeight >= byPriority[idx + 1].priority.sortWeight)
        }

        // 7. Sort by CREATED_DATE orders newest first
        val byCreated = TaskQueryEngine.apply(
            tasks = dataset,
            listNamesById = listNames,
            filterState = TaskFilterState(status = TaskStatusFilter.COMPLETED, sortBy = TaskSortOption.CREATED_DATE)
        )
        assertEquals(63, byCreated.size)
        for (idx in 0 until byCreated.lastIndex) {
            assertTrue(byCreated[idx].createdAt >= byCreated[idx + 1].createdAt)
        }
    }

    @Test
    fun `tasks custom lists unassigned tasks theme mode and general settings survive full app restart`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_full_restart_test_${System.nanoTime()}.db"
        val prefsFile = File(tempFolder.newFolder(), "calmtask_restart.preferences_pb")

        val customListId: String
        val db1 = openTestDatabase(context, dbName)
        val scope1 = CoroutineScope(Dispatchers.IO + Job())
        try {
            runBlocking {
                val listRepo1 = RoomTaskListRepository(db1.taskListDao())
                val taskRepo1 = RoomTaskRepository(db1.taskDao(), db1.taskListDao())
                val store1 = PreferenceDataStoreFactory.create(scope = scope1, produceFile = { prefsFile })
                val settingsRepo1 = DataStoreSettingsRepository(UserPreferencesStore(store1))

                listRepo1.ensureDefaultListsSeeded()
                val customList = listRepo1.createList("Travel", "star", "sky")
                customListId = customList.id

                val tempList = listRepo1.createList("Temporary", "folder", "peach")

                taskRepo1.upsertTask(
                    Task(
                        id = "restart_t1",
                        title = "Pack passport",
                        description = "Verify expiration date",
                        dueDate = "2027-01-15",
                        dueTime = "08:00",
                        priority = Priority.HIGH,
                        listId = customListId,
                        completed = false
                    )
                )
                taskRepo1.upsertTask(
                    Task(
                        id = "restart_t2",
                        title = "Archived errand",
                        priority = Priority.LOW,
                        listId = tempList.id,
                        completed = true,
                        completedAt = 1_700_123_456_000L
                    )
                )
                // Delete temporary list -> restart_t2 survives as unassigned
                listRepo1.deleteList(tempList.id)

                settingsRepo1.setThemeMode(ThemeMode.DARK)
                settingsRepo1.setDefaultListId(customListId)
                settingsRepo1.setStartOfWeek(StartOfWeek.SUNDAY)
                settingsRepo1.setConfirmBeforeDelete(false)
                assertEquals(ThemeMode.DARK, settingsRepo1.themeModeFlow.first())
            }
        } finally {
            scope1.cancel()
            db1.close()
        }

        // Simulate full cold app restart: reopen Room database & DataStore preferences file
        val db2 = openTestDatabase(context, dbName)
        val scope2 = CoroutineScope(Dispatchers.IO + Job())
        try {
            runBlocking {
                val listRepo2 = RoomTaskListRepository(db2.taskListDao())
                val taskRepo2 = RoomTaskRepository(db2.taskDao(), db2.taskListDao())
                val store2 = PreferenceDataStoreFactory.create(scope = scope2, produceFile = { prefsFile })
                val settingsRepo2 = DataStoreSettingsRepository(UserPreferencesStore(store2))

                // Calling ensureDefaultListsSeeded() on restart must NOT duplicate default lists
                listRepo2.ensureDefaultListsSeeded()
                val lists = listRepo2.observeAllLists().first()
                assertEquals(5, lists.size)
                assertTrue(lists.any { it.id == customListId && it.name == "Travel" })

                val tasks = taskRepo2.observeAllTasks().first()
                assertEquals(2, tasks.size)
                val t1 = tasks.first { it.id == "restart_t1" }
                assertEquals("Pack passport", t1.title)
                assertEquals("2027-01-15", t1.dueDate)
                assertEquals("08:00", t1.dueTime)
                assertEquals(customListId, t1.listId)
                assertFalse(t1.completed)

                val t2 = tasks.first { it.id == "restart_t2" }
                assertEquals("Archived errand", t2.title)
                assertNull(t2.listId)
                assertTrue(t2.completed)
                assertEquals(1_700_123_456_000L, t2.completedAt)

                val prefs = settingsRepo2.preferencesFlow.first()
                assertEquals(ThemeMode.DARK, prefs.themeMode)
                assertEquals(customListId, prefs.defaultListId)
                assertEquals(StartOfWeek.SUNDAY, prefs.startOfWeek)
                assertFalse(prefs.confirmBeforeDelete)
            }
        } finally {
            scope2.cancel()
            db2.close()
            context.deleteDatabase(dbName)
        }
    }
}
