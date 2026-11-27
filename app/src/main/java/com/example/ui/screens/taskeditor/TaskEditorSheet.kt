package com.example.ui.screens.taskeditor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.example.R
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.util.CalmDateUtils
import com.example.ui.components.CalmBottomSheet
import com.example.ui.components.CalmConfirmDialog
import com.example.ui.components.CalmFilterChip
import com.example.ui.components.CalmMultilineField
import com.example.ui.components.CalmPrimaryButton
import com.example.ui.components.CalmSecondaryButton
import com.example.ui.components.CalmTextButton
import com.example.ui.components.CalmTextField
import com.example.ui.theme.CalmElevation
import com.example.ui.theme.CalmListStyle
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Validated payload emitted when the user saves a new or edited task.
 */
data class TaskEditorResult(
    val existingTaskId: String?,
    val title: String,
    val description: String,
    val dueDate: String?,
    val dueTime: String?,
    val priority: Priority,
    val listId: String?
)

/**
 * Reusable Create / Edit Task modal bottom sheet using CalmTask components, quick presets,
 * custom list icons, and native Material 3 DatePicker and TimePicker controls.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    editingTask: Task?,
    availableLists: List<TaskList>,
    defaultDueDateIso: String?,
    todayIso: String,
    onSave: (TaskEditorResult) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    defaultListId: String? = null
) {
    val colors = CalmTaskTheme.colors
    val isReducedMotion = CalmTaskTheme.isReducedMotion
    val isEditMode = editingTask != null

    val initialTitle = editingTask?.title ?: ""
    val initialDescription = editingTask?.description ?: ""
    val initialDueDate = if (isEditMode) editingTask?.dueDate else defaultDueDateIso
    val initialDueTime = editingTask?.dueTime
    val initialPriority = editingTask?.priority ?: Priority.MEDIUM
    val initialListId = if (isEditMode) editingTask?.listId else defaultListId

    var title by rememberSaveable(editingTask?.id) { mutableStateOf(initialTitle) }
    var description by rememberSaveable(editingTask?.id) { mutableStateOf(initialDescription) }
    var dueDate by rememberSaveable(editingTask?.id, defaultDueDateIso) { mutableStateOf(initialDueDate) }
    var dueTime by rememberSaveable(editingTask?.id) { mutableStateOf(initialDueTime) }
    var priority by rememberSaveable(editingTask?.id) { mutableStateOf(initialPriority) }
    var listId by rememberSaveable(editingTask?.id, defaultListId) { mutableStateOf(initialListId) }

    var titleError by rememberSaveable { mutableStateOf<String?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    val tomorrowIso = remember(todayIso) { CalmDateUtils.tomorrowIso(todayIso) }
    val nextWeekIso = remember(todayIso) { CalmDateUtils.addDays(todayIso, 7) }
    val titleErrorText = stringResource(R.string.editor_field_title_error)

    val hasUnsavedChanges = title != initialTitle ||
        description != initialDescription ||
        dueDate != initialDueDate ||
        dueTime != initialDueTime ||
        priority != initialPriority ||
        listId != initialListId

    val attemptDismiss: () -> Unit = {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onDismiss()
        }
    }

    val attemptSave: () -> Unit = {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            titleError = titleErrorText
        } else {
            onSave(
                TaskEditorResult(
                    existingTaskId = editingTask?.id,
                    title = trimmedTitle,
                    description = description.trim(),
                    dueDate = dueDate,
                    dueTime = dueTime,
                    priority = priority,
                    listId = listId
                )
            )
        }
    }

    val selectPresetTime: (String) -> Unit = { preset24h ->
        dueTime = if (dueTime == preset24h) null else preset24h
        if (dueTime != null && dueDate == null) {
            dueDate = todayIso
        }
    }

    CalmBottomSheet(
        onDismissRequest = attemptDismiss,
        title = stringResource(if (isEditMode) R.string.editor_edit_title else R.string.editor_create_title),
        modifier = modifier.testTag("task_editor_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isReducedMotion) Modifier else Modifier.animateContentSize())
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.md)
        ) {
            CalmTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError != null && it.isNotBlank()) {
                        titleError = null
                    }
                },
                label = stringResource(R.string.editor_field_title_label),
                placeholder = stringResource(R.string.editor_field_title_placeholder),
                supportingText = if (title.length >= 80 && titleError == null) {
                    stringResource(R.string.editor_title_char_count, title.length)
                } else {
                    null
                },
                errorMessage = titleError,
                fieldTestTag = "editor_title_field",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.testTag("editor_title_input")
            )

            CalmMultilineField(
                value = description,
                onValueChange = { description = it },
                label = stringResource(R.string.editor_field_desc_label),
                placeholder = stringResource(R.string.editor_field_desc_placeholder),
                fieldTestTag = "editor_description_field",
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.testTag("editor_description_input")
            )

            // Due Date Section
            Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)) {
                EditorSectionLabel(text = stringResource(R.string.editor_section_due_date))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
                ) {
                    CalmFilterChip(
                        label = stringResource(R.string.editor_date_today),
                        selected = dueDate == todayIso,
                        leadingIcon = Icons.Rounded.Today,
                        onClick = { dueDate = todayIso },
                        modifier = Modifier.testTag("editor_date_today_chip")
                    )
                    CalmFilterChip(
                        label = stringResource(R.string.editor_date_tomorrow),
                        selected = dueDate == tomorrowIso,
                        leadingIcon = Icons.Rounded.WbTwilight,
                        onClick = { dueDate = tomorrowIso },
                        modifier = Modifier.testTag("editor_date_tomorrow_chip")
                    )
                    CalmFilterChip(
                        label = stringResource(R.string.editor_date_next_week),
                        selected = dueDate == nextWeekIso,
                        leadingIcon = Icons.Rounded.DateRange,
                        onClick = { dueDate = nextWeekIso },
                        modifier = Modifier.testTag("editor_date_next_week_chip")
                    )

                    val isCustomDate = dueDate != null &&
                        dueDate != todayIso &&
                        dueDate != tomorrowIso &&
                        dueDate != nextWeekIso
                    val customDateLabel = if (isCustomDate) {
                        CalmDateUtils.formatRelativeDate(dueDate!!, todayIso)
                    } else {
                        stringResource(R.string.editor_date_pick)
                    }
                    CalmFilterChip(
                        label = customDateLabel,
                        selected = isCustomDate,
                        leadingIcon = Icons.Rounded.CalendarMonth,
                        onClick = { showDatePicker = true },
                        modifier = Modifier.testTag("editor_date_pick_chip")
                    )
                    CalmFilterChip(
                        label = stringResource(R.string.editor_date_none),
                        selected = dueDate == null,
                        onClick = { dueDate = null },
                        modifier = Modifier.testTag("editor_date_none_chip")
                    )
                }
            }

            // Due Time Section
            Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)) {
                EditorSectionLabel(text = stringResource(R.string.editor_section_due_time))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
                ) {
                    val presetTimes = listOf(
                        "09:00" to R.string.editor_time_morning,
                        "14:00" to R.string.editor_time_afternoon,
                        "18:00" to R.string.editor_time_evening
                    )
                    presetTimes.forEach { (iso24, labelRes) ->
                        CalmFilterChip(
                            label = stringResource(labelRes),
                            selected = dueTime == iso24,
                            onClick = { selectPresetTime(iso24) },
                            modifier = Modifier.testTag("editor_time_preset_${iso24.replace(":", "")}")
                        )
                    }

                    val isCustomTime = dueTime != null && dueTime !in listOf("09:00", "14:00", "18:00")
                    val formattedTime = CalmDateUtils.formatTimeDisplay(dueTime)
                    CalmFilterChip(
                        label = if (isCustomTime && formattedTime != null) {
                            formattedTime
                        } else {
                            stringResource(R.string.editor_time_pick)
                        },
                        selected = isCustomTime,
                        leadingIcon = Icons.Rounded.Schedule,
                        onClick = { showTimePicker = true },
                        modifier = Modifier.testTag("editor_time_pick_chip")
                    )
                    AnimatedVisibility(
                        visible = dueTime != null,
                        enter = if (isReducedMotion) EnterTransition.None else fadeIn(),
                        exit = if (isReducedMotion) ExitTransition.None else fadeOut()
                    ) {
                        CalmFilterChip(
                            label = stringResource(R.string.editor_time_clear),
                            selected = false,
                            leadingIcon = Icons.Rounded.Close,
                            onClick = { dueTime = null },
                            modifier = Modifier.testTag("editor_time_clear_chip")
                        )
                    }
                }
            }

            // Priority Section
            Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)) {
                EditorSectionLabel(text = stringResource(R.string.editor_section_priority))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
                ) {
                    Priority.entries.forEach { level ->
                        val (labelRes, icon) = when (level) {
                            Priority.LOW -> R.string.priority_low to Icons.Rounded.ArrowDownward
                            Priority.MEDIUM -> R.string.priority_medium to Icons.Rounded.Remove
                            Priority.HIGH -> R.string.priority_high to Icons.Rounded.Flag
                        }
                        CalmFilterChip(
                            label = stringResource(labelRes),
                            selected = priority == level,
                            leadingIcon = icon,
                            onClick = { priority = level },
                            modifier = Modifier.testTag("editor_priority_${level.name.lowercase()}")
                        )
                    }
                }
            }

            // List Section
            if (availableLists.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)) {
                    EditorSectionLabel(text = stringResource(R.string.editor_section_list))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
                    ) {
                        CalmFilterChip(
                            label = stringResource(R.string.editor_list_none),
                            selected = listId == null,
                            onClick = { listId = null },
                            modifier = Modifier.testTag("editor_list_none")
                        )
                        availableLists.forEach { list ->
                            CalmFilterChip(
                                label = list.name,
                                selected = listId == list.id,
                                leadingIcon = CalmListStyle.resolveIcon(list.iconKey),
                                onClick = { listId = list.id },
                                modifier = Modifier.testTag("editor_list_${list.id}")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xs))

            // Form Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
            ) {
                CalmSecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = attemptDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_cancel_button")
                )
                CalmPrimaryButton(
                    text = stringResource(
                        if (isEditMode) R.string.action_update_task else R.string.action_create_task
                    ),
                    onClick = attemptSave,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("editor_save_button")
                )
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(dueDate, todayIso) {
            CalmDateUtils.isoDateToUtcMidnightMillis(dueDate ?: todayIso)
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
            onDismissRequest = { showDatePicker = false },
            shape = RoundedCornerShape(CalmRadius.xl),
            colors = datePickerColors,
            confirmButton = {
                CalmPrimaryButton(
                    text = stringResource(R.string.action_confirm),
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedMillis ->
                            dueDate = CalmDateUtils.utcMidnightMillisToIsoDate(selectedMillis)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm")
                )
            },
            dismissButton = {
                CalmTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = { showDatePicker = false },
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

    if (showTimePicker) {
        val (initialHour, initialMinute) = remember(dueTime) {
            CalmDateUtils.parseTime(dueTime) ?: (9 to 0)
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            shape = RoundedCornerShape(CalmRadius.xl),
            containerColor = colors.surfaceElevated,
            tonalElevation = CalmElevation.none,
            title = {
                Text(
                    text = stringResource(R.string.editor_time_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = CalmSpacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = colors.surfaceSubtle,
                            selectorColor = colors.primary,
                            containerColor = colors.surfaceElevated,
                            timeSelectorSelectedContainerColor = colors.accent.copy(alpha = if (colors.isDark) 1f else 0.6f),
                            timeSelectorSelectedContentColor = colors.onAccent,
                            timeSelectorUnselectedContainerColor = colors.surfaceSubtle,
                            timeSelectorUnselectedContentColor = colors.textPrimary
                        )
                    )
                }
            },
            confirmButton = {
                CalmPrimaryButton(
                    text = stringResource(R.string.action_confirm),
                    onClick = {
                        dueTime = CalmDateUtils.formatTime24h(
                            hour = timePickerState.hour,
                            minute = timePickerState.minute
                        )
                        if (dueDate == null) {
                            dueDate = todayIso
                        }
                        showTimePicker = false
                    },
                    modifier = Modifier.testTag("time_picker_confirm")
                )
            },
            dismissButton = {
                CalmTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = { showTimePicker = false },
                    contentColor = colors.textSecondary
                )
            }
        )
    }

    if (showDiscardDialog) {
        CalmConfirmDialog(
            title = stringResource(R.string.editor_discard_title),
            message = stringResource(R.string.editor_discard_message),
            confirmLabel = stringResource(R.string.action_discard),
            dismissLabel = stringResource(R.string.action_keep_editing),
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                onDismiss()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }
}

@Composable
private fun EditorSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = CalmTaskTheme.colors.textSecondary
    )
}
