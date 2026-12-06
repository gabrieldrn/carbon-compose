/*
 * Copyright 2024 Gabriel Derrien
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.gabrieldrn.carbon.textinput

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.common.tooling.loremIpsum
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale

/**
 * # Text area
 *
 * Use a text area when the expected user input is more than a few words and could span multiple
 * lines. Text area has several unique functionalities not included in the text input, like the
 * resize handle, word counter and character counter.
 *
 * ## Implementation note:
 * As per Carbon's documentation, the text area component has a minimum height of 40px/2.5rem, but
 * regarding accessibility on Android, this value is revised to the Large text input size, as it
 * complies with accessibility.
 *
 * (From [Text input documentation](https://carbondesignsystem.com/components/text-input/usage/))
 *
 * @param label Text that informs the user about the content they need to enter in the field.
 * @param textFieldState The [TextFieldState] holding the text and selection of the field. Create it
 * with [rememberTextFieldState] and read the current text from [TextFieldState.text].
 * @param modifier Optional [Modifier] for this text area.
 * @param placeholderText Optional text that provides hints or examples of what to enter.
 * @param helperText Optional helper text is pertinent information that assists the user in
 * correctly completing a field. It is often used to explain the correct data format.
 * @param state The interactive state of the text area.
 * @param counter Word/character counter values to be displayed next to the label. The first value
 * is the current count and the second value is the maximum value.
 * @param keyboardOptions Software keyboard options that contains configuration such as
 * [androidx.compose.ui.text.input.KeyboardType] and [androidx.compose.ui.text.input.ImeAction].
 * @param onKeyboardAction Called when the user presses the action button of the software keyboard.
 * When `null`, the default behavior for the configured
 * [androidx.compose.ui.text.input.ImeAction] is applied.
 * @param maxLines The maximum height in terms of maximum number of visible lines. It is required
 * that 1 <= [minLines] <= [maxLines].
 * @param minLines The minimum height in terms of minimum number of visible lines. It is required
 * that 1 <= [minLines] <= [maxLines].
 * @param inputTransformation Optional [InputTransformation] applied to changes made by the user,
 * e.g. to filter or limit the typed characters. It's not applied to programmatic changes.
 * @param outputTransformation Optional [OutputTransformation] changing how the text is displayed
 * without changing the content of [textFieldState].
 * @param interactionSource The [MutableInteractionSource] representing the stream of
 * [androidx.compose.foundation.interaction.Interaction]s for this text area. You can create and
 * pass in your own remembered [MutableInteractionSource] if you want to observe
 * [androidx.compose.foundation.interaction.Interaction]s and customize the appearance / behavior of
 * this text area in different [androidx.compose.foundation.interaction.Interaction]s.
 */
@Composable
public fun TextArea(
    label: String,
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
    placeholderText: String = "",
    helperText: String = "",
    state: TextInputState = TextInputState.Enabled,
    counter: Pair<Int, Int>? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val theme = Carbon.theme
    val typography = Carbon.typography
    val colors = TextInputColors.colors()

    val fieldTextColor by colors.fieldTextColor(state = state)
    val fieldTextStyle by remember(fieldTextColor) {
        mutableStateOf(typography.bodyCompact01.copy(color = fieldTextColor))
    }

    BasicTextField(
        state = textFieldState,
        modifier = modifier,
        enabled = state != TextInputState.Disabled,
        readOnly = state == TextInputState.ReadOnly,
        inputTransformation = inputTransformation,
        textStyle = fieldTextStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.MultiLine(
            minHeightInLines = minLines,
            maxHeightInLines = maxLines
        ),
        interactionSource = interactionSource,
        cursorBrush = SolidColor(fieldTextColor),
        outputTransformation = outputTransformation,
        decorator = TextFieldDecorator { innerTextField ->
            inputDecorator(
                label = label,
                value = textFieldState.text.toString(),
                placeholderText = placeholderText,
                helperText = helperText,
                state = state,
                theme = theme,
                colors = colors,
                singleLine = false,
                interactionSource = interactionSource,
                counter = counter,
                trailingIcon = null
            )(innerTextField)
        }
    )
}

