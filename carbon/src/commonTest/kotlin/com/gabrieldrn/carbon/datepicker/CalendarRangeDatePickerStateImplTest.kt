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

import androidx.compose.runtime.remember
import androidx.compose.ui.test.runComposeUiTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalendarRangeDatePickerStateImplTest {

    private val dateFormat = LocalDate.Format {
        year(); char('/'); monthNumber(); char('/'); day()
    }

    private val today = LocalDate(2024, 12, 22)

    private fun runWithState(
        selectableDates: SelectableDates<LocalDate> = SelectableDates { true },
        initialStartDate: LocalDate? = null,
        initialEndDate: LocalDate? = null,
        onFieldValidation: (DateRangeEndpoint, Boolean?) -> Unit = { _, _ -> },
        block: (CalendarRangeDatePickerState<LocalDate>) -> Unit
    ) = runComposeUiTest {
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        setContent {
            state = rememberCalendarRangeDatePickerState(
                today = today,
                initialStartDate = initialStartDate,
                initialEndDate = initialEndDate,
                dateFormat = dateFormat,
                selectableDates = selectableDates,
                onFieldValidation = remember { onFieldValidation }
            )
        }
        block(state!!)
    }

    @Test
    fun givenInitialDates_whenStateIsCreated_thenEndpointsAreInitialized() = runWithState(
        initialStartDate = LocalDate(2024, 1, 1),
        initialEndDate = LocalDate(2024, 1, 10)
    ) { state ->
        assertEquals(LocalDate(2024, 1, 1), state.selectedStartDate)
        assertEquals(LocalDate(2024, 1, 10), state.selectedEndDate)
    }

    @Test
    fun givenNoStart_whenDaySelected_thenStartSetAndPopupStaysOpen() = runWithState { state ->
        val result = state.onDaySelected(LocalDate(2024, 3, 5))

        assertFalse(result, "Popup should remain open after the first selection")
        assertEquals(LocalDate(2024, 3, 5), state.selectedStartDate)
        assertNull(state.selectedEndDate)
        assertTrue(state.isSelectingEnd)
    }

    @Test
    fun givenStartSelected_whenLaterDaySelected_thenEndSetAndPopupCloses() = runWithState { state ->
        state.onDaySelected(LocalDate(2024, 3, 5))
        val result = state.onDaySelected(LocalDate(2024, 3, 12))

        assertTrue(result, "Popup should close once the range is complete")
        assertEquals(LocalDate(2024, 3, 5), state.selectedStartDate)
        assertEquals(LocalDate(2024, 3, 12), state.selectedEndDate)
        assertFalse(state.isSelectingEnd)
    }

    @Test
    fun givenStartSelected_whenEarlierDaySelected_thenEndpointsAreSwapped() = runWithState { state ->
        state.onDaySelected(LocalDate(2024, 3, 12))
        state.onDaySelected(LocalDate(2024, 3, 5))

        assertEquals(LocalDate(2024, 3, 5), state.selectedStartDate)
        assertEquals(LocalDate(2024, 3, 12), state.selectedEndDate)
    }

    @Test
    fun givenCompleteRange_whenDaySelected_thenNewRangeStarts() = runWithState { state ->
        state.onDaySelected(LocalDate(2024, 3, 5))
        state.onDaySelected(LocalDate(2024, 3, 12))
        val result = state.onDaySelected(LocalDate(2024, 4, 1))

        assertFalse(result)
        assertEquals(LocalDate(2024, 4, 1), state.selectedStartDate)
        assertNull(state.selectedEndDate)
    }

    @Test
    fun givenSelectedRange_whenRangeRoleOf_thenRolesAreCorrect() = runWithState { state ->
        state.onDaySelected(LocalDate(2024, 3, 5))
        state.onDaySelected(LocalDate(2024, 3, 8))

        assertEquals(DayRangeRole.Start, state.rangeRoleOf(LocalDate(2024, 3, 5)))
        assertEquals(DayRangeRole.End, state.rangeRoleOf(LocalDate(2024, 3, 8)))
        assertEquals(DayRangeRole.InRange, state.rangeRoleOf(LocalDate(2024, 3, 6)))
        assertEquals(DayRangeRole.None, state.rangeRoleOf(LocalDate(2024, 3, 20)))
    }

    @Test
    fun givenStartOnly_whenPreviewEndSet_thenRangeRoleUsesPreview() = runWithState { state ->
        state.onDaySelected(LocalDate(2024, 3, 5))
        state.previewDate = LocalDate(2024, 3, 8)

        assertEquals(DayRangeRole.End, state.rangeRoleOf(LocalDate(2024, 3, 8)))
        assertEquals(DayRangeRole.InRange, state.rangeRoleOf(LocalDate(2024, 3, 6)))
    }

    @Test
    fun givenCompleteRangeAndActiveStart_whenDaySelected_thenOnlyStartIsEdited() = runWithState(
        initialStartDate = LocalDate(2024, 3, 5),
        initialEndDate = LocalDate(2024, 3, 12)
    ) { state ->
        state.activeEndpoint = DateRangeEndpoint.Start
        val result = state.onDaySelected(LocalDate(2024, 3, 8))

        assertTrue(result, "Popup should close once the start is edited")
        assertEquals(LocalDate(2024, 3, 8), state.selectedStartDate)
        assertEquals(LocalDate(2024, 3, 12), state.selectedEndDate)
    }

    @Test
    fun givenCompleteRangeAndActiveEnd_whenDaySelected_thenOnlyEndIsEdited() = runWithState(
        initialStartDate = LocalDate(2024, 3, 5),
        initialEndDate = LocalDate(2024, 3, 12)
    ) { state ->
        state.activeEndpoint = DateRangeEndpoint.End
        val result = state.onDaySelected(LocalDate(2024, 3, 20))

        assertTrue(result, "Popup should close once the end is edited")
        assertEquals(LocalDate(2024, 3, 5), state.selectedStartDate)
        assertEquals(LocalDate(2024, 3, 20), state.selectedEndDate)
    }

    @Test
    fun givenCompleteRangeAndActiveStart_whenDayAfterEndSelected_thenNewRangeStarts() =
        runWithState(
            initialStartDate = LocalDate(2024, 3, 5),
            initialEndDate = LocalDate(2024, 3, 12)
        ) { state ->
            state.activeEndpoint = DateRangeEndpoint.Start
            val result = state.onDaySelected(LocalDate(2024, 3, 20))

            assertFalse(result, "Popup should stay open while waiting for the new end")
            assertEquals(LocalDate(2024, 3, 20), state.selectedStartDate)
            assertNull(state.selectedEndDate)

            // The range is then completed by the regular flow, swapping endpoints if needed.
            assertTrue(state.onDaySelected(LocalDate(2024, 3, 15)))
            assertEquals(LocalDate(2024, 3, 15), state.selectedStartDate)
            assertEquals(LocalDate(2024, 3, 20), state.selectedEndDate)
        }

    @Test
    fun givenCompleteRangeAndActiveEnd_whenDayBeforeStartSelected_thenNewRangeStarts() =
        runWithState(
            initialStartDate = LocalDate(2024, 3, 5),
            initialEndDate = LocalDate(2024, 3, 12)
        ) { state ->
            state.activeEndpoint = DateRangeEndpoint.End
            val result = state.onDaySelected(LocalDate(2024, 3, 1))

            assertFalse(result)
            assertEquals(LocalDate(2024, 3, 1), state.selectedStartDate)
            assertNull(state.selectedEndDate)
        }

    @Test
    fun givenCompleteRangeAndActiveStart_whenPreviewSet_thenPreviewReplacesStart() = runWithState(
        initialStartDate = LocalDate(2024, 3, 5),
        initialEndDate = LocalDate(2024, 3, 12)
    ) { state ->
        state.activeEndpoint = DateRangeEndpoint.Start
        state.previewDate = LocalDate(2024, 3, 8)

        assertEquals(DayRangeRole.Start, state.rangeRoleOf(LocalDate(2024, 3, 8)))
        assertEquals(DayRangeRole.None, state.rangeRoleOf(LocalDate(2024, 3, 6)))
        assertEquals(DayRangeRole.InRange, state.rangeRoleOf(LocalDate(2024, 3, 10)))
        assertEquals(DayRangeRole.End, state.rangeRoleOf(LocalDate(2024, 3, 12)))
    }

    @Test
    fun givenCompleteRangeAndActiveEnd_whenPreviewSet_thenPreviewReplacesEnd() = runWithState(
        initialStartDate = LocalDate(2024, 3, 5),
        initialEndDate = LocalDate(2024, 3, 12)
    ) { state ->
        state.activeEndpoint = DateRangeEndpoint.End
        state.previewDate = LocalDate(2024, 3, 15)

        assertEquals(DayRangeRole.Start, state.rangeRoleOf(LocalDate(2024, 3, 5)))
        assertEquals(DayRangeRole.InRange, state.rangeRoleOf(LocalDate(2024, 3, 13)))
        assertEquals(DayRangeRole.End, state.rangeRoleOf(LocalDate(2024, 3, 15)))
    }

    @Test
    fun givenNonSelectableDay_whenDaySelected_thenIgnored() = runWithState(
        selectableDates = { it != LocalDate(2024, 3, 5) }
    ) { state ->
        val result = state.onDaySelected(LocalDate(2024, 3, 5))

        assertFalse(result)
        assertNull(state.selectedStartDate)
    }

    @Test
    fun givenValidStartFieldValue_whenUpdated_thenStartIsParsed() = runComposeUiTest {
        var validationResult: Boolean? = null
        var validatedEndpoint: DateRangeEndpoint? = null
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        setContent {
            state = rememberCalendarRangeDatePickerState(
                today = today,
                dateFormat = dateFormat,
                onFieldValidation = remember {
                    { endpoint, result ->
                        validatedEndpoint = endpoint
                        validationResult = result
                    }
                }
            )
        }
        var fieldUpdate: String? = null
        state?.updateStartFieldCallback = { fieldUpdate = it }

        runOnIdle { state?.updateStartFieldValue("2024/01/01") }

        assertEquals(LocalDate(2024, 1, 1), state?.selectedStartDate)
        assertTrue(validationResult ?: false)
        assertEquals(DateRangeEndpoint.Start, validatedEndpoint)
        assertEquals("2024/01/01", fieldUpdate)
    }

    @Test
    fun givenInvalidEndFieldValue_whenUpdated_thenValidationFails() = runComposeUiTest {
        var validationResult: Boolean? = null
        var validatedEndpoint: DateRangeEndpoint? = null
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        setContent {
            state = rememberCalendarRangeDatePickerState(
                today = today,
                dateFormat = dateFormat,
                onFieldValidation = remember {
                    { endpoint, result ->
                        validatedEndpoint = endpoint
                        validationResult = result
                    }
                }
            )
        }

        runOnIdle { state?.updateEndFieldValue("not a date") }

        assertNull(state?.selectedEndDate)
        assertFalse(validationResult ?: true)
        assertEquals(DateRangeEndpoint.End, validatedEndpoint)
    }

    @Test
    fun givenBlankFieldValue_whenUpdated_thenValidationReturnsNull() = runComposeUiTest {
        var validationResult: Boolean? = true
        var validatedEndpoint: DateRangeEndpoint? = null
        var state: CalendarRangeDatePickerState<LocalDate>? = null
        setContent {
            state = rememberCalendarRangeDatePickerState(
                today = today,
                initialStartDate = LocalDate(2024, 1, 1),
                dateFormat = dateFormat,
                onFieldValidation = remember {
                    { endpoint, result ->
                        validatedEndpoint = endpoint
                        validationResult = result
                    }
                }
            )
        }

        runOnIdle { state?.updateStartFieldValue("   ") }

        assertNull(state?.selectedStartDate)
        assertNull(validationResult)
        assertEquals(DateRangeEndpoint.Start, validatedEndpoint)
    }
}
