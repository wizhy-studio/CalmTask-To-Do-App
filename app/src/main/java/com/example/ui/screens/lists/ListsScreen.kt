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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.TaskList
import com.example.ui.components.CalmConfirmDialog
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmErrorState
import com.example.ui.components.CalmFab
import com.example.ui.components.CalmInteractiveCard
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.CalmTopBar
import com.example.ui.navigation.CalmTaskRoutes
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmListStyle
import com.example.ui.theme.CalmMotion
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * CalmTask Lists / Projects overview screen.
 * Displays all user lists (seeded defaults + custom lists) with task counts, progress indicators,
 * quick create/rename/delete management, and an Unassigned collection whenever unassigned tasks exist.
 */
@Composable
fun ListsScreen(
    viewModel: ListsViewModel,
    onOpenList: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var isEditorOpen by remember { mutableStateOf(false) }
    var editingList by remember { mutableStateOf<TaskList?>(null) }
    var deletingSummary by remember { mutableStateOf<TaskListSummary?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ListsUiEffect.ListCreated ->
                    onShowMessage(context.getString(R.string.feedback_list_created))
                ListsUiEffect.ListUpdated ->
                    onShowMessage(context.getString(R.string.feedback_list_updated))
                is ListsUiEffect.ListDeleted -> {
                    if (effect.preservedTaskCount > 0) {
                        onShowMessage(
                            context.getString(
                                R.string.feedback_list_deleted_preserved,
                                effect.preservedTaskCount
                            )
                        )
                    } else {
                        onShowMessage(context.getString(R.string.feedback_list_deleted))
                    }
                }
                ListsUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    val openCreateEditor: () -> Unit = {
        editingList = null
        isEditorOpen = true
    }

    val openEditEditor: (TaskList) -> Unit = { list ->
        editingList = list
        isEditorOpen = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_lists")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val subtitle = when (val state = uiState) {
                is ListsUiState.Ready -> {
                    if (state.summaries.isEmpty()) {
                        stringResource(R.string.lists_subtitle_empty)
                    } else {
                        stringResource(R.string.lists_subtitle_count, state.summaries.size)
                    }
                }
                else -> null
            }

            CalmTopBar(
                title = stringResource(R.string.nav_lists),
                subtitle = subtitle
            )

            when (val state = uiState) {
                ListsUiState.Loading -> {
                    CalmLoadingState(
                        message = stringResource(R.string.shell_loading_label),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("lists_loading_state")
                    )
                }

                is ListsUiState.Error -> {
                    CalmErrorState(
                        title = stringResource(R.string.lists_error_title),
                        message = stringResource(R.string.lists_error_desc),
                        onRetry = viewModel::retry,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(CalmSpacing.lg)
                            .testTag("lists_error_state")
                    )
                }

                is ListsUiState.Ready -> {
                    if (state.isEmpty) {
                        CalmEmptyState(
                            icon = Icons.Rounded.FolderOpen,
                            title = stringResource(R.string.lists_empty_title),
                            description = stringResource(R.string.lists_empty_desc),
                            actionLabel = stringResource(R.string.lists_empty_cta),
                            onActionClick = openCreateEditor,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("lists_empty_state")
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("lists_lazy_column"),
                            contentPadding = PaddingValues(
                                start = CalmSpacing.lg,
                                end = CalmSpacing.lg,
                                top = CalmSpacing.xs,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                        ) {
                            items(
                                items = state.summaries,
                                key = { it.list.id }
                            ) { summary ->
                                CalmListSummaryCard(
                                    summary = summary,
                                    onClick = { onOpenList(summary.list.id) },
                                    onEdit = { openEditEditor(summary.list) },
                                    onRequestDelete = { deletingSummary = summary }
                                )
                            }

                            if (state.unassignedTotal > 0) {
                                item(key = CalmTaskRoutes.UNASSIGNED_LIST_ID) {
                                    UnassignedSummaryCard(
                                        totalTasks = state.unassignedTotal,
                                        completedTasks = state.unassignedCompleted,
                                        progress = state.unassignedProgress,
                                        onClick = { onOpenList(CalmTaskRoutes.UNASSIGNED_LIST_ID) }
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
            contentDescription = stringResource(R.string.cd_add_list),
            onClick = openCreateEditor,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(CalmSpacing.lg)
                .testTag("lists_add_fab")
        )
    }

    if (isEditorOpen) {
        val currentEditing = editingList
        ListEditorSheet(
            editingList = currentEditing,
            onSave = { result ->
                if (currentEditing == null) {
                    viewModel.createList(
                        name = result.name,
                        iconKey = result.iconKey,
                        accentKey = result.accentKey
                    )
                } else {
                    viewModel.updateList(
                        existing = currentEditing,
                        name = result.name,
                        iconKey = result.iconKey,
                        accentKey = result.accentKey
                    )
                }
                isEditorOpen = false
                editingList = null
            },
            onDismiss = {
                isEditorOpen = false
                editingList = null
            }
        )
    }

    deletingSummary?.let { summary ->
        val message = if (summary.totalTasks > 0) {
            stringResource(
                R.string.delete_list_message_with_tasks,
                summary.list.name,
                summary.totalTasks
            )
        } else {
            stringResource(R.string.delete_list_message_empty, summary.list.name)
        }

        CalmConfirmDialog(
            title = stringResource(R.string.delete_list_title),
            message = message,
            confirmLabel = stringResource(R.string.action_delete),
            dismissLabel = stringResource(R.string.action_cancel),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteList(summary)
                deletingSummary = null
            },
            onDismiss = { deletingSummary = null }
        )
    }
}

@Composable
private fun CalmListSummaryCard(
    summary: TaskListSummary,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val accentContainer = CalmListStyle.resolveAccentContainer(summary.list.accentKey)
    val icon = CalmListStyle.resolveIcon(summary.list.iconKey)

    ListOverviewCardShell(
        icon = icon,
        accentContainer = accentContainer,
        title = summary.list.name,
        totalTasks = summary.totalTasks,
        completedTasks = summary.completedTasks,
        progress = summary.progress,
        onClick = onClick,
        modifier = Modifier.testTag("list_card_${summary.list.id}"),
        trailingAction = {
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(CalmDimensions.minTouchTarget)
                        .testTag("list_more_button_${summary.list.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_list_more_actions),
                        tint = colors.textMutedDecorative,
                        modifier = Modifier.size(CalmIconSize.sm)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = colors.surfaceElevated
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.action_rename_list),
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
                        modifier = Modifier.testTag("list_menu_edit_${summary.list.id}")
                    )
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
                        modifier = Modifier.testTag("list_menu_delete_${summary.list.id}")
                    )
                }
            }
        }
    )
}

@Composable
private fun UnassignedSummaryCard(
    totalTasks: Int,
    completedTasks: Int,
    progress: Float,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    ListOverviewCardShell(
        icon = Icons.Rounded.Inbox,
        accentContainer = colors.surfaceSubtle,
        title = stringResource(R.string.list_unassigned_name),
        totalTasks = totalTasks,
        completedTasks = completedTasks,
        progress = progress,
        onClick = onClick,
        modifier = Modifier.testTag("list_card_unassigned")
    )
}

@Composable
private fun ListOverviewCardShell(
    icon: ImageVector,
    accentContainer: Color,
    title: String,
    totalTasks: Int,
    completedTasks: Int,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: @Composable (() -> Unit)? = null
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.GentleMs),
        label = "listProgress"
    )
    val percentage = (progress * 100).toInt()

    CalmInteractiveCard(
        onClick = onClick,
        modifier = modifier,
        cornerRadius = CalmRadius.lg,
        contentPadding = PaddingValues(
            start = CalmSpacing.md,
            end = if (trailingAction != null) CalmSpacing.xs else CalmSpacing.md,
            top = CalmSpacing.md,
            bottom = CalmSpacing.md
        )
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
                        .size(44.dp)
                        .clip(RoundedCornerShape(CalmRadius.md))
                        .background(accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(CalmIconSize.md)
                    )
                }

                Spacer(modifier = Modifier.width(CalmSpacing.md))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.xxs)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (totalTasks == 0) {
                            stringResource(R.string.list_task_count_empty)
                        } else {
                            stringResource(R.string.list_task_count_summary, completedTasks, totalTasks)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (totalTasks > 0) {
                    Surface(
                        shape = RoundedCornerShape(CalmRadius.pill),
                        color = if (completedTasks == totalTasks) {
                            colors.success.copy(alpha = if (colors.isDark) 0.25f else 0.65f)
                        } else {
                            colors.surfaceSubtle
                        }
                    ) {
                        Text(
                            text = "$percentage%",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (completedTasks == totalTasks) {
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

                if (trailingAction != null) {
                    Spacer(modifier = Modifier.width(CalmSpacing.xxs))
                    trailingAction()
                }
            }

            if (totalTasks > 0) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = if (trailingAction != null) CalmSpacing.sm else 0.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(CalmRadius.pill)),
                    color = if (completedTasks == totalTasks) colors.success else colors.primary,
                    trackColor = colors.surfaceSubtle,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}
