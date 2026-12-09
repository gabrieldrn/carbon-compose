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

import androidx.compose.ui.test.performTextReplacement
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.textinput.TextInputState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class CalendarDatePickerTest {

    private val today = LocalDate(2025, 1, 1)

    private val dateFormat = LocalDate.Format {
        year(); char('/'); monthNumber(); char('/'); day()
    }

    @Test
    fun calendarDatePicker_default_validateLayout() = runComposeUiTest {
        setContent {
            CarbonDesignSystem {
                CalendarDatePicker(
                    datePickerState = rememberCalendarDatePickerState(
                        today = today,
                        dateFormat = dateFormat
                    ),
                    label = "Select date",
                    textFieldState = rememberTextFieldState(),
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                    modifier = Modifier.testTag("DatePicker")
                )
            }
        }

        onNodeWithTag(CalendarDatePickerTestTags.MENU)
            .assertDoesNotExist()
    }

    @Test
    fun calendarDatePicker_whenValidDateEntered_validateParsing() = runComposeUiTest {
        var fieldValidationResult: Boolean? = null
        var datePickerState: CalendarDatePickerState<LocalDate>? = null
        val fieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                datePickerState = rememberCalendarDatePickerState(
                    today = today,
                    initialSelectedDate = null,
                    dateFormat = dateFormat,
                    selectableDates = { true },
                    onFieldValidation = remember { { fieldValidationResult = it } }
                )
                CalendarDatePicker(
                    datePickerState = datePickerState,
                    label = "Select date",
                    textFieldState = fieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        val validDateString = "2024/06/15"

        datePickerState?.updateFieldValue(validDateString)

        waitForIdle()

        assertEquals(
            fieldValidationResult,
            true,
            "Valid date should be parsed successfully")
        assertEquals(LocalDate(2024, 6, 15), datePickerState?.selectedDate)
        assertEquals(validDateString, fieldState.text.toString())
    }

    @Test
    fun calendarDatePicker_whenInvalidDateEntered_validateError() = runComposeUiTest {
        var fieldValidationResult: Boolean? = null
        var datePickerState: CalendarDatePickerState<LocalDate>? = null
        val fieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                datePickerState = rememberCalendarDatePickerState(
                    today = today,
                    initialSelectedDate = null,
                    dateFormat = dateFormat,
                    selectableDates = { true },
                    onFieldValidation = remember { { fieldValidationResult = it } }
                )
                CalendarDatePicker(
                    datePickerState = datePickerState,
                    label = "Select date",
                    textFieldState = fieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        val invalidDateString = "invalid/date"

        runOnIdle {
            datePickerState?.updateFieldValue(invalidDateString)
        }

        waitForIdle()

        assertNotEquals(
            fieldValidationResult,
            true,
            "Invalid date should fail validation"
        )
        assertNull(
            datePickerState?.selectedDate,
            "Selected date should remain null for invalid input"
        )
        assertEquals(
            invalidDateString,
            fieldState.text.toString(),
            "Field value should still be updated")
    }

    @Test
    fun calendarDatePicker_withInitialDate_validateDisplay() = runComposeUiTest {
        val initialDate = LocalDate(2024, 3, 20)
        var datePickerState: CalendarDatePickerState<LocalDate>? = null
        val fieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                datePickerState = rememberCalendarDatePickerState(
                    today = today,
                    initialSelectedDate = initialDate,
                    dateFormat = dateFormat,
                    selectableDates = { true }
                )
                remember {
                    fieldState.setTextAndPlaceCursorAtEnd(
                        datePickerState.selectedDate?.let { dateFormat.format(it) } ?: ""
                    )
                }
                CalendarDatePicker(
                    datePickerState = datePickerState,
                    label = "Select date",
                    textFieldState = fieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        waitForIdle()

        assertEquals(initialDate, datePickerState?.selectedDate)
        assertEquals("2024/03/20", fieldState.text.toString())
    }

    @Test
    fun calendarDatePicker_disabled_validateState() = runComposeUiTest {
        setContent {
            CarbonDesignSystem {
                CalendarDatePicker(
                    datePickerState = rememberCalendarDatePickerState(
                        today = today,
                        dateFormat = dateFormat
                    ),
                    label = "Select date",
                    textFieldState = rememberTextFieldState(),
                    expanded = false,
                    inputState = TextInputState.Disabled,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        onNodeWithTag(CalendarDatePickerTestTags.TEXT_FIELD)
            .assertExists()
            .assertIsNotEnabled()
    }

    @Test
    fun calendarDatePicker_whenConfirmDateChangeReturnsFalse_validateDateNotChanged() = runComposeUiTest {
        val initialDate = LocalDate(2024, 1, 1)
        var datePickerState: CalendarDatePickerState<LocalDate>? = null
        val fieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                datePickerState = rememberCalendarDatePickerState(
                    today = today,
                    initialSelectedDate = initialDate,
                    dateFormat = dateFormat,
                    selectableDates = { false } // Never confirm date changes
                )
                remember {
                    fieldState.setTextAndPlaceCursorAtEnd(
                        datePickerState.selectedDate?.let { dateFormat.format(it) } ?: ""
                    )
                }
                CalendarDatePicker(
                    datePickerState = datePickerState,
                    label = "Select date",
                    textFieldState = fieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle {
            datePickerState?.updateFieldValue("2024/12/31")
        }

        waitForIdle()

        // Date should not change because confirmDateChange returns false
        assertEquals(initialDate, datePickerState?.selectedDate)
    }

    @Test
    fun calendarDatePicker_clearDate_validateEmptyField() = runComposeUiTest {
        val initialDate = LocalDate(2024, 5, 10)
        var datePickerState: CalendarDatePickerState<LocalDate>? = null
        val fieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                datePickerState = rememberCalendarDatePickerState(
                    today = today,
                    initialSelectedDate = initialDate,
                    dateFormat = dateFormat,
                    selectableDates = { true }
                )
                remember {
                    fieldState.setTextAndPlaceCursorAtEnd(
                        datePickerState.selectedDate?.let { dateFormat.format(it) } ?: ""
                    )
                }
                CalendarDatePicker(
                    datePickerState = datePickerState,
                    label = "Select date",
                    textFieldState = fieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle {
            datePickerState?.selectedDate = null
        }

        waitForIdle()

        assertNull(datePickerState?.selectedDate)
        assertEquals("", fieldState.text.toString())
    }

    @Test
    fun calendarDatePicker_whenUserTypesValidDate_validateParsing() = runComposeUiTest {
        var fieldValidationResult: Boolean? = null
        var datePickerState: CalendarDatePickerState<LocalDate>? = null
        val fieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                datePickerState = rememberCalendarDatePickerState(
                    today = today,
                    dateFormat = dateFormat,
                    onFieldValidation = remember { { fieldValidationResult = it } }
                )
                CalendarDatePicker(
                    datePickerState = datePickerState,
                    label = "Select date",
                    textFieldState = fieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        onNodeWithTag(CalendarDatePickerTestTags.TEXT_FIELD).performTextReplacement("2024/06/15")

        waitForIdle()

        assertEquals(true, fieldValidationResult)
        assertEquals(LocalDate(2024, 6, 15), datePickerState?.selectedDate)
        assertEquals("2024/06/15", fieldState.text.toString())
    }

    @Test
    fun calendarDatePicker_whenDateSetProgrammatically_validateFieldUpdated() = runComposeUiTest {
        var datePickerState: CalendarDatePickerState<LocalDate>? = null
        val fieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                datePickerState = rememberCalendarDatePickerState(
                    today = today,
                    dateFormat = dateFormat,
                )
                CalendarDatePicker(
                    datePickerState = datePickerState,
                    label = "Select date",
                    textFieldState = fieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle { datePickerState?.selectedDate = LocalDate(2025, 2, 3) }

        waitForIdle()

        assertEquals("2025/02/03", fieldState.text.toString())
    }
}