/**
 * # Text area
 *
 * Use a text area when the expected user input is more than a few words and could span multiple
 * lines. Text area has several unique functionalities not included in the text input, like the
 * resize handle, word counter and character counter.
 *
 * ## Implementation note:
 * As per Carbon's documentation, the text area component has a minimum height of 40px/2.5rem, but
 * regarding accessibility on Android, this value is revised to the Large text input size, as it
 * complies with accessibility.
 *
 * (From [Text input documentation](https://carbondesignsystem.com/components/text-input/usage/))
 *
 * @param label Text that informs the user about the content they need to enter in the field.
 * @param value The input [String] text to be shown in the text input.
 * @param onValueChange The callback that is triggered when the input service updates the text. An
 * updated text comes as a parameter of the callback
 * @param modifier Optional [Modifier] for this text input.
 * @param placeholderText Optionnal text that provides hints or examples of what to enter.
 * @param helperText Optional helper text is pertinent information that assists the user in
 * correctly completing a field. It is often used to explain the correct data format.
 * @param state The interactive state of the text input.
 * @param counter Word/character counter values to be displayed next to the label. The first value
 * is the current count and the second value is the maximum value.
 * @param keyboardOptions software keyboard options that contains configuration such as
 * [androidx.compose.ui.text.input.KeyboardType] and [androidx.compose.ui.text.input.ImeAction].
 * @param keyboardActions when the input service emits an IME action, the corresponding callback
 * is called. Note that this IME action may be different from what you specified in
 * [KeyboardOptions.imeAction].
 * @param maxLines the maximum height in terms of maximum number of visible lines. It is required
 * that 1 <= [minLines] <= [maxLines].
 * @param minLines the minimum height in terms of minimum number of visible lines. It is required
 * that 1 <= [minLines] <= [maxLines].
 * @param visualTransformation The visual transformation filter for changing the visual
 * representation of the input. By default no visual transformation is applied.
 * @param interactionSource the [MutableInteractionSource] representing the stream of
 * [androidx.compose.foundation.interaction.Interaction]s for this TextField. You can create and
 * pass in your own remembered [MutableInteractionSource] if you want to observe
 * [androidx.compose.foundation.interaction.Interaction]s and customize the appearance / behavior of
 * this TextField in different [androidx.compose.foundation.interaction.Interaction]s.
 */
@Deprecated(message = VALUE_BASED_INPUT_DEPRECATION_MESSAGE)
@Suppress("DEPRECATION")
@Composable
public fun TextArea(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String = "",
    helperText: String = "",
    state: TextInputState = TextInputState.Enabled,
    counter: Pair<Int, Int>? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val theme = Carbon.theme
    val typography = Carbon.typography
    val colors = TextInputColors.colors()

    val fieldTextColor by colors.fieldTextColor(state = state)
    val fieldTextStyle by remember(fieldTextColor) {
        mutableStateOf(typography.bodyCompact01.copy(color = fieldTextColor))
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = state != TextInputState.Disabled,
        readOnly = state == TextInputState.ReadOnly,
        textStyle = fieldTextStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = false,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.fieldTextColor(state = state).value),
        decorationBox = inputDecorator(
            label = label,
            value = value,
            placeholderText = placeholderText,
            helperText = helperText,
            state = state,
            theme = theme,
            colors = colors,
            singleLine = false,
            interactionSource = interactionSource,
            counter = counter,
            trailingIcon = null
        )
    )
}

// region Previews

@Preview
@Composable
private fun EmptyTextAreaPreview() {
    CarbonDesignSystem {
        TextArea(
            label = "Label",
            textFieldState = rememberTextFieldState(),
            modifier = Modifier.padding(SpacingScale.spacing03),
            placeholderText = "Placeholder",
            maxLines = 7
        )
    }
}

@Preview
@Composable
private fun TextAreaPreview(
    @PreviewParameter(TextInputStatePreviewParameterProvider::class) state: TextInputState
) {
    CarbonDesignSystem {
        TextArea(
            label = "Label",
            textFieldState = rememberTextFieldState(loremIpsum),
            modifier = Modifier.padding(SpacingScale.spacing03),
            placeholderText = "Placeholder",
            helperText = state.name,
            state = state,
            maxLines = 7
        )
    }
}

@Preview
@Composable
private fun TextAreaCounterPreview() {
    val textFieldState = rememberTextFieldState(loremIpsum)

    CarbonDesignSystem {
        TextArea(
            label = "Label",
            textFieldState = textFieldState,
            modifier = Modifier.padding(SpacingScale.spacing03),
            placeholderText = "Placeholder",
            helperText = "With counter",
            counter = textFieldState.text.split(" ").size to 100,
            maxLines = 7
        )
    }
}

// endregion
