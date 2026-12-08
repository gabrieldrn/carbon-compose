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

package com.gabrieldrn.carbon.website.data

/**
 * A symbol of the API reference (Dokka) of the `carbon` module.
 *
 * @property name Name of the symbol.
 * @property path Path of the symbol page, relative to the `carbon` module root of the API
 * reference.
 */
data class ApiReference(val name: String, val path: String)

/**
 * Documentation of a component available in Carbon Compose.
 *
 * @property slug Slug of the component page; must match the page file name in `pages/components`.
 * @property title Title of the component.
 * @property catalogRoute Route of the component in the catalog app (see catalog `Destination.kt`).
 * @property carbonSpec Slug of the component on carbondesignsystem.com.
 * @property description Short description of the component, from the Carbon guidelines.
 * @property apiReferences Main symbols of the component API.
 * @property usage Usage code sample.
 */
@Suppress("MaxLineLength", "LongParameterList")
enum class ComponentDoc(
    val slug: String,
    val title: String,
    val catalogRoute: String,
    val carbonSpec: String,
    val description: String,
    val apiReferences: List<ApiReference>,
    val usage: String,
) {
    Accordion(
        slug = "accordion",
        title = "Accordion",
        catalogRoute = "accordion",
        carbonSpec = "accordion",
        description = "An accordion is a vertically stacked list of headers that reveal or hide associated sections of content.",
        apiReferences = listOf(
            ApiReference("Accordion", "com.gabrieldrn.carbon.accordion/-accordion.html"),
        ),
        usage = """
            val sections = listOf(
                AccordionSection(AnnotatedString("Section 1"), AnnotatedString("Content 1")),
                AccordionSection(AnnotatedString("Section 2"), AnnotatedString("Content 2")),
            )

            Accordion(sections = sections, size = AccordionSize.Large)
        """.trimIndent(),
    ),
    Breadcrumb(
        slug = "breadcrumb",
        title = "Breadcrumb",
        catalogRoute = "breadcrumb",
        carbonSpec = "breadcrumb",
        description = "The breadcrumb is a secondary navigation pattern that helps a user understand the hierarchy among levels and navigate back through them.",
        apiReferences = listOf(
            ApiReference("Breadcrumb", "com.gabrieldrn.carbon.breadcrumb/-breadcrumb.html"),
        ),
        usage = """
            Breadcrumb(
                breadcrumbs = listOf(Breadcrumb("Home"), Breadcrumb("Components"), Breadcrumb("Breadcrumb")),
                onBreadcrumbClick = { breadcrumb -> /* Navigate */ },
            )
        """.trimIndent(),
    ),
    Button(
        slug = "button",
        title = "Button",
        catalogRoute = "button",
        carbonSpec = "button",
        description = "Buttons are clickable elements that are used to trigger actions. They communicate calls to action to the user and allow users to interact with pages in a variety of ways.",
        apiReferences = listOf(
            ApiReference("Button", "com.gabrieldrn.carbon.button/-button.html"),
            ApiReference("IconButton", "com.gabrieldrn.carbon.button/-icon-button.html"),
        ),
        usage = """
            Button(
                label = "Primary",
                onClick = { /* Do something */ },
                iconPainter = painterResource(Res.drawable.ic_add),
                buttonType = ButtonType.Primary,
            )

            IconButton(
                iconPainter = painterResource(Res.drawable.ic_add),
                onClick = { /* Do something */ },
                contentDescription = "Add",
            )
        """.trimIndent(),
    ),
    Checkbox(
        slug = "checkbox",
        title = "Checkbox",
        catalogRoute = "checkbox",
        carbonSpec = "checkbox",
        description = "Checkboxes are used when there are multiple items to select in a list. Users can select zero, one, or any number of items.",
        apiReferences = listOf(
            ApiReference("Checkbox", "com.gabrieldrn.carbon.checkbox/-checkbox.html"),
        ),
        usage = """
            var checked by remember { mutableStateOf(false) }

            Checkbox(
                checked = checked,
                label = "Checkbox label",
                onClick = { checked = !checked },
            )
        """.trimIndent(),
    ),
    ContentSwitcher(
        slug = "content-switcher",
        title = "Content switcher",
        catalogRoute = "contentswitcher",
        carbonSpec = "content-switcher",
        description = "Content switchers allow users to toggle between two or more content sections within the same space on screen.",
        apiReferences = listOf(
            ApiReference("ContentSwitcher", "com.gabrieldrn.carbon.contentswitcher/-content-switcher.html"),
            ApiReference("IconContentSwitcher", "com.gabrieldrn.carbon.contentswitcher/-icon-content-switcher.html"),
        ),
        usage = """
            val options = listOf("First", "Second", "Third")
            var selected by remember { mutableStateOf(options.first()) }

            ContentSwitcher(
                options = options,
                selectedOption = selected,
                onOptionSelected = { selected = it },
            )
        """.trimIndent(),
    ),
    DatePicker(
        slug = "date-picker",
        title = "Date picker",
        catalogRoute = "datepicker",
        carbonSpec = "date-picker",
        description = "A date picker allows users to select a date from a calendar or to type it in a text field.",
        apiReferences = listOf(
            ApiReference("SimpleDateInput", "com.gabrieldrn.carbon.datepicker/-simple-date-input.html"),
            ApiReference("CalendarDatePicker", "com.gabrieldrn.carbon.datepicker/-calendar-date-picker.html"),
        ),
        usage = """
            val state = rememberCalendarDatePickerState(today = today)
            var value by remember { mutableStateOf("") }
            var expanded by remember { mutableStateOf(false) }

            CalendarDatePicker(
                datePickerState = state,
                label = "Date",
                value = value,
                expanded = expanded,
                placeholderText = "yyyy/mm/dd",
                onValueChange = { value = it },
                onExpandedChange = { expanded = it },
                onDismissRequest = { expanded = false },
            )
        """.trimIndent(),
    ),
    Dropdown(
        slug = "dropdown",
        title = "Dropdown",
        catalogRoute = "dropdown",
        carbonSpec = "dropdown",
        description = "Dropdowns present a list of options from which a user can select one option.",
        apiReferences = listOf(
            ApiReference("Dropdown", "com.gabrieldrn.carbon.dropdown/-dropdown.html"),
        ),
        usage = """
            val options = (0..9).associateWith { DropdownOption("Option ${'$'}it") }
            var selected by remember { mutableStateOf<Int?>(null) }

            Dropdown(
                label = "Dropdown",
                placeholder = "Choose option",
                options = options,
                selectedOption = selected,
                onOptionSelected = { selected = it },
            )
        """.trimIndent(),
    ),
    Loading(
        slug = "loading",
        title = "Loading",
        catalogRoute = "loading",
        carbonSpec = "loading",
        description = "Loading spinners are used when retrieving data or performing slow computations, and help to notify users that loading is underway.",
        apiReferences = listOf(
            ApiReference("Loading", "com.gabrieldrn.carbon.loading/-loading.html"),
            ApiReference("SmallLoading", "com.gabrieldrn.carbon.loading/-small-loading.html"),
        ),
        usage = """
            Loading()

            SmallLoading()
        """.trimIndent(),
    ),
    Multiselect(
        slug = "multiselect",
        title = "Multi-select",
        catalogRoute = "dropdown/multiselect",
        carbonSpec = "dropdown",
        description = "A multi-select dropdown lets users select several options from a list.",
        apiReferences = listOf(
            ApiReference("MultiselectDropdown", "com.gabrieldrn.carbon.dropdown.multiselect/-multiselect-dropdown.html"),
        ),
        usage = """
            val options = (0..9).associateWith { DropdownOption("Option ${'$'}it") }
            var selected by remember { mutableStateOf(listOf<Int>()) }

            MultiselectDropdown(
                label = "Multi-select",
                placeholder = "Choose options",
                options = options,
                selectedOptions = selected,
                onOptionClicked = { selected = if (it in selected) selected - it else selected + it },
                onClearSelection = { selected = emptyList() },
            )
        """.trimIndent(),
    ),
    Notification(
        slug = "notification",
        title = "Notification",
        catalogRoute = "notification",
        carbonSpec = "notification",
        description = "Notifications are messages that communicate information to the user.",
        apiReferences = listOf(
            ApiReference("InlineNotification", "com.gabrieldrn.carbon.notification/-inline-notification.html"),
            ApiReference("ActionableInlineNotification", "com.gabrieldrn.carbon.notification/-actionable-inline-notification.html"),
            ApiReference("ToastNotification", "com.gabrieldrn.carbon.notification/-toast-notification.html"),
            ApiReference("ActionableToastNotification", "com.gabrieldrn.carbon.notification/-actionable-toast-notification.html"),
            ApiReference("CalloutNotification", "com.gabrieldrn.carbon.notification/-callout-notification.html"),
        ),
        usage = """
            InlineNotification(
                title = "Notification title",
                body = "Notification body",
                status = NotificationStatus.Informational,
                onClose = { /* Dismiss */ },
            )
        """.trimIndent(),
    ),
    Popover(
        slug = "popover",
        title = "Popover",
        catalogRoute = "popover",
        carbonSpec = "popover",
        description = "A popover is a layer that pops up over all other elements on a page.",
        apiReferences = listOf(
            ApiReference("PopoverBox", "com.gabrieldrn.carbon.popover/-popover-box.html"),
            ApiReference("PopoverCaretTipBox", "com.gabrieldrn.carbon.popover.carettip/-popover-caret-tip-box.html"),
            ApiReference("IconButtonWithPopover", "com.gabrieldrn.carbon.button/-icon-button-with-popover.html"),
        ),
        usage = """
            var isVisible by remember { mutableStateOf(false) }

            PopoverCaretTipBox(
                isVisible = isVisible,
                placement = PopoverCaretTipPlacement.Bottom,
                popoverContent = { /* Popover content */ },
                onDismissRequest = { isVisible = false },
            ) {
                IconButton(
                    iconPainter = painterResource(Res.drawable.ic_info),
                    onClick = { isVisible = !isVisible },
                )
            }
        """.trimIndent(),
    ),
    ProgressBar(
        slug = "progress-bar",
        title = "Progress bar",
        catalogRoute = "progressbar",
        carbonSpec = "progress-bar",
        description = "A progress bar provides feedback about the duration and progression of a process.",
        apiReferences = listOf(
            ApiReference("ProgressBar", "com.gabrieldrn.carbon.progressbar/-progress-bar.html"),
            ApiReference("IndeterminateProgressBar", "com.gabrieldrn.carbon.progressbar/-indeterminate-progress-bar.html"),
        ),
        usage = """
            ProgressBar(value = .75f, labelText = "Determinate", helperText = "75%")

            IndeterminateProgressBar(labelText = "Indeterminate", helperText = "Loading...")
        """.trimIndent(),
    ),
    RadioButton(
        slug = "radio-button",
        title = "Radio button",
        catalogRoute = "radiobutton",
        carbonSpec = "radio-button",
        description = "Use radio buttons when you have a group of mutually exclusive choices and only one selection from the group is allowed.",
        apiReferences = listOf(
            ApiReference("RadioButton", "com.gabrieldrn.carbon.radiobutton/-radio-button.html"),
        ),
        usage = """
            val options = listOf("Option 1", "Option 2", "Option 3")
            var selected by remember { mutableStateOf(options.first()) }

            options.forEach { option ->
                RadioButton(
                    selected = selected == option,
                    label = option,
                    onClick = { selected = option },
                )
            }
        """.trimIndent(),
    ),
    Slider(
        slug = "slider",
        title = "Slider",
        catalogRoute = "slider",
        carbonSpec = "slider",
        description = "Sliders provide a visual indication of adjustable content, where the user can increase or decrease the value by moving the handle along a horizontal track.",
        apiReferences = listOf(
            ApiReference("Slider", "com.gabrieldrn.carbon.slider/-slider.html"),
        ),
        usage = """
            var value by remember { mutableFloatStateOf(5f) }

            Slider(
                value = value,
                startLabel = "0",
                endLabel = "10",
                onValueChange = { value = it },
                label = "Slider label",
                sliderRange = 0f..10f,
                steps = 9,
            )
        """.trimIndent(),
    ),
    Tabs(
        slug = "tabs",
        title = "Tabs",
        catalogRoute = "tabs",
        carbonSpec = "tabs",
        description = "Use tabs to allow users to navigate easily between views within the same context.",
        apiReferences = listOf(
            ApiReference("TabList", "com.gabrieldrn.carbon.tab/-tab-list.html"),
            ApiReference("TabItem", "com.gabrieldrn.carbon.tab/-tab-item/index.html"),
        ),
        usage = """
            val tabs = listOf(TabItem("Dashboard"), TabItem("Monitoring"), TabItem("Activity"))
            var selected by remember { mutableStateOf(tabs.first()) }

            TabList(tabs = tabs, selectedTab = selected, onTabSelected = { selected = it })
        """.trimIndent(),
    ),
    Tag(
        slug = "tag",
        title = "Tag",
        catalogRoute = "tag",
        carbonSpec = "tag",
        description = "Use tags to label, categorize, or organize items using keywords that describe them.",
        apiReferences = listOf(
            ApiReference("ReadOnlyTag", "com.gabrieldrn.carbon.tag/-read-only-tag.html"),
        ),
        usage = """
            ReadOnlyTag(text = "Tag", type = TagType.Blue)
        """.trimIndent(),
    ),
    TextInput(
        slug = "text-input",
        title = "Text input",
        catalogRoute = "textinput",
        carbonSpec = "text-input",
        description = "Text inputs enable users to enter free-form text data.",
        apiReferences = listOf(
            ApiReference("TextInput", "com.gabrieldrn.carbon.textinput/-text-input.html"),
            ApiReference("TextArea", "com.gabrieldrn.carbon.textinput/-text-area.html"),
            ApiReference("PasswordInput", "com.gabrieldrn.carbon.textinput/-password-input.html"),
        ),
        usage = """
            TextInput(
                label = "Text input",
                textFieldState = rememberTextFieldState(),
                placeholderText = "Placeholder",
                helperText = "Helper text",
            )
        """.trimIndent(),
    ),
    Toggle(
        slug = "toggle",
        title = "Toggle",
        catalogRoute = "toggle",
        carbonSpec = "toggle",
        description = "A toggle is used to quickly switch between two possible states.",
        apiReferences = listOf(
            ApiReference("Toggle", "com.gabrieldrn.carbon.toggle/-toggle.html"),
            ApiReference("SmallToggle", "com.gabrieldrn.carbon.toggle/-small-toggle.html"),
        ),
        usage = """
            var isToggled by remember { mutableStateOf(true) }

            Toggle(
                isToggled = isToggled,
                onToggleChange = { isToggled = it },
                label = "Toggle label",
                actionText = if (isToggled) "On" else "Off",
            )
        """.trimIndent(),
    ),
    Tooltip(
        slug = "tooltip",
        title = "Tooltip",
        catalogRoute = "tooltip",
        carbonSpec = "tooltip",
        description = "Tooltips display additional information upon hover or focus. The information included should be contextual, helpful, and nonessential.",
        apiReferences = listOf(
            ApiReference("TooltipBox", "com.gabrieldrn.carbon.tooltip/-tooltip-box.html"),
        ),
        usage = """
            Button(
                label = "Hover me",
                onClick = {},
                tooltipParameters = TooltipParameters(
                    text = "Tooltips display additional information",
                    placement = PopoverCaretTipPlacement.Bottom,
                ),
            )
        """.trimIndent(),
    );

    companion object {
        /** Returns the component documented by the page at [path] (without base path), if any. */
        fun fromPath(path: String): ComponentDoc? {
            val prefix = "/components/"
            val slug = path.trimEnd('/').takeIf { it.startsWith(prefix) }?.removePrefix(prefix)
            return entries.firstOrNull { it.slug == slug }
        }
    }
}
