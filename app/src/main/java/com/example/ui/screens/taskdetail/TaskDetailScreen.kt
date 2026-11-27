package com.example.ui.screens.taskdetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.util.CalmDateUtils
import com.example.ui.components.CalmCard
import com.example.ui.components.CalmConfirmDialog
import com.example.ui.components.CalmDestructiveButton
import com.example.ui.components.CalmElevatedCard
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmErrorState
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.CalmPrimaryButton
import com.example.ui.components.CalmPriorityBadge
import com.example.ui.components.CalmTaskCheckbox
import com.example.ui.components.CalmTonalButton
import com.example.ui.components.CalmTopBar
import com.example.ui.screens.taskeditor.TaskEditorSheet
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmListStyle
import com.example.ui.theme.CalmMotion
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Polished CalmTask Task Detail screen presenting full task content (title, description,
 * completion status, due date, due time, priority, list, created & updated dates) along with
 * accessible Edit, Complete/Reopen, and Delete actions.
 */
@Composable
fun TaskDetailScreen(
    viewModel: TaskDetailViewModel,
    onNavigateBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    onTaskDeleted: (Task) -> Unit,
    modifier: Modifier = Modifier,
    confirmBeforeDelete: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showEditSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TaskDetailUiEffect.TaskUpdated ->
                    onShowMessage(context.getString(R.string.feedback_task_updated))
                TaskDetailUiEffect.TaskCompleted ->
                    onShowMessage(context.getString(R.string.feedback_task_completed))
                TaskDetailUiEffect.TaskReopened ->
                    onShowMessage(context.getString(R.string.feedback_task_reopened))
                is TaskDetailUiEffect.TaskDeleted -> {
                    onTaskDeleted(effect.deletedTask)
                    onNavigateBack()
                }
                TaskDetailUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_task_detail")
    ) {
        val readyState = uiState as? TaskDetailUiState.Ready

        CalmTopBar(
            title = stringResource(R.string.task_detail_title),
            onNavigateBack = onNavigateBack,
            actions = {
                if (readyState != null) {
                    IconButton(
                        onClick = { showEditSheet = true },
                        modifier = Modifier
                            .size(CalmDimensions.minTouchTarget)
                            .testTag("task_detail_top_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = CalmTaskTheme.colors.textSecondary,
                            modifier = Modifier.size(CalmIconSize.sm)
                        )
                    }
                }
            }
        )

        when (val state = uiState) {
            TaskDetailUiState.Loading -> {
                CalmLoadingState(
                    message = stringResource(R.string.shell_loading_label),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("task_detail_loading_state")
                )
            }

            TaskDetailUiState.NotFound -> {
                CalmEmptyState(
                    icon = Icons.Rounded.TaskAlt,
                    title = stringResource(R.string.task_detail_not_found_title),
                    description = stringResource(R.string.task_detail_not_found_desc),
                    actionLabel = stringResource(R.string.action_go_back),
                    onActionClick = onNavigateBack,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("task_detail_not_found_state")
                )
            }

            is TaskDetailUiState.Error -> {
                CalmErrorState(
                    title = stringResource(R.string.task_detail_error_title),
                    message = stringResource(R.string.task_detail_error_desc),
                    onRetry = viewModel::retry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CalmSpacing.lg)
                        .testTag("task_detail_error_state")
                )
            }

            is TaskDetailUiState.Ready -> {
                TaskDetailContent(
                    state = state,
                    onToggleComplete = viewModel::toggleCompletion,
                    onEdit = { showEditSheet = true },
                    onRequestDelete = {
                        if (confirmBeforeDelete) {
                            showDeleteConfirm = true
                        } else {
                            viewModel.deleteTask()
                        }
                    }
                )
            }
        }
    }

    val readyState = uiState as? TaskDetailUiState.Ready
    if (showEditSheet && readyState != null) {
        TaskEditorSheet(
            editingTask = readyState.task,
            availableLists = readyState.allLists,
            defaultDueDateIso = readyState.task.dueDate,
            todayIso = readyState.todayIso,
            onSave = { result ->
                viewModel.saveEdit(result)
                showEditSheet = false
            },
            onDismiss = { showEditSheet = false }
        )
    }

    if (showDeleteConfirm && readyState != null) {
        CalmConfirmDialog(
            title = stringResource(R.string.delete_task_title),
            message = stringResource(R.string.delete_task_message, readyState.task.title),
            confirmLabel = stringResource(R.string.action_delete),
            dismissLabel = stringResource(R.string.action_cancel),
            isDestructive = true,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deleteTask()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun TaskDetailContent(
    state: TaskDetailUiState.Ready,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val task = state.task

    val checkboxAccent = when {
        task.completed -> colors.success
        task.priority == Priority.HIGH -> colors.danger
        task.priority == Priority.MEDIUM -> colors.primary
        else -> colors.textMutedDecorative
    }

    val statusBg by animateColorAsState(
        targetValue = when {
            task.completed -> colors.success.copy(alpha = if (colors.isDark) 0.25f else 0.65f)
            state.isOverdue -> colors.dangerContainer
            else -> colors.accent.copy(alpha = if (colors.isDark) 0.85f else 0.45f)
        },
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.StandardMs),
        label = "detailStatusBg"
    )
    val statusContentColor = when {
        task.completed -> if (colors.isDark) colors.success else colors.successForeground
        state.isOverdue -> colors.danger
        else -> colors.onAccent
    }
    val statusText = when {
        task.completed -> stringResource(R.string.task_detail_status_completed)
        state.isOverdue -> stringResource(R.string.task_detail_status_overdue)
        else -> stringResource(R.string.task_detail_status_active)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(
                start = CalmSpacing.lg,
                end = CalmSpacing.lg,
                top = CalmSpacing.xs,
                bottom = 88.dp
            )
            .testTag("task_detail_scroll_container"),
        verticalArrangement = Arrangement.spacedBy(CalmSpacing.md)
    ) {
        // 1. Hero Card: Status Pill, Checkbox, Full Title, Full Description
        CalmElevatedCard(
            modifier = Modifier.testTag("task_detail_hero_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(CalmRadius.pill),
                    color = statusBg,
                    modifier = Modifier.testTag("task_detail_status_pill")
                ) {
                    AnimatedContent(
                        targetState = statusText,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                fadeIn(tween(CalmMotion.FastMs)) togetherWith fadeOut(tween(CalmMotion.FastMs))
                            }
                        },
                        label = "statusPillText"
                    ) { label ->
                        Row(
                            modifier = Modifier.padding(
                                horizontal = CalmSpacing.sm,
                                vertical = CalmSpacing.xxs
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xxs)
                        ) {
                            Icon(
                                imageVector = if (task.completed) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = statusContentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = statusContentColor
                            )
                        }
                    }
                }

                CalmTaskCheckbox(
                    checked = task.completed,
                    onCheckedChange = { onToggleComplete() },
                    accentBorderColor = checkboxAccent,
                    modifier = Modifier.testTag("task_detail_checkbox")
                )
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xs))

            Text(
                text = task.title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (task.completed) colors.textMuted else colors.textPrimary,
                modifier = Modifier.testTag("task_detail_title_text")
            )

            Spacer(modifier = Modifier.height(CalmSpacing.sm))

            if (task.description.isNotBlank()) {
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.completed) colors.textMuted else colors.textSecondary,
                    modifier = Modifier.testTag("task_detail_description_text")
                )
            } else {
                Text(
                    text = stringResource(R.string.task_detail_no_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                    modifier = Modifier.testTag("task_detail_empty_description")
                )
            }
        }

        // 2. Structured Details Card
        CalmCard(
            modifier = Modifier.testTag("task_detail_metadata_card")
        ) {
            Text(
                text = stringResource(R.string.task_detail_section_details),
                style = MaterialTheme.typography.titleSmall,
                color = colors.textSecondary,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(modifier = Modifier.height(CalmSpacing.sm))

            // Completion status
            DetailMetadataRow(
                icon = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                iconContainer = statusBg,
                iconTint = statusContentColor,
                label = stringResource(R.string.task_detail_label_status),
                value = statusText,
                valueColor = if (state.isOverdue) colors.danger else colors.textPrimary,
                modifier = Modifier.testTag("task_detail_row_status")
            )

            DetailDivider()

            // Due Date
            val dueDateDisplay = task.dueDate?.let {
                CalmDateUtils.formatDetailDate(it, state.todayIso)
            } ?: stringResource(R.string.task_detail_empty_due_date)
            DetailMetadataRow(
                icon = Icons.Rounded.CalendarToday,
                iconContainer = if (state.isOverdue) colors.dangerContainer else colors.surfaceSubtle,
                iconTint = if (state.isOverdue) colors.danger else colors.textSecondary,
                label = stringResource(R.string.task_detail_label_due_date),
                value = dueDateDisplay,
                valueColor = when {
                    state.isOverdue -> colors.danger
                    task.dueDate == null -> colors.textMuted
                    else -> colors.textPrimary
                },
                modifier = Modifier.testTag("task_detail_row_due_date")
            )

            DetailDivider()

            // Due Time
            val dueTimeDisplay = CalmDateUtils.formatTimeDisplay(task.dueTime)
                ?: stringResource(R.string.task_detail_empty_due_time)
            DetailMetadataRow(
                icon = Icons.Rounded.Schedule,
                iconContainer = colors.surfaceSubtle,
                iconTint = colors.textSecondary,
                label = stringResource(R.string.task_detail_label_due_time),
                value = dueTimeDisplay,
                valueColor = if (task.dueTime == null) colors.textMuted else colors.textPrimary,
                modifier = Modifier.testTag("task_detail_row_due_time")
            )

            DetailDivider()

            // Priority
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = CalmSpacing.xs)
                    .testTag("task_detail_row_priority"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailIconBadge(
                    icon = Icons.Rounded.Flag,
                    containerColor = colors.surfaceSubtle,
                    tint = colors.textSecondary
                )
                Spacer(modifier = Modifier.width(CalmSpacing.sm))
                Text(
                    text = stringResource(R.string.task_detail_label_priority),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                CalmPriorityBadge(priority = task.priority)
            }

            DetailDivider()

            // List
            val listIcon = state.list?.let { CalmListStyle.resolveIcon(it.iconKey) } ?: Icons.Rounded.Inbox
            val listAccent = state.list?.let { CalmListStyle.resolveAccentContainer(it.accentKey) }
                ?: colors.surfaceSubtle
            val listLabel = state.list?.name ?: stringResource(R.string.list_unassigned_name)
            DetailMetadataRow(
                icon = listIcon,
                iconContainer = listAccent,
                iconTint = colors.textPrimary,
                label = stringResource(R.string.task_detail_label_list),
                value = listLabel,
                valueColor = if (state.list == null) colors.textMuted else colors.textPrimary,
                modifier = Modifier.testTag("task_detail_row_list")
            )
        }

        // 3. Primary Action Bar (Complete/Reopen, Edit, Delete)
        CalmPrimaryButton(
            text = stringResource(
                if (task.completed) R.string.task_detail_action_reopen else R.string.task_detail_action_complete
            ),
            leadingIcon = if (task.completed) Icons.Rounded.Restore else Icons.Rounded.CheckCircle,
            onClick = onToggleComplete,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("task_detail_toggle_complete_button")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
        ) {
            CalmTonalButton(
                text = stringResource(R.string.action_edit),
                leadingIcon = Icons.Rounded.Edit,
                onClick = onEdit,
                modifier = Modifier
                    .weight(1f)
                    .testTag("task_detail_edit_button")
            )
            CalmDestructiveButton(
                text = stringResource(R.string.action_delete),
                leadingIcon = Icons.Rounded.DeleteOutline,
                onClick = onRequestDelete,
                modifier = Modifier
                    .weight(1f)
                    .testTag("task_detail_delete_button")
            )
        }

        // 4. Activity & Timestamps Card (Created, Updated, Completed)
        CalmCard(
            modifier = Modifier.testTag("task_detail_activity_card")
        ) {
            Text(
                text = stringResource(R.string.task_detail_section_activity),
                style = MaterialTheme.typography.titleSmall,
                color = colors.textSecondary,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(modifier = Modifier.height(CalmSpacing.sm))

            DetailMetadataRow(
                icon = Icons.Rounded.History,
                iconContainer = colors.surfaceSubtle,
                iconTint = colors.textSecondary,
                label = stringResource(R.string.task_detail_label_created),
                value = CalmDateUtils.formatTimestamp(task.createdAt),
                valueColor = colors.textPrimary,
                modifier = Modifier.testTag("task_detail_row_created")
            )

            DetailDivider()

            DetailMetadataRow(
                icon = Icons.Rounded.Update,
                iconContainer = colors.surfaceSubtle,
                iconTint = colors.textSecondary,
                label = stringResource(R.string.task_detail_label_updated),
                value = CalmDateUtils.formatTimestamp(task.updatedAt),
                valueColor = colors.textPrimary,
                modifier = Modifier.testTag("task_detail_row_updated")
            )

            if (task.completed && task.completedAt != null) {
                DetailDivider()
                DetailMetadataRow(
                    icon = Icons.Rounded.TaskAlt,
                    iconContainer = colors.success.copy(alpha = if (colors.isDark) 0.25f else 0.55f),
                    iconTint = if (colors.isDark) colors.success else colors.successForeground,
                    label = stringResource(R.string.task_detail_label_completed_on),
                    value = CalmDateUtils.formatTimestamp(task.completedAt),
                    valueColor = colors.textPrimary,
                    modifier = Modifier.testTag("task_detail_row_completed_on")
                )
            }
        }
    }
}

@Composable
private fun DetailMetadataRow(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = CalmSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DetailIconBadge(
            icon = icon,
            containerColor = iconContainer,
            tint = iconTint
        )
        Spacer(modifier = Modifier.width(CalmSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = valueColor
            )
        }
    }
}

@Composable
private fun DetailIconBadge(
    icon: ImageVector,
    containerColor: Color,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(CalmRadius.sm))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(CalmIconSize.sm)
        )
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = CalmSpacing.xxs),
        thickness = CalmBorder.thin,
        color = CalmTaskTheme.colors.divider
    )
}
