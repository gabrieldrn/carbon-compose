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

import androidx.compose.ui.test.performTextReplacement
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runComposeUiTest
import com.gabrieldrn.carbon.AndroidExcluded
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.foundation.misc.Adaptation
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
                    startTextFieldState = rememberTextFieldState(),
                    endTextFieldState = rememberTextFieldState(),
                    expanded = false,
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
        val startFieldState = TextFieldState()
        val endFieldState = TextFieldState()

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
                    startTextFieldState = startFieldState,
                    endTextFieldState = endFieldState,
                    expanded = false,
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
        assertEquals("2025/01/05", startFieldState.text.toString())
        assertEquals("2025/01/12", endFieldState.text.toString())
    }

    @Test
    fun calendarRangeDatePicker_whenValidStartEntered_validateParsing() = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        val startFieldState = TextFieldState()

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
                    startTextFieldState = startFieldState,
                    endTextFieldState = rememberTextFieldState(),
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle { state?.updateStartFieldValue("2024/06/15") }

        waitForIdle()

        assertEquals(LocalDate(2024, 6, 15), state?.selectedStartDate)
        assertEquals("2024/06/15", startFieldState.text.toString())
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
                    startTextFieldState = rememberTextFieldState(),
                    endTextFieldState = rememberTextFieldState(),
                    expanded = false,
                    startInputState = TextInputState.Disabled,
                    endInputState = TextInputState.Disabled,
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
    fun calendarRangeDatePicker_perFieldState_validateOnlyTargetedFieldIsAffected() =
        runComposeUiTest {
            setContent {
                CarbonDesignSystem {
                    CalendarRangeDatePicker(
                        datePickerState = rememberCalendarRangeDatePickerState(
                            today = today,
                            dateFormat = dateFormat
                        ),
                        startLabel = "Start",
                        endLabel = "End",
                        startTextFieldState = rememberTextFieldState(),
                        endTextFieldState = rememberTextFieldState(),
                        expanded = false,
                        startHelperText = "Start helper",
                        endHelperText = "End helper",
                        startInputState = TextInputState.Disabled,
                        endInputState = TextInputState.Enabled,
                        onExpandedChange = {},
                        onDismissRequest = {},
                    )
                }
            }

            onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START)
                .assertIsNotEnabled()
            onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END)
                .assertIsEnabled()
            onAllNodesWithText("Start helper", useUnmergedTree = true).assertCountEquals(1)
            onAllNodesWithText("End helper", useUnmergedTree = true).assertCountEquals(1)
        }

    @Test
    fun calendarRangeDatePicker_clearStart_validateEmptyField() = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        val startFieldState = TextFieldState()

        setContent {
            CarbonDesignSystem {
                state = rememberCalendarRangeDatePickerState(
                    today = today,
                    initialStartDate = LocalDate(2024, 5, 10),
                    dateFormat = dateFormat,
                    selectableDates = { true }
                )
                remember {
                    startFieldState.setTextAndPlaceCursorAtEnd(
                        state.selectedStartDate?.let { dateFormat.format(it) } ?: ""
                    )
                }
                CalendarRangeDatePicker(
                    datePickerState = state,
                    startLabel = "Start",
                    endLabel = "End",
                    startTextFieldState = startFieldState,
                    endTextFieldState = rememberTextFieldState(),
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        runOnIdle { state?.selectedStartDate = null }

        waitForIdle()

        assertNull(state?.selectedStartDate)
        assertEquals("", startFieldState.text.toString())
    }

    @Test
    fun calendarRangeDatePicker_default_whenFocusedFieldTappedAgain_validateMenuReopens() =
        validateMenuReopensOnFocusedFieldTap(Adaptation.None)

    @Test
    fun calendarRangeDatePicker_touchscreen_whenFocusedFieldTappedAgain_validateMenuReopens() =
        validateMenuReopensOnFocusedFieldTap(Adaptation.Touchscreens)

    private fun validateMenuReopensOnFocusedFieldTap(adaptation: Adaptation) =
        runComposeUiTest {
            val expandRequests = mutableListOf<Boolean>()

            setContent {
                CarbonDesignSystem(adaptation = adaptation) {
                    CalendarRangeDatePicker(
                        datePickerState = rememberCalendarRangeDatePickerState(
                            today = today,
                            dateFormat = dateFormat
                        ),
                        startLabel = "Start",
                        endLabel = "End",
                        startTextFieldState = rememberTextFieldState(),
                        endTextFieldState = rememberTextFieldState(),
                        // Kept collapsed so that no popup steals the focus from the tapped field,
                        // simulating a menu that has been dismissed while the field stays focused.
                        expanded = false,
                        onExpandedChange = { expandRequests += it },
                        onDismissRequest = {},
                    )
                }
            }

            listOf(
                CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START,
                CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END,
            ).forEach { tag ->
                onNodeWithTag(tag).performClick()
                waitForIdle()
                onNodeWithTag(tag).assertIsFocused()

                expandRequests.clear()
                onNodeWithTag(tag).performClick()
                waitForIdle()

                onNodeWithTag(tag).assertIsFocused()
                assertEquals(listOf(true), expandRequests.distinct(), "Field: $tag")
            }
        }

    @Test
    fun calendarRangeDatePicker_whenFieldClicked_validateActiveEndpoint() = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null

        setContent {
            CarbonDesignSystem {
                state = rememberCalendarRangeDatePickerState(
                    today = today,
                    initialStartDate = LocalDate(2025, 1, 5),
                    initialEndDate = LocalDate(2025, 1, 12),
                    dateFormat = dateFormat
                )
                CalendarRangeDatePicker(
                    datePickerState = state,
                    startLabel = "Start",
                    endLabel = "End",
                    startTextFieldState = rememberTextFieldState("2025/01/05"),
                    endTextFieldState = rememberTextFieldState("2025/01/12"),
                    // Kept collapsed so that no popup steals the focus from the clicked field.
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        assertNull(state?.activeEndpoint)

        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END).performClick()
        waitForIdle()
        assertEquals(DateRangeEndpoint.End, state?.activeEndpoint)

        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START).performClick()
        waitForIdle()
        assertEquals(DateRangeEndpoint.Start, state?.activeEndpoint)
    }

    @Test
    fun calendarRangeDatePicker_default_whenRangeSelected_validateFieldEditsOnlyItsEndpoint() =
        validateFieldEditsOnlyItsEndpoint(Adaptation.None)

    @Test
    fun calendarRangeDatePicker_touchscreen_whenRangeSelected_validateFieldEditsOnlyItsEndpoint() =
        validateFieldEditsOnlyItsEndpoint(Adaptation.Touchscreens)

    private fun validateFieldEditsOnlyItsEndpoint(adaptation: Adaptation) = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        var expanded by mutableStateOf(false)
        val startFieldState = TextFieldState("2025/01/05")
        val endFieldState = TextFieldState("2025/01/12")

        setContent {
            CarbonDesignSystem(adaptation = adaptation) {
                state = rememberCalendarRangeDatePickerState(
                    today = today,
                    initialStartDate = LocalDate(2025, 1, 5),
                    initialEndDate = LocalDate(2025, 1, 12),
                    dateFormat = dateFormat
                )
                CalendarRangeDatePicker(
                    datePickerState = state,
                    startLabel = "Start",
                    endLabel = "End",
                    startTextFieldState = startFieldState,
                    endTextFieldState = endFieldState,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    onDismissRequest = { expanded = false },
                )
            }
        }

        fun pickFromField(fieldTag: String, day: LocalDate) {
            onNodeWithTag(fieldTag).performClick()
            waitForIdle()
            onNodeWithTag(CalendarDatePickerTestTags.RANGE_MENU).assertExists()
            onNodeWithTag(
                "${CalendarDatePickerTestTags.MENU_DAY_ITEM}_$day",
                useUnmergedTree = true
            ).performClick()
            waitForIdle()
        }

        pickFromField(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END, LocalDate(2025, 1, 20))

        assertEquals(LocalDate(2025, 1, 5), state?.selectedStartDate)
        assertEquals(LocalDate(2025, 1, 20), state?.selectedEndDate)
        assertEquals("2025/01/20", endFieldState.text.toString())
        assertEquals(false, expanded, "Menu should close once the end is edited")

        pickFromField(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START, LocalDate(2025, 1, 8))

        assertEquals(LocalDate(2025, 1, 8), state?.selectedStartDate)
        assertEquals(LocalDate(2025, 1, 20), state?.selectedEndDate)
        assertEquals("2025/01/08", startFieldState.text.toString())
        assertEquals(false, expanded, "Menu should close once the start is edited")
    }

    @Test
    @AndroidExcluded
    fun calendarRangeDatePicker_whenDayFocusedWithKeyboard_validateRangePreview() =
        runComposeUiTest {
            var state: CalendarRangeDatePickerState<LocalDate>? = null

            setContent {
                CarbonDesignSystem {
                    state = rememberCalendarRangeDatePickerState(
                        today = today,
                        initialStartDate = today,
                        dateFormat = dateFormat
                    )
                    CalendarRangeDatePicker(
                        datePickerState = state,
                        startLabel = "Start",
                        endLabel = "End",
                        startTextFieldState = rememberTextFieldState(),
                        endTextFieldState = rememberTextFieldState(),
                        expanded = true,
                        onExpandedChange = {},
                        onDismissRequest = {},
                    )
                }
            }

            val previewedDate = LocalDate(2025, 1, 3)

            onNodeWithTag("${CalendarDatePickerTestTags.MENU_DAY_ITEM}_$today", useUnmergedTree = true)
                .requestFocus()
                .performKeyInput {
                    pressKey(Key.DirectionRight)
                    pressKey(Key.DirectionRight)
                }

            waitForIdle()

            assertEquals(previewedDate, state?.previewDate)
            assertEquals(DayRangeRole.End, state?.rangeRoleOf(previewedDate))
            assertEquals(DayRangeRole.InRange, state?.rangeRoleOf(LocalDate(2025, 1, 2)))
        }

    @Test
    fun calendarRangeDatePicker_whenUserTypesDates_validateParsing() = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        val startFieldState = TextFieldState()
        val endFieldState = TextFieldState()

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
                    startTextFieldState = startFieldState,
                    endTextFieldState = endFieldState,
                    expanded = false,
                    onExpandedChange = {},
                    onDismissRequest = {},
                )
            }
        }

        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_START)
            .performTextReplacement("2024/06/15")
        onNodeWithTag(CalendarDatePickerTestTags.RANGE_TEXT_FIELD_END)
            .performTextReplacement("2024/06/20")

        waitForIdle()

        assertEquals(LocalDate(2024, 6, 15), state?.selectedStartDate)
        assertEquals(LocalDate(2024, 6, 20), state?.selectedEndDate)
        assertEquals("2024/06/15", startFieldState.text.toString())
        assertEquals("2024/06/20", endFieldState.text.toString())
    }
}
