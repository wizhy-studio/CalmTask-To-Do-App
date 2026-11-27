package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.util.CalmDateUtils
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmMotion
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Presentation model consumed by [CalmTaskRow], decoupled from Room entities so it works
 * consistently across Today, Upcoming, Lists, Completed, and previews.
 */
data class CalmTaskRowData(
    val id: String,
    val title: String,
    val description: String = "",
    val completed: Boolean = false,
    val dueLabel: String? = null,
    val isOverdue: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val listName: String? = null
)

/**
 * Canonical reusable Task Row used across all task lists in CalmTask.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalmTaskRow(
    task: CalmTaskRowData,
    onToggleComplete: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion

    val checkboxAccent = when {
        task.completed -> colors.success
        task.priority == Priority.HIGH -> colors.danger
        task.priority == Priority.MEDIUM -> colors.primary
        else -> colors.textMutedDecorative
    }

    val cardContainerColor by animateColorAsState(
        targetValue = if (task.completed) {
            colors.surface.copy(alpha = if (colors.isDark) 0.72f else 0.8f)
        } else {
            colors.surface
        },
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "taskRowContainer"
    )
    val cardBorderColor by animateColorAsState(
        targetValue = if (task.completed) colors.divider else colors.border,
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "taskRowBorder"
    )
    val titleColor by animateColorAsState(
        targetValue = if (task.completed) colors.textMuted else colors.textPrimary,
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "taskRowTitle"
    )

    CalmInteractiveCard(
        onClick = onClick,
        modifier = modifier.testTag("task_row_${task.id}"),
        cornerRadius = CalmRadius.md,
        containerColor = cardContainerColor,
        borderColor = cardBorderColor,
        contentPadding = PaddingValues(
            start = CalmSpacing.xs,
            end = CalmSpacing.md,
            top = CalmSpacing.sm,
            bottom = CalmSpacing.sm
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            CalmTaskCheckbox(
                checked = task.completed,
                onCheckedChange = onToggleComplete,
                accentBorderColor = checkboxAccent,
                modifier = Modifier.testTag("task_checkbox_${task.id}")
            )

            Spacer(modifier = Modifier.width(CalmSpacing.xxs))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = CalmSpacing.xs)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(CalmSpacing.xxs))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (task.completed) colors.textMuted else colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(CalmSpacing.xs))

                FlowRow(
                    modifier = Modifier.alpha(if (task.completed) 0.78f else 1f),
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.xxs)
                ) {
                    CalmPriorityBadge(priority = task.priority)

                    if (!task.dueLabel.isNullOrBlank()) {
                        CalmMetadataChip(
                            text = task.dueLabel,
                            icon = Icons.Rounded.Schedule,
                            containerColor = if (task.isOverdue && !task.completed) {
                                colors.dangerContainer
                            } else {
                                colors.surfaceSubtle
                            },
                            contentColor = if (task.isOverdue && !task.completed) {
                                colors.danger
                            } else {
                                colors.textSecondary
                            }
                        )
                    }

                    if (!task.listName.isNullOrBlank()) {
                        CalmMetadataChip(
                            text = task.listName,
                            icon = Icons.Rounded.Folder
                        )
                    }
                }
            }

            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(CalmSpacing.xs))
                trailingContent()
            }
        }
    }
}

/**
 * Reusable [Task]-bound row with standard overflow Edit / Delete menu shared across Today,
 * Upcoming, Lists, and Completed screens (avoids component duplication).
 */
@Composable
fun CalmTaskItemWithActions(
    task: Task,
    todayIso: String,
    listName: String?,
    onToggleComplete: (Boolean) -> Unit,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
    showDateInDueLabel: Boolean = true,
    onMoveList: (() -> Unit)? = null,
    onRestore: (() -> Unit)? = null
) {
    val colors = CalmTaskTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val isOverdue = !task.completed && CalmDateUtils.isOverdue(task.dueDate, todayIso)
    val dueLabel = if (showDateInDueLabel) {
        CalmDateUtils.formatDueLabel(
            dueDate = task.dueDate,
            dueTime = task.dueTime,
            todayIso = todayIso,
            includeTodayDateWord = isOverdue || task.dueDate != todayIso
        )
    } else {
        CalmDateUtils.formatTimeDisplay(task.dueTime)
    }

    val rowData = remember(task, dueLabel, isOverdue, listName) {
        CalmTaskRowData(
            id = task.id,
            title = task.title,
            description = task.description,
            completed = task.completed,
            dueLabel = dueLabel,
            isOverdue = isOverdue,
            priority = task.priority,
            listName = listName
        )
    }

    CalmTaskRow(
        task = rowData,
        onToggleComplete = onToggleComplete,
        onClick = onClick,
        modifier = modifier,
        trailingContent = {
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(CalmDimensions.minTouchTarget)
                        .testTag("task_more_button_${task.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_task_more_actions),
                        tint = colors.textMutedDecorative,
                        modifier = Modifier.size(CalmIconSize.sm)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = colors.surfaceElevated
                ) {
                    if (task.completed && onRestore != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.action_restore_task),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Restore,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(CalmIconSize.sm)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onRestore()
                            },
                            modifier = Modifier.testTag("task_menu_restore_${task.id}")
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.action_edit),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(CalmIconSize.sm)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                        modifier = Modifier.testTag("task_menu_edit_${task.id}")
                    )
                    if (onMoveList != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.action_move_to_list),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.DriveFileMove,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(CalmIconSize.sm)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onMoveList()
                            },
                            modifier = Modifier.testTag("task_menu_move_${task.id}")
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.action_delete),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.danger
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = colors.danger,
                                modifier = Modifier.size(CalmIconSize.sm)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRequestDelete()
                        },
                        modifier = Modifier.testTag("task_menu_delete_${task.id}")
                    )
                }
            }
        }
    )
}
