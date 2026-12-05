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

import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.rememberVectorPainter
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.common.semantics.readOnly
import com.gabrieldrn.carbon.foundation.misc.Adaptation
import com.gabrieldrn.carbon.foundation.misc.LocalCarbonAdaptation
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale
import com.gabrieldrn.carbon.icons.calendarIcon
import com.gabrieldrn.carbon.textinput.ClickableTrailingIcon
import com.gabrieldrn.carbon.textinput.InputStateIcon
import com.gabrieldrn.carbon.textinput.TextInputColors
import com.gabrieldrn.carbon.textinput.TextInputState
import com.gabrieldrn.carbon.textinput.inputDecorator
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
 * highlighted as the range.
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
 * @param startValue The input [String] text to be shown in the start text input.
 * @param endValue The input [String] text to be shown in the end text input.
 * @param expanded Whether the calendar menu is currently expanded.
 * @param onStartValueChange Callback triggered when the input service updates the start text.
 * @param onEndValueChange Callback triggered when the input service updates the end text.
 * @param onExpandedChange Callback triggered when the expanded state of the calendar menu should be
 * changed.
 * @param onDismissRequest Callback triggered when the calendar menu should be dismissed.
 * @param modifier Optional [Modifier] for this component.
 * @param startPlaceholderText Optional text that provides hints or examples for the start field.
 * @param endPlaceholderText Optional text that provides hints or examples for the end field.
 * @param helperText Optional helper text displayed below the fields, often used to explain the
 * correct data format.
 * @param inputState The interactive state of the text inputs.
 * @param keyboardOptions Software keyboard options that contains configuration such as
 * [androidx.compose.ui.text.input.KeyboardType] and [androidx.compose.ui.text.input.ImeAction].
 * @param keyboardActions When the input service emits an IME action, the corresponding callback
 * is called.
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
    startValue: String,
    endValue: String,
    expanded: Boolean,
    onStartValueChange: (String) -> Unit,
    onEndValueChange: (String) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    startPlaceholderText: String = "",
    endPlaceholderText: String = "",
    helperText: String = "",
    inputState: TextInputState = TextInputState.Enabled,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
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

    datePickerState.updateStartFieldCallback = onStartValueChange
    datePickerState.updateEndFieldCallback = onEndValueChange

    @Composable
    fun StartField(fieldModifier: Modifier) {
        RangeDateField(
            value = startValue,
            label = startLabel,
            placeholderText = startPlaceholderText,
            helperText = helperText,
            onFieldValueChange = datePickerState::updateStartFieldValue,
            inputState = inputState,
            colors = colors,
            interactiveIcon = isTouchscreen,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = startInteractionSource,
            onExpandedChange = onExpandedChange,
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
        RangeDateField(
            value = endValue,
            label = endLabel,
            placeholderText = endPlaceholderText,
            helperText = helperText,
            onFieldValueChange = datePickerState::updateEndFieldValue,
            inputState = inputState,
            colors = colors,
            interactiveIcon = isTouchscreen,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = endInteractionSource,
            onExpandedChange = onExpandedChange,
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

@Composable
private fun RangeDateField(
    value: String,
    label: String,
    placeholderText: String,
    helperText: String,
    onFieldValueChange: (String) -> Unit,
    inputState: TextInputState,
    colors: TextInputColors,
    interactiveIcon: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    interactionSource: MutableInteractionSource,
    onExpandedChange: (Boolean) -> Unit,
    testTag: String,
    popup: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = Carbon.theme
    val typography = Carbon.typography

    val fieldTextColor by colors.fieldTextColor(state = inputState)
    val fieldTextStyle by remember(fieldTextColor) {
        mutableStateOf(typography.bodyCompact01.copy(color = fieldTextColor))
    }

    BasicTextField(
        value = value,
        onValueChange = onFieldValueChange,
        modifier = modifier
            .testTag(testTag)
            .then(
                when (inputState) {
                    TextInputState.Enabled,
                    TextInputState.Warning,
                    TextInputState.Error -> Modifier
                        .onFocusEvent {
                            if (it.isFocused) onExpandedChange(true)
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
            ),
        enabled = inputState != TextInputState.Disabled,
        readOnly = inputState == TextInputState.ReadOnly,
        textStyle = fieldTextStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = true,
        maxLines = 1,
        minLines = 1,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(fieldTextColor),
        decorationBox = inputDecorator(
            label = label,
            value = value,
            placeholderText = placeholderText,
            helperText = helperText,
            state = inputState,
            theme = theme,
            colors = colors,
            singleLine = true,
            interactionSource = interactionSource,
            counter = null,
            // On non-touchscreen adaptations the calendar icon is placed in the (non-interactive)
            // state-icon slot instead of a trailing IconButton. This mirrors the dropdown field's
            // chevron spacing and frees horizontal room for the editable date value.
            stateIcon = if (interactiveIcon) {
                { InputStateIcon(state = inputState) }
            } else {
                {
                    if (inputState == TextInputState.Error ||
                        inputState == TextInputState.Warning
                    ) {
                        InputStateIcon(state = inputState)
                    } else {
                        StaticCalendarIcon(isEnabled = inputState != TextInputState.Disabled)
                    }
                }
            },
            trailingIcon = if (interactiveIcon) {
                {
                    ClickableTrailingIcon(
                        icon = calendarIcon,
                        isEnabled = inputState != TextInputState.Disabled &&
                            inputState != TextInputState.ReadOnly,
                        onClick = { onExpandedChange(true) }
                    )
                }
            } else {
                null
            },
            popup = popup
        )
    )
}

/**
 * A non-interactive calendar icon shown in the state-icon slot of a range date field on
 * non-touchscreen adaptations, where the calendar menu is opened by focusing the field rather than
 * tapping the icon. The enclosing field slot already provides the surrounding spacing.
 */
@Composable
private fun StaticCalendarIcon(isEnabled: Boolean) {
    Image(
        painter = rememberVectorPainter(calendarIcon),
        contentDescription = null,
        colorFilter = ColorFilter.tint(
            if (isEnabled) Carbon.theme.iconPrimary else Carbon.theme.iconDisabled
        ),
        modifier = Modifier.size(16.dp)
    )
}

@Composable
private fun <T> RangeCalendarPopup(
    datePickerState: CalendarRangeDatePickerState<T>,
    calendar: CalendarMenuData<T>,
    dayOfWeekNames: DayOfWeekNames,
    onExpandedChange: (Boolean) -> Unit,
    onDismissRequest: () -> Unit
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
            calendar = calendar,
            today = datePickerState.today,
            selectableDates = datePickerState.selectableDates,
            onDayClicked = {
                if (datePickerState.onDaySelected(it)) {
                    onExpandedChange(false)
                }
            },
            onLoadPreviousMonth = datePickerState::onLoadPreviousMonth,
            onLoadNextMonth = datePickerState::onLoadNextMonth,
            onLoadPreviousYear = datePickerState::onLoadPreviousYear,
            onLoadNextYear = datePickerState::onLoadNextYear,
            dayOfWeekNames = dayOfWeekNames,
            rangeRoleProvider = datePickerState::rangeRoleOf,
            onDayHovered = { datePickerState.previewEndDate = it },
            modifier = Modifier.testTag(CalendarDatePickerTestTags.RANGE_MENU)
        )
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

        var startValue by remember {
            mutableStateOf(datePickerState.selectedStartDate?.let(dateFormat::format) ?: "")
        }
        var endValue by remember {
            mutableStateOf(datePickerState.selectedEndDate?.let(dateFormat::format) ?: "")
        }

        CalendarRangeDatePicker(
            datePickerState = datePickerState,
            startLabel = "Start date",
            endLabel = "End date",
            startValue = startValue,
            endValue = endValue,
            expanded = false,
            onStartValueChange = { startValue = it },
            onEndValueChange = { endValue = it },
            onExpandedChange = {},
            onDismissRequest = {}
        )
    }
}

// endregion
