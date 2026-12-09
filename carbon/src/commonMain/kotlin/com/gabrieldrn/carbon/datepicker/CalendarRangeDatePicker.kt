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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.foundation.misc.Adaptation
import com.gabrieldrn.carbon.foundation.misc.LocalCarbonAdaptation
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale
import com.gabrieldrn.carbon.textinput.TextInputColors
import com.gabrieldrn.carbon.textinput.TextInputState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.char

/**
 * # Date picker - Calendar - Date range
 *
 * Calendar pickers default to showing today's date when opened and only one month is shown at a
 * time. Calendar pickers allow users to navigate through months and years, however they work best
 * when used for recent or near future dates.
 *
 * ## About the variant
 * In a date range picker a user selects a start and an end date, either by manually typing them in
 * the two text fields or by picking them from the shared calendar menu. The first calendar
 * selection sets the start date, the second sets the end date, and the days in-between are
 * highlighted as the range. Once a range is selected, opening the calendar from one of the fields
 * only edits the date of that field.
 *
 * ## Compose implementation
 * This composable delegates date parsing, formatting and range computation to a
 * [CalendarRangeDatePickerState] that also manages the displayed month in a popup. A default
 * implementation of this state object is available with [rememberCalendarRangeDatePickerState],
 * using date data types from [kotlinx.datetime].
 *
 * (From [Date picker documentation](https://carbondesignsystem.com/components/date-picker/usage/#calendar-pickers))
 *
 * @param T Date data type, determined by [CalendarRangeDatePickerState].
 * @param datePickerState A [CalendarRangeDatePickerState] that is used to control the state of the
 * date range picker.
 * @param startLabel Text that informs the user about the start date field.
 * @param endLabel Text that informs the user about the end date field.
 * @param startTextFieldState The [TextFieldState] holding the text of the start date field. Create
 * it with [rememberTextFieldState], initialized with the formatted initial start date if any. Text
 * typed by the user is parsed by [datePickerState], and selecting a start date writes the formatted
 * date into it.
 * @param endTextFieldState The [TextFieldState] holding the text of the end date field, behaving
 * like [startTextFieldState] for the end date.
 * @param expanded Whether the calendar menu is currently expanded.
 * @param onExpandedChange Callback triggered when the expanded state of the calendar menu should be
 * changed.
 * @param onDismissRequest Callback triggered when the calendar menu should be dismissed.
 * @param modifier Optional [Modifier] for this component.
 * @param startPlaceholderText Optional text that provides hints or examples for the start field.
 * @param endPlaceholderText Optional text that provides hints or examples for the end field.
 * @param startHelperText Optional helper text displayed below the start field, often used to
 * explain the correct data format. Also used as the error or warning message of the start field.
 * @param endHelperText Optional helper text displayed below the end field, often used to explain
 * the correct data format. Also used as the error or warning message of the end field.
 * @param startInputState The interactive state of the start text input. Set it independently of
 * [endInputState] so that only the field triggering an error or warning is marked.
 * @param endInputState The interactive state of the end text input.
 * @param keyboardOptions Software keyboard options that contains configuration such as
 * [androidx.compose.ui.text.input.KeyboardType] and [androidx.compose.ui.text.input.ImeAction].
 * @param onKeyboardAction Called when the user presses the action button of the software keyboard.
 * When `null`, the default behavior for the configured
 * [androidx.compose.ui.text.input.ImeAction] is applied.
 * @param dayOfWeekNames Object providing the names of the days of the week to be displayed in the
 * calendar.
 * @param startInteractionSource The [MutableInteractionSource] for the start text field.
 * @param endInteractionSource The [MutableInteractionSource] for the end text field.
 */
