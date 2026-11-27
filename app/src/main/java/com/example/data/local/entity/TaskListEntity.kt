package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.model.TaskList

@Entity(
    tableName = "task_lists",
    indices = [Index(value = ["sortOrder"])]
)
data class TaskListEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String,
    val accentKey: String,
    val sortOrder: Int,
    val createdAt: Long,
    val updatedAt: Long
)

fun TaskListEntity.toDomain(): TaskList = TaskList(
    id = id,
    name = name,
    iconKey = iconKey,
    accentKey = accentKey,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun TaskList.toEntity(): TaskListEntity = TaskListEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    accentKey = accentKey,
    sortOrder = sortOrder,
    createdAt = createdAt,
    updatedAt = updatedAt
)
