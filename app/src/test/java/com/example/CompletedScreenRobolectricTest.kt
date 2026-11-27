package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.model.ThemeMode
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CompletedScreenRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `no completed tasks shows intentional calm empty state`() {
        val taskRepo = FakeTaskRepository(
            initialTasks = listOf(
                Task(id = "active-1", title = "Open task", completed = false, listId = TaskList.ID_PERSONAL)
            )
        )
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

        composeTestRule.onNodeWithTag("nav_item_completed").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("screen_completed").assertIsDisplayed()
        composeTestRule.onNodeWithTag("completed_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithText("No completed tasks yet").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `many completed tasks render cleanly and support restore and delete with undo`() {
        val completedTasks = (1..15).map { idx ->
            Task(
                id = "done-$idx",
                title = "Completed item $idx",
                description = "Archive detail $idx",
                completed = true,
                completedAt = 1_000_000L + idx,
                priority = if (idx % 3 == 0) Priority.HIGH else Priority.MEDIUM,
                listId = if (idx % 2 == 0) TaskList.ID_WORK else TaskList.ID_PERSONAL,
                createdAt = 500_000L + idx
            )
        }
        val taskRepo = FakeTaskRepository(initialTasks = completedTasks)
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

        composeTestRule.onNodeWithTag("nav_item_completed").performClick()
        composeTestRule.waitForIdle()

        // Newest created is done-15; scroll to oldest done-1 to verify list scrolling
        composeTestRule.onNodeWithText("15 completed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed item 15").assertIsDisplayed()
        composeTestRule.onNodeWithTag("completed_task_list").performScrollToKey("done-1")
        composeTestRule.onNodeWithText("Completed item 1").assertIsDisplayed()

        // Restore done-1 via overflow Restore action
        composeTestRule.onNodeWithTag("task_more_button_done-1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_restore_done-1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("14 completed").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("Completed item 1").fetchSemanticsNodes().size)

        // Delete done-2 with confirmation dialog then Undo
        composeTestRule.onNodeWithTag("completed_task_list").performScrollToKey("done-2")
        composeTestRule.onNodeWithTag("task_more_button_done-2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_menu_delete_done-2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("13 completed").assertIsDisplayed()
        composeTestRule.onNodeWithTag("snackbar_action_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("14 completed").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `search with no results shows empty search state and clear filters recovers`() {
        val taskRepo = FakeTaskRepository(
            initialTasks = listOf(
                Task(
                    id = "c1",
                    title = "Submit tax forms",
                    description = "Federal and state documents",
                    completed = true,
                    listId = TaskList.ID_WORK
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
                    taskListRepository = listRepo
                )
            }
        }

        composeTestRule.onNodeWithTag("nav_item_completed").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("completed_search_field").performTextInput("nonexistentxyz")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("completed_no_results_state").assertIsDisplayed()
        composeTestRule.onNodeWithText("No matching tasks").assertIsDisplayed()

        // Tap Clear filters CTA
        composeTestRule.onNodeWithTag("empty_state_action_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Submit tax forms").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `search works together with status, priority, list filters, and sorting in Dark Mode`() {
        val taskRepo = FakeTaskRepository(
            initialTasks = listOf(
                Task(
                    id = "m1",
                    title = "Report Q1",
                    description = "Finance summary",
                    completed = true,
                    dueDate = "2026-12-10",
                    priority = Priority.LOW,
                    listId = TaskList.ID_WORK,
                    createdAt = 100L
                ),
                Task(
                    id = "m2",
                    title = "Report Q2",
                    description = "Finance summary",
                    completed = false,
                    dueDate = "2026-12-02",
                    priority = Priority.HIGH,
                    listId = TaskList.ID_WORK,
                    createdAt = 200L
                ),
                Task(
                    id = "m3",
                    title = "Report health check",
                    description = "Annual clinic notes",
                    completed = false,
                    dueDate = "2026-12-01",
                    priority = Priority.HIGH,
                    listId = TaskList.ID_HEALTH,
                    createdAt = 300L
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

        composeTestRule.onNodeWithTag("nav_item_completed").performClick()
        composeTestRule.waitForIdle()

        // Switch status to All and search "Report" -> all 3 match
        composeTestRule.onNodeWithTag("filter_status_all").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("completed_search_field").performTextInput("Report")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("3 matching tasks").assertIsDisplayed()

        // Sort by Priority -> High priority items appear above Low priority item (m1)
        composeTestRule.onNodeWithTag("completed_controls_row")
            .performScrollToKey("sort_dropdown_trigger")
        composeTestRule.onNodeWithTag("completed_sort_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sort_option_priority").performClick()
        composeTestRule.waitForIdle()

        val m3Top = composeTestRule.onNodeWithTag("task_row_m3").fetchSemanticsNode().boundsInRoot.top
        val m2Top = composeTestRule.onNodeWithTag("task_row_m2").fetchSemanticsNode().boundsInRoot.top
        val m1Top = composeTestRule.onNodeWithTag("task_row_m1").fetchSemanticsNode().boundsInRoot.top
        assertTrue("Expected High-priority earlier-due m3 above m2", m3Top < m2Top)
        assertTrue("Expected High-priority m2 above Low-priority m1", m2Top < m1Top)

        // Open Filter sheet and filter by List = Work + Priority = High -> only m2 matches!
        composeTestRule.onNodeWithTag("completed_controls_row")
            .performScrollToKey("filter_sheet_trigger")
        composeTestRule.onNodeWithTag("completed_filter_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_filter_sort_sheet").assertIsDisplayed()

        composeTestRule.onNodeWithTag("sheet_priority_high").performClick()
        composeTestRule.onNodeWithTag("sheet_list_${TaskList.ID_WORK}").performClick()
        composeTestRule.onNodeWithTag("sheet_done_filters_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("1 matching task").assertIsDisplayed()
        composeTestRule.onNodeWithText("Report Q2").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("Report Q1").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("Report health check").fetchSemanticsNodes().size)
    }
}
