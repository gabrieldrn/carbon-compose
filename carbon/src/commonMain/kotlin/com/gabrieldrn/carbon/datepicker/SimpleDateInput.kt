/*
 * Copyright 2026 Gabriel Derrien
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

package com.gabrieldrn.carbon.datepicker

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.common.semantics.readOnly
import com.gabrieldrn.carbon.textinput.TextInputColors
import com.gabrieldrn.carbon.textinput.TextInputState
import com.gabrieldrn.carbon.textinput.inputDecorator

/**
 * # Date picker - Simple
 *
 * Simple date inputs allow users to type a specific date directly into a text field. Unlike the
 * calendar date picker, this variant has no calendar menu popup. The placeholder text should
 * indicate the expected date format to guide the user.
 *
 * ## Compose implementation
 * The component delegates date parsing and formatting to a [SimpleDateInputState]. Carbon offers
 * two implementations of this state:
 * - [rememberMemorableSimpleDateInputState] for precise dates (day, month and year).
 * - [rememberApproximateSimpleDateInputState] for approximate dates (month and year only).
 * Use the [inputState] parameter to reflect validation results
 * (e.g. [com.gabrieldrn.carbon.textinput.TextInputState.Error]) after checking the validity
 * callback passed to the remember* function.
 *
 * Text typed by the user is parsed by [state], and setting [SimpleDateInputState.selectedDate]
 * writes the formatted date into [textFieldState].
 *
 * (From [Date picker documentation](https://carbondesignsystem.com/components/date-picker/usage/#simple-date-input))
 *
 * @param T Date data type, determined by [SimpleDateInputState]. Most common types usually come
 * from `kotlinx.datetime`: [kotlinx.datetime.LocalDate] for "memorable" dates, and
 * [kotlinx.datetime.YearMonth] for approximate ones.
 * @param state A [SimpleDateInputState] that controls this component, holding the currently
 * selected date and the logic to parse typed input.
 * @param label Text that informs the user about the content they need to type in the field.
 * @param textFieldState The [TextFieldState] holding the text and selection of the field. Create it
 * with [rememberTextFieldState], initialized with the formatted initial date if any.
 * @param modifier Optional [Modifier] for this component.
 * @param placeholderText Optional hint text displayed when the field is empty, typically used to
 * convey the expected date format (e.g. `"mm/dd/yyyy"`).
 * @param helperText Optional helper text displayed below the field to assist the user in entering
 * the correct date format.
 * @param inputState The interactive state of the text field, such as
 * [com.gabrieldrn.carbon.textinput.TextInputState.Enabled],
 * [com.gabrieldrn.carbon.textinput.TextInputState.Error], or
 * [com.gabrieldrn.carbon.textinput.TextInputState.Disabled].
 * @param keyboardOptions Software keyboard options that contain configuration such as
 * [androidx.compose.ui.text.input.KeyboardType] and [androidx.compose.ui.text.input.ImeAction].
 * @param onKeyboardAction Called when the user presses the action button of the software keyboard.
 * When `null`, the default behavior for the configured
 * [androidx.compose.ui.text.input.ImeAction] is applied.
 * @param interactionSource The [MutableInteractionSource] representing the stream of
 * [androidx.compose.foundation.interaction.Interaction]s for this text field. You can create and
 * pass in your own remembered [MutableInteractionSource] if you want to observe interactions and
 * customize the appearance or behavior of this field in different interaction states.
 */
@Composable
public fun <T> SimpleDateInput(
    state: SimpleDateInputState<T>,
    label: String,
    textFieldState: TextFieldState,
    modifier: Modifier = Modifier,
    placeholderText: String = "",
    helperText: String = "",
    inputState: TextInputState = TextInputState.Enabled,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val theme = Carbon.theme
    val typography = Carbon.typography
    val colors = TextInputColors.colors()

    val sync = rememberDateTextFieldSync(textFieldState, state::updateFieldValue)
    state.updateFieldCallback = sync::updateField

    val fieldTextColor by colors.fieldTextColor(state = inputState)
    val fieldTextStyle by remember(fieldTextColor) {
        mutableStateOf(typography.bodyCompact01.copy(color = fieldTextColor))
    }

    BasicTextField(
        state = textFieldState,
        modifier = modifier.simpleDateInputSemantics(inputState, interactionSource),
        enabled = inputState != TextInputState.Disabled,
        readOnly = inputState == TextInputState.ReadOnly,
        inputTransformation = sync.inputTransformation,
        textStyle = fieldTextStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.SingleLine,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(fieldTextColor),
        decorator = TextFieldDecorator { innerTextField ->
            inputDecorator(
                label = label,
                value = textFieldState.text.toString(),
                placeholderText = placeholderText,
                helperText = helperText,
                state = inputState,
                theme = theme,
                colors = colors,
                singleLine = true,
                interactionSource = interactionSource,
                counter = null,
                trailingIcon = null,
            )(innerTextField)
        }
    )
}

private fun Modifier.simpleDateInputSemantics(
    inputState: TextInputState,
    interactionSource: MutableInteractionSource
): Modifier = then(
    when (inputState) {
        TextInputState.Disabled -> Modifier.semantics(mergeDescendants = true) {
            role = Role.ValuePicker
            disabled()
        }
        TextInputState.ReadOnly -> Modifier.readOnly(
            role = Role.ValuePicker,
            interactionSource = interactionSource,
            mergeDescendants = true
        )
        else -> Modifier
    }
)

// region Previews

@Preview
@Composable
private fun SimpleDateInputPreview() {
    CarbonDesignSystem {
        SimpleDateInput(
            state = rememberMemorableSimpleDateInputState(),
            label = "Date input",
            placeholderText = "dd/mm/yyyy",
            textFieldState = rememberTextFieldState(),
        )
    }
}

// endregion
