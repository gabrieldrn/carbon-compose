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

package com.gabrieldrn.carbon.website.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gabrieldrn.carbon.website.carbon.CarbonIcon
import com.gabrieldrn.carbon.website.carbon.CarbonIconView
import com.gabrieldrn.carbon.website.carbon.CarbonTheme
import com.gabrieldrn.carbon.website.carbon.CdsButton
import com.gabrieldrn.carbon.website.carbon.CdsLink
import com.gabrieldrn.carbon.website.carbon.currentCarbonTheme
import com.gabrieldrn.carbon.website.data.ComponentDoc
import com.varabyte.kobweb.core.AppGlobals
import com.varabyte.kobweb.core.isExporting
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.css.height
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Iframe
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLIFrameElement
import org.w3c.dom.MessageEvent
import org.w3c.dom.asList
import org.w3c.dom.events.Event

private const val FRAME_CLASS = "carbon-demo__frame"

/**
 * Live, minimal demo of a component, rendered by the catalog wasm app (Compose for Web) in a
 * canvas, embedded with `catalog/index.html?embed=<route>`.
 *
 * The frame resizes itself to the demo content height reported by the catalog, and follows the
 * site theme (see [broadcastThemeToDemos]).
 */
@Composable
fun ComponentDemo(doc: ComponentDoc) {
    var contentHeight by remember { mutableStateOf<Double?>(null) }
    val initialTheme = remember { currentCarbonTheme() }

    Div({ classes("carbon-demo") }) {
        Div({ classes("carbon-demo__stage") }) {
            // Not rendered while exporting: the static page would otherwise start loading the
            // wasm app before the site script re-renders the page.
            if (!AppGlobals.isExporting) {
                Iframe(
                    attrs = {
                        classes(FRAME_CLASS)
                        attr("title", "${doc.title} demo")
                        attr("loading", "lazy")
                        attr(
                            "src",
                            sitePath("/catalog/index.html") +
                                "?embed=${doc.catalogRoute}&theme=${initialTheme.id}"
                        )
                        style { contentHeight?.let { height(it.px) } }
                        ref { frame ->
                            val listener = { event: Event ->
                                onDemoMessage(event, frame) { contentHeight = it }
                            }
                            window.addEventListener("message", listener)
                            onDispose { window.removeEventListener("message", listener) }
                        }
                    }
                )
            }
            if (contentHeight == null) {
                Div({ classes("carbon-demo__placeholder") }) { Text("Loading demo…") }
            }
        }
        Div({ classes("carbon-demo__toolbar") }) {
            Span({ classes("carbon-demo__caption", "carbon-type-label-01") }) {
                Text("Live demo · Compose for Web")
            }
            Div({ classes("carbon-demo__actions") }) {
                CdsLink(
                    href = "https://carbondesignsystem.com/components/${doc.carbonSpec}/usage/",
                    label = "Carbon guidelines",
                )
                CdsButton(
                    label = "Open full demo",
                    href = sitePath("/catalog/") + "#${doc.catalogRoute}",
                    openInNewTab = true,
                ) {
                    CarbonIconView(CarbonIcon.Launch, slot = "icon")
                }
            }
        }
    }
}

private fun onDemoMessage(event: Event, frame: HTMLIFrameElement, onHeight: (Double) -> Unit) {
    val message = event as? MessageEvent ?: return
    if (message.origin != window.location.origin || message.source != frame.contentWindow) return
    val data = message.data.asDynamic()
    if (data?.type == "carbon-demo-height" && jsTypeOf(data.height) == "number") {
        onHeight(data.height.unsafeCast<Double>())
    }
}

/** Forwards a theme change to every embedded demo of the page. */
fun broadcastThemeToDemos(theme: CarbonTheme) {
    val message = js("{}")
    message.type = "carbon-demo-theme"
    message.theme = theme.id
    document.querySelectorAll(".$FRAME_CLASS").asList()
        .filterIsInstance<HTMLIFrameElement>()
        .forEach { it.contentWindow?.postMessage(message, window.location.origin) }
}
