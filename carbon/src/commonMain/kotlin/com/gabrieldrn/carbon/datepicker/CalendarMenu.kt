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

import androidx.compose.foundation.Image
import androidx.compose.foundation.Indication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.Res
import com.gabrieldrn.carbon.button.ButtonSize
import com.gabrieldrn.carbon.button.ButtonType
import com.gabrieldrn.carbon.button.IconButton
import com.gabrieldrn.carbon.carbon_datepicker_calendar_loadNextMonth_description
import com.gabrieldrn.carbon.carbon_datepicker_calendar_loadNextYear_description
import com.gabrieldrn.carbon.carbon_datepicker_calendar_loadPreviousMonth_description
import com.gabrieldrn.carbon.carbon_datepicker_calendar_loadPreviousYear_description
import com.gabrieldrn.carbon.foundation.color.CarbonLayer
import com.gabrieldrn.carbon.foundation.color.layerBackground
import com.gabrieldrn.carbon.foundation.color.layerHoverColor
import com.gabrieldrn.carbon.foundation.interaction.FocusIndication
import com.gabrieldrn.carbon.foundation.misc.Adaptation
import com.gabrieldrn.carbon.foundation.misc.LocalCarbonAdaptation
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale
import com.gabrieldrn.carbon.icons.chevronLeftIcon
import com.gabrieldrn.carbon.icons.chevronRightIcon
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource

internal val calendarMenuWidth = 288.dp

private const val DAYS_PER_WEEK = 7

/**
 * Provides the calendar data structure for displaying a month view in a date picker calendar menu.
 *
 * This interface encapsulates all the information needed to render a calendar grid for a specific
 * month, including the dates to display and their formatting.
 *
 * @param T The date type (e.g., [kotlinx.datetime.LocalDate]).
 */
@Stable
public interface CalendarMenuData<T> {

    /**
     * A 6x7 matrix representing the calendar grid for a month.
     *
     * Each list represents a week (row), and each [MonthDay] within represents a day (column).
     * The matrix includes days from the previous and next months to fill out the grid.
     */
    public val daysMatrix: List<List<MonthDay<T>>>

    /**
     * The formatted year name to be displayed in the calendar header (e.g., "2026").
     */
    public val yearName: String

    /**
     * The formatted month name to be displayed in the calendar header (e.g., "March").
     */
    public val monthName: String

    /**
     * Represents a single day in the calendar grid.
     *
     * @param T The date type (e.g., [kotlinx.datetime.LocalDate]).
     * @property date The actual date value.
     * @property dateString The formatted string representation of the day (typically just the day
     * number, e.g., "15").
     * @property isOutOfMonth `true` if this day belongs to the previous or next month (appears
     * dimmed in the UI), `false` if it belongs to the current displayed month.
     */
    @Stable
    public data class MonthDay<T>(
        val date: T,
        val dateString: String,
        val isOutOfMonth: Boolean
    )
}

/**
 * Moves the keyboard focus between day items with the arrow keys: left/right move by one day and
 * up/down by one week. [onMove] receives the offset, in grid cells, to apply to the focused day.
 */