@Composable
public fun <T> CalendarRangeDatePicker(
    datePickerState: CalendarRangeDatePickerState<T>,
    startLabel: String,
    endLabel: String,
    startTextFieldState: TextFieldState,
    endTextFieldState: TextFieldState,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    startPlaceholderText: String = "",
    endPlaceholderText: String = "",
    startHelperText: String = "",
    endHelperText: String = "",
    startInputState: TextInputState = TextInputState.Enabled,
    endInputState: TextInputState = TextInputState.Enabled,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    dayOfWeekNames: DayOfWeekNames = DayOfWeekNames.ENGLISH_ABBREVIATED,
    startInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    endInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val colors = TextInputColors.colors()
    val calendar by datePickerState.calendarMenuData

    // On touchscreens the fields are stacked and keep an actionable calendar icon that opens the
    // menu on tap. On other adaptations the fields sit side by side, so the calendar icon is purely
    // decorative (non-interactive) to leave room for the editable date value, and the menu is
    // opened by focusing a field.
    val isTouchscreen = LocalCarbonAdaptation.current == Adaptation.Touchscreens

    // Opening the menu from a field targets its endpoint, so that once a range is selected a new
    // calendar selection only edits the endpoint of the field that was clicked.
    fun expandFrom(endpoint: DateRangeEndpoint): (Boolean) -> Unit = { expand ->
        if (expand) datePickerState.activeEndpoint = endpoint
        onExpandedChange(expand)
    }

    @Composable
    fun StartField(fieldModifier: Modifier) {
        CalendarRangeDatePickerField(
            textFieldState = startTextFieldState,
            label = startLabel,
            placeholderText = startPlaceholderText,
            helperText = startHelperText,
            onUserInput = datePickerState::updateStartFieldValue,
            onFieldCallbackChange = { datePickerState.updateStartFieldCallback = it },
            inputState = startInputState,
            colors = colors,
            interactiveIcon = isTouchscreen,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            interactionSource = startInteractionSource,
            onExpandedChange = expandFrom(DateRangeEndpoint.Start),
            testTag = CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START,
            modifier = fieldModifier,
            popup = {
                if (expanded) {
                    RangeCalendarPopup(
                        datePickerState = datePickerState,
                        calendar = calendar,
                        dayOfWeekNames = dayOfWeekNames,
                        onExpandedChange = onExpandedChange,
                        onDismissRequest = onDismissRequest
                    )
                }
            }
        )
    }

    @Composable
    fun EndField(fieldModifier: Modifier) {
        CalendarRangeDatePickerField(
            textFieldState = endTextFieldState,
            label = endLabel,
            placeholderText = endPlaceholderText,
            helperText = endHelperText,
            onUserInput = datePickerState::updateEndFieldValue,
            onFieldCallbackChange = { datePickerState.updateEndFieldCallback = it },
            inputState = endInputState,
            colors = colors,
            interactiveIcon = isTouchscreen,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            interactionSource = endInteractionSource,
            onExpandedChange = expandFrom(DateRangeEndpoint.End),
            testTag = CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END,
            modifier = fieldModifier,
            popup = {}
        )
    }

    if (isTouchscreen) {
        Column(
            modifier = modifier.width(calendarMenuWidth),
            verticalArrangement = Arrangement.spacedBy(SpacingScale.spacing03)
        ) {
            StartField(Modifier.fillMaxWidth())
            EndField(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = modifier.width(calendarMenuWidth),
            horizontalArrangement = Arrangement.spacedBy(SpacingScale.spacing01)
        ) {
            StartField(Modifier.weight(1f))
            EndField(Modifier.weight(1f))
        }
    }
}

// region Previews

@Preview
@Composable
private fun CalendarRangeDatePickerPreview() {
    CarbonDesignSystem {
        val today = LocalDate(2024, 6, 1)
        val dateFormat = LocalDate.Format { year(); char('/'); monthNumber(); char('/'); day() }

        val datePickerState = rememberCalendarRangeDatePickerState(
            today = today,
            initialStartDate = today,
            initialEndDate = LocalDate(2024, 6, 8),
            dateFormat = dateFormat
        )

        CalendarRangeDatePicker(
            datePickerState = datePickerState,
            startLabel = "Start date",
            endLabel = "End date",
            startTextFieldState = rememberTextFieldState(dateFormat.format(today)),
            endTextFieldState = rememberTextFieldState(dateFormat.format(LocalDate(2024, 6, 8))),
            expanded = false,
            onExpandedChange = {},
            onDismissRequest = {}
        )
    }
}

// endregion
