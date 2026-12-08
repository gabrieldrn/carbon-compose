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

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gabrieldrn.carbon.accordion.Accordion
import com.gabrieldrn.carbon.breadcrumb.Breadcrumb
import com.gabrieldrn.carbon.button.Button
import com.gabrieldrn.carbon.catalog.Destination
import com.gabrieldrn.carbon.catalog.dropdown.DefaultDemoDropdown
import com.gabrieldrn.carbon.catalog.dropdown.MultiselectDemoDropdown
import com.gabrieldrn.carbon.checkbox.Checkbox
import com.gabrieldrn.carbon.contentswitcher.ContentSwitcher
import com.gabrieldrn.carbon.dropdown.base.DropdownInteractiveState
import com.gabrieldrn.carbon.dropdown.base.DropdownSize
import com.gabrieldrn.carbon.loading.Loading
import com.gabrieldrn.carbon.progressbar.ProgressBar
import com.gabrieldrn.carbon.radiobutton.RadioButton
import com.gabrieldrn.carbon.slider.Slider
import com.gabrieldrn.carbon.textinput.TextInput
import com.gabrieldrn.carbon.toggle.Toggle

/**
 * A minimal, self-contained demonstration of a component, meant to be embedded in the
 * documentation website. Full demonstrations with parameters live in the catalog screens.
 *
 * @property minHeight Minimum height reserved for the demo, e.g. to leave room for popups
 * (menus, calendars, tooltips) that would otherwise be clipped by the embedding frame.
 * @property content The demo content.
 */
data class EmbeddedDemo(
    val minHeight: Dp = Dp.Unspecified,
    val content: @Composable () -> Unit,
)

/**
 * Minimal demos, indexed by catalog [Destination]. The destination's route is used as the demo
 * identifier by the documentation website.
 */
val embeddedDemos: Map<Destination, EmbeddedDemo> = mapOf(
    // Height of the demo with all sections expanded (desktop widths): the frame doesn't resize
    // when sections are toggled.
    Destination.Accordion to EmbeddedDemo(minHeight = 393.dp) { AccordionEmbed() },
    Destination.Breadcrumb to EmbeddedDemo { BreadcrumbEmbed() },
    Destination.Button to EmbeddedDemo { ButtonEmbed() },
    Destination.Checkbox to EmbeddedDemo { CheckboxEmbed() },
    Destination.ContentSwitcher to EmbeddedDemo { ContentSwitcherEmbed() },
    Destination.DatePicker to EmbeddedDemo(minHeight = 460.dp) { DatePickerEmbed() },
    Destination.Dropdown to EmbeddedDemo(minHeight = 380.dp) {
        DefaultDemoDropdown(
            state = DropdownInteractiveState.Enabled,
            size = DropdownSize.Large,
            isInlined = false,
            maxFieldWidth = EMBED_FIELD_MAX_WIDTH,
        )
    },
    Destination.Loading to EmbeddedDemo { Loading() },
    Destination.MultiSelect to EmbeddedDemo(minHeight = 380.dp) {
        MultiselectDemoDropdown(
            state = DropdownInteractiveState.Enabled,
            size = DropdownSize.Large,
        )
    },
    Destination.Notification to EmbeddedDemo { NotificationEmbed() },
    Destination.Popover to EmbeddedDemo(minHeight = 260.dp) { PopoverEmbed() },
    Destination.ProgressBar to EmbeddedDemo { ProgressBarEmbed() },
    Destination.RadioButton to EmbeddedDemo { RadioButtonEmbed() },
    Destination.Slider to EmbeddedDemo { SliderEmbed() },
    Destination.Tabs to EmbeddedDemo { TabsEmbed() },
    Destination.Tag to EmbeddedDemo { TagEmbed() },
    Destination.TextInput to EmbeddedDemo {
        TextInput(
            label = "Text input",
            textFieldState = rememberTextFieldState(),
            placeholderText = "Placeholder",
            helperText = "Helper text",
            modifier = Modifier.widthIn(max = EMBED_FIELD_MAX_WIDTH),
        )
    },
    Destination.Toggle to EmbeddedDemo { ToggleEmbed() },
    Destination.Tooltip to EmbeddedDemo(minHeight = 140.dp) { TooltipEmbed() },
)

internal val EMBED_FIELD_MAX_WIDTH = 400.dp

internal const val DEMO_BODY =
    "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor " +
        "incididunt ut labore et dolore magna aliqua."
