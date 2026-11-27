package com.example.domain.model

import com.example.ui.navigation.CalmTaskRoutes

enum class TaskStatusFilter {
    COMPLETED,
    ALL,
    ACTIVE
}

enum class TaskSortOption {
    DUE_DATE,
    CREATED_DATE,
    PRIORITY
}

/**
 * Immutable search, filter, and sort criteria for task browsing & archive screens.
 */
data class TaskFilterState(
    val query: String = "",
    val status: TaskStatusFilter = TaskStatusFilter.COMPLETED,
    val priority: Priority? = null,
    val listId: String? = null,
    val sortBy: TaskSortOption = TaskSortOption.CREATED_DATE
) {
    val secondaryFilterCount: Int
        get() = (if (priority != null) 1 else 0) + (if (listId != null) 1 else 0)

    val hasActiveQueryOrFilters: Boolean
        get() = query.isNotBlank() ||
            status != TaskStatusFilter.COMPLETED ||
            priority != null ||
            listId != null

    val isModifiedFromDefault: Boolean
        get() = hasActiveQueryOrFilters || sortBy != TaskSortOption.CREATED_DATE
}

/**
 * Pure, deterministic filtering and sorting engine shared across UI and JVM unit tests.
 * Searches across task title, description, and assigned list name.
 */
object TaskQueryEngine {

    fun apply(
        tasks: List<Task>,
        listNamesById: Map<String, String>,
        filterState: TaskFilterState,
        unassignedSearchKeyword: String = "unassigned"
    ): List<Task> {
        val normalizedQuery = filterState.query.trim().lowercase()

        val filtered = tasks.filter { task ->
            matchesStatus(task, filterState.status) &&
                matchesPriority(task, filterState.priority) &&
                matchesList(task, filterState.listId) &&
                matchesQuery(task, normalizedQuery, listNamesById, unassignedSearchKeyword)
        }

        return when (filterState.sortBy) {
            TaskSortOption.DUE_DATE -> filtered.sortedWith(
                compareBy<Task> { it.dueDate == null }
                    .thenBy { it.dueDate ?: "9999-99-99" }
                    .thenBy { it.dueTime == null }
                    .thenBy { it.dueTime ?: "99:99" }
                    .thenByDescending { it.priority.sortWeight }
                    .thenByDescending { it.createdAt }
                    .thenBy { it.title.lowercase() }
            )

            TaskSortOption.CREATED_DATE -> filtered.sortedWith(
                compareByDescending<Task> { it.createdAt }
                    .thenByDescending { it.completedAt ?: 0L }
                    .thenBy { it.title.lowercase() }
            )

            TaskSortOption.PRIORITY -> filtered.sortedWith(
                compareByDescending<Task> { it.priority.sortWeight }
                    .thenBy { it.dueDate == null }
                    .thenBy { it.dueDate ?: "9999-99-99" }
                    .thenBy { it.dueTime == null }
                    .thenBy { it.dueTime ?: "99:99" }
                    .thenByDescending { it.createdAt }
                    .thenBy { it.title.lowercase() }
            )
        }
    }

    private fun matchesStatus(task: Task, status: TaskStatusFilter): Boolean =
        when (status) {
            TaskStatusFilter.ALL -> true
            TaskStatusFilter.ACTIVE -> !task.completed
            TaskStatusFilter.COMPLETED -> task.completed
        }

    private fun matchesPriority(task: Task, priority: Priority?): Boolean =
        priority == null || task.priority == priority

    private fun matchesList(task: Task, listId: String?): Boolean =
        when (listId) {
            null -> true
            CalmTaskRoutes.UNASSIGNED_LIST_ID -> task.listId == null
            else -> task.listId == listId
        }

    private fun matchesQuery(
        task: Task,
        normalizedQuery: String,
        listNamesById: Map<String, String>,
        unassignedSearchKeyword: String
    ): Boolean {
        if (normalizedQuery.isEmpty()) return true
        if (task.title.lowercase().contains(normalizedQuery)) return true
        if (task.description.lowercase().contains(normalizedQuery)) return true
        val resolvedListName = task.listId?.let { listNamesById[it] } ?: unassignedSearchKeyword
        return resolvedListName.lowercase().contains(normalizedQuery)
    }
}
