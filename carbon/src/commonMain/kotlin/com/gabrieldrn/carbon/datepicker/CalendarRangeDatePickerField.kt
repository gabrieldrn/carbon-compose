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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.requestFocus
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.common.semantics.readOnly
import com.gabrieldrn.carbon.icons.calendarIcon
import com.gabrieldrn.carbon.textinput.InputStateIcon
import com.gabrieldrn.carbon.textinput.TextInputColors
import com.gabrieldrn.carbon.textinput.TextInputState
import com.gabrieldrn.carbon.textinput.inputDecorator
import kotlinx.datetime.format.DayOfWeekNames

/**
 * A single text field of a [CalendarRangeDatePicker] (either the start or the end date field).
 *
 * On touchscreens ([interactiveIcon] = true) the field shows a clickable calendar trailing icon
 * that opens the calendar menu. On other adaptations, the calendar icon is decorative and the menu
 * is opened by focusing the field.
 */
@Composable
internal fun CalendarRangeDatePickerField(
    textFieldState: TextFieldState,
    label: String,
    placeholderText: String,
    helperText: String,
    onUserInput: (String) -> Unit,
    onFieldCallbackChange: ((String) -> Unit) -> Unit,
    inputState: TextInputState,
    colors: TextInputColors,
    interactiveIcon: Boolean,
    keyboardOptions: KeyboardOptions,
    onKeyboardAction: KeyboardActionHandler?,
    interactionSource: MutableInteractionSource,
    onExpandedChange: (Boolean) -> Unit,
    testTag: String,
    popup: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = Carbon.theme
    val typography = Carbon.typography

    val sync = rememberDateTextFieldSync(textFieldState, onUserInput)
    onFieldCallbackChange(sync::updateField)

    val fieldTextColor by colors.fieldTextColor(state = inputState)
    val fieldTextStyle by remember(fieldTextColor) {
        mutableStateOf(typography.bodyCompact01.copy(color = fieldTextColor))
    }

    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val expandMenu = remember { { currentOnExpandedChange(true) } }

    BasicTextField(
        state = textFieldState,
        modifier = modifier
            .testTag(testTag)
            .then(
                when (inputState) {
                    TextInputState.Enabled,
                    TextInputState.Warning,
                    TextInputState.Error -> Modifier
                        // onFocusChanged rather than onFocusEvent: the latter is re-dispatched on
                        // every focus invalidation (e.g. a recomposition after the menu closes),
                        // which would immediately reopen the menu from the still-focused field.
                        .onFocusChanged {
                            if (it.isFocused) onExpandedChange(true)
                        }
                        .expandOnTap(onTap = expandMenu)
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
                stateIcon = { RangeFieldStateIcon(inputState, interactiveIcon) },
                trailingIcon = if (interactiveIcon) {
                    { CalendarTrailingIcon(inputState, onExpandedChange) }
                } else {
                    null
                },
                popup = popup
            )(innerTextField)
        }
    )
}

/**
 * State-icon slot of a range date field. On non-touchscreen adaptations ([interactiveIcon] = false)
 * the calendar icon is placed in this (non-interactive) slot instead of a trailing IconButton,
 * unless an error or warning icon must be shown. This mirrors the dropdown field's chevron spacing
 * and frees horizontal room for the editable date value.
 */
@Composable
private fun RangeFieldStateIcon(inputState: TextInputState, interactiveIcon: Boolean) {
    if (interactiveIcon ||
        inputState == TextInputState.Error ||
        inputState == TextInputState.Warning
    ) {
        InputStateIcon(state = inputState)
    } else {
        StaticCalendarIcon(isEnabled = inputState != TextInputState.Disabled)
    }
}

/**
 * Calls [onTap] on every tap on the field.
 *
 * Focusing the field opens the calendar menu only once: tapping a field that is already focused
 * doesn't change its focus state, so once the menu is dismissed it couldn't be reopened by tapping
 * the field again. The tap is observed in the [PointerEventPass.Initial] pass without being
 * consumed, leaving the text field's own gesture handling untouched.
 */
private fun Modifier.expandOnTap(onTap: () -> Unit): Modifier =
    pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(pass = PointerEventPass.Initial)
            if (waitForUpOrCancellation(pass = PointerEventPass.Initial) != null) onTap()
        }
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

/**
 * Popup anchored below a [CalendarRangeDatePickerField] hosting the shared range [CalendarMenu].
 */
@Composable
internal fun <T> RangeCalendarPopup(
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
            onDayHovered = { datePickerState.previewDate = it },
            modifier = Modifier.testTag(CalendarDatePickerTestTags.RANGE_MENU)
        )
    }
}
