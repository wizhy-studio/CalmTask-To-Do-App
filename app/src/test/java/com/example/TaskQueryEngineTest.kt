package com.example

import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskFilterState
import com.example.domain.model.TaskList
import com.example.domain.model.TaskQueryEngine
import com.example.domain.model.TaskSortOption
import com.example.domain.model.TaskStatusFilter
import com.example.ui.navigation.CalmTaskRoutes
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskQueryEngineTest {

    private val listNames = mapOf(
        TaskList.ID_PERSONAL to "Personal",
        TaskList.ID_WORK to "Work",
        TaskList.ID_HEALTH to "Health"
    )

    private val sampleTasks = listOf(
        Task(
            id = "t1",
            title = "Quarterly review",
            description = "Prepare metrics slide deck",
            completed = true,
            completedAt = 3000L,
            dueDate = "2026-12-05",
            priority = Priority.HIGH,
            listId = TaskList.ID_WORK,
            createdAt = 1000L
        ),
        Task(
            id = "t2",
            title = "Morning yoga",
            description = "20 minute stretch routine",
            completed = true,
            completedAt = 4000L,
            dueDate = "2026-11-30",
            priority = Priority.LOW,
            listId = TaskList.ID_HEALTH,
            createdAt = 2000L
        ),
        Task(
            id = "t3",
            title = "Plan winter trip",
            description = "Book train tickets and hotel",
            completed = false,
            dueDate = "2026-12-01",
            priority = Priority.MEDIUM,
            listId = TaskList.ID_PERSONAL,
            createdAt = 3000L
        ),
        Task(
            id = "t4",
            title = "Fix inbox clutter",
            description = "Archive old receipts",
            completed = false,
            dueDate = null,
            priority = Priority.HIGH,
            listId = null,
            createdAt = 4000L
        )
    )

    @Test
    fun `search matches title, description, list name, and unassigned case-insensitively`() {
        val allState = TaskFilterState(status = TaskStatusFilter.ALL)

        assertEquals(
            listOf("t1"),
            TaskQueryEngine.apply(sampleTasks, listNames, allState.copy(query = "QUARTERLY")).map { it.id }
        )
        assertEquals(
            listOf("t2"),
            TaskQueryEngine.apply(sampleTasks, listNames, allState.copy(query = "stretch")).map { it.id }
        )
        assertEquals(
            listOf("t3"),
            TaskQueryEngine.apply(sampleTasks, listNames, allState.copy(query = "personal")).map { it.id }
        )
        assertEquals(
            listOf("t4"),
            TaskQueryEngine.apply(sampleTasks, listNames, allState.copy(query = "unassigned")).map { it.id }
        )
    }

    @Test
    fun `status, priority, and list filters combine accurately with search`() {
        val result = TaskQueryEngine.apply(
            tasks = sampleTasks,
            listNamesById = listNames,
            filterState = TaskFilterState(
                query = "metrics",
                status = TaskStatusFilter.COMPLETED,
                priority = Priority.HIGH,
                listId = TaskList.ID_WORK
            )
        )
        assertEquals(listOf("t1"), result.map { it.id })

        val unassignedActive = TaskQueryEngine.apply(
            tasks = sampleTasks,
            listNamesById = listNames,
            filterState = TaskFilterState(
                status = TaskStatusFilter.ACTIVE,
                listId = CalmTaskRoutes.UNASSIGNED_LIST_ID
            )
        )
        assertEquals(listOf("t4"), unassignedActive.map { it.id })
    }

    @Test
    fun `sorting orders deterministically by due date, created date, and priority`() {
        val allBase = TaskFilterState(status = TaskStatusFilter.ALL)

        val byDueDate = TaskQueryEngine.apply(
            sampleTasks,
            listNames,
            allBase.copy(sortBy = TaskSortOption.DUE_DATE)
        )
        assertEquals(listOf("t2", "t3", "t1", "t4"), byDueDate.map { it.id })

        val byCreated = TaskQueryEngine.apply(
            sampleTasks,
            listNames,
            allBase.copy(sortBy = TaskSortOption.CREATED_DATE)
        )
        assertEquals(listOf("t4", "t3", "t2", "t1"), byCreated.map { it.id })

        val byPriority = TaskQueryEngine.apply(
            sampleTasks,
            listNames,
            allBase.copy(sortBy = TaskSortOption.PRIORITY)
        )
        // t1 (HIGH, dated) -> t4 (HIGH, no date) -> t3 (MEDIUM) -> t2 (LOW)
        assertEquals(listOf("t1", "t4", "t3", "t2"), byPriority.map { it.id })
    }
}
