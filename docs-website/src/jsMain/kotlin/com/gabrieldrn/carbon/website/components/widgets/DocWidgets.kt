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

package com.gabrieldrn.carbon.website.components.widgets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.gabrieldrn.carbon.website.carbon.CarbonElement
import com.gabrieldrn.carbon.website.carbon.CarbonIcon
import com.gabrieldrn.carbon.website.carbon.CarbonIconView
import com.gabrieldrn.carbon.website.carbon.CdsButton
import com.gabrieldrn.carbon.website.carbon.CdsButtonKind
import com.gabrieldrn.carbon.website.carbon.CdsLink
import com.gabrieldrn.carbon.website.carbon.booleanAttr
import com.gabrieldrn.carbon.website.components.apiReferencePath
import com.gabrieldrn.carbon.website.components.sitePath
import kotlinx.browser.localStorage
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text

// Widgets available to markdown pages through the `{{{ .components.widgets.Name(...) }}}` syntax.

/** Header of the landing page. */
@Composable
fun Hero() {
    Div({ classes("hero") }) {
        H1({ classes("carbon-type-expressive-heading-05") }) { Text("Carbon Compose") }
        P({ classes("hero__tagline") }) {
            Text(
                "IBM's Carbon Design System for Compose Multiplatform. " +
                    "Android, iOS, Desktop and Web."
            )
        }
        Div({ classes("hero__actions") }) {
            CdsButton(label = "Get started", href = sitePath("/getting-started/import-lib")) {
                CarbonIconView(CarbonIcon.ArrowRight, slot = "icon")
            }
            CdsButton(
                label = "Browse components",
                href = sitePath("/components/"),
                kind = CdsButtonKind.Tertiary,
            )
            CdsButton(
                label = "Open the catalog",
                href = sitePath("/catalog/"),
                kind = CdsButtonKind.Ghost,
                openInNewTab = true,
            ) {
                CarbonIconView(CarbonIcon.Launch, slot = "icon")
            }
        }
    }
}

/**
 * Highlighted message (Carbon inline notification) with rich [content].
 *
 * @param kind Notification kind: `info`, `warning`, `error` or `success`.
 * @param title Title of the message.
 * @param content Content of the message.
 */
@Composable
fun Callout(kind: String, title: String, content: @Composable () -> Unit) {
    CarbonElement(
        "cds-inline-notification",
        attrs = {
            classes("callout")
            attr("kind", kind)
            attr("title", title)
            booleanAttr("low-contrast", true)
            booleanAttr("hide-close-button", true)
            attr("role", "note")
        },
    ) {
        Div({ attr("slot", "subtitle") }) { content() }
    }
}

/**
 * Link to a symbol of the API reference (Dokka).
 *
 * @param label Label of the link, e.g. `fun CarbonDesignSystem()`.
 * @param path Path of the symbol page, relative to the API reference root, e.g.
 * `carbon/com.gabrieldrn.carbon/-carbon-design-system.html`.
 */
@Composable
fun ApiLink(label: String, path: String) {
    P({ classes("api-link") }) {
        CdsLink(href = apiReferencePath(path), label = label, icon = CarbonIcon.ArrowUpRight)
    }
}

// region Gradle tabs

private const val GRADLE_SYNTAX_STORAGE_KEY = "carbon-docs-gradle-syntax"

/** Ways of declaring a Gradle dependency, as tabs ids and labels. */
private val gradleSyntaxes = listOf(
    "catalog" to "Version catalog",
    "kts" to "KTS",
    "groovy" to "Groovy",
)

/** Syntax selected by the user, defaulting to the version catalog. */
private fun storedGradleSyntax(): String =
    localStorage.getItem(GRADLE_SYNTAX_STORAGE_KEY)
        ?.takeIf { stored -> gradleSyntaxes.any { it.first == stored } }
        ?: gradleSyntaxes.first().first

/**
 * Tabs switching between Gradle dependency declaration syntaxes. The content of each syntax is
 * declared after the tabs, in [GradleTabPanel]s of the same [group] (not nested: Kobweb markdown
 * blocks don't support nesting). The selected syntax is remembered across pages.
 *
 * @param group Identifier of the tabs, unique on the page.
 */
@Composable
fun GradleTabs(group: String) {
    val selected = remember { storedGradleSyntax() }
    CarbonElement(
        "cds-tabs",
        attrs = {
            classes("gradle-tabs")
            attr("value", selected)
            addEventListener("cds-tabs-selected") { event ->
                event.nativeEvent.asDynamic().detail?.item?.value?.unsafeCast<String>()
                    ?.let { localStorage.setItem(GRADLE_SYNTAX_STORAGE_KEY, it) }
            }
        },
    ) {
        gradleSyntaxes.forEach { (id, label) ->
            CarbonElement(
                "cds-tab",
                attrs = {
                    attr("value", id)
                    attr("target", tabPanelId(group, id))
                },
            ) { Text(label) }
        }
    }
}

/**
 * Content of a [GradleTabs] tab, shown when the tab is selected.
 *
 * @param group Identifier of the [GradleTabs].
 * @param syntax Syntax of the tab: `catalog`, `kts` or `groovy`.
 * @param content Content of the tab.
 */
@Composable
fun GradleTabPanel(group: String, syntax: String, content: @Composable () -> Unit) {
    val isSelected = remember { storedGradleSyntax() == syntax }
    Div({
        id(tabPanelId(group, syntax))
        classes("gradle-tabs__panel")
        attr("role", "tabpanel")
        // Initial state only: `cds-tab` elements toggle the attribute afterwards.
        if (!isSelected) attr("hidden", "")
    }) {
        content()
    }
}

private fun tabPanelId(group: String, syntax: String) = "$group-$syntax-panel"

// endregion
