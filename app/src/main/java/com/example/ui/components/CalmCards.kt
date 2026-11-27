package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmElevation
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Standard CalmTask surface card using subtle border + gentle surface contrast.
 * In Dark Mode, favors crisp hairline borders and surface steps over heavy shadows.
 */
@Composable
fun CalmCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CalmRadius.md,
    containerColor: Color = CalmTaskTheme.colors.surface,
    borderColor: Color = CalmTaskTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(CalmSpacing.md),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CalmTaskTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = colors.textPrimary
        ),
        border = BorderStroke(CalmBorder.thin, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (colors.isDark) CalmElevation.none else CalmElevation.subtle
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Slightly elevated hero/summary card (e.g., Today progress card, Task Detail hero).
 */
@Composable
fun CalmElevatedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CalmRadius.lg,
    containerColor: Color = CalmTaskTheme.colors.surfaceElevated,
    contentPadding: PaddingValues = PaddingValues(CalmSpacing.lg),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CalmTaskTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = colors.textPrimary
        ),
        border = BorderStroke(CalmBorder.thin, colors.border),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (colors.isDark) CalmElevation.subtle else CalmElevation.card
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Clickable CalmTask card with built-in Material ripple feedback and refined disabled styling.
 */
@Composable
fun CalmInteractiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = CalmRadius.md,
    containerColor: Color = CalmTaskTheme.colors.surface,
    borderColor: Color = CalmTaskTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(CalmSpacing.md),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CalmTaskTheme.colors
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = colors.textPrimary,
            disabledContainerColor = colors.surfaceSubtle,
            disabledContentColor = colors.textMuted
        ),
        border = BorderStroke(CalmBorder.thin, if (enabled) borderColor else colors.divider),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (colors.isDark) CalmElevation.none else CalmElevation.subtle,
            pressedElevation = if (colors.isDark) CalmElevation.subtle else CalmElevation.card,
            disabledElevation = CalmElevation.none
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}
