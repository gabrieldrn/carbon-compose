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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.gabrieldrn.carbon.catalog.embed

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.url.URLSearchParams

/*
 * Bridge between an embedded demo (rendered in an iframe) and the documentation website.
 *
 * Messages sent to the parent page:
 * - `{ type: "carbon-demo-height", route: <route>, height: <css px> }` whenever the content height
 *   of the demo changes. The first message of a route also signals that the demo is displayed.
 *
 * Messages received from the parent page:
 * - `{ type: "carbon-demo-theme", theme: "white" | "g10" | "g90" | "g100" }` to switch themes.
 * - `{ type: "carbon-demo-route", route: <route> }` to switch to another demo, without reloading
 *   the app. This lets the website keep a single, pre-loaded frame across its pages.
 */

private const val EMBED_QUERY_PARAM = "embed"
private const val THEME_QUERY_PARAM = "theme"

private fun postHeightToParent(route: String, height: Double): Unit = js(
    "window.parent.postMessage(" +
        "{ type: 'carbon-demo-height', route: route, height: height }, window.location.origin)"
)

private fun listenToParentMessages(onTheme: (String) -> Unit, onRoute: (String) -> Unit): Unit = js(
    """
    window.addEventListener('message', (event) => {
        if (event.origin !== window.location.origin) return;
        const data = event.data;
        if (!data) return;
        if (data.type === 'carbon-demo-theme' && typeof data.theme === 'string') {
            onTheme(data.theme);
        } else if (data.type === 'carbon-demo-route' && typeof data.route === 'string') {
            onRoute(data.route);
        }
    })
    """
)

/** Returns the demo route requested through the `embed` query parameter, if any. */
internal fun requestedEmbedRoute(): String? =
    URLSearchParams(window.location.search.toJsString()).get(EMBED_QUERY_PARAM)

/**
 * Renders the minimal demo matching [route] in the whole document, without the catalog shell.
 * Falls back to [onUnknownRoute] if no embedded demo exists for this route.
 */
@OptIn(ExperimentalComposeUiApi::class)
internal fun renderEmbeddedDemo(route: String, onUnknownRoute: () -> Unit) {
    if (findEmbeddedDemo(route) == null) return onUnknownRoute()
    val body = document.body ?: return
    val initialThemeId = URLSearchParams(window.location.search.toJsString())
        .get(THEME_QUERY_PARAM)

    ComposeViewport(body) {
        var themeId by remember { mutableStateOf(initialThemeId) }
        var currentRoute by remember { mutableStateOf(route) }
        LaunchedEffect(Unit) {
            listenToParentMessages(
                onTheme = { themeId = it },
                // Unknown routes are ignored: the current demo stays displayed.
                onRoute = { if (findEmbeddedDemo(it) != null) currentRoute = it },
            )
        }

        val demo = findEmbeddedDemo(currentRoute) ?: return@ComposeViewport
        // Keyed by route: each demo starts from a fresh state.
        key(currentRoute) {
            EmbeddedDemoHost(
                demo = demo,
                theme = embedThemeFromId(themeId),
                onContentHeightChanged = { postHeightToParent(currentRoute, it.toDouble()) },
            )
        }
    }
}
