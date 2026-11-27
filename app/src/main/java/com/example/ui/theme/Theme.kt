package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.domain.model.ThemeMode

private val CalmLightMaterialColorScheme = lightColorScheme(
    primary = LightCalmTaskColors.primary,
    onPrimary = LightCalmTaskColors.onPrimary,
    primaryContainer = LightCalmTaskColors.accent,
    onPrimaryContainer = LightCalmTaskColors.onAccent,
    secondary = LightCalmTaskColors.success,
    onSecondary = LightCalmTaskColors.successForeground,
    secondaryContainer = LightCalmTaskColors.surfaceSubtle,
    onSecondaryContainer = LightCalmTaskColors.textPrimary,
    tertiary = LightCalmTaskColors.highlight,
    onTertiary = LightCalmTaskColors.highlightForeground,
    background = LightCalmTaskColors.background,
    onBackground = LightCalmTaskColors.textPrimary,
    surface = LightCalmTaskColors.surface,
    onSurface = LightCalmTaskColors.textPrimary,
    surfaceVariant = LightCalmTaskColors.surfaceSubtle,
    onSurfaceVariant = LightCalmTaskColors.textSecondary,
    surfaceContainerLowest = LightCalmTaskColors.surface,
    surfaceContainerLow = LightCalmTaskColors.surfaceElevated,
    surfaceContainer = LightCalmTaskColors.surface,
    surfaceContainerHigh = LightCalmTaskColors.surfaceElevated,
    surfaceContainerHighest = LightCalmTaskColors.surfaceSubtle,
    outline = LightCalmTaskColors.border,
    outlineVariant = LightCalmTaskColors.divider,
    error = LightCalmTaskColors.danger,
    onError = LightCalmTaskColors.onPrimary,
    errorContainer = LightCalmTaskColors.dangerContainer,
    onErrorContainer = LightCalmTaskColors.danger
)

private val CalmDarkMaterialColorScheme = darkColorScheme(
    primary = DarkCalmTaskColors.primary,
    onPrimary = DarkCalmTaskColors.onPrimary,
    primaryContainer = DarkCalmTaskColors.accent,
    onPrimaryContainer = DarkCalmTaskColors.onAccent,
    secondary = DarkCalmTaskColors.success,
    onSecondary = DarkCalmTaskColors.successForeground,
    secondaryContainer = DarkCalmTaskColors.surfaceSubtle,
    onSecondaryContainer = DarkCalmTaskColors.textPrimary,
    tertiary = DarkCalmTaskColors.highlight,
    onTertiary = DarkCalmTaskColors.highlightForeground,
    background = DarkCalmTaskColors.background,
    onBackground = DarkCalmTaskColors.textPrimary,
    surface = DarkCalmTaskColors.surface,
    onSurface = DarkCalmTaskColors.textPrimary,
    surfaceVariant = DarkCalmTaskColors.surfaceSubtle,
    onSurfaceVariant = DarkCalmTaskColors.textSecondary,
    surfaceContainerLowest = DarkCalmTaskColors.background,
    surfaceContainerLow = DarkCalmTaskColors.surface,
    surfaceContainer = DarkCalmTaskColors.surface,
    surfaceContainerHigh = DarkCalmTaskColors.surfaceElevated,
    surfaceContainerHighest = DarkCalmTaskColors.surfaceSubtle,
    outline = DarkCalmTaskColors.border,
    outlineVariant = DarkCalmTaskColors.divider,
    error = DarkCalmTaskColors.danger,
    onError = DarkCalmTaskColors.onPrimary,
    errorContainer = DarkCalmTaskColors.dangerContainer,
    onErrorContainer = DarkCalmTaskColors.danger
)

/**
 * Resolves [ThemeMode] into a concrete dark/light boolean.
 */
@Composable
fun resolveDarkTheme(themeMode: ThemeMode): Boolean = when (themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

/**
 * CalmTask root theme wrapping Material 3 with centralized semantic [CalmTaskColors],
 * bundled typography, shapes, reduced-motion awareness, and system bar icon polarity sync.
 */
@Composable
fun CalmTaskTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = resolveDarkTheme(themeMode)
    val calmColors = if (isDark) DarkCalmTaskColors else LightCalmTaskColors
    val materialScheme = if (isDark) CalmDarkMaterialColorScheme else CalmLightMaterialColorScheme

    val context = LocalContext.current
    val view = LocalView.current
    val isReducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    if (!view.isInEditMode) {
        SideEffect {
            val activity = context.findActivity()
            if (activity != null) {
                val controller = WindowCompat.getInsetsController(activity.window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalCalmTaskColors provides calmColors,
        LocalCalmReducedMotion provides isReducedMotion
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = CalmTaskTypography,
            shapes = CalmShapes,
            content = content
        )
    }
}

/**
 * Convenience accessor for CalmTask semantic design tokens inside any Composable.
 */
object CalmTaskTheme {
    val colors: CalmTaskColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCalmTaskColors.current

    val isReducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalCalmReducedMotion.current
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
