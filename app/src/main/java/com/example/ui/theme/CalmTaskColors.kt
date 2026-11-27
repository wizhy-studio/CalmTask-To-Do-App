package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic color tokens for CalmTask.
 * Ensures both Light and Dark themes are intentionally crafted with strong surface hierarchy
 * and WCAG AA readability.
 */
@Immutable
data class CalmTaskColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textMutedDecorative: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val onAccent: Color,
    val success: Color,
    val successForeground: Color,
    val highlight: Color,
    val highlightForeground: Color,
    val warning: Color,
    val danger: Color,
    val dangerContainer: Color,
    val border: Color,
    val divider: Color,
    val isDark: Boolean
)

val LightCalmTaskColors = CalmTaskColors(
    background = CalmPalette.LightBackground,
    surface = CalmPalette.LightSurface,
    surfaceElevated = CalmPalette.LightSurfaceElevated,
    surfaceSubtle = CalmPalette.LightSurfaceSubtle,
    textPrimary = CalmPalette.LightTextPrimary,
    textSecondary = CalmPalette.LightTextSecondary,
    textMuted = CalmPalette.LightTextMuted,
    textMutedDecorative = CalmPalette.LightTextMutedDecorative,
    primary = CalmPalette.LightPrimary,
    onPrimary = CalmPalette.LightOnPrimary,
    accent = CalmPalette.LightAccent,
    onAccent = CalmPalette.LightOnAccent,
    success = CalmPalette.LightSuccess,
    successForeground = CalmPalette.LightSuccessForeground,
    highlight = CalmPalette.LightHighlight,
    highlightForeground = CalmPalette.LightHighlightForeground,
    warning = CalmPalette.LightWarning,
    danger = CalmPalette.LightDanger,
    dangerContainer = CalmPalette.LightDangerContainer,
    border = CalmPalette.LightBorder,
    divider = CalmPalette.LightDivider,
    isDark = false
)

val DarkCalmTaskColors = CalmTaskColors(
    background = CalmPalette.DarkBackground,
    surface = CalmPalette.DarkSurface,
    surfaceElevated = CalmPalette.DarkSurfaceElevated,
    surfaceSubtle = CalmPalette.DarkSurfaceSubtle,
    textPrimary = CalmPalette.DarkTextPrimary,
    textSecondary = CalmPalette.DarkTextSecondary,
    textMuted = CalmPalette.DarkTextMuted,
    textMutedDecorative = CalmPalette.DarkTextMutedDecorative,
    primary = CalmPalette.DarkPrimary,
    onPrimary = CalmPalette.DarkOnPrimary,
    accent = CalmPalette.DarkAccent,
    onAccent = CalmPalette.DarkOnAccent,
    success = CalmPalette.DarkSuccess,
    successForeground = CalmPalette.DarkSuccessForeground,
    highlight = CalmPalette.DarkHighlight,
    highlightForeground = CalmPalette.DarkHighlightForeground,
    warning = CalmPalette.DarkWarning,
    danger = CalmPalette.DarkDanger,
    dangerContainer = CalmPalette.DarkDangerContainer,
    border = CalmPalette.DarkBorder,
    divider = CalmPalette.DarkDivider,
    isDark = true
)

val LocalCalmTaskColors = staticCompositionLocalOf { LightCalmTaskColors }
