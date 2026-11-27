package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Priority
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Interactive filter/selection chip meeting 48.dp touch target height and CalmTask token colors.
 */
@Composable
fun CalmFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val colors = CalmTaskTheme.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = CalmDimensions.minTouchTarget),
        shape = RoundedCornerShape(CalmRadius.pill),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = leadingIcon?.let { icon ->
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(CalmIconSize.xs)
                )
            }
        },
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = colors.border,
            selectedBorderColor = colors.primary,
            disabledBorderColor = colors.divider,
            disabledSelectedBorderColor = colors.divider,
            borderWidth = CalmBorder.thin,
            selectedBorderWidth = CalmBorder.focused
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colors.surface,
            labelColor = colors.textSecondary,
            iconColor = colors.textSecondary,
            selectedContainerColor = colors.accent.copy(alpha = if (colors.isDark) 1f else 0.55f),
            selectedLabelColor = colors.onAccent,
            selectedLeadingIconColor = colors.onAccent,
            disabledContainerColor = colors.surfaceSubtle,
            disabledLabelColor = colors.textMuted,
            disabledLeadingIconColor = colors.textMuted,
            disabledSelectedContainerColor = colors.surfaceSubtle
        )
    )
}

/**
 * Accessible priority indicator pairing icon + text label + semantic tint (never color-only).
 */
@Composable
fun CalmPriorityBadge(
    priority: Priority,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val (labelRes, icon, containerColor, contentColor) = when (priority) {
        Priority.HIGH -> PriorityVisual(
            labelRes = R.string.priority_high,
            icon = Icons.Rounded.Flag,
            container = colors.dangerContainer,
            content = colors.danger
        )
        Priority.MEDIUM -> PriorityVisual(
            labelRes = R.string.priority_medium,
            icon = Icons.Rounded.Remove,
            container = colors.highlight.copy(alpha = if (colors.isDark) 0.25f else 0.5f),
            content = if (colors.isDark) colors.highlight else colors.highlightForeground
        )
        Priority.LOW -> PriorityVisual(
            labelRes = R.string.priority_low,
            icon = Icons.Rounded.ArrowDownward,
            container = colors.surfaceSubtle,
            content = colors.textSecondary
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(CalmRadius.xs),
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CalmSpacing.xs, vertical = CalmSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xxs)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact read-only metadata pill (due date/time, list name, tag).
 */
@Composable
fun CalmMetadataChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = CalmTaskTheme.colors.surfaceSubtle,
    contentColor: Color = CalmTaskTheme.colors.textSecondary
) {
    val colors = CalmTaskTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(CalmRadius.xs),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(
            CalmBorder.thin,
            if (colors.isDark) colors.border else colors.divider
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CalmSpacing.xs, vertical = CalmSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xxs)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class PriorityVisual(
    val labelRes: Int,
    val icon: ImageVector,
    val container: Color,
    val content: Color
)
