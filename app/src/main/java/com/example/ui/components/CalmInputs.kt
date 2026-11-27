package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.example.R
import com.example.ui.theme.CalmDimensions
import com.example.ui.theme.CalmIconSize
import com.example.ui.theme.CalmRadius
import com.example.ui.theme.CalmSpacing
import com.example.ui.theme.CalmTaskTheme

@Composable
fun CalmTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    fieldTestTag: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = CalmTaskTheme.colors
    val isError = !errorMessage.isNullOrBlank()

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isError) colors.danger else colors.textSecondary
            )
            Spacer(modifier = Modifier.height(CalmSpacing.xs))
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fieldTestTag != null) Modifier.testTag(fieldTestTag) else Modifier),
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            isError = isError,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
            placeholder = placeholder?.let {
                {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted
                    )
                }
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon ?: if (value.isNotEmpty() && singleLine && enabled) {
                {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier
                            .size(CalmDimensions.minTouchTarget)
                            .testTag("input_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_input),
                            tint = colors.textMutedDecorative,
                            modifier = Modifier.size(CalmIconSize.sm)
                        )
                    }
                }
            } else {
                null
            },
            supportingText = (errorMessage ?: supportingText)?.let { helper ->
                {
                    Text(
                        text = helper,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isError) colors.danger else colors.textMuted
                    )
                }
            },
            shape = RoundedCornerShape(CalmRadius.sm),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surfaceSubtle.copy(alpha = if (colors.isDark) 0.7f else 0.45f),
                disabledContainerColor = colors.surfaceSubtle.copy(alpha = 0.4f),
                errorContainerColor = colors.dangerContainer.copy(alpha = 0.45f),
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.border,
                disabledBorderColor = colors.divider,
                errorBorderColor = colors.danger,
                cursorColor = colors.primary,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                disabledTextColor = colors.textMuted,
                disabledPlaceholderColor = colors.textMuted
            )
        )
    }
}

@Composable
fun CalmMultilineField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    errorMessage: String? = null,
    fieldTestTag: String? = null,
    minLines: Int = 3,
    maxLines: Int = 6
) {
    CalmTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        errorMessage = errorMessage,
        fieldTestTag = fieldTestTag,
        singleLine = false,
        minLines = minLines,
        maxLines = maxLines
    )
}

@Composable
fun CalmSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions? = null
) {
    val colors = CalmTaskTheme.colors
    val focusManager = LocalFocusManager.current
    val resolvedActions = keyboardActions ?: KeyboardActions(
        onSearch = { focusManager.clearFocus() }
    )

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textMuted
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search_icon),
                tint = colors.textSecondary,
                modifier = Modifier.size(CalmIconSize.sm)
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier
                        .size(CalmDimensions.minTouchTarget)
                        .testTag("search_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_input),
                        tint = colors.textSecondary,
                        modifier = Modifier.size(CalmIconSize.sm)
                    )
                }
            }
        } else {
            null
        },
        shape = RoundedCornerShape(CalmRadius.pill),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = resolvedActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.border,
            cursorColor = colors.primary
        )
    )
}
