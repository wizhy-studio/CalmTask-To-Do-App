package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.TaskListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskListDao {
    @Query("SELECT * FROM task_lists ORDER BY sortOrder ASC, name ASC")
    fun observeAllLists(): Flow<List<TaskListEntity>>

    @Query("SELECT * FROM task_lists WHERE id = :listId LIMIT 1")
    fun observeListById(listId: String): Flow<TaskListEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM task_lists WHERE id = :listId)")
    suspend fun existsById(listId: String): Boolean

    @Query("SELECT COUNT(*) FROM task_lists")
    suspend fun getListCount(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM task_lists")
    suspend fun getMaxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertListsIgnore(lists: List<TaskListEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertList(list: TaskListEntity)

    @Query("DELETE FROM task_lists WHERE id = :listId")
    suspend fun deleteListById(listId: String)
}
