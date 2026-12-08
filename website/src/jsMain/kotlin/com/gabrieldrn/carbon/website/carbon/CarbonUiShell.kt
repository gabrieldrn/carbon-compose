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

package com.gabrieldrn.carbon.website.carbon

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.ContentBuilder
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement

// Carbon UI shell web components (<cds-header>, <cds-side-nav>, ...).

/** `<cds-header>`: top bar of the UI shell. */
@Composable
internal fun CdsHeader(ariaLabel: String, content: ContentBuilder<HTMLElement>) =
    CarbonElement("cds-header", attrs = { attr("aria-label", ariaLabel) }, content = content)

/** `<cds-header-menu-button>`: toggles the side nav on small screens. */
@Composable
internal fun CdsHeaderMenuButton() = CarbonElement(
    "cds-header-menu-button",
    attrs = {
        attr("button-label-active", "Close menu")
        attr("button-label-inactive", "Open menu")
        attr("collapse-mode", "responsive")
    },
)

/** `<cds-header-name>`: product name of the UI shell header. */
@Composable
internal fun CdsHeaderName(href: String, prefix: String, name: String) = CarbonElement(
    "cds-header-name",
    attrs = {
        attr("href", href)
        attr("prefix", prefix)
    },
    content = { Text(name) },
)

/** `<cds-header-global-action>`: icon action of the UI shell header. */
@Composable
internal fun CdsHeaderGlobalAction(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) = CarbonElement(
    "cds-header-global-action",
    attrs = {
        attr("aria-label", label)
        attr("tooltip-text", label)
        attr("tooltip-alignment", "right")
        onClick { onClick() }
    },
    content = { icon() },
)

/** `<cds-side-nav>`: navigation panel of the UI shell. */
@Composable
internal fun CdsSideNav(ariaLabel: String, content: ContentBuilder<HTMLElement>) = CarbonElement(
    "cds-side-nav",
    attrs = {
        attr("aria-label", ariaLabel)
        attr("collapse-mode", "responsive")
        booleanAttr("expanded", true)
    },
) {
    CarbonElement("cds-side-nav-items", content = content)
}

/** `<cds-side-nav-link>`: top level link of the side nav. */
@Composable
internal fun CdsSideNavLink(href: String, label: String, active: Boolean = false) = CarbonElement(
    "cds-side-nav-link",
    attrs = {
        attr("href", href)
        booleanAttr("active", active)
    },
    content = { Text(label) },
)

/** `<cds-side-nav-menu>`: expandable group of the side nav. */
@Composable
internal fun CdsSideNavMenu(
    title: String,
    expanded: Boolean,
    content: ContentBuilder<HTMLElement>,
) = CarbonElement(
    "cds-side-nav-menu",
    attrs = {
        attr("title", title)
        booleanAttr("expanded", expanded)
    },
    content = content,
)

/** `<cds-side-nav-menu-item>`: link nested in a [CdsSideNavMenu]. */
@Composable
internal fun CdsSideNavMenuItem(href: String, label: String, active: Boolean = false) =
    CarbonElement(
        "cds-side-nav-menu-item",
        attrs = {
            attr("href", href)
            booleanAttr("active", active)
        },
        content = { Text(label) },
    )

/** `<cds-side-nav-divider>`. */
@Composable
internal fun CdsSideNavDivider() = CarbonElement("cds-side-nav-divider")
