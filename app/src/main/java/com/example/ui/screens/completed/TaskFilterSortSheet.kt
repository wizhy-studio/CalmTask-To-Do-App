package com.example.ui.screens.completed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.domain.model.Priority
import com.example.domain.model.TaskFilterState
import com.example.domain.model.TaskList
import com.example.domain.model.TaskSortOption
import com.example.domain.model.TaskStatusFilter
import com.example.ui.components.CalmBottomSheet
import com.example.ui.components.CalmFilterChip
import com.example.ui.components.CalmPrimaryButton
import com.example.ui.components.CalmSecondaryButton
import com.example.ui.navigation.CalmTaskRoutes
import com.example.ui.theme.CalmListStyle
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Calm, uncluttered Filter & Sort bottom sheet so advanced filters (Priority, List, Sort)
 * remain immediately accessible without crowding the main task list.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskFilterSortSheet(
    filterState: TaskFilterState,
    availableLists: List<TaskList>,
    hasUnassignedTasks: Boolean,
    onSelectStatus: (TaskStatusFilter) -> Unit,
    onSelectPriority: (Priority?) -> Unit,
    onSelectList: (String?) -> Unit,
    onSelectSort: (TaskSortOption) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.filter_sheet_title),
        modifier = modifier.testTag("task_filter_sort_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.md)
        ) {
            // Status Filter
            FilterSection(title = stringResource(R.string.filter_section_status)) {
                CalmFilterChip(
                    label = stringResource(R.string.filter_status_completed),
                    selected = filterState.status == TaskStatusFilter.COMPLETED,
                    onClick = { onSelectStatus(TaskStatusFilter.COMPLETED) },
                    modifier = Modifier.testTag("sheet_status_completed")
                )
                CalmFilterChip(
                    label = stringResource(R.string.filter_status_all),
                    selected = filterState.status == TaskStatusFilter.ALL,
                    onClick = { onSelectStatus(TaskStatusFilter.ALL) },
                    modifier = Modifier.testTag("sheet_status_all")
                )
                CalmFilterChip(
                    label = stringResource(R.string.filter_status_active),
                    selected = filterState.status == TaskStatusFilter.ACTIVE,
                    onClick = { onSelectStatus(TaskStatusFilter.ACTIVE) },
                    modifier = Modifier.testTag("sheet_status_active")
                )
            }

            // Priority Filter
            FilterSection(title = stringResource(R.string.filter_section_priority)) {
                CalmFilterChip(
                    label = stringResource(R.string.filter_any),
                    selected = filterState.priority == null,
                    onClick = { onSelectPriority(null) },
                    modifier = Modifier.testTag("sheet_priority_any")
                )
                Priority.entries.forEach { level ->
                    val (labelRes, icon) = when (level) {
                        Priority.LOW -> R.string.priority_low to Icons.Rounded.ArrowDownward
                        Priority.MEDIUM -> R.string.priority_medium to Icons.Rounded.Remove
                        Priority.HIGH -> R.string.priority_high to Icons.Rounded.Flag
                    }
                    CalmFilterChip(
                        label = stringResource(labelRes),
                        selected = filterState.priority == level,
                        leadingIcon = icon,
                        onClick = {
                            onSelectPriority(if (filterState.priority == level) null else level)
                        },
                        modifier = Modifier.testTag("sheet_priority_${level.name.lowercase()}")
                    )
                }
            }

            // List Filter
            if (availableLists.isNotEmpty() || hasUnassignedTasks) {
                FilterSection(title = stringResource(R.string.filter_section_list)) {
                    CalmFilterChip(
                        label = stringResource(R.string.filter_any),
                        selected = filterState.listId == null,
                        onClick = { onSelectList(null) },
                        modifier = Modifier.testTag("sheet_list_any")
                    )
                    availableLists.forEach { list ->
                        CalmFilterChip(
                            label = list.name,
                            selected = filterState.listId == list.id,
                            leadingIcon = CalmListStyle.resolveIcon(list.iconKey),
                            onClick = {
                                onSelectList(if (filterState.listId == list.id) null else list.id)
                            },
                            modifier = Modifier.testTag("sheet_list_${list.id}")
                        )
                    }
                    if (hasUnassignedTasks || filterState.listId == CalmTaskRoutes.UNASSIGNED_LIST_ID) {
                        CalmFilterChip(
                            label = stringResource(R.string.list_unassigned_name),
                            selected = filterState.listId == CalmTaskRoutes.UNASSIGNED_LIST_ID,
                            leadingIcon = Icons.Rounded.Inbox,
                            onClick = {
                                onSelectList(
                                    if (filterState.listId == CalmTaskRoutes.UNASSIGNED_LIST_ID) {
                                        null
                                    } else {
                                        CalmTaskRoutes.UNASSIGNED_LIST_ID
                                    }
                                )
                            },
                            modifier = Modifier.testTag("sheet_list_unassigned")
                        )
                    }
                }
            }

            // Sort Order
            FilterSection(title = stringResource(R.string.filter_section_sort)) {
                CalmFilterChip(
                    label = stringResource(R.string.sort_option_created_date),
                    selected = filterState.sortBy == TaskSortOption.CREATED_DATE,
                    onClick = { onSelectSort(TaskSortOption.CREATED_DATE) },
                    modifier = Modifier.testTag("sheet_sort_created_date")
                )
                CalmFilterChip(
                    label = stringResource(R.string.sort_option_due_date),
                    selected = filterState.sortBy == TaskSortOption.DUE_DATE,
                    onClick = { onSelectSort(TaskSortOption.DUE_DATE) },
                    modifier = Modifier.testTag("sheet_sort_due_date")
                )
                CalmFilterChip(
                    label = stringResource(R.string.sort_option_priority),
                    selected = filterState.sortBy == TaskSortOption.PRIORITY,
                    onClick = { onSelectSort(TaskSortOption.PRIORITY) },
                    modifier = Modifier.testTag("sheet_sort_priority")
                )
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xxs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
            ) {
                CalmSecondaryButton(
                    text = stringResource(R.string.action_reset_filters),
                    onClick = onReset,
                    enabled = filterState.isModifiedFromDefault,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sheet_reset_filters_button")
                )
                CalmPrimaryButton(
                    text = stringResource(R.string.action_done),
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("sheet_done_filters_button")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = CalmTaskTheme.colors.textSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
        ) {
            content()
        }
    }
}
