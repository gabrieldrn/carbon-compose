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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.accordion.Accordion
import com.gabrieldrn.carbon.accordion.AccordionSection
import com.gabrieldrn.carbon.accordion.AccordionSize
import com.gabrieldrn.carbon.breadcrumb.Breadcrumb
import com.gabrieldrn.carbon.button.Button
import com.gabrieldrn.carbon.button.ButtonType
import com.gabrieldrn.carbon.button.IconButton
import com.gabrieldrn.carbon.catalog.Res
import com.gabrieldrn.carbon.catalog.ic_add
import com.gabrieldrn.carbon.catalog.ic_cognitive
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale
import com.gabrieldrn.carbon.notification.InlineNotification
import com.gabrieldrn.carbon.notification.NotificationStatus
import com.gabrieldrn.carbon.popover.carettip.PopoverCaretTipBox
import com.gabrieldrn.carbon.popover.carettip.PopoverCaretTipPlacement
import com.gabrieldrn.carbon.progressbar.IndeterminateProgressBar
import com.gabrieldrn.carbon.progressbar.ProgressBar
import com.gabrieldrn.carbon.tag.ReadOnlyTag
import com.gabrieldrn.carbon.tag.TagType
import com.gabrieldrn.carbon.tooltip.TooltipParameters
import org.jetbrains.compose.resources.painterResource

// Minimal demos of action, navigation and feedback components.

private const val ACCORDION_SECTIONS = 3

@Composable
internal fun AccordionEmbed() {
    val sections = remember {
        (1..ACCORDION_SECTIONS).map {
            AccordionSection(AnnotatedString("Section $it"), AnnotatedString(DEMO_BODY))
        }
    }
    Accordion(sections = sections, size = AccordionSize.Large)
}

@Composable
internal fun BreadcrumbEmbed() {
    val breadcrumbs = remember {
        listOf(Breadcrumb("Home"), Breadcrumb("Components"), Breadcrumb("Breadcrumb"))
    }
    Breadcrumb(breadcrumbs = breadcrumbs, onBreadcrumbClick = {})
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ButtonEmbed() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(SpacingScale.spacing05),
        verticalArrangement = Arrangement.spacedBy(SpacingScale.spacing05),
    ) {
        listOf(ButtonType.Primary, ButtonType.Secondary, ButtonType.Tertiary, ButtonType.Ghost)
            .forEach { type ->
                Button(
                    label = type.name,
                    onClick = {},
                    iconPainter = painterResource(Res.drawable.ic_add),
                    buttonType = type,
                )
            }
        IconButton(
            onClick = {},
            iconPainter = painterResource(Res.drawable.ic_add),
            contentDescription = "Icon button",
        )
    }
}

@Composable
internal fun NotificationEmbed() {
    InlineNotification(
        title = "Notification title",
        body = DEMO_BODY,
        status = NotificationStatus.Informational,
        onClose = {},
    )
}

@Composable
internal fun PopoverEmbed() {
    var isVisible by remember { mutableStateOf(false) }
    PopoverCaretTipBox(
        isVisible = isVisible,
        placement = PopoverCaretTipPlacement.Bottom,
        popoverMaxWidth = 300.dp,
        popoverContent = {
            BasicText(
                text = DEMO_BODY,
                style = Carbon.typography.body01.copy(color = Carbon.theme.textPrimary),
                modifier = Modifier.padding(SpacingScale.spacing05),
            )
        },
        onDismissRequest = { isVisible = false },
    ) {
        IconButton(
            iconPainter = painterResource(Res.drawable.ic_cognitive),
            onClick = { isVisible = !isVisible },
            contentDescription = "Toggle popover",
        )
    }
}

@Composable
internal fun ProgressBarEmbed() {
    Column(
        verticalArrangement = Arrangement.spacedBy(SpacingScale.spacing07),
        modifier = Modifier.widthIn(max = EMBED_FIELD_MAX_WIDTH),
    ) {
        ProgressBar(value = .75f, labelText = "Determinate", helperText = "75%")
        IndeterminateProgressBar(labelText = "Indeterminate", helperText = "Loading...")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TagEmbed() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(SpacingScale.spacing03),
        verticalArrangement = Arrangement.spacedBy(SpacingScale.spacing03),
    ) {
        TagType.entries.forEach { type -> ReadOnlyTag(text = type.name, type = type) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TooltipEmbed() {
    Button(
        label = "Hover me",
        onClick = {},
        tooltipParameters = TooltipParameters(
            text = "Tooltips display additional information",
            singleLine = true,
            placement = PopoverCaretTipPlacement.Bottom,
        ),
    )
}
