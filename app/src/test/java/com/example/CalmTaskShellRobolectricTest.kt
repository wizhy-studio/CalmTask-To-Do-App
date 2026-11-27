package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.domain.model.ThemeMode
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme
import com.example.ui.theme.DarkCalmTaskColors
import com.example.ui.theme.LightCalmTaskColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalmTaskShellRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `theme switches cleanly between Light, Dark, and System modes`() {
        var currentTheme by mutableStateOf(ThemeMode.LIGHT)
        var resolvedIsDark = false
        var resolvedBackground = LightCalmTaskColors.background

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = currentTheme) {
                resolvedIsDark = CalmTaskTheme.colors.isDark
                resolvedBackground = CalmTaskTheme.colors.background
                CalmTaskApp(
                    themeMode = currentTheme,
                    onSelectThemeMode = { currentTheme = it },
                    taskRepository = FakeTaskRepository(),
                    taskListRepository = FakeTaskListRepository()
                )
            }
        }

        composeTestRule.waitForIdle()
        assertEquals(false, resolvedIsDark)
        assertEquals(LightCalmTaskColors.background, resolvedBackground)

        // Navigate to Settings where Appearance selector lives
        composeTestRule.onNodeWithTag("nav_item_settings").performClick()
        composeTestRule.waitForIdle()

        // Switch to Dark via UI selector
        composeTestRule.onNodeWithTag("theme_option_dark").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.DARK, currentTheme)
        assertEquals(true, resolvedIsDark)
        assertEquals(DarkCalmTaskColors.background, resolvedBackground)

        // Switch to System via UI selector
        composeTestRule.onNodeWithTag("theme_option_system").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.SYSTEM, currentTheme)

        // Switch back to Light
        composeTestRule.onNodeWithTag("theme_option_light").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemeMode.LIGHT, currentTheme)
        assertEquals(false, resolvedIsDark)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp")
    fun `navigation shell switches across all five top-level tabs`() {
        var currentTheme by mutableStateOf(ThemeMode.LIGHT)

        composeTestRule.setContent {
            CalmTaskTheme(themeMode = currentTheme) {
                CalmTaskApp(
                    themeMode = currentTheme,
                    onSelectThemeMode = { currentTheme = it },
                    taskRepository = FakeTaskRepository(),
                    taskListRepository = FakeTaskListRepository()
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calm_bottom_nav_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("screen_today").assertIsDisplayed()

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
        composeTestRule.onNodeWithTag("theme_mode_selector").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_item_today").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_today").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp")
    fun `responsive shell switches to NavigationRail on expanded tablet viewport`() {
        composeTestRule.setContent {
            CalmTaskTheme(themeMode = ThemeMode.LIGHT) {
                CalmTaskApp(
                    themeMode = ThemeMode.LIGHT,
                    onSelectThemeMode = {},
                    taskRepository = FakeTaskRepository(),
                    taskListRepository = FakeTaskListRepository()
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("calm_navigation_rail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rail_nav_item_lists").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("screen_lists").assertIsDisplayed()
    }
}
