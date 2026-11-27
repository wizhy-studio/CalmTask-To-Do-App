package com.example.ui.screens.upcoming

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.Task
import com.example.domain.util.CalmDateUtils
import com.example.domain.util.DateStripItem
import com.example.ui.components.CalmConfirmDialog
import com.example.ui.components.CalmEmptyState
import com.example.ui.components.CalmErrorState
import com.example.ui.components.CalmFab
import com.example.ui.components.CalmFilterChip
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.CalmPrimaryButton
import com.example.ui.components.CalmTaskItemWithActions
import com.example.ui.components.CalmTextButton
import com.example.ui.components.CalmTopBar
import com.example.ui.screens.taskeditor.TaskEditorSheet
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmElevation
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Phase 3 Upcoming screen supporting Tomorrow, future dates, No-date tasks, interactive date
 * selection (rolling date strip + native Material 3 DatePicker), completed future tasks visibility,
 * task counts per group, and inline create/complete/edit/delete+undo actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingScreen(
    viewModel: UpcomingViewModel,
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
    var showCalendarPicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                UpcomingUiEffect.TaskCreated ->
                    onShowMessage(context.getString(R.string.feedback_task_created))
                UpcomingUiEffect.TaskUpdated ->
                    onShowMessage(context.getString(R.string.feedback_task_updated))
                UpcomingUiEffect.TaskCompleted ->
                    onShowMessage(context.getString(R.string.feedback_task_completed))
                UpcomingUiEffect.TaskReopened ->
                    onShowMessage(context.getString(R.string.feedback_task_reopened))
                is UpcomingUiEffect.TaskDeleted -> {
                    onShowUndoMessage(
                        context.getString(R.string.feedback_task_deleted),
                        context.getString(R.string.action_undo),
                        viewModel::undoDelete
                    )
                }
                UpcomingUiEffect.TaskRestored ->
                    onShowMessage(context.getString(R.string.feedback_task_restored))
                UpcomingUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_upcoming")
    ) {
        when (val state = uiState) {
            UpcomingUiState.Loading -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(title = stringResource(R.string.nav_upcoming))
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmLoadingState(message = stringResource(R.string.shell_loading_label))
                    }
                }
            }

            is UpcomingUiState.Error -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(title = stringResource(R.string.nav_upcoming))
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = CalmSpacing.lg),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmErrorState(
                            title = stringResource(R.string.upcoming_error_title),
                            message = stringResource(R.string.upcoming_error_desc),
                            onRetry = viewModel::retry
                        )
                    }
                }
            }

            is UpcomingUiState.Ready -> {
                val colors = CalmTaskTheme.colors
                val subtitleText = if (state.totalActiveUpcomingCount == 0) {
                    stringResource(R.string.upcoming_subtitle_empty)
                } else {
                    stringResource(R.string.upcoming_subtitle_count, state.totalActiveUpcomingCount)
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(
                        title = stringResource(R.string.nav_upcoming),
                        subtitle = subtitleText,
                        actions = {
                            IconButton(
                                onClick = { showCalendarPicker = true },
                                modifier = Modifier
                                    .size(CalmDimensions.minTouchTarget)
                                    .testTag("upcoming_calendar_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = stringResource(R.string.cd_pick_calendar_date),
                                    tint = colors.primary,
                                    modifier = Modifier.size(CalmIconSize.md)
                                )
                            }
                        }
                    )

                    // Interactive horizontal date strip (All + Today + Tomorrow + 12 future days)
                    UpcomingDateStrip(
                        dateStrip = state.dateStrip,
                        selectedDateIso = state.selectedDateIso,
                        taskCountsByDate = state.taskCountsByDate,
                        onSelectDate = viewModel::selectDate
                    )

                    // Active filter row: custom calendar date chip + Show Completed toggle
                    val showControlsRow = state.isSelectedDateOutsideStrip || state.completedCountInScope > 0
                    if (showControlsRow) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = CalmSpacing.lg, vertical = CalmSpacing.xs),
                            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (state.isSelectedDateOutsideStrip && state.selectedDateIso != null) {
                                val formatted = CalmDateUtils.formatRelativeDate(
                                    state.selectedDateIso,
                                    state.todayIso
                                )
                                CalmFilterChip(
                                    label = stringResource(R.string.upcoming_filter_custom_date, formatted),
                                    selected = true,
                                    leadingIcon = Icons.Rounded.Close,
                                    onClick = { viewModel.selectDate(null) },
                                    modifier = Modifier.testTag("upcoming_clear_custom_date_chip")
                                )
                            }

                            if (state.completedCountInScope > 0) {
                                CalmFilterChip(
                                    label = stringResource(
                                        R.string.upcoming_filter_show_completed,
                                        state.completedCountInScope
                                    ),
                                    selected = state.showCompleted,
                                    leadingIcon = Icons.Rounded.CheckCircle,
                                    onClick = viewModel::toggleShowCompleted,
                                    modifier = Modifier.testTag("upcoming_toggle_completed_chip")
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("upcoming_task_list"),
                        contentPadding = PaddingValues(
                            start = CalmSpacing.lg,
                            end = CalmSpacing.lg,
                            top = CalmSpacing.sm,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                    ) {
                        if (state.isEmpty) {
                            item(key = "upcoming_empty_state") {
                                val selectedIso = state.selectedDateIso
                                val emptyTitle = if (selectedIso != null) {
                                    stringResource(
                                        R.string.upcoming_empty_date_title,
                                        CalmDateUtils.formatRelativeDate(selectedIso, state.todayIso)
                                    )
                                } else {
                                    stringResource(R.string.upcoming_empty_all_title)
                                }
                                val emptyDesc = if (selectedIso != null) {
                                    stringResource(R.string.upcoming_empty_date_desc)
                                } else {
                                    stringResource(R.string.upcoming_empty_all_desc)
                                }

                                Spacer(modifier = Modifier.height(CalmSpacing.md))
                                CalmEmptyState(
                                    icon = Icons.Rounded.EventAvailable,
                                    title = emptyTitle,
                                    description = emptyDesc,
                                    actionLabel = stringResource(R.string.upcoming_empty_cta),
                                    onActionClick = {
                                        editingTask = null
                                        showEditor = true
                                    }
                                )
                            }
                        } else {
                            state.groups.forEach { group ->
                                item(key = "header_${group.id}") {
                                    val headerText = if (group.isNoDate) {
                                        stringResource(R.string.upcoming_section_no_date)
                                    } else {
                                        group.headerLabel.orEmpty()
                                    }
                                    UpcomingGroupHeader(
                                        title = headerText,
                                        count = group.totalCount,
                                        groupId = group.id
                                    )
                                }

                                items(
                                    items = group.tasks,
                                    key = { it.id }
                                ) { task ->
                                    CalmTaskItemWithActions(
                                        task = task,
                                        todayIso = state.todayIso,
                                        listName = task.listId?.let { state.listNamesById[it] },
                                        showDateInDueLabel = false,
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
                        .testTag("upcoming_add_task_fab")
                )

                if (showEditor) {
                    val resolvedDefaultListId = defaultListId?.takeIf { id ->
                        state.lists.any { it.id == id }
                    }
                    TaskEditorSheet(
                        editingTask = editingTask,
                        availableLists = state.lists,
                        defaultDueDateIso = state.selectedDateIso ?: state.tomorrowIso,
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

                if (showCalendarPicker) {
                    val initialMillis = remember(state.selectedDateIso, state.tomorrowIso) {
                        CalmDateUtils.isoDateToUtcMidnightMillis(
                            state.selectedDateIso ?: state.tomorrowIso
                        )
                    }
                    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
                    val datePickerColors = DatePickerDefaults.colors(
                        containerColor = colors.surfaceElevated,
                        titleContentColor = colors.textSecondary,
                        headlineContentColor = colors.textPrimary,
                        weekdayContentColor = colors.textSecondary,
                        subheadContentColor = colors.textSecondary,
                        navigationContentColor = colors.textPrimary,
                        yearContentColor = colors.textPrimary,
                        currentYearContentColor = colors.primary,
                        selectedYearContentColor = colors.onPrimary,
                        selectedYearContainerColor = colors.primary,
                        dayContentColor = colors.textPrimary,
                        selectedDayContentColor = colors.onPrimary,
                        selectedDayContainerColor = colors.primary,
                        todayContentColor = colors.primary,
                        todayDateBorderColor = colors.primary,
                        dividerColor = colors.divider
                    )
                    DatePickerDialog(
                        onDismissRequest = { showCalendarPicker = false },
                        shape = RoundedCornerShape(CalmRadius.xl),
                        colors = datePickerColors,
                        confirmButton = {
                            CalmPrimaryButton(
                                text = stringResource(R.string.action_confirm),
                                onClick = {
                                    datePickerState.selectedDateMillis?.let { millis ->
                                        viewModel.selectDate(CalmDateUtils.utcMidnightMillisToIsoDate(millis))
                                    }
                                    showCalendarPicker = false
                                },
                                modifier = Modifier.testTag("upcoming_calendar_confirm")
                            )
                        },
                        dismissButton = {
                            CalmTextButton(
                                text = stringResource(R.string.action_cancel),
                                onClick = { showCalendarPicker = false },
                                contentColor = colors.textSecondary
                            )
                        }
                    ) {
                        DatePicker(
                            state = datePickerState,
                            colors = datePickerColors
                        )
                    }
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
private fun UpcomingDateStrip(
    dateStrip: List<DateStripItem>,
    selectedDateIso: String?,
    taskCountsByDate: Map<String, Int>,
    onSelectDate: (String?) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .testTag("upcoming_date_strip"),
        contentPadding = PaddingValues(horizontal = CalmSpacing.lg, vertical = CalmSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
    ) {
        item(key = "strip_all") {
            DateStripAllPill(
                selected = selectedDateIso == null,
                onClick = { onSelectDate(null) }
            )
        }

        items(
            items = dateStrip,
            key = { it.isoDate }
        ) { day ->
            val hasTasks = (taskCountsByDate[day.isoDate] ?: 0) > 0
            DateStripDayPill(
                item = day,
                selected = selectedDateIso == day.isoDate,
                hasActiveTasks = hasTasks,
                onClick = { onSelectDate(day.isoDate) }
            )
        }
    }
}

@Composable
private fun DateStripAllPill(
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val allDescription = stringResource(R.string.cd_date_strip_all)
    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 68.dp)
            .clip(RoundedCornerShape(CalmRadius.md))
            .semantics(mergeDescendants = true) {
                contentDescription = allDescription
            }
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .testTag("date_strip_all"),
        shape = RoundedCornerShape(CalmRadius.md),
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.textPrimary,
        border = if (selected) null else BorderStroke(CalmBorder.thin, colors.border),
        shadowElevation = if (selected && !colors.isDark) CalmElevation.subtle else CalmElevation.none
    ) {
        Box(
            modifier = Modifier.padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.upcoming_filter_all),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun DateStripDayPill(
    item: DateStripItem,
    selected: Boolean,
    hasActiveTasks: Boolean,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val tagSuffix = when {
        item.isToday -> "today"
        item.isTomorrow -> "tomorrow"
        else -> item.isoDate
    }
    val dayDescription = if (hasActiveTasks) {
        stringResource(R.string.cd_date_strip_day_with_tasks, item.dayOfWeekShort, item.dayOfMonth)
    } else {
        stringResource(R.string.cd_date_strip_day, item.dayOfWeekShort, item.dayOfMonth)
    }

    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = CalmDimensions.minTouchTarget + 8.dp, minHeight = 68.dp)
            .clip(RoundedCornerShape(CalmRadius.md))
            .semantics(mergeDescendants = true) {
                contentDescription = dayDescription
            }
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .testTag("date_strip_$tagSuffix"),
        shape = RoundedCornerShape(CalmRadius.md),
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.textPrimary,
        border = if (selected) {
            null
        } else {
            BorderStroke(
                CalmBorder.thin,
                if (item.isToday) colors.primary.copy(alpha = 0.6f) else colors.border
            )
        },
        shadowElevation = if (selected && !colors.isDark) CalmElevation.subtle else CalmElevation.none
    ) {
        Column(
            modifier = Modifier.padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.dayOfWeekShort,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.onPrimary.copy(alpha = 0.88f) else colors.textSecondary
            )
            Spacer(modifier = Modifier.height(CalmSpacing.xxs))
            Text(
                text = item.dayOfMonth,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) colors.onPrimary else colors.textPrimary
            )
            Spacer(modifier = Modifier.height(CalmSpacing.xxs))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !hasActiveTasks -> androidx.compose.ui.graphics.Color.Transparent
                            selected -> colors.onPrimary
                            else -> colors.primary
                        }
                    )
            )
        }
    }
}

@Composable
private fun UpcomingGroupHeader(
    title: String,
    count: Int,
    groupId: String
) {
    val colors = CalmTaskTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = CalmSpacing.sm, bottom = CalmSpacing.xxs)
            .testTag("upcoming_group_header_$groupId"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        Surface(
            shape = RoundedCornerShape(CalmRadius.pill),
            color = colors.surfaceSubtle
        ) {
            Text(
                text = stringResource(R.string.upcoming_group_count, count),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
                modifier = Modifier
                    .padding(horizontal = CalmSpacing.xs, vertical = CalmSpacing.xxs)
                    .testTag("upcoming_group_count_$groupId")
            )
        }
    }
}
