package com.example.ui.navigation

/**
 * Centralized Navigation Compose route constants for CalmTask.
 */
object CalmTaskRoutes {
    // Primary 5 top-level destinations
    const val TODAY = "today"
    const val UPCOMING = "upcoming"
    const val LISTS = "lists"
    const val COMPLETED = "completed"
    const val SETTINGS = "settings"

    // Secondary routes
    const val ARG_LIST_ID = "listId"
    const val LIST_DETAIL = "lists/{$ARG_LIST_ID}"
    const val UNASSIGNED_LIST_ID = "__unassigned__"

    const val ARG_TASK_ID = "taskId"
    const val TASK_DETAIL = "task/{$ARG_TASK_ID}"

    fun listDetailRoute(listId: String): String = "lists/$listId"
    fun taskDetailRoute(taskId: String): String = "task/$taskId"

    val topLevelRoutes: Set<String> = setOf(TODAY, UPCOMING, LISTS, COMPLETED, SETTINGS)
}
