package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Raw CalmTask color palette constants.
 * UI components must consume semantic tokens via [CalmTaskTheme.colors] or [MaterialTheme.colorScheme]
 * rather than referencing these raw palette constants directly.
 */
object CalmPalette {
    // Light Mode — Soft Lavender Pastel
    val LightBackground = Color(0xFFF0EEF6)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceElevated = Color(0xFFFAF9FD)
    val LightSurfaceSubtle = Color(0xFFE6E2F0)
    val LightTextPrimary = Color(0xFF342F40)
    val LightTextSecondary = Color(0xFF5B567A)
    val LightTextMuted = Color(0xFF666180)
    val LightTextMutedDecorative = Color(0xFF9898AD)
    val LightPrimary = Color(0xFF655F88)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightAccent = Color(0xFFB4B1CB)
    val LightOnAccent = Color(0xFF342F40)
    val LightSuccess = Color(0xFFBBE3E3)
    val LightSuccessForeground = Color(0xFF235959)
    val LightHighlight = Color(0xFFE3BBBD)
    val LightHighlightForeground = Color(0xFF693539)
    val LightWarning = Color(0xFF934F49)
    val LightDanger = Color(0xFF934F49)
    val LightDangerContainer = Color(0xFFF5E6E5)
    val LightBorder = Color(0xFFE2DFEC)
    val LightDivider = Color(0xFFEAE7F2)

    // Dark Mode — Intentional Deep Twilight Lavender
    val DarkBackground = Color(0xFF181722)
    val DarkSurface = Color(0xFF242230)
    val DarkSurfaceElevated = Color(0xFF2C2939)
    val DarkSurfaceSubtle = Color(0xFF322F42)
    val DarkTextPrimary = Color(0xFFF2F0F6)
    val DarkTextSecondary = Color(0xFFB9B5C9)
    val DarkTextMuted = Color(0xFFA49FB8)
    val DarkTextMutedDecorative = Color(0xFF89849B)
    val DarkPrimary = Color(0xFF9F9BBC)
    val DarkOnPrimary = Color(0xFF181722)
    val DarkAccent = Color(0xFF3D3952)
    val DarkOnAccent = Color(0xFFF2F0F6)
    val DarkSuccess = Color(0xFF7FB9B9)
    val DarkSuccessForeground = Color(0xFF132929)
    val DarkHighlight = Color(0xFFD8A5AA)
    val DarkHighlightForeground = Color(0xFF271517)
    val DarkWarning = Color(0xFFC18A83)
    val DarkDanger = Color(0xFFD4958E)
    val DarkDangerContainer = Color(0xFF3A2628)
    val DarkBorder = Color(0xFF353245)
    val DarkDivider = Color(0xFF2E2B3D)

    // Curated List Accent Pairs (Light container / Dark container)
    val ListLavenderLight = Color(0xFFDDD9EE)
    val ListLavenderDark = Color(0xFF3C3854)
    val ListMintLight = Color(0xFFCDECEC)
    val ListMintDark = Color(0xFF264042)
    val ListBlushLight = Color(0xFFF0D5D7)
    val ListBlushDark = Color(0xFF472F34)
    val ListSkyLight = Color(0xFFD5E3F2)
    val ListSkyDark = Color(0xFF28394A)
    val ListPeachLight = Color(0xFFF2DFD3)
    val ListPeachDark = Color(0xFF47362D)
    val ListSageLight = Color(0xFFD8E8DC)
    val ListSageDark = Color(0xFF2B3F31)
}
