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

package com.gabrieldrn.carbon.catalog.embed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gabrieldrn.carbon.checkbox.Checkbox
import com.gabrieldrn.carbon.contentswitcher.ContentSwitcher
import com.gabrieldrn.carbon.datepicker.CalendarDatePicker
import com.gabrieldrn.carbon.datepicker.rememberCalendarDatePickerState
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale
import com.gabrieldrn.carbon.radiobutton.RadioButton
import com.gabrieldrn.carbon.slider.Slider
import com.gabrieldrn.carbon.tab.TabItem
import com.gabrieldrn.carbon.tab.TabList
import com.gabrieldrn.carbon.toggle.Toggle
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

// Minimal demos of input and selection components.

private const val SLIDER_INITIAL_VALUE = 5f

@Composable
internal fun CheckboxEmbed() {
    Column(verticalArrangement = Arrangement.spacedBy(SpacingScale.spacing03)) {
        listOf("Checkbox label", "Another option").forEachIndexed { index, label ->
            var checked by remember { mutableStateOf(index == 0) }
            Checkbox(checked = checked, label = label, onClick = { checked = !checked })
        }
    }
}

@Composable
internal fun ContentSwitcherEmbed() {
    val options = remember { listOf("First", "Second", "Third") }
    var selected by remember { mutableStateOf(options.first()) }
    ContentSwitcher(
        options = options,
        selectedOption = selected,
        onOptionSelected = { selected = it },
    )
}

@Composable
internal fun DatePickerEmbed() {
    val today = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    }
    val state = rememberCalendarDatePickerState(today = today)
    var fieldValue by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    CalendarDatePicker(
        datePickerState = state,
        label = "Date",
        value = fieldValue,
        expanded = expanded,
        placeholderText = "yyyy/mm/dd",
        onValueChange = { fieldValue = it },
        onExpandedChange = { expanded = it },
        onDismissRequest = { expanded = false },
        modifier = Modifier.widthIn(max = 288.dp),
    )
}

@Composable
internal fun RadioButtonEmbed() {
    val options = remember { listOf("Option 1", "Option 2", "Option 3") }
    var selected by remember { mutableStateOf(options.first()) }
    Column(verticalArrangement = Arrangement.spacedBy(SpacingScale.spacing03)) {
        options.forEach { option ->
            RadioButton(
                selected = selected == option,
                label = option,
                onClick = { selected = option },
            )
        }
    }
}

@Composable
internal fun SliderEmbed() {
    var value by remember { mutableFloatStateOf(SLIDER_INITIAL_VALUE) }
    Slider(
        value = value,
        startLabel = "0",
        endLabel = "10",
        onValueChange = { value = it },
        label = "Slider label",
        sliderRange = 0f..10f,
        steps = 9,
        modifier = Modifier.widthIn(max = EMBED_FIELD_MAX_WIDTH),
    )
}

@Composable
internal fun TabsEmbed() {
    val tabs = remember {
        listOf(
            TabItem(label = "Dashboard"),
            TabItem(label = "Monitoring"),
            TabItem(label = "Activity"),
            TabItem(label = "Disabled", enabled = false),
        )
    }
    var selected by remember { mutableStateOf(tabs.first()) }
    TabList(tabs = tabs, selectedTab = selected, onTabSelected = { selected = it })
}

@Composable
internal fun ToggleEmbed() {
    var isToggled by remember { mutableStateOf(true) }
    Toggle(
        isToggled = isToggled,
        onToggleChange = { isToggled = it },
        label = "Toggle label",
        actionText = if (isToggled) "On" else "Off",
    )
}
