package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalmTaskDatabase
import com.example.data.repository.RoomTaskListRepository
import com.example.data.repository.RoomTaskRepository
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TaskPersistenceRobolectricTest {

    @Test
    fun `tasks and seeded lists survive database close and reopen`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_persistence_test_${System.nanoTime()}.db"
        val today = "2026-11-27"

        // First app session: seed default lists, create, edit, and toggle task
        val db1 = Room.databaseBuilder(context, CalmTaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val listRepo1 = RoomTaskListRepository(db1.taskListDao())
        val taskRepo1 = RoomTaskRepository(db1.taskDao())

        listRepo1.ensureDefaultListsSeeded()
        val seededLists = listRepo1.observeAllLists().first()
        assertEquals(4, seededLists.size)

        val createdTask = Task(
            id = "task-persist-1",
            title = "Prepare calm weekly review",
            description = "Check priorities and clear desk before evening.",
            dueDate = today,
            dueTime = "16:00",
            priority = Priority.HIGH,
            listId = TaskList.ID_WORK
        )
        taskRepo1.upsertTask(createdTask)
        taskRepo1.setTaskCompleted(createdTask.id, completed = true, timestamp = 1_700_000_000_000L)
        db1.close()

        // Second app session (simulating app restart): reopen same DB file
        val db2 = Room.databaseBuilder(context, CalmTaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val listRepo2 = RoomTaskListRepository(db2.taskListDao())
        val taskRepo2 = RoomTaskRepository(db2.taskDao())

        val persistedLists = listRepo2.observeAllLists().first()
        assertEquals(4, persistedLists.size)

        val persistedTodayTasks = taskRepo2.observeTodayTasks(today).first()
        assertEquals(1, persistedTodayTasks.size)
        val restored = persistedTodayTasks.first()
        assertEquals("Prepare calm weekly review", restored.title)
        assertEquals(Priority.HIGH, restored.priority)
        assertEquals(TaskList.ID_WORK, restored.listId)
        assertTrue(restored.completed)
        assertNotNull(restored.completedAt)

        // Reopen, delete, and verify undo re-insert
        taskRepo2.setTaskCompleted(restored.id, completed = false)
        assertFalse(taskRepo2.observeTodayTasks(today).first().first().completed)

        taskRepo2.deleteTask(restored.id)
        assertTrue(taskRepo2.observeTodayTasks(today).first().isEmpty())

        // Undo restores exact task
        taskRepo2.upsertTask(restored.copy(completed = false, completedAt = null))
        assertEquals(1, taskRepo2.observeTodayTasks(today).first().size)

        db2.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun `custom lists, task reassignment, and safe list deletion survive database reopen`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_lists_persistence_test_${System.nanoTime()}.db"

        val db1 = Room.databaseBuilder(context, CalmTaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val listRepo1 = RoomTaskListRepository(db1.taskListDao())
        val taskRepo1 = RoomTaskRepository(db1.taskDao())

        listRepo1.ensureDefaultListsSeeded()
        val readingList = listRepo1.createList(
            name = "Reading",
            iconKey = "book",
            accentKey = "sage"
        )
        // Rename the custom list
        listRepo1.updateList(readingList.copy(name = "Books & Articles"))

        val bookTask = Task(
            id = "task-book-1",
            title = "Read chapter on calm architecture",
            priority = Priority.MEDIUM,
            listId = readingList.id
        )
        taskRepo1.upsertTask(bookTask)

        // Move task to Work, then back to Books & Articles
        taskRepo1.moveTaskToList(bookTask.id, TaskList.ID_WORK)
        assertEquals(1, taskRepo1.observeTasksByList(TaskList.ID_WORK).first().size)
        assertEquals(0, taskRepo1.observeTasksByList(readingList.id).first().size)

        taskRepo1.moveTaskToList(bookTask.id, readingList.id)
        assertEquals(1, taskRepo1.observeTasksByList(readingList.id).first().size)

        // Delete the list — ForeignKey.SET_NULL must preserve the task with listId == null
        listRepo1.deleteList(readingList.id)
        db1.close()

        val db2 = Room.databaseBuilder(context, CalmTaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        val listRepo2 = RoomTaskListRepository(db2.taskListDao())
        val taskRepo2 = RoomTaskRepository(db2.taskDao())

        val remainingLists = listRepo2.observeAllLists().first()
        assertEquals(4, remainingLists.size)
        assertFalse(remainingLists.any { it.id == readingList.id })

        val unassignedTasks = taskRepo2.observeUnassignedTasks().first()
        assertEquals(1, unassignedTasks.size)
        assertEquals("Read chapter on calm architecture", unassignedTasks.first().title)
        assertEquals(null, unassignedTasks.first().listId)

        db2.close()
        context.deleteDatabase(dbName)
    }
}
