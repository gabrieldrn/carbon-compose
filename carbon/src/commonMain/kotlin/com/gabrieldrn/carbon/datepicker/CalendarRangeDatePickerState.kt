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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.gabrieldrn.carbon.datepicker.CalendarRangeDatePickerStateImpl.Companion.Saver
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import kotlinx.datetime.minusMonth
import kotlinx.datetime.minusYear
import kotlinx.datetime.plusMonth
import kotlinx.datetime.plusYear
import kotlinx.datetime.yearMonth

/**
 * The role a given day plays within a selected (or previewed) date range, used by the calendar menu
 * to render range highlighting.
 */
public enum class DayRangeRole {

    /** The day is not part of any range. */
    None,

    /** The day is the start endpoint of the range. */
    Start,

    /** The day is the end endpoint of the range. */
    End,

    /** The day is strictly between the two range endpoints. */
    InRange
}

/**
 * One of the two endpoints of a date range, used to target which date a calendar selection edits.
 */
public enum class DateRangeEndpoint {

    /** The start date of the range. */
    Start,

    /** The end date of the range. */
    End
}

/**
 * A state holder for the Calendar Range Date Picker to observe the selected start and end dates and
 * synchronize them with two text fields.
 *
 * This interface provides the core state management for range calendar date pickers, handling the
 * selection of a start and an end date, validation, range highlighting, and navigation between
 * months and years.
 *
 * @param T The date type (e.g., [kotlinx.datetime.LocalDate]).
 */
@Stable
public interface CalendarRangeDatePickerState<T> {

    /**
     * Determines which dates are selectable in the calendar.
     */
    public val selectableDates: SelectableDates<T>

    /**
     * The current day.
     */
    public val today: T

    /**
     * The currently selected start date, or `null` if no start date is selected.
     */
    public var selectedStartDate: T?

    /**
     * The currently selected end date, or `null` if no end date is selected.
     */
    public var selectedEndDate: T?

    /**
     * The date currently hovered by the user in the calendar, or `null`. This drives the live range
     * highlight before a date is committed: it previews the end of the range while the end date is
     * being chosen, or the endpoint targeted by [activeEndpoint] when editing a single endpoint.
     */
    public var previewDate: T?

    /**
     * The endpoint whose text field opened the calendar menu, or `null` when the menu wasn't opened
     * from a specific field.
     *
     * When a complete range is already selected, a calendar selection only edits this endpoint
     * instead of starting a new range.
     */
    public var activeEndpoint: DateRangeEndpoint?

    /**
     * `true` when the picker is waiting for the user to select the end of the range (i.e. a start
     * date is selected but no end date yet).
     */
    public val isSelectingEnd: Boolean

    /**
     * Provides the calendar menu data structure for rendering the calendar popup.
     */
    public val calendarMenuData: State<CalendarMenuData<T>>

    /**
     * A callback invoked by the state to update the start text field value.
     */
    public var updateStartFieldCallback: ((String) -> Unit)?

    /**
     * A callback invoked by the state to update the end text field value.
     */
    public var updateEndFieldCallback: ((String) -> Unit)?

    /**
     * Processes a new string value input for the start field.
     *
     * @param newValue The raw string input to process.
     */
    public fun updateStartFieldValue(newValue: String)

    /**
     * Processes a new string value input for the end field.
     *
     * @param newValue The raw string input to process.
     */
    public fun updateEndFieldValue(newValue: String)

    /**
     * Invoked when the user selects a [date] from the calendar menu.
     *
     * When [activeEndpoint] is set and a complete range is already selected, only the active
     * endpoint is updated. If the new date would invert the range, a new range is started from
     * [date] instead.
     *
     * Otherwise, the first selection sets the start date (and clears the end date), the second
     * selection sets the end date (swapping the two endpoints if the second date is earlier than
     * the start).
     *
     * @param date The date selected by the user.
     * @return `true` when the range selection is complete and the popup should be dismissed,
     * `false` when the picker is still waiting for the end date.
     */
    public fun onDaySelected(date: T): Boolean

    /**
     * Computes the [DayRangeRole] of the given [date] against the current selection, taking the
     * [previewDate] into account while a date is being chosen.
     *
     * @param date The date to evaluate.
     */
    public fun rangeRoleOf(date: T): DayRangeRole

