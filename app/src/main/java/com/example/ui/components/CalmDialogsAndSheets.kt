package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.ui.theme.CalmElevation
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Reusable CalmTask modal dialog foundation supporting standard and destructive confirmations.
 */
@Composable
fun CalmConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = stringResource(R.string.action_confirm),
    dismissLabel: String = stringResource(R.string.action_cancel),
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("calm_confirm_dialog"),
        shape = RoundedCornerShape(CalmRadius.xl),
        containerColor = colors.surfaceElevated,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        tonalElevation = CalmElevation.none,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            if (isDestructive) {
                CalmDestructiveButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    modifier = Modifier.testTag("dialog_confirm_button")
                )
            } else {
                CalmPrimaryButton(
                    text = confirmLabel,
                    onClick = onConfirm,
                    modifier = Modifier.testTag("dialog_confirm_button")
                )
            }
        },
        dismissButton = {
            CalmTextButton(
                text = dismissLabel,
                onClick = onDismiss,
                contentColor = colors.textSecondary,
                modifier = Modifier.testTag("dialog_dismiss_button")
            )
        }
    )
}

/**
 * Reusable CalmTask modal bottom sheet foundation with soft 28.dp top corners,
 * subtle drag handle, and explicit keyboard (IME) + navigation bar inset handling.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalmBottomSheet(
    onDismissRequest: () -> Unit,
    title: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CalmTaskTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier.testTag("calm_bottom_sheet"),
        shape = RoundedCornerShape(
            topStart = CalmRadius.sheetTop,
            topEnd = CalmRadius.sheetTop
        ),
        containerColor = colors.surfaceElevated,
        contentColor = colors.textPrimary,
        tonalElevation = CalmElevation.none,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = colors.border)
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    start = CalmSpacing.xl,
                    end = CalmSpacing.xl,
                    bottom = CalmSpacing.xl
                )
        ) {
            if (!title.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                Spacer(modifier = Modifier.height(CalmSpacing.md))
            }
            content()
        }
    }
}