private fun Modifier.menuKeyboardNavigation(
    daysPerWeek: Int,
    onMove: (offset: Int) -> Unit,
) = onPreviewKeyEvent {
    if (it.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
    val offset = when (it.key) {
        Key.DirectionLeft -> -1
        Key.DirectionRight -> 1
        Key.DirectionUp -> -daysPerWeek
        Key.DirectionDown -> daysPerWeek
        else -> return@onPreviewKeyEvent false
    }
    onMove(offset)
    true
}

/**
 * A keyboard focus move that crossed the bounds of the displayed month, waiting for the adjacent
 * month to be loaded.
 *
 * Grid indexes of the new month are resolved by locating [anchorDate], a day displayed in both the
 * previous and the new grid (the first day of the grid when going backward, the last one when going
 * forward), and shifting [targetIndex] accordingly.
 *
 * @param T The date type.
 * @property anchorDate The date used to align the previous grid with the new one.
 * @property anchorIndex The index of [anchorDate] in the previous grid.
 * @property targetIndex The index of the day to focus, relative to the previous grid. Can be out
 * of its bounds.
 * @property fromIndex The index of the day the keyboard move started from, in the previous grid.
 * @property offset The offset of the keyboard move, used to skip non-selectable days.
 * @property toPreviousMonth Whether the previous month was loaded, as opposed to the next one.
 */
private class PendingDayFocus<T>(
    val anchorDate: T,
    val anchorIndex: Int,
    val targetIndex: Int,
    val fromIndex: Int,
    val offset: Int,
    val toPreviousMonth: Boolean
) {
    fun resolveIn(days: List<CalendarMenuData.MonthDay<T>>): Int? {
        val newAnchorIndex = days.indexOfFirst { it.date == anchorDate }
        if (newAnchorIndex < 0) return null
        return (targetIndex + newAnchorIndex - anchorIndex).takeIf { it in days.indices }
    }
}

/**
 * Keyboard focus navigation between the day items of the calendar grid.
 *
 * Non-selectable days are skipped, and moving past the bounds of the displayed month loads the
 * adjacent one before focusing the target day. If the adjacent month has no selectable day in that
 * direction, the original month is loaded back and its day refocused.
 *
 * @param T The date type.
 */
@Stable
private class DayFocusNavigation<T> {

    var days: List<CalendarMenuData.MonthDay<T>> = emptyList()
        private set

    /** A [FocusRequester] per day item, indexed like the flattened grid. */
    var focusRequesters: List<FocusRequester> = emptyList()
        private set

    var selectableDates: SelectableDates<T> = SelectableDates { true }
    var onLoadPreviousMonth: () -> Unit = {}
    var onLoadNextMonth: () -> Unit = {}

    private var pendingDayFocus: PendingDayFocus<T>? = null
    private var restoredDayFocusIndex: Int? = null

    fun updateDays(newDays: List<CalendarMenuData.MonthDay<T>>) {
        if (newDays.size != focusRequesters.size) {
            focusRequesters = List(newDays.size) { FocusRequester() }
        }
        days = newDays
    }

    /**
     * Moves the focus from the day at [fromIndex] by [offset] grid cells, loading the adjacent
     * month when the target is out of the displayed month.
     */
    fun moveFocus(fromIndex: Int, offset: Int) {
        val targetIndex = firstSelectableOrOutOfMonth(fromIndex + offset, offset)
        if (isInMonth(targetIndex)) {
            focusRequesters[targetIndex].requestFocus()
            return
        }
        val toPreviousMonth = targetIndex < days.indexOfFirst { !it.isOutOfMonth }
        val anchorIndex = if (toPreviousMonth) 0 else days.lastIndex
        pendingDayFocus = PendingDayFocus(
            anchorDate = days[anchorIndex].date,
            anchorIndex = anchorIndex,
            targetIndex = targetIndex,
            fromIndex = fromIndex,
            offset = offset,
            toPreviousMonth = toPreviousMonth
        )
        if (toPreviousMonth) onLoadPreviousMonth() else onLoadNextMonth()
    }

    /** Applies a focus move pending on a month change, once the new [days] are displayed. */
    fun onDaysDisplayed() {
        restoredDayFocusIndex?.let { focusRequesters.getOrNull(it)?.requestFocus() }
        restoredDayFocusIndex = null

        val pending = pendingDayFocus ?: return
        pendingDayFocus = null
        val resolved = pending.resolveIn(days) ?: return
        val target = firstSelectableOrOutOfMonth(resolved, pending.offset)
        if (isInMonth(target)) {
            focusRequesters[target].requestFocus()
        } else {
            // No selectable day in that direction: go back to the month the move started from and
            // focus its day again, as it may have lost focus while showing a disabled day.
            restoredDayFocusIndex = pending.fromIndex
            if (pending.toPreviousMonth) onLoadNextMonth() else onLoadPreviousMonth()
        }
    }

    private fun isInMonth(index: Int): Boolean = days.getOrNull(index)?.isOutOfMonth == false

    /**
     * Returns the index of the first selectable day of the displayed month from [index], stepping
     * by [offset], or the first index falling outside of the displayed month.
     */
    private fun firstSelectableOrOutOfMonth(index: Int, offset: Int): Int {
        var target = index
        while (isInMonth(target) && !selectableDates.isSelectable(days[target].date)) {
            target += offset
        }
        return target
    }
}

@Composable
private fun <T> rememberDayFocusNavigation(
    calendar: CalendarMenuData<T>,
    selectableDates: SelectableDates<T>,
    onLoadPreviousMonth: () -> Unit,
    onLoadNextMonth: () -> Unit
): DayFocusNavigation<T> {
    val navigation = remember { DayFocusNavigation<T>() }
    navigation.selectableDates = selectableDates
    navigation.onLoadPreviousMonth = onLoadPreviousMonth
    navigation.onLoadNextMonth = onLoadNextMonth
    remember(calendar) { navigation.updateDays(calendar.daysMatrix.flatten()) }

    // Once a new month is displayed, focus the day the keyboard navigation was heading to.
    LaunchedEffect(navigation.days) { navigation.onDaysDisplayed() }

    return navigation
}

@Composable
internal fun <T> CalendarMenu(
    calendar: CalendarMenuData<T>,
    today: T,
    selectableDates: SelectableDates<T>,
    onDayClicked: (T) -> Unit,
    onLoadPreviousMonth: () -> Unit,
    onLoadNextMonth: () -> Unit,
    onLoadPreviousYear: () -> Unit,
    onLoadNextYear: () -> Unit,
    modifier: Modifier = Modifier,
    dayOfWeekNames: DayOfWeekNames = DayOfWeekNames.ENGLISH_ABBREVIATED,
    selectedDate: T? = null,
    rangeRoleProvider: ((T) -> DayRangeRole)? = null,
    onDayHovered: ((T?) -> Unit)? = null,
) {
    val theme = Carbon.theme
    val adaptation = LocalCarbonAdaptation.current

    val regularTextStyle = Carbon.typography.bodyCompact01.copy(color = theme.textPrimary)

    val dayTextStyles = CalendarDayTextStyles(
        regular = regularTextStyle,
        outOfMonth = regularTextStyle.copy(color = theme.textSecondary),
        today = regularTextStyle.copy(
            color = theme.linkPrimary,
            fontWeight = FontWeight.SemiBold
        ),
        disabled = regularTextStyle.copy(color = theme.textDisabled),
        selected = regularTextStyle.copy(
            color = theme.textOnColor,
            fontWeight = FontWeight.SemiBold
        )
    )

    val dayItemIndication = remember(theme) { FocusIndication(theme) }

    val rotatedDayOfWeekNames = remember(dayOfWeekNames) {
        with(dayOfWeekNames.names) { listOf(last()) + dropLast(1) }
    }

    // Day hovered by the pointer or focused with the keyboard, previewed as a range endpoint.
    var highlightedDate by remember { mutableStateOf<T?>(null) }

    LaunchedEffect(highlightedDate) {
        onDayHovered?.invoke(highlightedDate)
    }

    val dayFocusNavigation = rememberDayFocusNavigation(
        calendar = calendar,
        selectableDates = selectableDates,
        onLoadPreviousMonth = onLoadPreviousMonth,
        onLoadNextMonth = onLoadNextMonth
    )
    val daysPerWeek = calendar.daysMatrix.firstOrNull()?.size ?: DAYS_PER_WEEK

    CarbonLayer {
        Column(
            modifier = modifier
                .width(calendarMenuWidth)
                .dropShadow(
                    shape = RectangleShape,
                    shadow = Shadow(
                        radius = 3.dp,
                        spread = 0.dp,
                        color = Color.Black.copy(alpha = .2f),
                        offset = DpOffset(0.dp, 2.dp)
                    )
                )
                .layerBackground()
                .padding(SpacingScale.spacing02),
        ) {
            if (adaptation == Adaptation.Touchscreens) {
                TouchscreenYearMonthSelector(
                    calendar = calendar,
                    onLoadPreviousMonth = onLoadPreviousMonth,
                    onLoadNextMonth = onLoadNextMonth,
                    onLoadPreviousYear = onLoadPreviousYear,
                    onLoadNextYear = onLoadNextYear,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(CalendarDatePickerTestTags.MENU_TOUCHSCREEN_YEARMONTH_SELECTOR)
                )
            } else {
                DefaultYearMonthSelector(
                    calendar = calendar,
                    onLoadPreviousMonth = onLoadPreviousMonth,
                    onLoadNextMonth = onLoadNextMonth,
                    onLoadPreviousYear = onLoadPreviousYear,
                    onLoadNextYear = onLoadNextYear,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(CalendarDatePickerTestTags.MENU_DEFAULT_YEARMONTH_SELECTOR)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(SpacingScale.spacing08)
            ) {
                rotatedDayOfWeekNames.forEach { dayName ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        BasicText(
                            text = dayName,
                            style = regularTextStyle,
                        )
                    }
                }
            }

            Column {
                calendar.daysMatrix.forEachIndexed { weekIndex, week ->
                    Row(
                        modifier = Modifier.height(SpacingScale.spacing08),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        week.forEachIndexed { dayIndex, day ->
                            val index = weekIndex * daysPerWeek + dayIndex
                            CalendarDayItem(
                                day = day.dateString,
                                isEnabled = selectableDates.isSelectable(day.date),
                                isToday = day.date == today,
                                isSelected = day.date == selectedDate,
                                isOutOfMonth = day.isOutOfMonth,
                                rangeRole = rangeRoleProvider?.invoke(day.date)
                                    ?: DayRangeRole.None,
                                onHighlightChange = { highlighted ->
                                    if (highlighted) {
                                        highlightedDate = day.date
                                    } else if (highlightedDate == day.date) {
                                        highlightedDate = null
                                    }
                                },
                                textStyles = dayTextStyles,
                                indication = dayItemIndication,
                                onClick = { onDayClicked(day.date) },
                                modifier = Modifier
                                    .menuKeyboardNavigation(daysPerWeek) { offset ->
                                        dayFocusNavigation.moveFocus(index, offset)
                                    }
                                    .focusRequester(dayFocusNavigation.focusRequesters[index])
                                    .fillMaxHeight()
                                    .weight(1f)
                                    .testTag(
                                        CalendarDatePickerTestTags.MENU_DAY_ITEM +
                                            "_${day.date}"
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> DefaultYearMonthSelector(
    calendar: CalendarMenuData<T>,
    onLoadPreviousMonth: () -> Unit,
    onLoadNextMonth: () -> Unit,
    onLoadPreviousYear: () -> Unit,
    onLoadNextYear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .testTag(CalendarDatePickerTestTags.MENU_DEFAULT_YEARMONTH_SELECTOR)
    ) {
        IconButton(
            iconPainter = rememberVectorPainter(chevronLeftIcon),
            buttonType = ButtonType.Ghost,
            buttonSize = ButtonSize.Medium,
            contentDescription = stringResource(
                Res.string.carbon_datepicker_calendar_loadPreviousMonth_description
            ),
            onClick = onLoadPreviousMonth,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .testTag(CalendarDatePickerTestTags.MENU_PREV_MONTH_BUTTON)
        )

        IconButton(
            iconPainter = rememberVectorPainter(chevronRightIcon),
            buttonType = ButtonType.Ghost,
            buttonSize = ButtonSize.Medium,
            contentDescription = stringResource(
                Res.string.carbon_datepicker_calendar_loadNextMonth_description
            ),
            onClick = onLoadNextMonth,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .testTag(CalendarDatePickerTestTags.MENU_NEXT_MONTH_BUTTON)
        )

        Row(
            modifier = Modifier
                .fillMaxHeight()
                .align(Alignment.Center)
                .padding(horizontal = SpacingScale.spacing09),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = calendar.monthName,
                style = Carbon.typography.headingCompact01.copy(
                    color = Carbon.theme.textPrimary,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.testTag(CalendarDatePickerTestTags.MENU_MONTH)
            )

            DefaultYearSelector(
                calendar = calendar,
                onLoadNextYear = onLoadNextYear,
                onLoadPreviousYear = onLoadPreviousYear
            )
        }
    }
}

@Composable
private fun <T> DefaultYearSelector(
    calendar: CalendarMenuData<T>,
    onLoadNextYear: () -> Unit,
    onLoadPreviousYear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = Carbon.theme
    val isInPreview = LocalInspectionMode.current
    val yearSelectorInteractionSource = remember { MutableInteractionSource() }
    val isYearSelectorHovered by yearSelectorInteractionSource.collectIsHoveredAsState()

    Row(
        modifier = modifier.hoverable(interactionSource = yearSelectorInteractionSource),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            text = calendar.yearName,
            style = Carbon.typography.headingCompact01.copy(
                color = Carbon.theme.textPrimary,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .padding(start = SpacingScale.spacing03)
                .testTag(CalendarDatePickerTestTags.MENU_YEAR)
        )

        val nextYearInteractionSource = remember { MutableInteractionSource() }
        val prevYearInteractionSource = remember { MutableInteractionSource() }

        val nextYearIsFocused by nextYearInteractionSource.collectIsFocusedAsState()
        val prevYearIsFocused by prevYearInteractionSource.collectIsFocusedAsState()

        Column(
            modifier = Modifier
                .padding(start = SpacingScale.spacing02)
                .graphicsLayer {
                    alpha =
                        if (isYearSelectorHovered ||
                            nextYearIsFocused ||
                            prevYearIsFocused ||
                            isInPreview
                        ) 1f else 0f
                }
        ) {
            @Composable
            fun CaretButton(
                icon: ImageVector,
                onClick: () -> Unit,
                contentDescription: String,
                modifier: Modifier = Modifier,
                interactionSource: MutableInteractionSource =
                    remember { MutableInteractionSource() },
            ) {
                val isHovered by interactionSource.collectIsHoveredAsState()
                val isFocused by interactionSource.collectIsFocusedAsState()

                Box(
                    modifier = modifier
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                        .width(16.dp)
                        .padding(vertical = SpacingScale.spacing01)
                        .semantics(mergeDescendants = true) {
                            this.contentDescription = contentDescription
                        }
                ) {
                    Image(
                        painter = rememberVectorPainter(icon),
                        colorFilter = ColorFilter.tint(
                            if (isHovered || isFocused) theme.buttonColors.buttonPrimary
                            else theme.iconPrimary
                        ),
                        contentDescription = null
                    )
                }
            }

            CaretButton(
                icon = CaretIncreaseYear,
                onClick = onLoadNextYear,
                contentDescription = stringResource(
                    Res.string.carbon_datepicker_calendar_loadNextYear_description
                ),
                interactionSource = nextYearInteractionSource,
                modifier = Modifier
                    .testTag(CalendarDatePickerTestTags.MENU_NEXT_YEAR_BUTTON)
            )

            CaretButton(
                icon = CaretDecreaseYear,
                onClick = onLoadPreviousYear,
                contentDescription = stringResource(
                    Res.string.carbon_datepicker_calendar_loadPreviousYear_description
                ),
                interactionSource = prevYearInteractionSource,
                modifier = Modifier
                    .testTag(CalendarDatePickerTestTags.MENU_PREV_YEAR_BUTTON)
            )
        }
    }
}

@Composable
private fun <T> TouchscreenYearMonthSelector(
    calendar: CalendarMenuData<T>,
    onLoadPreviousMonth: () -> Unit,
    onLoadNextMonth: () -> Unit,
    onLoadPreviousYear: () -> Unit,
    onLoadNextYear: () -> Unit,
    modifier: Modifier = Modifier
) {
    @Composable
    fun ValueSelector(
        value: String,
        loadPrevDescription: String,
        loadNextDescription: String,
        loadPrevTestTag: String,
        loadNextTestTag: String,
        valueTestTag: String,
        onLoadPrev: () -> Unit,
        onLoadNext: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            IconButton(
                iconPainter = rememberVectorPainter(chevronLeftIcon),
                buttonType = ButtonType.Ghost,
                buttonSize = ButtonSize.Medium,
                contentDescription = loadPrevDescription,
                onClick = onLoadPrev,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .testTag(loadPrevTestTag)
            )

            IconButton(
                iconPainter = rememberVectorPainter(chevronRightIcon),
                buttonType = ButtonType.Ghost,
                buttonSize = ButtonSize.Medium,
                contentDescription = loadNextDescription,
                onClick = onLoadNext,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .testTag(loadNextTestTag)
            )

            BasicText(
                text = value,
                style = Carbon.typography.headingCompact01.copy(
                    color = Carbon.theme.textPrimary,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier
                    .align(Alignment.Center)
                    .testTag(valueTestTag)
            )
        }
    }

    Column(modifier = modifier) {
        ValueSelector(
            value = calendar.yearName,
            loadPrevDescription = stringResource(
                Res.string.carbon_datepicker_calendar_loadPreviousYear_description
            ),
            loadNextDescription = stringResource(
                Res.string.carbon_datepicker_calendar_loadNextYear_description
            ),
            loadPrevTestTag = CalendarDatePickerTestTags.MENU_PREV_YEAR_BUTTON,
            loadNextTestTag = CalendarDatePickerTestTags.MENU_NEXT_YEAR_BUTTON,
            valueTestTag = CalendarDatePickerTestTags.MENU_YEAR,
            onLoadPrev = onLoadPreviousYear,
            onLoadNext = onLoadNextYear,
        )
        ValueSelector(
            value = calendar.monthName,
            loadPrevDescription = stringResource(
                Res.string.carbon_datepicker_calendar_loadPreviousMonth_description
            ),
            loadNextDescription = stringResource(
                Res.string.carbon_datepicker_calendar_loadNextMonth_description
            ),
            loadPrevTestTag = CalendarDatePickerTestTags.MENU_PREV_MONTH_BUTTON,
            loadNextTestTag = CalendarDatePickerTestTags.MENU_NEXT_MONTH_BUTTON,
            valueTestTag = CalendarDatePickerTestTags.MENU_MONTH,
            onLoadPrev = onLoadPreviousMonth,
            onLoadNext = onLoadNextMonth,
        )
    }
}

@Composable
private fun CalendarDayItem(
    day: String,
    isEnabled: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    isOutOfMonth: Boolean,
    textStyles: CalendarDayTextStyles,
    indication: Indication,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rangeRole: DayRangeRole = DayRangeRole.None,
    onHighlightChange: (Boolean) -> Unit = {},
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    // A day is highlighted when hovered with a pointer or focused with the keyboard.
    LaunchedEffect(isHovered, isFocused) {
        onHighlightChange(isHovered || isFocused)
    }

    val isSelectedOrEndpoint = isSelected ||
        rangeRole == DayRangeRole.Start ||
        rangeRole == DayRangeRole.End

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clickable(
                onClick = onClick,
                enabled = isEnabled,
                interactionSource = interactionSource,
                indication = indication
            )
            .pointerHoverIcon(PointerIcon.Hand)
            .background(
                when {
                    isSelectedOrEndpoint -> Carbon.theme.backgroundBrand
                    rangeRole == DayRangeRole.InRange -> Carbon.theme.highlight
                    isHovered -> Carbon.theme.layerHoverColor(Carbon.layer)
                    else -> Color.Transparent
                }
            )
    ) {
        BasicText(
            text = day,
            style = textStyles.styleFor(
                isEnabled = isEnabled,
                isToday = isToday,
                isSelectedOrEndpoint = isSelectedOrEndpoint,
                isOutOfMonth = isOutOfMonth
            ),
        )

        if (isToday && !isSelectedOrEndpoint) {
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .size(4.dp)
                    .background(Carbon.theme.linkPrimary)
                    .align(Alignment.BottomCenter)
            )
        }
    }
}

/**
 * The set of text styles used to render a day cell in the calendar menu, depending on its state.
 */
@Stable
private class CalendarDayTextStyles(
    val regular: TextStyle,
    val outOfMonth: TextStyle,
    val today: TextStyle,
    val disabled: TextStyle,
    val selected: TextStyle
) {

    fun styleFor(
        isEnabled: Boolean,
        isToday: Boolean,
        isSelectedOrEndpoint: Boolean,
        isOutOfMonth: Boolean
    ): TextStyle = when {
        !isEnabled && isToday -> today.merge(disabled)
        !isEnabled -> disabled
        isSelectedOrEndpoint -> selected
        isToday -> today
        isOutOfMonth -> outOfMonth
        else -> regular
    }
}

/**
 * Convenience overload rendering a [CalendarMenu] for a single-date [CalendarDatePickerState],
 * highlighting its [CalendarDatePickerState.selectedDate].
 */
@Composable
internal fun <T> CalendarMenu(
    datePickerState: CalendarDatePickerState<T>,
    onDayClicked: (T) -> Unit,
    modifier: Modifier = Modifier,
    dayOfWeekNames: DayOfWeekNames = DayOfWeekNames.ENGLISH_ABBREVIATED,
) {
    val calendar by datePickerState.calendarMenuData
    CalendarMenu(
        calendar = calendar,
        today = datePickerState.today,
        selectableDates = datePickerState.selectableDates,
        onDayClicked = onDayClicked,
        onLoadPreviousMonth = datePickerState::onLoadPreviousMonth,
        onLoadNextMonth = datePickerState::onLoadNextMonth,
        onLoadPreviousYear = datePickerState::onLoadPreviousYear,
        onLoadNextYear = datePickerState::onLoadNextYear,
        modifier = modifier,
        dayOfWeekNames = dayOfWeekNames,
        selectedDate = datePickerState.selectedDate,
    )
}

@Preview
@Composable
private fun CalendarMenuPreview() {
    CarbonDesignSystem {
        val today = remember {
            LocalDate(2025, 12, 1)
        }

        val pickerState = rememberCalendarDatePickerState(
            today = today,
            selectableDates = { it != today.plus(1, DateTimeUnit.DAY) },
        )

        pickerState.selectedDate = today.plus(2, DateTimeUnit.DAY)

        CalendarMenu(
            datePickerState = pickerState,
            onDayClicked = {},
            modifier = Modifier.padding(SpacingScale.spacing04)
        )
    }
}

@Preview
@Composable
private fun TouchscreenCalendarMenuPreview() {
    CarbonDesignSystem(adaptation = Adaptation.Touchscreens) {
        val today = remember {
            LocalDate(2025, 12, 1)
        }

        val pickerState = rememberCalendarDatePickerState(
            today = today,
            selectableDates = { it != today.plus(1, DateTimeUnit.DAY) },
        )

        pickerState.selectedDate = today.plus(2, DateTimeUnit.DAY)

        CalendarMenu(
            datePickerState = pickerState,
            onDayClicked = {},
            modifier = Modifier.padding(SpacingScale.spacing04)
        )
    }
}
