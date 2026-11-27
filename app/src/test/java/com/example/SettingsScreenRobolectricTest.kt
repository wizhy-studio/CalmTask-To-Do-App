package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.repository.InMemorySettingsRepository
import com.example.domain.model.Priority
import com.example.domain.model.StartOfWeek
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.model.ThemeMode
import com.example.domain.util.CalmDateUtils
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme
import com.example.ui.theme.DarkCalmTaskColors
import com.example.ui.theme.LightCalmTaskColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsScreenRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `theme switching applies Light, Dark, and System modes and persists to repository`() = runBlocking {
        val settingsRepo = InMemorySettingsRepository()
        val taskRepo = FakeTaskRepository()
        val listRepo = FakeTaskListRepository()
        var currentTheme by mutableStateOf(ThemeMode.LIGHT)
        var resolvedIsDark = false
        var resolvedSurface = LightCalmTaskColors.surface

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = currentTheme) {
                resolvedIsDark = CalmTaskTheme.colors.isDark
                resolvedSurface = CalmTaskTheme.colors.surface
                CalmTaskApp(
                    themeMode = currentTheme,
                    onSelectThemeMode = { currentTheme = it },
                    taskRepository = taskRepo,
                    taskListRepository = listRepo,
                    settingsRepository = settingsRepo
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_settings").assertIsDisplayed()

        // Switch to Dark mode
        composeTestRule.onNodeWithTag("theme_option_dark").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.DARK, settingsRepo.preferencesFlow.first().themeMode)
        assertTrue(resolvedIsDark)
        assertEquals(DarkCalmTaskColors.surface, resolvedSurface)

        // Switch to System mode
        composeTestRule.onNodeWithTag("theme_option_system").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.SYSTEM, settingsRepo.preferencesFlow.first().themeMode)

        // Switch back to Light mode
        composeTestRule.onNodeWithTag("theme_option_light").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.LIGHT, settingsRepo.preferencesFlow.first().themeMode)
        assertFalse(resolvedIsDark)
        assertEquals(LightCalmTaskColors.surface, resolvedSurface)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `default list setting pre-selects list when creating a task on Today`() = runBlocking {
        val settingsRepo = InMemorySettingsRepository()
        val taskRepo = FakeTaskRepository()
        val listRepo = FakeTaskListRepository()
        listRepo.ensureDefaultListsSeeded()

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.LIGHT) {
                CalmTaskApp(
                    themeMode = ThemeMode.LIGHT,
                    onSelectThemeMode = {},
                    taskRepository = taskRepo,
                    taskListRepository = listRepo,
                    settingsRepository = settingsRepo
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()

        // Open Default List sheet and pick Work
        composeTestRule.onNodeWithTag("settings_default_list_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_default_list_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("default_list_option_${TaskList.ID_WORK}").performClick()
        composeTestRule.waitForIdle()

        assertEquals(TaskList.ID_WORK, settingsRepo.preferencesFlow.first().defaultListId)
        composeTestRule.onNodeWithTag("settings_default_list_value", useUnmergedTree = true)
            .assertTextContains("Work")

        // Switch back to Today and create a task without manually choosing a list
        composeTestRule.onNodeWithTag("nav_item_today").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_add_task_fab").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Prepare Q3 roadmap")
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        val savedTasks = taskRepo.observeAllTasks().first()
        assertEquals(1, savedTasks.size)
        assertEquals(TaskList.ID_WORK, savedTasks.first().listId)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `start of week and confirm before delete preferences persist and affect delete flow`() = runBlocking {
        val todayIso = CalmDateUtils.todayIso()
        val settingsRepo = InMemorySettingsRepository()
        val taskRepo = FakeTaskRepository(
            initialTasks = listOf(
                Task(
                    id = "t-delete",
                    title = "Archive old receipts",
                    dueDate = todayIso,
                    priority = Priority.LOW
                )
            )
        )
        val listRepo = FakeTaskListRepository()

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.LIGHT) {
                CalmTaskApp(
                    themeMode = ThemeMode.LIGHT,
                    onSelectThemeMode = {},
                    taskRepository = taskRepo,
                    taskListRepository = listRepo,
                    settingsRepository = settingsRepo
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()

        // Switch Start of Week to Sunday
        composeTestRule.onNodeWithTag("start_of_week_sunday").performClick()
        composeTestRule.waitForIdle()
        assertEquals(StartOfWeek.SUNDAY, settingsRepo.preferencesFlow.first().startOfWeek)
        composeTestRule.onNodeWithTag("start_of_week_sunday").assertIsSelected()

        // Turn OFF Confirm before deleting (single merged switch row for TalkBack)
        composeTestRule.onNodeWithTag("settings_confirm_delete_row").assertIsOn()
        composeTestRule.onNodeWithTag("settings_confirm_delete_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_confirm_delete_row").assertIsOff()
        assertFalse(settingsRepo.preferencesFlow.first().confirmBeforeDelete)

        // Return to Today and delete task — should delete immediately without confirmation dialog
        composeTestRule.onNodeWithTag("nav_item_today").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_more_button_t-delete").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_delete_t-delete").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("calm_confirm_dialog").assertDoesNotExist()
        assertTrue(taskRepo.observeAllTasks().first().isEmpty())
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `about section displays app identity, version, and opens About and Privacy dialogs in Dark mode`() {
        val settingsRepo = InMemorySettingsRepository()
        val taskRepo = FakeTaskRepository()
        val listRepo = FakeTaskListRepository()

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.DARK) {
                CalmTaskApp(
                    themeMode = ThemeMode.DARK,
                    onSelectThemeMode = {},
                    taskRepository = taskRepo,
                    taskListRepository = listRepo,
                    settingsRepository = settingsRepo
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("settings_section_about"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_about_app_name").assertTextContains("CalmTask")
        composeTestRule.onNodeWithTag("settings_about_version")
            .assertTextContains(BuildConfig.VERSION_NAME, substring = true)

        // Open About dialog
        composeTestRule.onNodeWithTag("settings_about_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_about_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_about_dialog_close_button").performClick()
        composeTestRule.waitForIdle()

        // Open Privacy dialog
        composeTestRule.onNodeWithTag("settings_privacy_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_privacy_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_privacy_dialog_close_button").performClick()
        composeTestRule.waitForIdle()
    }
}
