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

package com.gabrieldrn.carbon.website.components.layouts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gabrieldrn.carbon.website.carbon.CarbonIcon
import com.gabrieldrn.carbon.website.carbon.CarbonIconView
import com.gabrieldrn.carbon.website.carbon.CarbonTheme
import com.gabrieldrn.carbon.website.carbon.CdsHeader
import com.gabrieldrn.carbon.website.carbon.CdsHeaderGlobalAction
import com.gabrieldrn.carbon.website.carbon.CdsHeaderMenuButton
import com.gabrieldrn.carbon.website.carbon.CdsHeaderName
import com.gabrieldrn.carbon.website.carbon.CdsSideNav
import com.gabrieldrn.carbon.website.carbon.CdsSideNavDivider
import com.gabrieldrn.carbon.website.carbon.CdsSideNavLink
import com.gabrieldrn.carbon.website.carbon.CdsSideNavMenu
import com.gabrieldrn.carbon.website.carbon.CdsSideNavMenuItem
import com.gabrieldrn.carbon.website.carbon.applyCarbonTheme
import com.gabrieldrn.carbon.website.carbon.currentCarbonTheme
import com.gabrieldrn.carbon.website.components.DemoFrame
import com.gabrieldrn.carbon.website.components.REPOSITORY_URL
import com.gabrieldrn.carbon.website.components.SITE_NAME
import com.gabrieldrn.carbon.website.components.broadcastThemeToDemos
import com.gabrieldrn.carbon.website.components.sitePath
import com.gabrieldrn.carbon.website.data.ComponentDoc
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.core.layout.Layout
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.navigation.remove
import com.varabyte.kobwebx.markdown.markdown
import kotlinx.browser.document
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text

/** Front matter key of markdown pages: hides the title header when `true` (e.g. landing page). */
private const val HIDE_TITLE_KEY = "hideTitle"

/**
 * Layout of every page: Carbon UI shell (header and side navigation), page header and content.
 *
 * Kobweb keeps layouts across page navigations, which is what makes the [DemoFrame] persistent:
 * a single catalog app instance is loaded once (and pre-loaded from any page) and switches demos
 * when navigating between component pages.
 *
 * The page title comes from the [ComponentDoc] matching the route, or from the `title` front
 * matter of markdown pages. Other pages render their own header and title (see [DocumentTitle]).
 *
 * @param ctx Context of the current page.
 * @param content Content of the page.
 */
@Layout
@Composable
fun SiteLayout(ctx: PageContext, content: @Composable () -> Unit) {
    val path = BasePath.remove(ctx.route.path).ifEmpty { "/" }
    val doc = ComponentDoc.fromPath(path)
    val frontMatter = ctx.markdown?.frontMatter
    val title = doc?.title ?: frontMatter?.get("title")?.singleOrNull()
    val showTitle = frontMatter?.get(HIDE_TITLE_KEY)?.singleOrNull() != "true"

    title?.let { DocumentTitle(it) }

    CdsHeader(ariaLabel = SITE_NAME) {
        CdsHeaderMenuButton()
        CdsHeaderName(href = sitePath("/"), prefix = "Carbon", name = "Compose")
        Div({ classes("cds--header__global") }) {
            ThemeToggle()
        }
        SideNavigation(currentPath = path)
    }

    Main({ classes("site-content") }) {
        Div({ classes("site-content__inner") }) {
            if (title != null && showTitle) {
                H1({ classes("page-title", "carbon-type-productive-heading-05") }) { Text(title) }
            }
            doc?.let {
                P({ classes("page-lede", "carbon-type-body-01") }) { Text(it.description) }
            }
            // Always composed at the same position, so that the frame is kept across pages.
            DemoFrame(doc)
            Div({ classes("page-body", "carbon-type-body-01") }) {
                content()
            }
        }
    }
}

/** Sets the document title of the page to [title]. */
@Composable
fun DocumentTitle(title: String) {
    LaunchedEffect(title) {
        document.title = if (title == SITE_NAME) SITE_NAME else "$title | $SITE_NAME"
    }
}

@Composable
private fun ThemeToggle() {
    var theme by remember { mutableStateOf(currentCarbonTheme()) }
    CdsHeaderGlobalAction(
        label = if (theme.isDark) "Switch to light theme" else "Switch to dark theme",
        onClick = {
            theme = if (theme.isDark) CarbonTheme.Light else CarbonTheme.Dark
            applyCarbonTheme(theme)
            broadcastThemeToDemos(theme)
        },
    ) {
        CarbonIconView(
            icon = if (theme.isDark) CarbonIcon.Light else CarbonIcon.Asleep,
            slot = "icon",
        )
    }
}

private val gettingStartedPages = listOf(
    "/getting-started/import-lib" to "Import Carbon",
    "/getting-started/usage" to "Using Carbon",
)

@Composable
private fun SideNavigation(currentPath: String) {
    val current = currentPath.trimEnd('/').ifEmpty { "/" }
    CdsSideNav(ariaLabel = "Side navigation") {
        CdsSideNavLink(href = sitePath("/"), label = "Overview", active = current == "/")
        CdsSideNavMenu(title = "Getting started", expanded = true) {
            gettingStartedPages.forEach { (href, label) ->
                CdsSideNavMenuItem(href = sitePath(href), label = label, active = current == href)
            }
        }
        CdsSideNavMenu(title = "Components", expanded = current.startsWith("/components")) {
            CdsSideNavMenuItem(
                href = sitePath("/components/"),
                label = "All components",
                active = current == "/components",
            )
            ComponentDoc.entries.forEach { doc ->
                val href = "/components/${doc.slug}"
                CdsSideNavMenuItem(
                    href = sitePath(href),
                    label = doc.title,
                    active = current == href,
                )
            }
        }
        CdsSideNavLink(
            href = sitePath("/test-utils/"),
            label = "Test utilities",
            active = current == "/test-utils",
        )
        CdsSideNavDivider()
        CdsSideNavLink(href = sitePath("/catalog/"), label = "Catalog app")
        CdsSideNavLink(href = sitePath("/api/"), label = "API reference")
        CdsSideNavLink(href = REPOSITORY_URL, label = "GitHub")
    }
}
