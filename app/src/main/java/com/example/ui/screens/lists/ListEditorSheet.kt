package com.example.ui.screens.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.example.R
import com.example.domain.model.TaskList
import com.example.ui.components.CalmBottomSheet
import com.example.ui.components.CalmPrimaryButton
import com.example.ui.components.CalmSecondaryButton
import com.example.ui.components.CalmTextField
import com.example.ui.theme.CalmBorder
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmListStyle
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

/**
 * Validated payload emitted when creating or updating a [TaskList].
 */
data class ListEditorResult(
    val name: String,
    val iconKey: String,
    val accentKey: String
)

/**
 * Reusable Create / Edit List modal bottom sheet with name validation, curated icon picker,
 * and soft pastel accent selector.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListEditorSheet(
    editingList: TaskList?,
    onSave: (ListEditorResult) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val isEditMode = editingList != null

    var name by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.name ?: "") }
    var iconKey by rememberSaveable(editingList?.id) {
        mutableStateOf(editingList?.iconKey ?: "folder")
    }
    var accentKey by rememberSaveable(editingList?.id) {
        mutableStateOf(editingList?.accentKey ?: "lavender")
    }
    var nameError by rememberSaveable(editingList?.id) { mutableStateOf<String?>(null) }

    val nameErrorText = stringResource(R.string.list_editor_name_error)

    val attemptSave: () -> Unit = {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            nameError = nameErrorText
        } else {
            onSave(
                ListEditorResult(
                    name = trimmed,
                    iconKey = iconKey,
                    accentKey = accentKey
                )
            )
        }
    }

    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(
            if (isEditMode) R.string.list_editor_edit_title else R.string.list_editor_create_title
        ),
        modifier = modifier.testTag("list_editor_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.lg)
        ) {
            CalmTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (nameError != null && it.isNotBlank()) {
                        nameError = null
                    }
                },
                label = stringResource(R.string.list_editor_name_label),
                placeholder = stringResource(R.string.list_editor_name_placeholder),
                errorMessage = nameError,
                fieldTestTag = "list_editor_name_field",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { attemptSave() }),
                modifier = Modifier.testTag("list_editor_name_input")
            )

            // Icon Picker
            Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)) {
                Text(
                    text = stringResource(R.string.list_editor_icon_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                ) {
                    val selectedAccentColor = CalmListStyle.resolveAccentContainer(accentKey)
                    CalmListStyle.iconOptions.forEach { option ->
                        val isSelected = iconKey == option.key
                        Box(
                            modifier = Modifier
                                .size(CalmDimensions.minTouchTarget)
                                .clip(RoundedCornerShape(CalmRadius.md))
                                .background(
                                    if (isSelected) selectedAccentColor else colors.surfaceSubtle
                                )
                                .border(
                                    width = if (isSelected) CalmBorder.focused else CalmBorder.thin,
                                    color = if (isSelected) colors.primary else colors.border,
                                    shape = RoundedCornerShape(CalmRadius.md)
                                )
                                .semantics {
                                    contentDescription = option.label
                                }
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { iconKey = option.key }
                                )
                                .testTag("list_icon_${option.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = if (isSelected) colors.textPrimary else colors.textSecondary,
                                modifier = Modifier.size(CalmIconSize.md)
                            )
                        }
                    }
                }
            }

            // Accent Color Picker
            Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)) {
                Text(
                    text = stringResource(R.string.list_editor_accent_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                ) {
                    CalmListStyle.accentOptions.forEach { option ->
                        val isSelected = accentKey == option.key
                        val swatchColor = option.containerColor()
                        Box(
                            modifier = Modifier
                                .size(CalmDimensions.minTouchTarget)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(
                                    width = if (isSelected) CalmBorder.focused else CalmBorder.thin,
                                    color = if (isSelected) colors.primary else colors.border,
                                    shape = CircleShape
                                )
                                .semantics {
                                    contentDescription = option.label
                                }
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { accentKey = option.key }
                                )
                                .testTag("list_accent_${option.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(CalmIconSize.sm)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xxs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
            ) {
                CalmSecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("list_editor_cancel_button")
                )
                CalmPrimaryButton(
                    text = stringResource(
                        if (isEditMode) R.string.action_save_list else R.string.action_create_list
                    ),
                    onClick = attemptSave,
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("list_editor_save_button")
                )
            }
        }
    }
}
