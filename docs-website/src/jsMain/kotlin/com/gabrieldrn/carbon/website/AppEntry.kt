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

package com.gabrieldrn.carbon.website

import androidx.compose.runtime.Composable
import com.gabrieldrn.carbon.website.carbon.injectCarbonThemeStyles
import com.gabrieldrn.carbon.website.carbon.loadCarbonWebComponents
import com.varabyte.kobweb.core.App
import com.varabyte.kobweb.core.KobwebApp
import com.varabyte.kobweb.core.init.InitKobweb
import com.varabyte.kobweb.core.init.InitKobwebContext
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.navigation.Router
import com.varabyte.kobweb.navigation.remove
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.MouseEvent
import org.w3c.dom.url.URL

/** Paths served next to the site but not handled by Kobweb (full page loads). */
private val externalSitePaths = listOf("/catalog", "/api")

@InitKobweb
fun initSite(ctx: InitKobwebContext) {
    loadCarbonWebComponents()
    injectCarbonThemeStyles()
    document.addEventListener("click", { event -> routeInternalLink(event, ctx.router) })
}

@App
@Composable
fun AppEntry(content: @Composable () -> Unit) {
    KobwebApp {
        content()
    }
}

/**
 * Carbon web components render their links (`<a href>`) in their shadow DOM. Clicks on links to
 * site pages are routed by Kobweb instead of reloading the whole page.
 */
private fun routeInternalLink(event: Event, router: Router) {
    val route = event.takeIf { it.isPlainClick() }?.internalLinkRoute() ?: return
    if (router.tryRoutingTo(route)) {
        event.preventDefault()
        window.scrollTo(0.0, 0.0)
    }
}

private fun Event.isPlainClick(): Boolean {
    val mouseEvent = this as? MouseEvent
    return mouseEvent != null && !defaultPrevented && mouseEvent.button == 0.toShort() &&
        !mouseEvent.ctrlKey && !mouseEvent.metaKey && !mouseEvent.shiftKey && !mouseEvent.altKey
}

/** Site route of the link clicked, if it targets a page of this site in the same tab. */
private fun Event.internalLinkRoute(): String? {
    val anchor = asDynamic().composedPath().unsafeCast<Array<Any?>>()
        .firstOrNull { it is HTMLAnchorElement }
        ?.unsafeCast<HTMLAnchorElement>()
    // Some web components render anchors without href (e.g. <cds-tab>): not links.
    val url = anchor
        ?.takeIf { it.hasAttribute("href") && (it.target.isEmpty() || it.target == "_self") }
        ?.let { URL(it.href) }
        ?.takeIf { it.origin == window.location.origin }
    val path = url?.let { BasePath.remove(it.pathname) }
    return path
        ?.takeUnless { externalSitePaths.any { prefix -> path.startsWith(prefix) } }
        ?.let { it + url.search + url.hash }
}
