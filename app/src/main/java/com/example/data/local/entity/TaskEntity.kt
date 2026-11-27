package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.Priority
import com.example.domain.model.Task

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["listId"]),
        Index(value = ["dueDate"]),
        Index(value = ["completed"]),
        Index(value = ["priorityWeight"])
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val completed: Boolean,
    val completedAt: Long?,
    val dueDate: String?,
    val dueTime: String?,
    val priorityWeight: Int,
    val listId: String?,
    val createdAt: Long,
    val updatedAt: Long
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    completed = completed,
    completedAt = completedAt,
    dueDate = dueDate,
    dueTime = dueTime,
    priority = Priority.fromSortWeight(priorityWeight),
    listId = listId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    completed = completed,
    completedAt = completedAt,
    dueDate = dueDate,
    dueTime = dueTime,
    priorityWeight = priority.sortWeight,
    listId = listId,
    createdAt = createdAt,
    updatedAt = updatedAt
)