    /**
     * Invoked when the user requests to display the previous month in the calendar popup menu.
     */
    public fun onLoadPreviousMonth()

    /**
     * Invoked when the user requests to display the next month in the calendar popup menu.
     */
    public fun onLoadNextMonth()

    /**
     * Invoked when the user requests to display the previous year in the calendar popup menu.
     */
    public fun onLoadPreviousYear()

    /**
     * Invoked when the user requests to display the next year in the calendar popup menu.
     */
    public fun onLoadNextYear()
}

/**
 * Creates and provides a [CalendarRangeDatePickerState] implementation using date data types from
 * [`kotlinx.datetime`](https://github.com/Kotlin/kotlinx-datetime).
 *
 * @param today The current day represented by a [LocalDate].
 * @param initialStartDate The initial start [LocalDate] to be selected, or `null`.
 * @param initialEndDate The initial end [LocalDate] to be selected, or `null`.
 * @param dateFormat The [DateTimeFormat] used to parse and format the date strings. Defaults to
 * `yyyy/MM/dd`.
 * @param yearFormat The [DateTimeFormat] used to format the displayed year in the calendar.
 * @param monthFormat The [DateTimeFormat] used to format the displayed month in the calendar.
 * @param selectableDates A [SelectableDates] instance that determines which dates are selectable.
 * Defaults to all dates being selectable.
 * @param onFieldValidation Callback invoked when the state tries to parse a field value or format a
 * selected date, with the [DateRangeEndpoint] of the field concerned so that only that field can be
 * marked invalid. Receives `true` when successful, `false` otherwise, or `null` when the field is
 * empty.
 */
@Composable
public fun rememberCalendarRangeDatePickerState(
    today: LocalDate,
    initialStartDate: LocalDate? = null,
    initialEndDate: LocalDate? = null,
    dateFormat: DateTimeFormat<LocalDate> = LocalDate.Format {
        year(); char('/'); monthNumber(); char('/'); day()
    },
    yearFormat: DateTimeFormat<YearMonth> = YearMonth.Format {
        year()
    },
    monthFormat: DateTimeFormat<YearMonth> = YearMonth.Format {
        monthName(MonthNames.ENGLISH_FULL)
    },
    selectableDates: SelectableDates<LocalDate> = SelectableDates { true },
    onFieldValidation: (DateRangeEndpoint, Boolean?) -> Unit = { _, _ -> }
): CalendarRangeDatePickerState<LocalDate> =
    rememberSaveable(
        today,
        dateFormat,
        selectableDates,
        onFieldValidation,
        saver = CalendarRangeDatePickerStateImpl.Saver(
            dateFormat = dateFormat,
            yearFormat = yearFormat,
            monthFormat = monthFormat,
            selectableDates = selectableDates,
            onFieldValidation = onFieldValidation
        )
    ) {
        CalendarRangeDatePickerStateImpl(
            today = today,
            initialStartDate = initialStartDate,
            initialEndDate = initialEndDate,
            dateFormat = dateFormat,
            yearFormat = yearFormat,
            monthFormat = monthFormat,
            selectableDates = selectableDates,
            onFieldValidation = onFieldValidation
        )
    }

