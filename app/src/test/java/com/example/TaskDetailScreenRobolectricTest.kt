package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h892dp")
class TaskDetailScreenRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `task detail displays all metadata fields and supports complete, reopen, edit, and delete with undo`() {
        val today = CalmDateUtils.todayIso()
        val task = Task(
            id = "detail-1",
            title = "Prepare quarterly calm retrospective",
            description = "Gather team highlights and key lessons learned.",
            completed = false,
            dueDate = today,
            dueTime = "14:00",
            priority = Priority.HIGH,
            listId = TaskList.ID_WORK,
            createdAt = 1_700_000_000_000L,
            updatedAt = 1_700_003_600_000L
        )
        val taskRepo = FakeTaskRepository(listOf(task))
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
        // Tap task row on Today -> navigates to TaskDetailScreen
        composeTestRule.onNodeWithTag("task_row_detail-1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("screen_task_detail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_title_text")
            .assertTextContains("Prepare quarterly calm retrospective")
        composeTestRule.onNodeWithTag("task_detail_description_text")
            .assertTextContains("Gather team highlights and key lessons learned.")
        composeTestRule.onNodeWithTag("task_detail_status_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_row_due_date").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_row_due_time").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_row_priority").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_row_list").assertIsDisplayed()

        // Verify Activity card (Created & Last updated)
        composeTestRule.onNodeWithTag("task_detail_row_created").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_row_updated").performScrollTo().assertIsDisplayed()

        // Complete task from detail action button
        composeTestRule.onNodeWithTag("task_detail_toggle_complete_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_detail_toggle_complete_button")
            .assertTextContains("Reopen task")

        // Reopen task from detail action button
        composeTestRule.onNodeWithTag("task_detail_toggle_complete_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_detail_toggle_complete_button")
            .assertTextContains("Mark complete")

        // Edit task from detail screen using enhanced time preset
        composeTestRule.onNodeWithTag("task_detail_edit_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_editor_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_title_field").performTextClearance()
        composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Updated calm retrospective")
        composeTestRule.onNodeWithTag("editor_time_preset_1800").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("task_detail_title_text")
            .performScrollTo()
            .assertTextContains("Updated calm retrospective")

        // Delete task -> pops back to Today -> Undo restores it
        composeTestRule.onNodeWithTag("task_detail_row_updated").performScrollTo()
        composeTestRule.onNodeWithTag("task_detail_delete_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calm_confirm_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("screen_today").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("Updated calm retrospective").fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("snackbar_action_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Updated calm retrospective").assertIsDisplayed()
    }

    @Test
    fun `task detail handles missing optional fields gracefully`() {
        val task = Task(
            id = "minimal-1",
            title = "Simple note task",
            description = "",
            completed = false,
            dueDate = null,
            dueTime = null,
            priority = Priority.LOW,
            listId = null
        )
        val taskRepo = FakeTaskRepository(listOf(task))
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

        // Open via Upcoming (no-date group) -> tap row
        composeTestRule.onNodeWithTag("nav_item_upcoming").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_row_minimal-1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("screen_task_detail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_empty_description").assertIsDisplayed()
        composeTestRule.onNodeWithText("No due date").assertIsDisplayed()
        composeTestRule.onNodeWithText("No time set").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unassigned").assertIsDisplayed()
    }

    @Test
    fun `task detail handles very long title and multi-paragraph description in Dark Mode`() {
        val today = CalmDateUtils.todayIso()
        val longTitle = "Review the entire annual design architecture plan and coordinate cross-platform accessibility testing milestones with engineering and QA teams"
        val longDescription = "Paragraph one: verify WCAG AA contrast ratios across every pastel lavender light surface and deep twilight dark surface.\n\nParagraph two: ensure edge-to-edge system bar padding, keyboard insets, and responsive tablet layouts remain completely clean with zero clipped text."

        val task = Task(
            id = "long-detail-1",
            title = longTitle,
            description = longDescription,
            completed = false,
            dueDate = today,
            dueTime = "09:00",
            priority = Priority.MEDIUM,
            listId = TaskList.ID_PERSONAL
        )
        val taskRepo = FakeTaskRepository(listOf(task))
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
        composeTestRule.onNodeWithTag("task_row_long-detail-1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("screen_task_detail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_title_text").assertTextContains(longTitle)
        composeTestRule.onNodeWithTag("task_detail_description_text").assertTextContains(longDescription)
        composeTestRule.onNodeWithTag("task_detail_toggle_complete_button").performScrollTo().assertIsDisplayed()
    }
}
