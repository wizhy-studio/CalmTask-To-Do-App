package com.example.ui.screens.today

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.Task
import com.example.domain.util.GreetingPeriod
import com.example.ui.components.CalmConfirmDialog
import com.example.ui.components.CalmElevatedCard
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmErrorState
import com.example.ui.components.CalmFab
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.CalmSuccessBanner
import com.example.ui.components.CalmTaskItemWithActions
import com.example.ui.components.CalmTopBar
import com.example.ui.screens.taskeditor.TaskEditorSheet
import com.example.ui.theme.CalmMotion
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Primary Today screen featuring time-aware greeting, current date, today's task count & progress,
 * active and completed tasks, intentional empty state, Create/Edit task sheet, delete confirmation,
 * and Undo feedback.
 */
@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenTaskDetail: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoMessage: (message: String, actionLabel: String, onUndo: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    defaultListId: String? = null,
    confirmBeforeDelete: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var taskPendingDelete by remember { mutableStateOf<Task?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TodayUiEffect.TaskCreated ->
                    onShowMessage(context.getString(R.string.feedback_task_created))
                is TodayUiEffect.TaskCreatedOtherDate ->
                    onShowMessage(
                        context.getString(R.string.feedback_task_created_other_date, effect.relativeDateLabel)
                    )
                TodayUiEffect.TaskCreatedNoDate ->
                    onShowMessage(context.getString(R.string.feedback_task_created_no_date))
                TodayUiEffect.TaskUpdated ->
                    onShowMessage(context.getString(R.string.feedback_task_updated))
                TodayUiEffect.TaskCompleted ->
                    onShowMessage(context.getString(R.string.feedback_task_completed))
                TodayUiEffect.TaskReopened ->
                    onShowMessage(context.getString(R.string.feedback_task_reopened))
                is TodayUiEffect.TaskDeleted -> {
                    onShowUndoMessage(
                        context.getString(R.string.feedback_task_deleted),
                        context.getString(R.string.action_undo),
                        viewModel::undoDelete
                    )
                }
                TodayUiEffect.TaskRestored ->
                    onShowMessage(context.getString(R.string.feedback_task_restored))
                TodayUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_today")
    ) {
        when (val state = uiState) {
            TodayUiState.Loading -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(title = stringResource(R.string.nav_today))
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmLoadingState(message = stringResource(R.string.shell_loading_label))
                    }
                }
            }

            is TodayUiState.Error -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(title = stringResource(R.string.nav_today))
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = CalmSpacing.lg),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmErrorState(
                            title = stringResource(R.string.today_error_title),
                            message = stringResource(R.string.today_error_desc),
                            onRetry = viewModel::retry
                        )
                    }
                }
            }

            is TodayUiState.Ready -> {
                val greetingTitle = when (state.greetingPeriod) {
                    GreetingPeriod.MORNING -> stringResource(R.string.greeting_morning)
                    GreetingPeriod.AFTERNOON -> stringResource(R.string.greeting_afternoon)
                    GreetingPeriod.EVENING -> stringResource(R.string.greeting_evening)
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(
                        title = greetingTitle,
                        subtitle = state.formattedDate
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("today_task_list"),
                        contentPadding = PaddingValues(
                            start = CalmSpacing.lg,
                            end = CalmSpacing.lg,
                            top = CalmSpacing.xs,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                    ) {
                        item(key = "today_progress_card") {
                            TodayProgressCard(
                                completedCount = state.completedCount,
                                totalCount = state.totalCount,
                                progress = state.progress
                            )
                        }

                        if (state.isEmpty) {
                            item(key = "today_empty_state") {
                                Spacer(modifier = Modifier.height(CalmSpacing.sm))
                                CalmEmptyState(
                                    icon = Icons.Rounded.WbSunny,
                                    title = stringResource(R.string.today_empty_title),
                                    description = stringResource(R.string.today_empty_desc),
                                    actionLabel = stringResource(R.string.today_empty_cta),
                                    onActionClick = {
                                        editingTask = null
                                        showEditor = true
                                    }
                                )
                            }
                        } else {
                            if (state.activeTasks.isEmpty() && state.completedTasks.isNotEmpty()) {
                                item(key = "today_all_done_banner") {
                                    CalmSuccessBanner(
                                        message = stringResource(R.string.today_progress_all_done)
                                    )
                                }
                            }

                            if (state.activeTasks.isNotEmpty()) {
                                item(key = "active_section_header") {
                                    TodaySectionHeader(
                                        title = stringResource(
                                            R.string.today_section_active,
                                            state.activeTasks.size
                                        )
                                    )
                                }
                                items(
                                    items = state.activeTasks,
                                    key = { it.id }
                                ) { task ->
                                    CalmTaskItemWithActions(
                                        task = task,
                                        todayIso = state.todayIso,
                                        listName = task.listId?.let { state.listNamesById[it] },
                                        onToggleComplete = { checked ->
                                            viewModel.toggleTaskCompletion(task, checked)
                                        },
                                        onClick = { onOpenTaskDetail(task.id) },
                                        onEdit = {
                                            editingTask = task
                                            showEditor = true
                                        },
                                        onRequestDelete = {
                                            if (confirmBeforeDelete) {
                                                taskPendingDelete = task
                                            } else {
                                                viewModel.deleteTask(task)
                                            }
                                        }
                                    )
                                }
                            }

                            if (state.completedTasks.isNotEmpty()) {
                                item(key = "completed_section_header") {
                                    Spacer(modifier = Modifier.height(CalmSpacing.xs))
                                    TodaySectionHeader(
                                        title = stringResource(
                                            R.string.today_section_completed,
                                            state.completedTasks.size
                                        )
                                    )
                                }
                                items(
                                    items = state.completedTasks,
                                    key = { it.id }
                                ) { task ->
                                    CalmTaskItemWithActions(
                                        task = task,
                                        todayIso = state.todayIso,
                                        listName = task.listId?.let { state.listNamesById[it] },
                                        onToggleComplete = { checked ->
                                            viewModel.toggleTaskCompletion(task, checked)
                                        },
                                        onClick = { onOpenTaskDetail(task.id) },
                                        onEdit = {
                                            editingTask = task
                                            showEditor = true
                                        },
                                        onRequestDelete = {
                                            if (confirmBeforeDelete) {
                                                taskPendingDelete = task
                                            } else {
                                                viewModel.deleteTask(task)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                CalmFab(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_task),
                    onClick = {
                        editingTask = null
                        showEditor = true
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(CalmSpacing.lg)
                        .testTag("today_add_task_fab")
                )

                if (showEditor) {
                    val resolvedDefaultListId = defaultListId?.takeIf { id ->
                        state.lists.any { it.id == id }
                    }
                    TaskEditorSheet(
                        editingTask = editingTask,
                        availableLists = state.lists,
                        defaultDueDateIso = state.todayIso,
                        todayIso = state.todayIso,
                        defaultListId = resolvedDefaultListId,
                        onSave = { result ->
                            viewModel.saveTask(result, editingTask)
                            showEditor = false
                            editingTask = null
                        },
                        onDismiss = {
                            showEditor = false
                            editingTask = null
                        }
                    )
                }
            }
        }
    }

    taskPendingDelete?.let { task ->
        CalmConfirmDialog(
            title = stringResource(R.string.delete_task_title),
            message = stringResource(R.string.delete_task_message, task.title),
            confirmLabel = stringResource(R.string.action_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteTask(task)
                taskPendingDelete = null
            },
            onDismiss = { taskPendingDelete = null }
        )
    }
}

@Composable
private fun TodayProgressCard(
    completedCount: Int,
    totalCount: Int,
    progress: Float
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.GentleMs),
        label = "today_progress_bar"
    )
    val percent = (progress * 100).toInt()

    CalmElevatedCard(
        modifier = Modifier.testTag("today_progress_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.today_progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(CalmSpacing.xxs))
                Text(
                    text = if (totalCount == 0) {
                        stringResource(R.string.today_progress_empty_summary)
                    } else {
                        stringResource(R.string.today_progress_summary, completedCount, totalCount)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    modifier = Modifier.testTag("today_progress_summary_text")
                )
            }

            Surface(
                shape = RoundedCornerShape(CalmRadius.pill),
                color = if (totalCount > 0 && completedCount == totalCount) {
                    colors.success.copy(alpha = if (colors.isDark) 0.25f else 0.65f)
                } else {
                    colors.accent.copy(alpha = if (colors.isDark) 1f else 0.45f)
                }
            ) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (totalCount > 0 && completedCount == totalCount) {
                        if (colors.isDark) colors.success else colors.successForeground
                    } else {
                        colors.onAccent
                    },
                    modifier = Modifier
                        .padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.xxs)
                        .testTag("today_progress_percent")
                )
            }
        }

        Spacer(modifier = Modifier.height(CalmSpacing.md))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(CalmRadius.pill))
                .background(colors.surfaceSubtle)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(CalmRadius.pill))
                    .background(
                        if (totalCount > 0 && completedCount == totalCount) {
                            colors.success
                        } else {
                            colors.primary
                        }
                    )
            )
        }
    }
}

@Composable
private fun TodaySectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = CalmTaskTheme.colors.textSecondary,
        modifier = Modifier
            .padding(top = CalmSpacing.sm, bottom = CalmSpacing.xxs)
            .semantics { heading() }
    )
}