@Stable
@Suppress("LongParameterList")
private class CalendarRangeDatePickerStateImpl(
    initialStartDate: LocalDate?,
    initialEndDate: LocalDate?,
    override val today: LocalDate,
    val dateFormat: DateTimeFormat<LocalDate>,
    val yearFormat: DateTimeFormat<YearMonth>,
    val monthFormat: DateTimeFormat<YearMonth>,
    override val selectableDates: SelectableDates<LocalDate>,
    val onFieldValidation: (DateRangeEndpoint, Boolean?) -> Unit
) : CalendarRangeDatePickerState<LocalDate> {

    private var _selectedStartDate by mutableStateOf(initialStartDate)
    private var _selectedEndDate by mutableStateOf(initialEndDate)

    override var selectedStartDate: LocalDate?
        get() = _selectedStartDate
        set(value) {
            _selectedStartDate =
                commitEndpoint(DateRangeEndpoint.Start, value, updateStartFieldCallback)
            updateCalendarMenuData()
        }

    override var selectedEndDate: LocalDate?
        get() = _selectedEndDate
        set(value) {
            _selectedEndDate = commitEndpoint(DateRangeEndpoint.End, value, updateEndFieldCallback)
            updateCalendarMenuData()
        }

    override var previewDate: LocalDate? by mutableStateOf(null)

    override var activeEndpoint: DateRangeEndpoint? by mutableStateOf(null)

    override val isSelectingEnd: Boolean
        get() = _selectedStartDate != null && _selectedEndDate == null

    override var calendarMenuData: MutableState<CalendarMenuDataImpl> = mutableStateOf(
        CalendarMenuDataImpl((initialStartDate ?: today).yearMonth)
    )

    override var updateStartFieldCallback: ((String) -> Unit)? = null
    override var updateEndFieldCallback: ((String) -> Unit)? = null

    /**
     * Applies the assignment logic shared by both endpoint setters: clears and reports empty when
     * `null`, rejects non-selectable dates, otherwise formats and reports the value. Returns the
     * value to store (may be unchanged when rejected).
     */
    private fun commitEndpoint(
        endpoint: DateRangeEndpoint,
        value: LocalDate?,
        fieldCallback: ((String) -> Unit)?
    ): LocalDate? = when {
        value == null -> {
            fieldCallback?.invoke("")
            onFieldValidation(endpoint, null)
            null
        }
        !selectableDates.isSelectable(value) -> {
            onFieldValidation(endpoint, false)
            null
        }
        else -> try {
            fieldCallback?.invoke(dateFormat.format(value))
            onFieldValidation(endpoint, true)
            value
        } catch (_: IllegalArgumentException) {
            onFieldValidation(endpoint, false)
            null
        }
    }

    override fun updateStartFieldValue(newValue: String) {
        _selectedStartDate = parseFieldValue(DateRangeEndpoint.Start, newValue, _selectedStartDate)
        updateCalendarMenuData()
        updateStartFieldCallback?.invoke(newValue)
    }

    override fun updateEndFieldValue(newValue: String) {
        _selectedEndDate = parseFieldValue(DateRangeEndpoint.End, newValue, _selectedEndDate)
        updateCalendarMenuData()
        updateEndFieldCallback?.invoke(newValue)
    }

    private fun parseFieldValue(
        endpoint: DateRangeEndpoint,
        newValue: String,
        current: LocalDate?
    ): LocalDate? {
        if (newValue.isBlank()) {
            onFieldValidation(endpoint, null)
            return null
        }
        return try {
            val parsed = dateFormat.parse(newValue).takeIf(selectableDates::isSelectable)
            onFieldValidation(endpoint, true)
            parsed ?: current
        } catch (_: IllegalArgumentException) {
            onFieldValidation(endpoint, false)
            current
        }
    }

    override fun onDaySelected(date: LocalDate): Boolean {
        if (!selectableDates.isSelectable(date)) return false

        previewDate = null

        val start = _selectedStartDate
        val end = _selectedEndDate
        val endpoint = activeEndpoint

        return when {
            start != null && end != null && endpoint != null ->
                editEndpoint(endpoint, date, start, end)
            start == null || end != null -> beginRange(date)
            else -> completeRange(start, date)
        }
    }

    /**
     * Edits only the given [endpoint] of the complete [start]–[end] range, unless [date] would
     * invert the range, in which case a new range is started from [date].
     */
    private fun editEndpoint(
        endpoint: DateRangeEndpoint,
        date: LocalDate,
        start: LocalDate,
        end: LocalDate
    ): Boolean = when {
        endpoint == DateRangeEndpoint.Start && date <= end -> {
            selectedStartDate = date
            true
        }
        endpoint == DateRangeEndpoint.End && date >= start -> {
            selectedEndDate = date
            true
        }
        else -> beginRange(date)
    }

    /**
     * Starts a new range from [date] and waits for the end date. Returns `false`, as the popup
     * should stay open.
     */
    private fun beginRange(date: LocalDate): Boolean {
        selectedEndDate = null
        selectedStartDate = date
        return false
    }

    /**
     * Completes the range started at [start] with [date], swapping endpoints when [date] precedes
     * [start]. Returns `true`, as the popup should be dismissed.
     */
    private fun completeRange(start: LocalDate, date: LocalDate): Boolean {
        if (date < start) {
            selectedStartDate = date
            selectedEndDate = start
        } else {
            selectedEndDate = date
        }
        return true
    }

    override fun rangeRoleOf(date: LocalDate): DayRangeRole {
        val (start, end) = displayedRange(
            start = _selectedStartDate,
            end = _selectedEndDate,
            preview = previewDate,
            activeEndpoint = activeEndpoint
        )

        return when {
            start == null -> DayRangeRole.None
            date == start -> DayRangeRole.Start
            end == null -> DayRangeRole.None
            date == end -> DayRangeRole.End
            date > minOf(start, end) && date < maxOf(start, end) -> DayRangeRole.InRange
            else -> DayRangeRole.None
        }
    }

    private fun updateCalendarMenuData() {
        val yearMonth = (_selectedStartDate ?: _selectedEndDate ?: today).yearMonth
        if (calendarMenuData.value.yearMonth == yearMonth) return
        calendarMenuData.value = CalendarMenuDataImpl(yearMonth)
    }

    override fun onLoadPreviousMonth() {
        calendarMenuData.value =
            CalendarMenuDataImpl(calendarMenuData.value.yearMonth.minusMonth())
    }

    override fun onLoadNextMonth() {
        calendarMenuData.value =
            CalendarMenuDataImpl(calendarMenuData.value.yearMonth.plusMonth())
    }

    override fun onLoadPreviousYear() {
        calendarMenuData.value =
            CalendarMenuDataImpl(calendarMenuData.value.yearMonth.minusYear())
    }

    override fun onLoadNextYear() {
        calendarMenuData.value =
            CalendarMenuDataImpl(calendarMenuData.value.yearMonth.plusYear())
    }

    inner class CalendarMenuDataImpl(val yearMonth: YearMonth) : CalendarMenuData<LocalDate> {

        override val daysMatrix: List<List<CalendarMenuData.MonthDay<LocalDate>>> =
            buildCalendarDaysMatrix(yearMonth)
        override val yearName: String = yearFormat.format(yearMonth)
        override val monthName: String = monthFormat.format(yearMonth)
    }

    companion object {

        /**
         * Default [Saver] implementation for [CalendarRangeDatePickerStateImpl].
         *
         * @param dateFormat The [DateTimeFormat] used to parse and format the date strings.
         * @param yearFormat The [DateTimeFormat] used to format the displayed year in the calendar.
         * @param monthFormat The [DateTimeFormat] used to format the displayed month in the
         * calendar.
         * @param selectableDates A [SelectableDates] instance that determines which dates are
         * selectable.
         * @param onFieldValidation Callback invoked when the state tries to parse a field value or
         * format a selected date, with the [DateRangeEndpoint] of the field concerned.
         */
        fun Saver(
            dateFormat: DateTimeFormat<LocalDate>,
            yearFormat: DateTimeFormat<YearMonth>,
            monthFormat: DateTimeFormat<YearMonth>,
            selectableDates: SelectableDates<LocalDate>,
            onFieldValidation: (DateRangeEndpoint, Boolean?) -> Unit
        ): Saver<CalendarRangeDatePickerState<LocalDate>, *> = listSaver(
            save = { listOf(it.today, it.selectedStartDate, it.selectedEndDate) },
            restore = {
                CalendarRangeDatePickerStateImpl(
                    today = it[0]!!,
                    initialStartDate = it[1],
                    initialEndDate = it[2],
                    dateFormat = dateFormat,
                    yearFormat = yearFormat,
                    monthFormat = monthFormat,
                    selectableDates = selectableDates,
                    onFieldValidation = onFieldValidation
                )
            }
        )
    }
}

/**
 * Computes the range to highlight in the calendar: the selected [start]–[end] range, with the
 * hovered [preview] date applied to the endpoint the next selection would set (the end while it is
 * being chosen, or the [activeEndpoint] when editing a complete range).
 */
private fun displayedRange(
    start: LocalDate?,
    end: LocalDate?,
    preview: LocalDate?,
    activeEndpoint: DateRangeEndpoint?
): Pair<LocalDate?, LocalDate?> = when {
    start == null || preview == null -> start to end
    end == null -> start to preview
    activeEndpoint == DateRangeEndpoint.Start && preview <= end -> preview to end
    activeEndpoint == DateRangeEndpoint.End && preview >= start -> start to preview
    else -> start to end
}
