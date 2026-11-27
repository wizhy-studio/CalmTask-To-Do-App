package com.example.domain.model

import java.util.UUID

/**
 * Domain model for a Task List / Project.
 */
data class TaskList(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val iconKey: String = "folder",
    val accentKey: String = "lavender",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
) {
    companion object {
        const val ID_PERSONAL = "list_personal"
        const val ID_WORK = "list_work"
        const val ID_HEALTH = "list_health"
        const val ID_SHOPPING = "list_shopping"

        fun defaultLists(now: Long = System.currentTimeMillis()): List<TaskList> = listOf(
            TaskList(
                id = ID_PERSONAL,
                name = "Personal",
                iconKey = "person",
                accentKey = "lavender",
                sortOrder = 0,
                createdAt = now,
                updatedAt = now
            ),
            TaskList(
                id = ID_WORK,
                name = "Work",
                iconKey = "work",
                accentKey = "sky",
                sortOrder = 1,
                createdAt = now,
                updatedAt = now
            ),
            TaskList(
                id = ID_HEALTH,
                name = "Health",
                iconKey = "favorite",
                accentKey = "mint",
                sortOrder = 2,
                createdAt = now,
                updatedAt = now
            ),
            TaskList(
                id = ID_SHOPPING,
                name = "Shopping",
                iconKey = "shopping_bag",
                accentKey = "blush",
                sortOrder = 3,
                createdAt = now,
                updatedAt = now
            )
        )
    }
}
