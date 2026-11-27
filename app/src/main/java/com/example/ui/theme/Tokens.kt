package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * 8.dp-aligned spacing scale for consistent hierarchy and breathing room.
 */
object CalmSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

/**
 * Differentiated corner-radius scale for refined, calm geometry.
 */
object CalmRadius {
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val sheetTop = 28.dp
    val pill = 999.dp
}

/**
 * Subtle hairline border thicknesses.
 */
object CalmBorder {
    val thin = 1.dp
    val focused = 1.5.dp
}

/**
 * Restrained elevation values favoring surface contrast & borders over heavy shadows.
 */
object CalmElevation {
    val none = 0.dp
    val subtle = 1.dp
    val card = 2.dp
    val floating = 4.dp
    val overlay = 6.dp
}

/**
 * Consistent iconography sizing tokens.
 */
object CalmIconSize {
    val xs = 16.dp
    val sm = 20.dp
    val md = 24.dp
    val lg = 32.dp
    val hero = 56.dp
}

/**
 * Accessibility touch target & adaptive width thresholds.
 */
object CalmDimensions {
    val minTouchTarget = 48.dp
    val buttonHeight = 50.dp
    val compactBreakpoint = 600.dp
    val maxReadingWidth = 720.dp
    val checkboxVisualSize = 24.dp
}

/**
 * Subtle, fast motion durations (in ms). Collapsed to 0 when reduced motion is enabled.
 */
object CalmMotion {
    const val FastMs = 150
    const val StandardMs = 220
    const val GentleMs = 280
}

val CalmShapes = Shapes(
    extraSmall = RoundedCornerShape(CalmRadius.xs),
    small = RoundedCornerShape(CalmRadius.sm),
    medium = RoundedCornerShape(CalmRadius.md),
    large = RoundedCornerShape(CalmRadius.lg),
    extraLarge = RoundedCornerShape(CalmRadius.xl)
)

/**
 * True when Android system animations are disabled (reduced motion accessibility setting).
 */
val LocalCalmReducedMotion = staticCompositionLocalOf { false }
