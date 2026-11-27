package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmMotion
import com.example.ui.theme.CalmTaskTheme

/**
 * CalmTask custom circular task checkbox.
 * Provides a full 48.dp x 48.dp accessible touch target around a 24.dp circular visual control,
 * with gentle mint fill and spring checkmark animation (respecting reduced motion).
 */
@Composable
fun CalmTaskCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentBorderColor: Color = CalmTaskTheme.colors.primary,
    contentDescriptionText: String? = null
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion

    val fillColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> colors.surfaceSubtle
            checked -> colors.success
            else -> Color.Transparent
        },
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "checkbox_fill"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.divider
            checked -> colors.success
            else -> accentBorderColor.copy(alpha = if (colors.isDark) 0.9f else 0.78f)
        },
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "checkbox_border"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
        },
        label = "checkbox_scale"
    )

    val defaultCd = stringResource(
        if (checked) R.string.cd_task_reopen else R.string.cd_task_complete
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(CalmDimensions.minTouchTarget)
            .clip(CircleShape)
            .semantics {
                contentDescription = contentDescriptionText ?: defaultCd
            }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp),
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(CalmDimensions.checkboxVisualSize)
                .clip(CircleShape)
                .background(fillColor)
                .border(
                    width = 1.75.dp,
                    color = borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checkScale > 0.05f) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = if (enabled) colors.successForeground else colors.textMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .scale(checkScale)
                )
            }
        }
    }
}
