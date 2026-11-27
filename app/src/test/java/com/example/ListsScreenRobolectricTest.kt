package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.model.ThemeMode
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.navigation.CalmTaskRoutes
import com.example.ui.theme.CalmTaskTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ListsScreenRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `lists screen displays default lists with accurate task counts and progress`() {
        val taskRepo = FakeTaskRepository(
            initialTasks = listOf(
                Task(id = "t1", title = "Morning walk", completed = true, listId = TaskList.ID_HEALTH),
                Task(id = "t2", title = "Stretch routine", completed = false, listId = TaskList.ID_HEALTH),
                Task(id = "t3", title = "Draft design doc", completed = false, listId = TaskList.ID_WORK)
            )
        )
        val listRepo = FakeTaskListRepository(
            onListDeleted = { taskRepo.unassignTasksForList(it) }
        )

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

        composeTestRule.onNodeWithTag("nav_item_lists").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("screen_lists").assertIsDisplayed()
        composeTestRule.onNodeWithTag("list_card_${TaskList.ID_PERSONAL}").assertIsDisplayed()
        composeTestRule.onNodeWithTag("list_card_${TaskList.ID_WORK}").assertIsDisplayed()
        composeTestRule.onNodeWithTag("list_card_${TaskList.ID_HEALTH}").assertIsDisplayed()
        composeTestRule.onNodeWithTag("list_card_${TaskList.ID_SHOPPING}").assertIsDisplayed()

        // Health has 1 of 2 completed (50%), Work has 0 of 1 completed (0%)
        composeTestRule.onNodeWithText("1 of 2 completed").assertIsDisplayed()
        composeTestRule.onNodeWithText("50%").assertIsDisplayed()
        composeTestRule.onNodeWithText("0 of 1 completed").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `create custom list and rename existing list updates lists screen`() {
        val taskRepo = FakeTaskRepository()
        val listRepo = FakeTaskListRepository(
            onListDeleted = { taskRepo.unassignTasksForList(it) }
        )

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

        composeTestRule.onNodeWithTag("nav_item_lists").performClick()
        composeTestRule.waitForIdle()

        // Create custom list "Travel"
        composeTestRule.onNodeWithTag("lists_add_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("list_editor_sheet").assertIsDisplayed()

        // Validate empty submit shows error
        composeTestRule.onNodeWithTag("list_editor_save_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Please enter a list name.").assertIsDisplayed()

        composeTestRule.onNodeWithTag("list_editor_name_field").performTextInput("Travel")
        composeTestRule.onNodeWithTag("list_icon_star").performClick()
        composeTestRule.onNodeWithTag("list_accent_sky").performClick()
        composeTestRule.onNodeWithTag("list_editor_save_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Travel").assertIsDisplayed()

        // Rename "Shopping" to "Groceries"
        composeTestRule.onNodeWithTag("list_more_button_${TaskList.ID_SHOPPING}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("list_menu_edit_${TaskList.ID_SHOPPING}").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("list_editor_name_field").performTextClearance()
        composeTestRule.onNodeWithTag("list_editor_name_field").performTextInput("Groceries")
        composeTestRule.onNodeWithTag("list_editor_save_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Groceries").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("Shopping").fetchSemanticsNodes().size)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `open empty list, add task inside list, and reassign task to another list`() {
        val taskRepo = FakeTaskRepository()
        val listRepo = FakeTaskListRepository(
            onListDeleted = { taskRepo.unassignTasksForList(it) }
        )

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

        composeTestRule.onNodeWithTag("nav_item_lists").performClick()
        composeTestRule.waitForIdle()

        // Open empty Personal list
        composeTestRule.onNodeWithTag("list_card_${TaskList.ID_PERSONAL}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_list_detail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("list_detail_empty_state").assertIsDisplayed()

        // Create a task from inside Personal — should default to Personal
        composeTestRule.onNodeWithTag("list_detail_add_task_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Call Mom")
        composeTestRule.onNodeWithTag("editor_save_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Call Mom").assertIsDisplayed()

        // Navigate back and verify Personal shows 0 of 1 completed
        composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("0 of 1 completed").assertIsDisplayed()

        // Re-open Personal and move the task to Work via Move to list
        composeTestRule.onNodeWithTag("list_card_${TaskList.ID_PERSONAL}").performClick()
        composeTestRule.waitForIdle()

        val taskId = runBlocking {
            taskRepo.observeAllTasks().first().first().id
        }

        composeTestRule.onNodeWithTag("task_more_button_$taskId").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_move_$taskId").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("move_task_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("move_option_${TaskList.ID_WORK}").performClick()
        composeTestRule.waitForIdle()

        // Personal is now empty again
        composeTestRule.onNodeWithTag("list_detail_empty_state").assertIsDisplayed()

        // Navigate back and open Work — "Call Mom" is now there!
        composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("list_card_${TaskList.ID_WORK}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Call Mom").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `deleting list with tasks warns user and preserves tasks in Unassigned`() {
        val taskRepo = FakeTaskRepository(
            initialTasks = listOf(
                Task(
                    id = "work-1",
                    title = "Finalize Q4 roadmap",
                    priority = Priority.HIGH,
                    listId = TaskList.ID_WORK
                )
            )
        )
        val listRepo = FakeTaskListRepository(
            onListDeleted = { taskRepo.unassignTasksForList(it) }
        )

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

        composeTestRule.onNodeWithTag("nav_item_lists").performClick()
        composeTestRule.waitForIdle()

        // Open Work overflow menu and tap Delete
        composeTestRule.onNodeWithTag("list_more_button_${TaskList.ID_WORK}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("list_menu_delete_${TaskList.ID_WORK}").performClick()
        composeTestRule.waitForIdle()

        // Confirmation dialog clearly states task preservation policy
        composeTestRule.onNodeWithTag("calm_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "\"Work\" contains 1 task(s). Deleting this list will keep all tasks and move them to Unassigned."
        ).assertIsDisplayed()

        // Confirm delete
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()

        // Work card is gone, Unassigned card appears
        assertEquals(0, composeTestRule.onAllNodesWithText("Work").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("lists_lazy_column")
            .performScrollToKey(com.example.ui.navigation.CalmTaskRoutes.UNASSIGNED_LIST_ID)
        composeTestRule.onNodeWithTag("list_card_unassigned").assertIsDisplayed()

        // Open Unassigned and verify the preserved task is intact
        composeTestRule.onNodeWithTag("list_card_unassigned").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_list_detail").assertIsDisplayed()
        composeTestRule.onNodeWithText("Finalize Q4 roadmap").assertIsDisplayed()
    }
}
