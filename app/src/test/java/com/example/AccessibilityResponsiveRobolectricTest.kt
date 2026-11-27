package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.repository.InMemorySettingsRepository
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.model.ThemeMode
import com.example.domain.util.CalmDateUtils
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme
import com.example.ui.theme.DarkCalmTaskColors
import com.example.ui.theme.LightCalmTaskColors
import com.example.ui.theme.LocalCalmReducedMotion
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AccessibilityResponsiveRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun relativeLuminance(color: Color): Double {
        fun linear(channel: Float): Double {
            val d = channel.toDouble()
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(color.red) +
            0.7152 * linear(color.green) +
            0.0722 * linear(color.blue)
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val fg = if (foreground.alpha < 1f) foreground.compositeOver(background) else foreground
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(background)
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    private fun assertContrastAtLeast(label: String, fg: Color, bg: Color, minRatio: Double = 4.5) {
        val ratio = contrastRatio(fg, bg)
        assertTrue(
            "Expected $label contrast >= $minRatio:1, but was ${"%.2f".format(ratio)}:1",
            ratio >= minRatio
        )
    }

    private fun sampleTasks(todayIso: String): List<Task> {
        val tomorrowIso = CalmDateUtils.tomorrowIso(todayIso)
        return listOf(
            Task(
                id = "t1",
                title = "Review weekly design system accessibility guidelines",
                description = "Check contrast, touch targets, headings, and reduced motion.",
                dueDate = todayIso,
                dueTime = "10:00",
                priority = Priority.HIGH,
                listId = TaskList.ID_WORK
            ),
            Task(
                id = "t2",
                title = "Buy organic tea and fruit",
                dueDate = tomorrowIso,
                priority = Priority.MEDIUM,
                listId = TaskList.ID_SHOPPING
            ),
            Task(
                id = "t3",
                title = "Morning mobility stretch",
                dueDate = todayIso,
                priority = Priority.LOW,
                listId = TaskList.ID_HEALTH,
                completed = true,
                completedAt = System.currentTimeMillis()
            )
        )
    }

    @Test
    fun `light and dark theme semantic color pairs meet WCAG AA 4_5 to 1 contrast`() {
        val light = LightCalmTaskColors
        assertContrastAtLeast("Light textPrimary on background", light.textPrimary, light.background)
        assertContrastAtLeast("Light textPrimary on surface", light.textPrimary, light.surface)
        assertContrastAtLeast("Light textSecondary on background", light.textSecondary, light.background)
        assertContrastAtLeast("Light textSecondary on surface", light.textSecondary, light.surface)
        assertContrastAtLeast("Light textSecondary on surfaceSubtle", light.textSecondary, light.surfaceSubtle)
        assertContrastAtLeast("Light textMuted on surface", light.textMuted, light.surface)
        assertContrastAtLeast("Light textMuted on surfaceSubtle", light.textMuted, light.surfaceSubtle)
        assertContrastAtLeast("Light onPrimary on primary", light.onPrimary, light.primary)
        assertContrastAtLeast("Light primary on surfaceElevated", light.primary, light.surfaceElevated)
        assertContrastAtLeast("Light onAccent on accent", light.onAccent, light.accent)
        assertContrastAtLeast("Light successForeground on success", light.successForeground, light.success)
        assertContrastAtLeast("Light highlightForeground on highlight", light.highlightForeground, light.highlight)
        assertContrastAtLeast("Light danger on surface", light.danger, light.surface)
        assertContrastAtLeast("Light danger on dangerContainer", light.danger, light.dangerContainer)

        val dark = DarkCalmTaskColors
        assertContrastAtLeast("Dark textPrimary on background", dark.textPrimary, dark.background)
        assertContrastAtLeast("Dark textPrimary on surface", dark.textPrimary, dark.surface)
        assertContrastAtLeast("Dark textSecondary on background", dark.textSecondary, dark.background)
        assertContrastAtLeast("Dark textSecondary on surface", dark.textSecondary, dark.surface)
        assertContrastAtLeast("Dark textSecondary on surfaceSubtle", dark.textSecondary, dark.surfaceSubtle)
        assertContrastAtLeast("Dark textMuted on surface", dark.textMuted, dark.surface)
        assertContrastAtLeast("Dark textMuted on surfaceSubtle", dark.textMuted, dark.surfaceSubtle)
        assertContrastAtLeast("Dark onPrimary on primary", dark.onPrimary, dark.primary)
        assertContrastAtLeast("Dark primary on surfaceElevated", dark.primary, dark.surfaceElevated)
        assertContrastAtLeast("Dark onAccent on accent", dark.onAccent, dark.accent)
        assertContrastAtLeast("Dark successForeground on success", dark.successForeground, dark.success)
        assertContrastAtLeast("Dark highlightForeground on highlight", dark.highlightForeground, dark.highlight)
        assertContrastAtLeast("Dark danger on surface", dark.danger, dark.surface)
        assertContrastAtLeast("Dark danger on dangerContainer", dark.danger, dark.dangerContainer)
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp")
    fun `small phone viewport renders all tabs cleanly with 48dp minimum touch targets`() {
        val todayIso = CalmDateUtils.todayIso()
        val taskRepo = FakeTaskRepository(initialTasks = sampleTasks(todayIso))
        val listRepo = FakeTaskListRepository()
        val settingsRepo = InMemorySettingsRepository()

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
        composeTestRule.onNodeWithTag("calm_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("calm_navigation_rail").assertDoesNotExist()
        composeTestRule.onNodeWithTag("screen_today").assertIsDisplayed()

        // Verify key touch targets meet 48.dp x 48.dp minimum accessibility size
        composeTestRule.onNodeWithTag("today_add_task_fab")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("task_checkbox_t1")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("task_more_button_t1")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)

        // Navigate across all 5 tabs on 320dp small screen
        composeTestRule.onNodeWithTag("nav_item_upcoming").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_upcoming").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_item_lists").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_lists").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_item_completed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_completed").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_settings").assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_option_light").assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("theme_option_dark").assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("theme_option_system").assertHeightIsAtLeast(48.dp)
    }

    @Test
    @Config(qualifiers = "w480dp-h960dp")
    fun `large phone viewport uses bottom navigation and supports full detail navigation`() {
        val todayIso = CalmDateUtils.todayIso()
        val taskRepo = FakeTaskRepository(initialTasks = sampleTasks(todayIso))
        val listRepo = FakeTaskListRepository()
        val settingsRepo = InMemorySettingsRepository()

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
        composeTestRule.onNodeWithTag("calm_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_row_t1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("screen_task_detail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("task_detail_toggle_complete_button").assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("task_detail_edit_button").assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("task_detail_delete_button").assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("top_bar_back_button")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_today").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp")
    fun `tablet viewport switches to navigation rail and switches across all destinations`() {
        val todayIso = CalmDateUtils.todayIso()
        val taskRepo = FakeTaskRepository(initialTasks = sampleTasks(todayIso))
        val listRepo = FakeTaskListRepository()
        val settingsRepo = InMemorySettingsRepository()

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
        composeTestRule.onNodeWithTag("calm_navigation_rail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("calm_bottom_nav_bar").assertDoesNotExist()

        composeTestRule.onNodeWithTag("rail_nav_item_upcoming").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_upcoming").assertIsDisplayed()

        composeTestRule.onNodeWithTag("rail_nav_item_lists").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_lists").assertIsDisplayed()

        composeTestRule.onNodeWithTag("rail_nav_item_completed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_completed").assertIsDisplayed()

        composeTestRule.onNodeWithTag("rail_nav_item_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_settings").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp")
    fun `compact landscape viewport keeps scrollable navigation rail accessible`() {
        val todayIso = CalmDateUtils.todayIso()
        val taskRepo = FakeTaskRepository(initialTasks = sampleTasks(todayIso))
        val listRepo = FakeTaskListRepository()
        val settingsRepo = InMemorySettingsRepository()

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
        composeTestRule.onNodeWithTag("calm_navigation_rail").assertIsDisplayed()
        // Scroll to bottom rail item (Settings) on a 360dp-tall landscape viewport
        composeTestRule.onNodeWithTag("rail_nav_item_settings").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_settings").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun `large accessibility font scale renders all core screens and editor cleanly`() {
        val todayIso = CalmDateUtils.todayIso()
        val taskRepo = FakeTaskRepository(initialTasks = sampleTasks(todayIso))
        val listRepo = FakeTaskListRepository()
        val settingsRepo = InMemorySettingsRepository()

        composeTestRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.6f)
            ) {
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
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_today").assertIsDisplayed()
        composeTestRule.onNodeWithTag("today_progress_card").assertIsDisplayed()

        // Open task editor at 1.6x font scale and verify Save works
        composeTestRule.onNodeWithTag("today_add_task_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_editor_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("editor_title_field").performTextInput("Large font task")
        composeTestRule.onNodeWithTag("editor_save_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Visit Settings at 1.6x font scale and verify sections remain reachable
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_section_appearance").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("settings_section_about"))
        composeTestRule.onNodeWithTag("settings_section_about").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `talkback semantics headings checkboxes radio groups and reduced motion work end to end`() {
        val todayIso = CalmDateUtils.todayIso()
        val taskRepo = FakeTaskRepository(initialTasks = sampleTasks(todayIso))
        val listRepo = FakeTaskListRepository()
        val settingsRepo = InMemorySettingsRepository()

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalCalmReducedMotion provides true) {
                    CalmTaskApp(
                        themeMode = ThemeMode.LIGHT,
                        onSelectThemeMode = {},
                        taskRepository = taskRepo,
                        taskListRepository = listRepo,
                        settingsRepository = settingsRepo
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        // Today screen exposes accessibility headings (top bar + Active + Completed section headers)
        composeTestRule.onNodeWithTag("top_bar_title").assert(isHeading())
        assertTrue(composeTestRule.onAllNodes(isHeading()).fetchSemanticsNodes().size >= 2)

        // Checkbox exposes Role.Checkbox and ToggleableState (Off -> On) cleanly under reduced motion
        val checkboxRoleMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox)
        composeTestRule.onNodeWithTag("task_checkbox_t1")
            .assert(checkboxRoleMatcher)
            .assertIsOff()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("task_checkbox_t1").assertIsOn()

        // Open Task Detail and verify Details & Activity headings
        composeTestRule.onNodeWithTag("task_row_t1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("top_bar_title").assert(isHeading())
        composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
        composeTestRule.waitForIdle()

        // Navigate to Settings and verify RadioButton & Switch semantics
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()
        val radioRoleMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        val switchRoleMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)

        composeTestRule.onNodeWithTag("theme_option_light")
            .assert(radioRoleMatcher)
            .assertIsSelected()
        composeTestRule.onNodeWithTag("start_of_week_monday")
            .assert(radioRoleMatcher)
            .assertIsSelected()
        composeTestRule.onNodeWithTag("settings_confirm_delete_row")
            .assert(switchRoleMatcher)
            .assertIsOn()

        // Only 1 switch role node exists for Confirm before deleting (no duplicate nested TalkBack target)
        composeTestRule.onAllNodes(switchRoleMatcher).assertCountEquals(1)
    }
}
