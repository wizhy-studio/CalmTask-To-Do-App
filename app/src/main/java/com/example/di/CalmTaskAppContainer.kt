package com.example.di

import android.content.Context
import com.example.data.local.CalmTaskDatabase
import com.example.data.local.preferences.UserPreferencesStore
import com.example.data.repository.DataStoreSettingsRepository
import com.example.data.repository.RoomTaskListRepository
import com.example.data.repository.RoomTaskRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.TaskListRepository
import com.example.data.repository.TaskRepository

/**
 * Lightweight manual dependency container providing constructor-injected repositories across CalmTask.
 */
interface CalmTaskAppContainer {
    val settingsRepository: SettingsRepository
    val taskRepository: TaskRepository
    val taskListRepository: TaskListRepository
}

class DefaultCalmTaskAppContainer(context: Context) : CalmTaskAppContainer {
    private val appContext = context.applicationContext

    private val database: CalmTaskDatabase by lazy {
        CalmTaskDatabase.create(appContext)
    }

    private val userPreferencesStore: UserPreferencesStore by lazy {
        UserPreferencesStore(appContext)
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(userPreferencesStore)
    }

    override val taskRepository: TaskRepository by lazy {
        RoomTaskRepository(database.taskDao(), database.taskListDao())
    }

    override val taskListRepository: TaskListRepository by lazy {
        RoomTaskListRepository(database.taskListDao())
    }
}
