package com.example

import com.example.data.repository.TaskListRepository
import com.example.data.repository.TaskRepository
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeTaskRepository(initialTasks: List<Task> = emptyList()) : TaskRepository {
    private val tasksFlow = MutableStateFlow(initialTasks)

    private fun sortTasks(list: List<Task>): List<Task> =
        list.sortedWith(
            compareBy<Task> { it.completed }
                .thenBy { it.dueDate == null }
                .thenBy { it.dueDate ?: "9999-99-99" }
                .thenBy { it.dueTime == null }
                .thenBy { it.dueTime ?: "99:99" }
                .thenByDescending { it.priority.sortWeight }
                .thenByDescending { it.createdAt }
        )

    override fun observeTodayTasks(todayIso: String): Flow<List<Task>> =
        tasksFlow.map { list ->
            sortTasks(
                list.filter { task ->
                    task.dueDate == todayIso ||
                        (task.dueDate != null && task.dueDate < todayIso && !task.completed)
                }
            )
        }

    override fun observeAllTasks(): Flow<List<Task>> = tasksFlow.map(::sortTasks)

    override fun observeTasksByList(listId: String): Flow<List<Task>> =
        tasksFlow.map { list -> sortTasks(list.filter { it.listId == listId }) }

    override fun observeUnassignedTasks(): Flow<List<Task>> =
        tasksFlow.map { list -> sortTasks(list.filter { it.listId == null }) }

    override fun observeTaskById(taskId: String): Flow<Task?> =
        tasksFlow.map { list -> list.firstOrNull { it.id == taskId } }

    override suspend fun upsertTask(task: Task) {
        tasksFlow.update { current ->
            val withoutExisting = current.filterNot { it.id == task.id }
            withoutExisting + task
        }
    }

    override suspend fun setTaskCompleted(taskId: String, completed: Boolean, timestamp: Long) {
        tasksFlow.update { current ->
            current.map { task ->
                if (task.id == taskId) {
                    task.copy(
                        completed = completed,
                        completedAt = if (completed) timestamp else null,
                        updatedAt = timestamp
                    )
                } else {
                    task
                }
            }
        }
    }

    override suspend fun moveTaskToList(taskId: String, listId: String?, timestamp: Long) {
        tasksFlow.update { current ->
            current.map { task ->
                if (task.id == taskId) {
                    task.copy(listId = listId, updatedAt = timestamp)
                } else {
                    task
                }
            }
        }
    }

    override suspend fun deleteTask(taskId: String) {
        tasksFlow.update { current -> current.filterNot { it.id == taskId } }
    }

    /**
     * Simulates Room ForeignKey.SET_NULL when a TaskList is deleted.
     */
    fun unassignTasksForList(listId: String) {
        tasksFlow.update { current ->
            current.map { task ->
                if (task.listId == listId) task.copy(listId = null) else task
            }
        }
    }
}

class FakeTaskListRepository(
    initialLists: List<TaskList> = TaskList.defaultLists(),
    private val onListDeleted: (String) -> Unit = {}
) : TaskListRepository {
    private val listsFlow = MutableStateFlow(initialLists)

    override fun observeAllLists(): Flow<List<TaskList>> =
        listsFlow.map { list -> list.sortedWith(compareBy<TaskList> { it.sortOrder }.thenBy { it.name }) }

    override fun observeListById(listId: String): Flow<TaskList?> =
        listsFlow.map { list -> list.firstOrNull { it.id == listId } }

    override suspend fun ensureDefaultListsSeeded() {
        if (listsFlow.value.isEmpty()) {
            listsFlow.value = TaskList.defaultLists()
        }
    }

    override suspend fun createList(
        name: String,
        iconKey: String,
        accentKey: String,
        now: Long
    ): TaskList {
        val nextOrder = (listsFlow.value.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val created = TaskList(
            name = name.trim(),
            iconKey = iconKey,
            accentKey = accentKey,
            sortOrder = nextOrder,
            createdAt = now,
            updatedAt = now
        )
        listsFlow.update { it + created }
        return created
    }

    override suspend fun updateList(list: TaskList) {
        listsFlow.update { current ->
            current.map { if (it.id == list.id) list else it }
        }
    }

    override suspend fun deleteList(listId: String) {
        listsFlow.update { current -> current.filterNot { it.id == listId } }
        onListDeleted(listId)
    }
}
