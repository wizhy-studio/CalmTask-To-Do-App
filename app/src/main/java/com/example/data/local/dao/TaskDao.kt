package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT * FROM tasks
        WHERE dueDate = :todayIso
           OR (dueDate IS NOT NULL AND dueDate < :todayIso AND completed = 0)
        ORDER BY completed ASC,
                 dueDate ASC,
                 CASE WHEN dueTime IS NULL THEN 1 ELSE 0 END ASC,
                 dueTime ASC,
                 priorityWeight DESC,
                 createdAt DESC
        """
    )
    fun observeTodayTasks(todayIso: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE listId = :listId
        ORDER BY completed ASC,
                 CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END ASC,
                 dueDate ASC,
                 priorityWeight DESC,
                 createdAt DESC
        """
    )
    fun observeTasksByList(listId: String): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE listId IS NULL
        ORDER BY completed ASC,
                 CASE WHEN dueDate IS NULL THEN 1 ELSE 0 END ASC,
                 dueDate ASC,
                 priorityWeight DESC,
                 createdAt DESC
        """
    )
    fun observeUnassignedTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    fun observeTaskById(taskId: String): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query(
        """
        UPDATE tasks
        SET completed = :completed,
            completedAt = :completedAt,
            updatedAt = :updatedAt
        WHERE id = :taskId
        """
    )
    suspend fun setTaskCompleted(
        taskId: String,
        completed: Boolean,
        completedAt: Long?,
        updatedAt: Long
    )

    @Query(
        """
        UPDATE tasks
        SET listId = :listId,
            updatedAt = :updatedAt
        WHERE id = :taskId
        """
    )
    suspend fun updateTaskList(
        taskId: String,
        listId: String?,
        updatedAt: Long
    )

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: String)
}
