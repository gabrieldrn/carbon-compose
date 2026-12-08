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

package com.gabrieldrn.carbon.website.pages

import androidx.compose.runtime.Composable
import com.gabrieldrn.carbon.website.carbon.CarbonIcon
import com.gabrieldrn.carbon.website.carbon.CarbonIconView
import com.gabrieldrn.carbon.website.carbon.CdsButton
import com.gabrieldrn.carbon.website.carbon.CdsButtonKind
import com.gabrieldrn.carbon.website.carbon.CdsInlineNotification
import com.gabrieldrn.carbon.website.components.REPOSITORY_URL
import com.gabrieldrn.carbon.website.components.SiteLayout
import com.gabrieldrn.carbon.website.components.sitePath
import com.varabyte.kobweb.core.Page
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul

private val platforms = listOf("Android", "iOS", "Desktop (Windows, Linux, macOS)", "Web (WasmJs)")

@Page
@Composable
fun HomePage() {
    SiteLayout(title = "Carbon Compose") {
        Div({ classes("hero") }) {
            H1({ classes("carbon-type-expressive-heading-05") }) { Text("Carbon Compose") }
            P({ classes("hero__tagline", "carbon-type-body-01") }) {
                Text(
                    "IBM's Carbon Design System for Compose Multiplatform. " +
                        "Android, iOS, Desktop and Web."
                )
            }
            Div({ classes("hero__actions") }) {
                CdsButton(label = "Browse components", href = sitePath("/components/")) {
                    CarbonIconView(CarbonIcon.ArrowRight, slot = "icon")
                }
                CdsButton(
                    label = "Open the catalog",
                    href = sitePath("/catalog/"),
                    kind = CdsButtonKind.Tertiary,
                    openInNewTab = true,
                ) {
                    CarbonIconView(CarbonIcon.Launch, slot = "icon")
                }
                CdsButton(
                    label = "GitHub",
                    href = REPOSITORY_URL,
                    kind = CdsButtonKind.Ghost,
                    openInNewTab = true,
                )
            }
        }

        CdsInlineNotification(
            kind = "info",
            title = "Website preview",
            subtitle = "Built with Kotlin (Kobweb) and Carbon web components.",
        )

        H2({ classes("section-title", "carbon-type-heading-04") }) { Text("Overview") }
        P({ classes("carbon-type-body-01") }) {
            Text(
                "Carbon Compose is an implementation of the Carbon Design System built using " +
                    "Kotlin Multiplatform and Compose Multiplatform. It is available for the " +
                    "following platforms:"
            )
        }
        Ul({ classes("bullet-list", "carbon-type-body-01") }) {
            platforms.forEach { Li { Text(it) } }
        }
    }
}
