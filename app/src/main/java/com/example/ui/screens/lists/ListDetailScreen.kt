package com.example.ui.screens.lists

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.ui.components.CalmBottomSheet
import com.example.ui.components.CalmCard
import com.example.ui.components.CalmConfirmDialog
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmErrorState
import com.example.ui.components.CalmFab
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.CalmTaskItemWithActions
import com.example.ui.components.CalmTopBar
import com.example.ui.screens.taskeditor.TaskEditorSheet
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmListStyle
import com.example.ui.theme.CalmMotion
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * CalmTask List Detail screen showing all active and completed tasks within a selected list
 * (or the Unassigned collection), with direct task creation, completion, editing, deletion,
 * and effortless Move-to-List reassignment.
 */
@Composable
fun ListDetailScreen(
    viewModel: ListDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenTaskDetail: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoMessage: (String, String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    confirmBeforeDelete: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var isTaskEditorOpen by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var deletingTask by remember { mutableStateOf<Task?>(null) }
    var movingTask by remember { mutableStateOf<Task?>(null) }
    var isListEditorOpen by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ListDetailUiEffect.TaskCreated ->
                    onShowMessage(context.getString(R.string.feedback_task_created))
                ListDetailUiEffect.TaskUpdated ->
                    onShowMessage(context.getString(R.string.feedback_task_updated))
                ListDetailUiEffect.TaskCompleted ->
                    onShowMessage(context.getString(R.string.feedback_task_completed))
                ListDetailUiEffect.TaskReopened ->
                    onShowMessage(context.getString(R.string.feedback_task_reopened))
                is ListDetailUiEffect.TaskDeleted -> {
                    onShowUndoMessage(
                        context.getString(R.string.feedback_task_deleted),
                        context.getString(R.string.action_undo),
                        viewModel::undoDelete
                    )
                }
                ListDetailUiEffect.TaskRestored ->
                    onShowMessage(context.getString(R.string.feedback_task_restored))
                is ListDetailUiEffect.TaskMoved -> {
                    if (effect.targetListName != null) {
                        onShowMessage(
                            context.getString(R.string.feedback_task_moved, effect.targetListName)
                        )
                    } else {
                        onShowMessage(context.getString(R.string.feedback_task_moved_unassigned))
                    }
                }
                ListDetailUiEffect.ListUpdated ->
                    onShowMessage(context.getString(R.string.feedback_list_updated))
                ListDetailUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    val openCreateTask: () -> Unit = {
        editingTask = null
        isTaskEditorOpen = true
    }

    val openEditTask: (Task) -> Unit = { task ->
        editingTask = task
        isTaskEditorOpen = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_list_detail")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val readyState = uiState as? ListDetailUiState.Ready
            val headerTitle = when {
                readyState == null -> stringResource(R.string.nav_lists)
                readyState.isUnassigned -> stringResource(R.string.list_unassigned_name)
                readyState.list != null -> readyState.list.name
                else -> stringResource(R.string.nav_lists)
            }
            val headerSubtitle = readyState?.let { state ->
                if (state.totalCount == 0) {
                    if (state.isUnassigned) {
                        stringResource(R.string.list_unassigned_subtitle)
                    } else {
                        stringResource(R.string.list_task_count_empty)
                    }
                } else {
                    stringResource(
                        R.string.list_task_count_summary,
                        state.completedCount,
                        state.totalCount
                    )
                }
            }

            CalmTopBar(
                title = headerTitle,
                subtitle = headerSubtitle,
                onNavigateBack = onNavigateBack,
                actions = {
                    if (readyState != null && !readyState.isUnassigned && readyState.list != null) {
                        IconButton(
                            onClick = { isListEditorOpen = true },
                            modifier = Modifier
                                .size(CalmDimensions.minTouchTarget)
                                .testTag("list_detail_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_list),
                                tint = CalmTaskTheme.colors.textSecondary,
                                modifier = Modifier.size(CalmIconSize.sm)
                            )
                        }
                    }
                }
            )

            when (val state = uiState) {
                ListDetailUiState.Loading -> {
                    CalmLoadingState(
                        message = stringResource(R.string.shell_loading_label),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("list_detail_loading_state")
                    )
                }

                is ListDetailUiState.Error -> {
                    CalmErrorState(
                        title = stringResource(R.string.lists_error_title),
                        message = stringResource(R.string.lists_error_desc),
                        onRetry = viewModel::retry,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(CalmSpacing.lg)
                            .testTag("list_detail_error_state")
                    )
                }

                is ListDetailUiState.Ready -> {
                    if (state.isEmpty) {
                        CalmEmptyState(
                            icon = if (state.isUnassigned) Icons.Rounded.Inbox else Icons.Rounded.TaskAlt,
                            title = if (state.isUnassigned) {
                                stringResource(R.string.list_detail_unassigned_empty_title)
                            } else {
                                stringResource(R.string.list_detail_empty_title, headerTitle)
                            },
                            description = if (state.isUnassigned) {
                                stringResource(R.string.list_detail_unassigned_empty_desc)
                            } else {
                                stringResource(R.string.list_detail_empty_desc)
                            },
                            actionLabel = if (state.isUnassigned) {
                                null
                            } else {
                                stringResource(R.string.list_detail_empty_cta)
                            },
                            onActionClick = if (state.isUnassigned) null else openCreateTask,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("list_detail_empty_state")
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("list_detail_task_list"),
                            contentPadding = PaddingValues(
                                start = CalmSpacing.lg,
                                end = CalmSpacing.lg,
                                top = CalmSpacing.xs,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                        ) {
                            item(key = "list_progress_card") {
                                ListDetailProgressCard(
                                    icon = state.list?.let { CalmListStyle.resolveIcon(it.iconKey) }
                                        ?: Icons.Rounded.Inbox,
                                    accentContainer = state.list?.let {
                                        CalmListStyle.resolveAccentContainer(it.accentKey)
                                    } ?: CalmTaskTheme.colors.surfaceSubtle,
                                    completedCount = state.completedCount,
                                    totalCount = state.totalCount,
                                    progress = state.progress
                                )
                            }

                            if (state.activeTasks.isNotEmpty()) {
                                item(key = "header_active") {
                                    ListSectionHeader(
                                        text = stringResource(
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
                                        listName = null,
                                        onToggleComplete = { checked ->
                                            viewModel.toggleTaskCompletion(task, checked)
                                        },
                                        onClick = { onOpenTaskDetail(task.id) },
                                        onEdit = { openEditTask(task) },
                                        onMoveList = { movingTask = task },
                                        onRequestDelete = {
                                            if (confirmBeforeDelete) {
                                                deletingTask = task
                                            } else {
                                                viewModel.deleteTask(task)
                                            }
                                        }
                                    )
                                }
                            }

                            if (state.completedTasks.isNotEmpty()) {
                                item(key = "header_completed") {
                                    Spacer(modifier = Modifier.height(CalmSpacing.xs))
                                    ListSectionHeader(
                                        text = stringResource(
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
                                        listName = null,
                                        onToggleComplete = { checked ->
                                            viewModel.toggleTaskCompletion(task, checked)
                                        },
                                        onClick = { onOpenTaskDetail(task.id) },
                                        onEdit = { openEditTask(task) },
                                        onMoveList = { movingTask = task },
                                        onRequestDelete = {
                                            if (confirmBeforeDelete) {
                                                deletingTask = task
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
            }
        }

        CalmFab(
            icon = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.cd_add_task),
            onClick = openCreateTask,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(CalmSpacing.lg)
                .testTag("list_detail_add_task_fab")
        )
    }

    val readyState = uiState as? ListDetailUiState.Ready
    if (isTaskEditorOpen && readyState != null) {
        TaskEditorSheet(
            editingTask = editingTask,
            availableLists = readyState.allLists,
            defaultDueDateIso = null,
            todayIso = readyState.todayIso,
            defaultListId = if (readyState.isUnassigned) null else readyState.list?.id,
            onSave = { result ->
                viewModel.saveTask(result = result, existingTask = editingTask)
                isTaskEditorOpen = false
                editingTask = null
            },
            onDismiss = {
                isTaskEditorOpen = false
                editingTask = null
            }
        )
    }

    if (isListEditorOpen && readyState?.list != null) {
        val currentList = readyState.list
        ListEditorSheet(
            editingList = currentList,
            onSave = { result ->
                viewModel.updateCurrentList(
                    existing = currentList,
                    name = result.name,
                    iconKey = result.iconKey,
                    accentKey = result.accentKey
                )
                isListEditorOpen = false
            },
            onDismiss = { isListEditorOpen = false }
        )
    }

    movingTask?.let { task ->
        if (readyState != null) {
            MoveTaskToListSheet(
                currentListId = task.listId,
                availableLists = readyState.allLists,
                onSelectList = { targetList ->
                    viewModel.moveTaskToList(task, targetList)
                    movingTask = null
                },
                onDismiss = { movingTask = null }
            )
        }
    }

    deletingTask?.let { task ->
        CalmConfirmDialog(
            title = stringResource(R.string.delete_task_title),
            message = stringResource(R.string.delete_task_message, task.title),
            confirmLabel = stringResource(R.string.action_delete),
            dismissLabel = stringResource(R.string.action_cancel),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteTask(task)
                deletingTask = null
            },
            onDismiss = { deletingTask = null }
        )
    }
}

@Composable
private fun ListDetailProgressCard(
    icon: ImageVector,
    accentContainer: Color,
    completedCount: Int,
    totalCount: Int,
    progress: Float
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.GentleMs),
        label = "listDetailProgress"
    )
    val percentage = (progress * 100).toInt()

    CalmCard(
        modifier = Modifier.testTag("list_detail_progress_card"),
        cornerRadius = CalmRadius.lg
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(CalmRadius.md))
                        .background(accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(CalmIconSize.sm)
                    )
                }

                Spacer(modifier = Modifier.width(CalmSpacing.md))

                Text(
                    text = stringResource(R.string.list_task_count_summary, completedCount, totalCount),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )

                val isComplete = completedCount == totalCount
                Surface(
                    shape = RoundedCornerShape(CalmRadius.pill),
                    color = if (isComplete) {
                        colors.success.copy(alpha = if (colors.isDark) 0.25f else 0.65f)
                    } else {
                        colors.surfaceSubtle
                    }
                ) {
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isComplete) {
                            if (colors.isDark) colors.success else colors.successForeground
                        } else {
                            colors.textPrimary
                        },
                        modifier = Modifier.padding(
                            horizontal = CalmSpacing.sm,
                            vertical = CalmSpacing.xxs
                        )
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(CalmRadius.pill)),
                color = if (completedCount == totalCount) colors.success else colors.primary,
                trackColor = colors.surfaceSubtle,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoveTaskToListSheet(
    currentListId: String?,
    availableLists: List<TaskList>,
    onSelectList: (TaskList?) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CalmTaskTheme.colors

    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.move_task_sheet_title),
        modifier = Modifier.testTag("move_task_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
        ) {
            MoveTargetRow(
                label = stringResource(R.string.list_unassigned_name),
                icon = Icons.Rounded.Inbox,
                accentContainer = colors.surfaceSubtle,
                selected = currentListId == null,
                onClick = { onSelectList(null) },
                modifier = Modifier.testTag("move_option_unassigned")
            )

            availableLists.forEach { list ->
                MoveTargetRow(
                    label = list.name,
                    icon = CalmListStyle.resolveIcon(list.iconKey),
                    accentContainer = CalmListStyle.resolveAccentContainer(list.accentKey),
                    selected = currentListId == list.id,
                    onClick = { onSelectList(list) },
                    modifier = Modifier.testTag("move_option_${list.id}")
                )
            }
        }
    }
}

@Composable
private fun MoveTargetRow(
    label: String,
    icon: ImageVector,
    accentContainer: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalmDimensions.minTouchTarget)
            .clip(RoundedCornerShape(CalmRadius.md))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            ),
        shape = RoundedCornerShape(CalmRadius.md),
        color = if (selected) colors.surfaceSubtle else Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(CalmRadius.sm))
                    .background(accentContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(CalmIconSize.sm)
                )
            }

            Spacer(modifier = Modifier.width(CalmSpacing.md))

            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(CalmIconSize.sm)
                )
            }
        }
    }
}

@Composable
private fun ListSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = CalmTaskTheme.colors.textSecondary,
        modifier = Modifier
            .padding(top = CalmSpacing.xs, bottom = CalmSpacing.xxs)
            .semantics { heading() }
    )
}
