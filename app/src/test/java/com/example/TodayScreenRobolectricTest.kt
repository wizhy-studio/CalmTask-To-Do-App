package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.model.ThemeMode
import com.example.domain.util.CalmDateUtils
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h892dp")
class TodayScreenRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `empty state shows when Today has zero tasks and creates task with validation`() {
        val taskRepo = FakeTaskRepository()
        val listRepo = FakeTaskListRepository()

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.LIGHT) {
                CalmTaskApp(
                    themeMode = ThemeMode.LIGHT,
                    onSelectThemeMode = {},
                    taskRepository = taskRepo,
                    taskListRepository = listRepo
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calm_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("today_progress_summary_text")
            .assertTextContains("No tasks scheduled for today")

        // Open Create Task sheet via FAB
        composeTestRule.onNodeWithTag("today_add_task_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_editor_sheet").assertIsDisplayed()

        // Try saving blank title -> validation message shown
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Please enter a task title.").assertIsDisplayed()

        // Enter title, description, High priority, Personal list -> save
        composeTestRule.onNodeWithTag("editor_title_input").performScrollTo()
        composeTestRule.onNodeWithText("What would you like to focus on?").performTextInput("Plan afternoon walk")
        composeTestRule.onNodeWithTag("editor_priority_high").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("editor_list_${TaskList.ID_PERSONAL}").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Task now appears on Today with 0 of 1 completed
        composeTestRule.onNodeWithText("Plan afternoon walk").assertIsDisplayed()
        composeTestRule.onNodeWithTag("today_progress_summary_text")
            .assertTextContains("0 of 1 completed")
    }

    @Test
    fun `complete, reopen, edit, delete with confirmation, and undo work end-to-end`() {
        val today = CalmDateUtils.todayIso()
        val initialTask = Task(
            id = "t1",
            title = "Write calm release notes",
            description = "Keep summary concise and friendly",
            dueDate = today,
            priority = Priority.MEDIUM,
            listId = TaskList.ID_WORK
        )
        val taskRepo = FakeTaskRepository(listOf(initialTask))
        val listRepo = FakeTaskListRepository()

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.LIGHT) {
                CalmTaskApp(
                    themeMode = ThemeMode.LIGHT,
                    onSelectThemeMode = {},
                    taskRepository = taskRepo,
                    taskListRepository = listRepo
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Write calm release notes").assertIsDisplayed()
        composeTestRule.onNodeWithTag("today_progress_percent").assertTextContains("0%")

        // Complete task
        composeTestRule.onNodeWithTag("task_checkbox_t1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_progress_percent").assertTextContains("100%")
        composeTestRule.onNodeWithTag("calm_success_banner").assertIsDisplayed()

        // Reopen task
        composeTestRule.onNodeWithTag("task_checkbox_t1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("today_progress_percent").assertTextContains("0%")

        // Edit task via overflow menu Edit action
        composeTestRule.onNodeWithTag("task_more_button_t1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_edit_t1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_editor_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_title_field").performTextClearance()
        composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Finalize calm notes")
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Finalize calm notes").assertIsDisplayed()

        // Delete task -> confirm dialog -> Undo restores it
        composeTestRule.onNodeWithTag("task_more_button_t1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_delete_t1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calm_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()

        // Empty state shown after delete
        composeTestRule.onNodeWithTag("calm_empty_state").assertIsDisplayed()

        // Tap Undo on Snackbar -> task restored
        composeTestRule.onNodeWithTag("snackbar_action_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Finalize calm notes").assertIsDisplayed()
    }

    @Test
    fun `long title and long description render cleanly in Dark Mode`() {
        val today = CalmDateUtils.todayIso()
        val longTitle = "Organize quarterly product roadmap presentation and align cross-functional design milestones with every engineering stakeholder before Friday afternoon"
        val longDesc = "Include updated accessibility guidelines, dark mode color tokens, Room migration checklist, and responsive layout benchmarks across compact phones and wide tablets."

        val taskRepo = FakeTaskRepository(
            listOf(
                Task(
                    id = "long_1",
                    title = longTitle,
                    description = longDesc,
                    dueDate = today,
                    dueTime = "15:45",
                    priority = Priority.HIGH,
                    listId = TaskList.ID_WORK
                )
            )
        )
        val listRepo = FakeTaskListRepository()

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.DARK) {
                CalmTaskApp(
                    themeMode = ThemeMode.DARK,
                    onSelectThemeMode = {},
                    taskRepository = taskRepo,
                    taskListRepository = listRepo
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_row_long_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("today_progress_card").assertIsDisplayed()
    }
}
