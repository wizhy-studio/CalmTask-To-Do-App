package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmElevation
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

@Composable
fun CalmPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    val colors = CalmTaskTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.defaultMinSize(
            minWidth = CalmDimensions.minTouchTarget,
            minHeight = CalmDimensions.buttonHeight
        ),
        shape = RoundedCornerShape(CalmRadius.md),
        contentPadding = PaddingValues(horizontal = CalmSpacing.lg, vertical = CalmSpacing.sm),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceSubtle,
            disabledContentColor = colors.textMuted
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = CalmElevation.none,
            pressedElevation = CalmElevation.subtle
        )
    ) {
        CalmButtonContent(
            text = text,
            loading = loading,
            leadingIcon = leadingIcon,
            indicatorColor = colors.onPrimary
        )
    }
}

@Composable
fun CalmSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val colors = CalmTaskTheme.colors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(
            minWidth = CalmDimensions.minTouchTarget,
            minHeight = CalmDimensions.buttonHeight
        ),
        shape = RoundedCornerShape(CalmRadius.md),
        border = BorderStroke(
            width = CalmBorder.thin,
            color = if (enabled) colors.border else colors.divider
        ),
        contentPadding = PaddingValues(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
            disabledContainerColor = colors.surfaceSubtle.copy(alpha = 0.5f),
            disabledContentColor = colors.textMuted
        )
    ) {
        CalmButtonContent(
            text = text,
            loading = false,
            leadingIcon = leadingIcon,
            indicatorColor = colors.textPrimary
        )
    }
}

@Composable
fun CalmTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val colors = CalmTaskTheme.colors
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(
            minWidth = CalmDimensions.minTouchTarget,
            minHeight = CalmDimensions.buttonHeight
        ),
        shape = RoundedCornerShape(CalmRadius.md),
        contentPadding = PaddingValues(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = colors.accent.copy(alpha = if (colors.isDark) 1f else 0.45f),
            contentColor = colors.onAccent,
            disabledContainerColor = colors.surfaceSubtle,
            disabledContentColor = colors.textMuted
        )
    ) {
        CalmButtonContent(
            text = text,
            loading = false,
            leadingIcon = leadingIcon,
            indicatorColor = colors.onAccent
        )
    }
}

@Composable
fun CalmTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = CalmTaskTheme.colors.primary
) {
    val colors = CalmTaskTheme.colors
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(
            minWidth = CalmDimensions.minTouchTarget,
            minHeight = CalmDimensions.minTouchTarget
        ),
        shape = RoundedCornerShape(CalmRadius.sm),
        colors = ButtonDefaults.textButtonColors(
            contentColor = contentColor,
            disabledContentColor = colors.textMuted
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CalmDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val colors = CalmTaskTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(
            minWidth = CalmDimensions.minTouchTarget,
            minHeight = CalmDimensions.buttonHeight
        ),
        shape = RoundedCornerShape(CalmRadius.md),
        contentPadding = PaddingValues(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.dangerContainer,
            contentColor = colors.danger,
            disabledContainerColor = colors.surfaceSubtle,
            disabledContentColor = colors.textMuted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = CalmElevation.none)
    ) {
        CalmButtonContent(
            text = text,
            loading = false,
            leadingIcon = leadingIcon,
            indicatorColor = colors.danger
        )
    }
}

@Composable
fun CalmFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.size(56.dp),
        shape = RoundedCornerShape(CalmRadius.md),
        containerColor = colors.primary,
        contentColor = colors.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = CalmElevation.floating,
            pressedElevation = CalmElevation.overlay
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(CalmIconSize.md)
        )
    }
}

@Composable
private fun CalmButtonContent(
    text: String,
    loading: Boolean,
    leadingIcon: ImageVector?,
    indicatorColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = indicatorColor
            )
            Spacer(modifier = Modifier.width(CalmSpacing.xs))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(CalmIconSize.sm)
            )
            Spacer(modifier = Modifier.width(CalmSpacing.xs))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
