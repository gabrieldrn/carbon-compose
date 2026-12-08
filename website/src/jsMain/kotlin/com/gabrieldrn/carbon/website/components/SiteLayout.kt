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
import com.gabrieldrn.carbon.website.data.ComponentDoc
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.navigation.remove
import kotlinx.browser.document
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Main

/** Absolute path of a site page, including the site base path. */
fun sitePath(path: String): String = BasePath.prependTo(path)

/** GitHub repository of the project. */
const val REPOSITORY_URL: String = "https://github.com/gabrieldrn/carbon-compose"

/**
 * Root layout of every page: Carbon UI shell (header and side navigation) and page content.
 *
 * @param title Title of the page, used for the document title.
 * @param content Content of the page.
 */
@Composable
fun SiteLayout(title: String, content: @Composable () -> Unit) {
    val path = BasePath.remove(rememberPageContext().route.path)

    LaunchedEffect(title) {
        document.title = if (title == SITE_NAME) SITE_NAME else "$title | $SITE_NAME"
    }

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
            content()
        }
    }
}

private const val SITE_NAME = "Carbon Compose"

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

@Composable
private fun SideNavigation(currentPath: String) {
    CdsSideNav(ariaLabel = "Side navigation") {
        CdsSideNavLink(href = sitePath("/"), label = "Overview", active = currentPath == "/")
        CdsSideNavMenu(title = "Components", expanded = currentPath.startsWith("/components")) {
            CdsSideNavMenuItem(
                href = sitePath("/components/"),
                label = "All components",
                active = currentPath.trimEnd('/') == "/components",
            )
            ComponentDoc.entries.forEach { doc ->
                val href = "/components/${doc.slug}"
                CdsSideNavMenuItem(
                    href = sitePath(href),
                    label = doc.title,
                    active = currentPath.trimEnd('/') == href,
                )
            }
        }
        CdsSideNavDivider()
        CdsSideNavLink(href = sitePath("/catalog/"), label = "Catalog app")
        CdsSideNavLink(href = sitePath("/api/"), label = "API reference")
        CdsSideNavLink(href = REPOSITORY_URL, label = "GitHub")
    }
}
