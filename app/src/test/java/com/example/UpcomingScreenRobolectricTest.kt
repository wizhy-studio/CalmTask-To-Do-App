package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.model.ThemeMode
import com.example.domain.util.CalmDateUtils
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h892dp")
class UpcomingScreenRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `upcoming groups tomorrow, future dates, no-date, and handles completed future toggle`() {
        val today = CalmDateUtils.todayIso()
        val tomorrow = CalmDateUtils.addDays(today, 1)
        val inThreeDays = CalmDateUtils.addDays(today, 3)

        val tasks = listOf(
            Task(id = "today_1", title = "Today focus item", dueDate = today, priority = Priority.HIGH),
            Task(id = "tom_1", title = "Dentist checkup", dueDate = tomorrow, dueTime = "10:00", listId = TaskList.ID_HEALTH),
            Task(id = "fut_1", title = "Submit quarterly budget", dueDate = inThreeDays, priority = Priority.HIGH, listId = TaskList.ID_WORK),
            Task(id = "fut_done", title = "Book train ticket", dueDate = inThreeDays, completed = true, completedAt = 1_700_000_000_000L),
            Task(id = "nodate_1", title = "Read design book", dueDate = null, priority = Priority.LOW)
        )
        val taskRepo = FakeTaskRepository(tasks)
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
        composeTestRule.onNodeWithTag("nav_item_upcoming").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_upcoming").assertIsDisplayed()

        // All Upcoming view shows Tomorrow, Future date group (with completed future task), and No due date
        composeTestRule.onNodeWithTag("upcoming_group_header_date_$tomorrow").assertIsDisplayed()
        composeTestRule.onNodeWithTag("upcoming_group_count_date_$tomorrow").assertTextContains("1")
        composeTestRule.onNodeWithText("Dentist checkup").assertIsDisplayed()

        composeTestRule.onNodeWithTag("upcoming_group_count_date_$inThreeDays").assertTextContains("2")
        composeTestRule.onNodeWithText("Submit quarterly budget").assertIsDisplayed()
        composeTestRule.onNodeWithText("Book train ticket").assertIsDisplayed()

        composeTestRule.onNodeWithTag("upcoming_task_list").performScrollToKey("header_no_date")
        composeTestRule.onNodeWithTag("upcoming_group_header_no_date").assertIsDisplayed()
        composeTestRule.onNodeWithTag("upcoming_task_list").performScrollToKey("nodate_1")
        composeTestRule.onNodeWithText("Read design book").assertIsDisplayed()

        // Toggle off completed future tasks -> completed task hidden, group count drops to 1
        composeTestRule.onNodeWithTag("upcoming_toggle_completed_chip").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("upcoming_task_list").performScrollToKey("header_date_$inThreeDays")
        composeTestRule.onNodeWithText("Book train ticket").assertDoesNotExist()
        composeTestRule.onNodeWithTag("upcoming_group_count_date_$inThreeDays").assertTextContains("1")

        // Select Today in date strip -> displays Today's task cleanly
        composeTestRule.onNodeWithTag("date_strip_today").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Today focus item").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dentist checkup").assertDoesNotExist()

        // Select Tomorrow in date strip -> displays Tomorrow's task only
        composeTestRule.onNodeWithTag("date_strip_tomorrow").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Dentist checkup").assertIsDisplayed()
        composeTestRule.onNodeWithText("Today focus item").assertDoesNotExist()

        // Switch back to All
        composeTestRule.onNodeWithTag("date_strip_all").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("upcoming_task_list").performScrollToKey("nodate_1")
        composeTestRule.onNodeWithText("Read design book").assertIsDisplayed()
    }

    @Test
    fun `upcoming supports empty state, create, complete, edit, delete confirmation, and undo in Dark Mode`() {
        val taskRepo = FakeTaskRepository()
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
        composeTestRule.onNodeWithTag("nav_item_upcoming").performClick()
        composeTestRule.waitForIdle()

        // Empty state shown initially
        composeTestRule.onNodeWithTag("calm_empty_state").assertIsDisplayed()

        // Create a task (defaults to Tomorrow)
        composeTestRule.onNodeWithTag("upcoming_add_task_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Buy morning groceries")
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Buy morning groceries").assertIsDisplayed()

        val taskId = runBlocking {
            taskRepo.observeAllTasks().first()
        }.first().id

        // Edit the created task via overflow menu
        composeTestRule.onNodeWithTag("task_more_button_$taskId").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_edit_$taskId").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_title_field").performTextClearance()
        composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Buy organic produce")
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Buy organic produce").assertIsDisplayed()

        // Verify completion toggle works without removing from view
        composeTestRule.onNodeWithTag("task_checkbox_$taskId").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("upcoming_toggle_completed_chip").assertIsDisplayed()

        // Delete with confirmation + Undo
        composeTestRule.onNodeWithTag("task_more_button_$taskId").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_delete_$taskId").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calm_empty_state").assertIsDisplayed()

        composeTestRule.onNodeWithTag("snackbar_action_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Buy organic produce").assertIsDisplayed()
    }
}
