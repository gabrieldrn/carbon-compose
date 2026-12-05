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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.textinput.TextInputState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalendarRangeDatePickerTest {

    private val today = LocalDate(2025, 1, 1)

    private val dateFormat = LocalDate.Format {
        year(); char('/'); monthNumber(); char('/'); day()
    }

    @Test
    fun calendarRangeDatePicker_default_validateLayout() = runComposeUiTest {
        setContent {
            CarbonDesignSystem {
                CalendarRangeDatePicker(
                    datePickerState = rememberCalendarRangeDatePickerState(
                        today = today,
                        dateFormat = dateFormat
                    ),
                    startLabel = "Start",
                    endLabel = "End",
                    startValue = "",
                    endValue = "",
                    expanded = false,
                    onStartValueChange = {},
                    onEndValueChange = {},
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START).assertExists()
        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END).assertExists()
        onNodeWithTag(CalendarDatePickerTestTags.RANGE_MENU).assertDoesNotExist()
    }

    @Test
    fun calendarRangeDatePicker_whenDaysSelected_validateRange() = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        var startValue by mutableStateOf("")
        var endValue by mutableStateOf("")

        setContent {
            CarbonDesignSystem {
                state = rememberCalendarRangeDatePickerState(
                    today = today,
                    dateFormat = dateFormat,
                    selectableDates = { true }
                )
                CalendarRangeDatePicker(
                    datePickerState = state,
                    startLabel = "Start",
                    endLabel = "End",
                    startValue = startValue,
                    endValue = endValue,
                    expanded = false,
                    onStartValueChange = { startValue = it },
                    onEndValueChange = { endValue = it },
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle {
            state?.onDaySelected(LocalDate(2025, 1, 5))
            state?.onDaySelected(LocalDate(2025, 1, 12))
        }

        waitForIdle()

        assertEquals(LocalDate(2025, 1, 5), state?.selectedStartDate)
        assertEquals(LocalDate(2025, 1, 12), state?.selectedEndDate)
        assertEquals("2025/01/05", startValue)
        assertEquals("2025/01/12", endValue)
    }

    @Test
    fun calendarRangeDatePicker_whenValidStartEntered_validateParsing() = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        var startValue by mutableStateOf("")

        setContent {
            CarbonDesignSystem {
                state = rememberCalendarRangeDatePickerState(
                    today = today,
                    dateFormat = dateFormat,
                    selectableDates = { true }
                )
                CalendarRangeDatePicker(
                    datePickerState = state,
                    startLabel = "Start",
                    endLabel = "End",
                    startValue = startValue,
                    endValue = "",
                    expanded = false,
                    onStartValueChange = { startValue = it },
                    onEndValueChange = {},
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle { state?.updateStartFieldValue("2024/06/15") }

        waitForIdle()

        assertEquals(LocalDate(2024, 6, 15), state?.selectedStartDate)
        assertEquals("2024/06/15", startValue)
    }

    @Test
    fun calendarRangeDatePicker_disabled_validateState() = runComposeUiTest {
        setContent {
            CarbonDesignSystem {
                CalendarRangeDatePicker(
                    datePickerState = rememberCalendarRangeDatePickerState(
                        today = today,
                        dateFormat = dateFormat
                    ),
                    startLabel = "Start",
                    endLabel = "End",
                    startValue = "",
                    endValue = "",
                    expanded = false,
                    inputState = TextInputState.Disabled,
                    onStartValueChange = {},
                    onEndValueChange = {},
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START)
            .assertExists()
            .assertIsNotEnabled()
        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END)
            .assertExists()
            .assertIsNotEnabled()
    }

    @Test
    fun calendarRangeDatePicker_clearStart_validateEmptyField() = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        var startValue by mutableStateOf("")

        setContent {
            CarbonDesignSystem {
                state = rememberCalendarRangeDatePickerState(
                    today = today,
                    initialStartDate = LocalDate(2024, 5, 10),
                    dateFormat = dateFormat,
                    selectableDates = { true }
                )
                startValue = state.selectedStartDate?.let { dateFormat.format(it) } ?: ""
                CalendarRangeDatePicker(
                    datePickerState = state,
                    startLabel = "Start",
                    endLabel = "End",
                    startValue = startValue,
                    endValue = "",
                    expanded = false,
                    onStartValueChange = { startValue = it },
                    onEndValueChange = {},
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle { state?.selectedStartDate = null }

        waitForIdle()

        assertNull(state?.selectedStartDate)
        assertEquals("", startValue)
    }
}
