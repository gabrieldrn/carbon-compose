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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import com.gabrieldrn.carbon.website.carbon.CarbonIcon
import com.gabrieldrn.carbon.website.carbon.CarbonIconView
import com.gabrieldrn.carbon.website.carbon.CarbonTheme
import com.gabrieldrn.carbon.website.carbon.CdsButton
import com.gabrieldrn.carbon.website.carbon.CdsInlineLoading
import com.gabrieldrn.carbon.website.carbon.CdsLink
import com.gabrieldrn.carbon.website.carbon.currentCarbonTheme
import com.gabrieldrn.carbon.website.data.ComponentDoc
import com.varabyte.kobweb.core.AppGlobals
import com.varabyte.kobweb.core.isExporting
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.suspendCancellableCoroutine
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
import kotlin.coroutines.resume

private const val FRAME_CLASS = "carbon-demo__frame"
private const val ROUTE_MESSAGE = "carbon-demo-route"

/** Longest time to wait for the browser to be idle before pre-loading the demos. */
private const val PRELOAD_IDLE_TIMEOUT_MS = 3000

/**
 * Live, minimal demo of the component documented by [doc], rendered by the catalog wasm app
 * (Compose for Web) in a canvas, embedded with `catalog/index.html?embed=<route>`.
 *
 * A single frame serves every component page: it must be composed at a stable position of a
 * Kobweb layout, which is kept across page navigations. Switching between component pages then
 * only sends the new demo route to the already running app, instead of loading it again.
 *
 * On pages without demo ([doc] is `null`), the frame is parked off-screen and pre-loaded once the
 * browser is idle (unless the user enabled data saving), so the first demo shows up quickly.
 *
 * The frame resizes itself to the demo content height reported by the catalog, and follows the
 * site theme (see [broadcastThemeToDemos]).
 */
@Composable
fun DemoFrame(doc: ComponentDoc?) {
    // While exporting, the static page would otherwise start loading the wasm app before the site
    // script re-renders the page.
    if (AppGlobals.isExporting) return

    val state = remember { DemoFrameState() }
    val targetRoute = doc?.catalogRoute
    SideEffect { state.targetRoute = targetRoute }
    LaunchedEffect(targetRoute) { state.show(targetRoute) }
    val isReady = state.isShowing(targetRoute)

    Div({
        classes("carbon-demo")
        if (doc == null) {
            classes("carbon-demo--parked")
            attr("inert", "")
            attr("aria-hidden", "true")
        }
    }) {
        Div({ classes("carbon-demo__stage") }) {
            state.url?.let { url ->
                DemoIframe(
                    state = state,
                    url = url,
                    title = doc?.let { "${it.title} demo" } ?: "Component demo",
                    isReady = isReady,
                )
            }
            if (!isReady) {
                Div({ classes("carbon-demo__placeholder") }) {
                    CdsInlineLoading("Loading demo…")
                }
            }
        }
        doc?.let { DemoToolbar(it) }
    }
}

/** State of the [DemoFrame], kept across pages. */
@Stable
private class DemoFrameState {
    /** URL the frame is created with (initial route and theme): must not change afterwards. */
    var url: String? by mutableStateOf(null)
        private set

    /** Route of the demo currently displayed by the frame. */
    private var shownRoute: String? by mutableStateOf(null)

    /** Height of the demo currently displayed, in CSS pixels. */
    var contentHeight: Double? by mutableStateOf(null)
        private set

    /** Route of the demo to display, `null` on pages without demo. */
    var targetRoute: String? = null

    var frame: HTMLIFrameElement? = null

    fun isShowing(route: String?): Boolean = route != null && shownRoute == route

    /** Loads the frame if needed (pre-loading it when idle), and switches it to [route]. */
    suspend fun show(route: String?) {
        when {
            url != null -> route?.let { frame?.postDemoMessage(ROUTE_MESSAGE, "route", it) }
            route != null -> url = demoUrl(route)
            !isDataSaverEnabled() -> {
                awaitIdle()
                url = demoUrl(ComponentDoc.entries.first().catalogRoute)
            }
        }
    }

    fun onDemoDisplayed(route: String, height: Double) {
        shownRoute = route
        contentHeight = height
        // Catches up with navigations made while the app was loading.
        val target = targetRoute
        if (target != null && target != route) {
            frame?.postDemoMessage(ROUTE_MESSAGE, "route", target)
        }
    }
}

@Composable
private fun DemoIframe(state: DemoFrameState, url: String, title: String, isReady: Boolean) {
    Iframe(
        attrs = {
            classes(FRAME_CLASS)
            if (!isReady) classes("$FRAME_CLASS--loading")
            attr("title", title)
            attr("src", url)
            style { state.contentHeight?.takeIf { isReady }?.let { height(it.px) } }
            ref { element ->
                state.frame = element
                val listener = { event: Event ->
                    onDemoMessage(event, element, state::onDemoDisplayed)
                }
                window.addEventListener("message", listener)
                onDispose {
                    window.removeEventListener("message", listener)
                    state.frame = null
                }
            }
        }
    )
}

@Composable
private fun DemoToolbar(doc: ComponentDoc) {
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

private fun demoUrl(route: String): String =
    sitePath("/catalog/index.html") + "?embed=$route&theme=${currentCarbonTheme().id}"

private fun onDemoMessage(
    event: Event,
    frame: HTMLIFrameElement,
    onHeight: (route: String, height: Double) -> Unit,
) {
    val message = (event as? MessageEvent)
        ?.takeIf { it.origin == window.location.origin && it.source == frame.contentWindow }
    val data = message?.data?.asDynamic()
    if (data?.type == "carbon-demo-height" &&
        jsTypeOf(data.route) == "string" &&
        jsTypeOf(data.height) == "number"
    ) {
        onHeight(data.route.unsafeCast<String>(), data.height.unsafeCast<Double>())
    }
}

private fun HTMLIFrameElement.postDemoMessage(type: String, key: String, value: String) {
    val message = js("{}")
    message.type = type
    message[key] = value
    contentWindow?.postMessage(message, window.location.origin)
}

/** Forwards a theme change to the embedded demos of the page. */
fun broadcastThemeToDemos(theme: CarbonTheme) {
    document.querySelectorAll(".$FRAME_CLASS").asList()
        .filterIsInstance<HTMLIFrameElement>()
        .forEach { it.postDemoMessage(type = "carbon-demo-theme", key = "theme", value = theme.id) }
}

private fun isDataSaverEnabled(): Boolean =
    window.navigator.asDynamic().connection?.saveData == true

/** Suspends until the browser is idle, using `requestIdleCallback` when available. */
private suspend fun awaitIdle() = suspendCancellableCoroutine { continuation ->
    val resume: () -> Unit = { if (continuation.isActive) continuation.resume(Unit) }
    val win = window.asDynamic()
    if (win.requestIdleCallback != undefined) {
        val options = js("{}")
        options.timeout = PRELOAD_IDLE_TIMEOUT_MS
        win.requestIdleCallback(resume, options)
    } else {
        window.setTimeout(resume, PRELOAD_IDLE_TIMEOUT_MS)
    }
}
