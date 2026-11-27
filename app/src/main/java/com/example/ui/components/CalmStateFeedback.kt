package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ThemeMode
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmElevation
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * CalmTask styled toast/snackbar host supporting action buttons (e.g., Undo).
 */
@Composable
fun CalmSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.xs)
            .testTag("calm_snackbar_host")
    ) { snackbarData ->
        Snackbar(
            modifier = if (colors.isDark) {
                Modifier.border(
                    width = CalmBorder.thin,
                    color = colors.border,
                    shape = RoundedCornerShape(CalmRadius.md)
                )
            } else {
                Modifier
            },
            shape = RoundedCornerShape(CalmRadius.md),
            containerColor = if (colors.isDark) colors.surfaceElevated else colors.textPrimary,
            contentColor = if (colors.isDark) colors.textPrimary else colors.surface,
            action = snackbarData.visuals.actionLabel?.let { actionLabel ->
                {
                    TextButton(
                        onClick = { snackbarData.performAction() },
                        modifier = Modifier.testTag("snackbar_action_button")
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (colors.isDark) colors.success else colors.accent
                        )
                    }
                }
            }
        ) {
            Text(
                text = snackbarData.visuals.message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Gentle loading state foundation.
 */
@Composable
fun CalmLoadingState(
    message: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(CalmSpacing.xl)
            .testTag("calm_loading_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            strokeWidth = 3.dp,
            color = colors.primary,
            trackColor = colors.surfaceSubtle
        )
        if (!message.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(CalmSpacing.md))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Intentional empty state foundation explaining what is empty and what the user can do next.
 */
@Composable
fun CalmEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = CalmTaskTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CalmSpacing.xl, vertical = CalmSpacing.xxl)
            .testTag("calm_empty_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(colors.accent.copy(alpha = if (colors.isDark) 0.7f else 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onAccent,
                modifier = Modifier.size(CalmIconSize.lg)
            )
        }

        Spacer(modifier = Modifier.height(CalmSpacing.lg))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(CalmSpacing.xs))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(modifier = Modifier.height(CalmSpacing.lg))
            CalmPrimaryButton(
                text = actionLabel,
                onClick = onActionClick,
                modifier = Modifier.testTag("empty_state_action_button")
            )
        }
    }
}

/**
 * Human-readable, actionable error state foundation (never exposes technical stack traces).
 */
@Composable
fun CalmErrorState(
    title: String,
    message: String,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.action_retry),
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    CalmCard(
        modifier = modifier.testTag("calm_error_state"),
        containerColor = colors.dangerContainer.copy(alpha = if (colors.isDark) 0.7f else 0.75f),
        borderColor = colors.danger.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(CalmIconSize.lg)
            )
            Spacer(modifier = Modifier.height(CalmSpacing.sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(CalmSpacing.xxs))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(CalmSpacing.md))
                CalmSecondaryButton(
                    text = retryLabel,
                    onClick = onRetry,
                    modifier = Modifier.testTag("error_state_retry_button")
                )
            }
        }
    }
}

/**
 * Inline calm success banner for completion milestones or confirmations.
 */
@Composable
fun CalmSuccessBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calm_success_banner"),
        shape = RoundedCornerShape(CalmRadius.sm),
        color = colors.success.copy(alpha = if (colors.isDark) 0.25f else 0.65f),
        border = BorderStroke(CalmBorder.thin, colors.success)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (colors.isDark) colors.success else colors.successForeground,
                modifier = Modifier.size(CalmIconSize.sm)
            )
            Spacer(modifier = Modifier.width(CalmSpacing.sm))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
            )
        }
    }
}

/**
 * Reusable Light / Dark / System segmented theme selector used in Settings and Phase 1 verification.
 */
@Composable
fun CalmThemeModeSelector(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors

    val options = listOf(
        Triple(ThemeMode.LIGHT, R.string.theme_light, Icons.Rounded.LightMode),
        Triple(ThemeMode.DARK, R.string.theme_dark, Icons.Rounded.DarkMode),
        Triple(ThemeMode.SYSTEM, R.string.theme_system, Icons.Rounded.BrightnessAuto)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_mode_selector"),
        shape = RoundedCornerShape(CalmRadius.md),
        color = colors.surfaceSubtle,
        border = BorderStroke(CalmBorder.thin, colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(CalmSpacing.xxs),
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xxs)
        ) {
            options.forEach { (mode, labelRes, icon) ->
                val isSelected = selectedMode == mode
                val label = stringResource(labelRes)
                val containerColor: Color = if (isSelected) colors.surfaceElevated else Color.Transparent
                val contentColor: Color = if (isSelected) colors.primary else colors.textSecondary

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = CalmDimensions.minTouchTarget)
                        .clip(RoundedCornerShape(CalmRadius.sm))
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelectMode(mode) }
                        )
                        .testTag("theme_option_${mode.storageKey.lowercase()}"),
                    shape = RoundedCornerShape(CalmRadius.sm),
                    color = containerColor,
                    contentColor = contentColor,
                    border = if (isSelected) BorderStroke(CalmBorder.thin, colors.primary) else null,
                    shadowElevation = if (isSelected && !colors.isDark) CalmElevation.subtle else CalmElevation.none
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = CalmSpacing.xxs, vertical = CalmSpacing.sm),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(CalmIconSize.xs),
                            tint = if (isSelected) colors.primary else colors.textSecondary
                        )
                        Spacer(modifier = Modifier.width(CalmSpacing.xxs))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
