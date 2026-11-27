package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CalmTaskDatabase
import com.example.data.local.preferences.UserPreferencesStore
import com.example.data.repository.DataStoreSettingsRepository
import com.example.data.repository.RoomTaskListRepository
import com.example.data.repository.RoomTaskRepository
import com.example.domain.model.TaskList
import com.example.domain.model.ThemeMode
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Phase 11 Final User Journey end-to-end verification against real Room SQLite
 * and real DataStore Preferences, including simulated full application restart.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h892dp")
class FinalUserJourneyRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun openTestDb(context: Context, dbName: String): CalmTaskDatabase =
        Room.databaseBuilder(context, CalmTaskDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .setQueryExecutor { it.run() }
            .setTransactionExecutor { it.run() }
            .build()

    @Test
    fun `complete production user journey persists across full simulated app restart`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "calmtask_final_journey_${System.nanoTime()}.db"
        val prefsFile = File(tempFolder.newFolder(), "calmtask_final_journey.preferences_pb")

        var sessionKey by mutableStateOf(1)
        var currentThemeMode by mutableStateOf(ThemeMode.LIGHT)

        val db1 = openTestDb(context, dbName)
        val scope1 = CoroutineScope(Dispatchers.IO + Job())
        val store1 = PreferenceDataStoreFactory.create(scope = scope1, produceFile = { prefsFile })
        val settingsRepo1 = DataStoreSettingsRepository(UserPreferencesStore(store1))
        val listRepo1 = RoomTaskListRepository(db1.taskListDao())
        val taskRepo1 = RoomTaskRepository(db1.taskDao(), db1.taskListDao())

        var activeTaskRepo by mutableStateOf(taskRepo1)
        var activeListRepo by mutableStateOf(listRepo1)
        var activeSettingsRepo by mutableStateOf(settingsRepo1)

        var db2: CalmTaskDatabase? = null
        var scope2: CoroutineScope? = null

        try {
            composeTestRule.setContent {
                val activeSession = sessionKey
                androidx.compose.runtime.key(activeSession) {
                    CalmTaskTheme(themeMode = currentThemeMode) {
                        CalmTaskApp(
                            themeMode = currentThemeMode,
                            onSelectThemeMode = { mode ->
                                currentThemeMode = mode
                                runBlocking { activeSettingsRepo.setThemeMode(mode) }
                            },
                            taskRepository = activeTaskRepo,
                            taskListRepository = activeListRepo,
                            settingsRepository = activeSettingsRepo
                        )
                    }
                }
            }

            // 1. Launch -> Today
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("today_progress_card").assertIsDisplayed()
            composeTestRule.onNodeWithTag("calm_empty_state").assertIsDisplayed()

            // 2. Create task (High priority, Work list, scheduled Today)
            composeTestRule.onNodeWithTag("today_add_task_fab").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("task_editor_sheet").assertIsDisplayed()
            composeTestRule.onNodeWithTag("editor_title_field").performScrollTo()
                .performTextInput("Draft quarterly roadmap")
            composeTestRule.onNodeWithTag("editor_priority_high").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("editor_list_${TaskList.ID_WORK}").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Draft quarterly roadmap").assertIsDisplayed()

            val createdTaskId = runBlocking { taskRepo1.observeAllTasks().first().single().id }

            // 3. Edit task
            composeTestRule.onNodeWithTag("task_more_button_$createdTaskId").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("task_menu_edit_$createdTaskId").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("editor_title_field").performTextClearance()
            composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Finalize quarterly roadmap")
            composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Finalize quarterly roadmap").assertIsDisplayed()

            // 4. Complete task
            composeTestRule.onNodeWithTag("task_checkbox_$createdTaskId").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("today_progress_percent").assertTextContains("100%")

            // 5. Upcoming tab
            composeTestRule.onNodeWithTag("nav_item_upcoming").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("screen_upcoming").assertIsDisplayed()
            composeTestRule.onNodeWithTag("upcoming_date_strip").assertIsDisplayed()

            // 6. Lists tab
            composeTestRule.onNodeWithTag("nav_item_lists").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("screen_lists").assertIsDisplayed()
            composeTestRule.onNodeWithTag("list_card_${TaskList.ID_WORK}").assertIsDisplayed()

            // 7. Completed tab -> Search -> Filter -> Restore task
            composeTestRule.onNodeWithTag("nav_item_completed").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Finalize quarterly roadmap").assertIsDisplayed()

            // Search
            composeTestRule.onNodeWithTag("completed_search_field").performTextInput("roadmap")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Finalize quarterly roadmap").assertIsDisplayed()

            // Filter by High priority via Filter & Sort sheet
            composeTestRule.onNodeWithTag("completed_filter_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("sheet_priority_high").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("sheet_done_filters_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Finalize quarterly roadmap").assertIsDisplayed()

            // Restore task back to active
            composeTestRule.onNodeWithTag("task_more_button_$createdTaskId").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("task_menu_restore_$createdTaskId").performClick()
            composeTestRule.waitForIdle()

            val restoredBeforeRestart = runBlocking { taskRepo1.observeTaskById(createdTaskId).first() }!!
            assertFalse("Task must be active after Restore", restoredBeforeRestart.completed)

            // 8. Settings -> Switch Light to Dark
            composeTestRule.onNodeWithTag("nav_item_settings").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("screen_settings").assertIsDisplayed()
            composeTestRule.onNodeWithTag("theme_option_dark").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("theme_option_dark").assertIsSelected()
            assertEquals(ThemeMode.DARK, currentThemeMode)

            // 9. Simulate full cold app restart (close DB & DataStore, reopen from disk, remount fresh CalmTaskApp)
            scope1.cancel()
            db1.close()

            val reopenedDb = openTestDb(context, dbName).also { db2 = it }
            val reopenedScope = CoroutineScope(Dispatchers.IO + Job()).also { scope2 = it }
            val reopenedStore = PreferenceDataStoreFactory.create(scope = reopenedScope, produceFile = { prefsFile })
            val reopenedSettingsRepo = DataStoreSettingsRepository(UserPreferencesStore(reopenedStore))
            val reopenedListRepo = RoomTaskListRepository(reopenedDb.taskListDao())
            val reopenedTaskRepo = RoomTaskRepository(reopenedDb.taskDao(), reopenedDb.taskListDao())

            val persistedTheme = runBlocking { reopenedSettingsRepo.themeModeFlow.first() }
            assertEquals(ThemeMode.DARK, persistedTheme)

            val persistedTasks = runBlocking { reopenedTaskRepo.observeAllTasks().first() }
            assertEquals(1, persistedTasks.size)
            assertEquals("Finalize quarterly roadmap", persistedTasks.first().title)
            assertEquals(TaskList.ID_WORK, persistedTasks.first().listId)
            assertFalse(persistedTasks.first().completed)

            // Remount fresh UI session with persisted repositories & persisted Dark theme
            composeTestRule.runOnUiThread {
                currentThemeMode = persistedTheme
                activeTaskRepo = reopenedTaskRepo
                activeListRepo = reopenedListRepo
                activeSettingsRepo = reopenedSettingsRepo
                sessionKey = 2
            }
            composeTestRule.waitForIdle()

            // 10. Verify restored active task appears immediately on Today after restart
            composeTestRule.onNodeWithText("Finalize quarterly roadmap").assertIsDisplayed()
            composeTestRule.onNodeWithTag("today_progress_summary_text")
                .assertTextContains("0 of 1 completed")

            // Verify Dark theme selection remains active in Settings after restart
            composeTestRule.onNodeWithTag("nav_item_settings").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("theme_option_dark").assertIsSelected()
            assertTrue(currentThemeMode == ThemeMode.DARK)
        } finally {
            scope1.cancel()
            scope2?.cancel()
            if (db1.isOpen) db1.close()
            db2?.takeIf { it.isOpen }?.close()
            context.deleteDatabase(dbName)
        }
    }
}
