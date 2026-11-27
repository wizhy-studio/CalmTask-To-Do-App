package com.example.data.repository

import com.example.data.local.dao.TaskListDao
import com.example.data.local.entity.toDomain
import com.example.data.local.entity.toEntity
import com.example.domain.model.TaskList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Abstraction for TaskList persistence, CRUD operations, and deterministic initial seeding.
 */
interface TaskListRepository {
    fun observeAllLists(): Flow<List<TaskList>>
    fun observeListById(listId: String): Flow<TaskList?>
    suspend fun ensureDefaultListsSeeded()
    suspend fun createList(name: String, iconKey: String, accentKey: String, now: Long = System.currentTimeMillis()): TaskList
    suspend fun updateList(list: TaskList)
    suspend fun deleteList(listId: String)
}

class RoomTaskListRepository(
    private val taskListDao: TaskListDao
) : TaskListRepository {

    private val seedMutex = Mutex()
    @Volatile
    private var seededChecked = false

    override fun observeAllLists(): Flow<List<TaskList>> =
        taskListDao.observeAllLists().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeListById(listId: String): Flow<TaskList?> =
        taskListDao.observeListById(listId).map { it?.toDomain() }

    override suspend fun ensureDefaultListsSeeded() {
        if (seededChecked) return
        seedMutex.withLock {
            if (seededChecked) return
            if (taskListDao.getListCount() == 0) {
                taskListDao.insertListsIgnore(
                    TaskList.defaultLists().map { it.toEntity() }
                )
            }
            seededChecked = true
        }
    }

    override suspend fun createList(
        name: String,
        iconKey: String,
        accentKey: String,
        now: Long
    ): TaskList {
        val nextSortOrder = taskListDao.getMaxSortOrder() + 1
        val newList = TaskList(
            name = name.trim(),
            iconKey = iconKey,
            accentKey = accentKey,
            sortOrder = nextSortOrder,
            createdAt = now,
            updatedAt = now
        )
        taskListDao.upsertList(newList.toEntity())
        return newList
    }

    override suspend fun updateList(list: TaskList) {
        taskListDao.upsertList(list.toEntity())
    }

    override suspend fun deleteList(listId: String) {
        // Foreign key ON DELETE SET NULL preserves all tasks in this list as Unassigned
        taskListDao.deleteListById(listId)
    }
}
