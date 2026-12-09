/*
 * Copyright 2025 Gabriel Derrien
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.requestFocus
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.common.semantics.readOnly
import com.gabrieldrn.carbon.icons.calendarIcon
import com.gabrieldrn.carbon.textinput.ClickableTrailingIcon
import com.gabrieldrn.carbon.textinput.TextInputColors
import com.gabrieldrn.carbon.textinput.TextInputState
import com.gabrieldrn.carbon.textinput.inputDecorator
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.char

/**
 * # Date picker - Calendar - Single date
 *
 * Calendar pickers default to showing today’s date when opened and only one month is shown at a
 * time. Calendar pickers allow users to navigate through months and years, however they work best
 * when used for recent or near future dates. If a user needs to input a far distant or future date
 * consider having the calendar default open to a more convenient day.
 *
 * ## About the variant
 * In a single date picker a user has the option to either manually input a date in the text field
 * or select one specific date from the menu calendar. It requires a day, month, and year to be
 * selected.
 *
 * ## Compose implementation
 * This composable delegates date parsing and formatting to a [CalendarDatePickerState] that also
 * manage the displayed month in a popup.
 * A default implementation of this state object is available with
 * [rememberCalendarDatePickerState], using date data types from [kotlinx.datetime].
 *
 * (From [Date picker documentation](https://carbondesignsystem.com/components/date-picker/usage/#calendar-pickers))
 *
 * @param T Date data type, determined by [CalendarDatePickerState].
 * @param datePickerState A [CalendarDatePickerState] that is used to control the state of the
 * date picker.
 * @param label Text that informs the user about the content they need to type in the field.
 * @param textFieldState The [TextFieldState] holding the text and selection of the field. Create it
 * with [rememberTextFieldState], initialized with the formatted initial date if any. Text typed by
 * the user is parsed by [datePickerState], and selecting a date writes the formatted date into it.
 * @param expanded Whether the calendar menu is currently expanded.
 * @param onExpandedChange Callback triggered when the expanded state of the calendar menu should be
 * changed.
 * @param onDismissRequest Callback triggered when the calendar menu should be dismissed.
 * @param modifier Optional [Modifier] for this text input.
 * @param placeholderText Optional text that provides hints or examples of what to type.
 * @param helperText Optional helper text is pertinent information that assists the user in
 * correctly completing a field. It is often used to explain the correct data format.
 * @param inputState The interactive state of the text input.
 * @param keyboardOptions Software keyboard options that contains configuration such as
 * [androidx.compose.ui.text.input.KeyboardType] and [androidx.compose.ui.text.input.ImeAction].
 * @param onKeyboardAction Called when the user presses the action button of the software keyboard.
 * When `null`, the default behavior for the configured
 * [androidx.compose.ui.text.input.ImeAction] is applied.
 * @param dayOfWeekNames Object providing the names of the days of the week to be displayed in the
 * calendar.
 * @param interactionSource The [MutableInteractionSource] representing the stream of
 * [androidx.compose.foundation.interaction.Interaction]s for this TextField. You can create and
 * pass in your own remembered [MutableInteractionSource] if you want to observe
 * [androidx.compose.foundation.interaction.Interaction]s and customize the appearance / behavior of
 * this TextField in different [androidx.compose.foundation.interaction.Interaction]s.
 */
@Composable
public fun <T> CalendarDatePicker(
    datePickerState: CalendarDatePickerState<T>,
    label: String,
    textFieldState: TextFieldState,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    placeholderText: String = "",
    helperText: String = "",
    inputState: TextInputState = TextInputState.Enabled,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    dayOfWeekNames: DayOfWeekNames = DayOfWeekNames.ENGLISH_ABBREVIATED,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val theme = Carbon.theme
    val typography = Carbon.typography
    val colors = TextInputColors.colors()

    val sync = rememberDateTextFieldSync(textFieldState, datePickerState::updateFieldValue)
    datePickerState.updateFieldCallback = sync::updateField

    val fieldTextColor by colors.fieldTextColor(state = inputState)
    val fieldTextStyle by remember(fieldTextColor) {
        mutableStateOf(typography.bodyCompact01.copy(color = fieldTextColor))
    }

    BasicTextField(
        state = textFieldState,
        modifier = modifier.calendarDatePickerField(
            inputState = inputState,
            interactionSource = interactionSource,
            onExpandedChange = onExpandedChange
        ),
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
                trailingIcon = { CalendarTrailingIcon(inputState, onExpandedChange) },
                popup = {
                    if (expanded) {
                        CalendarPopup(
                            datePickerState = datePickerState,
                            dayOfWeekNames = dayOfWeekNames,
                            onExpandedChange = onExpandedChange,
                            onDismissRequest = onDismissRequest
                        )
                    }
                }
            )(innerTextField)
        }
    )
}

private fun Modifier.calendarDatePickerField(
    inputState: TextInputState,
    interactionSource: MutableInteractionSource,
    onExpandedChange: (Boolean) -> Unit,
): Modifier = this
    .testTag(CalendarDatePickerTestTags.TEXT_FIELD)
    .width(calendarMenuWidth)
    .then(
        when (inputState) {
            TextInputState.Enabled,
            TextInputState.Warning,
            TextInputState.Error -> Modifier
                .onFocusChanged {
                    onExpandedChange(it.isFocused)
                }
                .semantics(mergeDescendants = true) {
                    requestFocus {
                        onExpandedChange(true)
                        true
                    }
                }
            TextInputState.Disabled -> Modifier.semantics {
                role = Role.ValuePicker
                disabled()
            }
            TextInputState.ReadOnly -> Modifier.readOnly(
                role = Role.ValuePicker,
                interactionSource = interactionSource,
                mergeDescendants = true
            )
        }
    )

@Composable
internal fun CalendarTrailingIcon(
    inputState: TextInputState,
    onExpandedChange: (Boolean) -> Unit,
) {
    ClickableTrailingIcon(
        icon = calendarIcon,
        isEnabled = inputState != TextInputState.Disabled &&
            inputState != TextInputState.ReadOnly,
        onClick = { onExpandedChange(true) }
    )
}

@Composable
private fun <T> CalendarPopup(
    datePickerState: CalendarDatePickerState<T>,
    dayOfWeekNames: DayOfWeekNames,
    onExpandedChange: (Boolean) -> Unit,
    onDismissRequest: () -> Unit,
) {
    Popup(
        popupPositionProvider = object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset = IntOffset(
                x = anchorBounds.left,
                y = anchorBounds.top + anchorBounds.height
            )
        },
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        CalendarMenu(
            datePickerState = datePickerState,
            onDayClicked = {
                datePickerState.selectedDate = it
                onExpandedChange(false)
            },
            dayOfWeekNames = dayOfWeekNames,
            modifier = Modifier
                .testTag(CalendarDatePickerTestTags.MENU)
        )
    }
}

// region Previews

@Preview
@Composable
private fun CalendarDatePickerPreview() {
    CarbonDesignSystem {
        val today = LocalDate(2024, 6, 1)
        val dateFormat = LocalDate.Format { year(); char('/'); monthNumber(); char('/'); day() }

        val datePickerState = rememberCalendarDatePickerState(
            today = today,
            initialSelectedDate = today,
            dateFormat = dateFormat
        )

        CalendarDatePicker(
            datePickerState = datePickerState,
            label = "Select a date",
            textFieldState = rememberTextFieldState(dateFormat.format(today)),
            expanded = false,
            onExpandedChange = {},
            onDismissRequest = {}
        )
    }
}

// endregion
