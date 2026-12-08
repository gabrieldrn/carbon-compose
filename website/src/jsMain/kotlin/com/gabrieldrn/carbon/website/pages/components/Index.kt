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

package com.gabrieldrn.carbon.website.pages.components

import androidx.compose.runtime.Composable
import com.gabrieldrn.carbon.website.carbon.CdsClickableTile
import com.gabrieldrn.carbon.website.components.SiteLayout
import com.gabrieldrn.carbon.website.components.sitePath
import com.gabrieldrn.carbon.website.data.ComponentDoc
import com.varabyte.kobweb.core.Page
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text

@Page
@Composable
fun ComponentsPage() {
    SiteLayout(title = "Components") {
        H1({ classes("page-title", "carbon-type-productive-heading-05") }) { Text("Components") }
        P({ classes("page-lede", "carbon-type-body-01") }) {
            Text(
                "Every component page includes a live, minimal demo rendered with Compose for " +
                    "Web. Open the catalog app for complete demos with all parameters."
            )
        }
        Div({ classes("tile-grid") }) {
            ComponentDoc.entries.forEach { doc ->
                CdsClickableTile(href = sitePath("/components/${doc.slug}")) {
                    P({ classes("tile-grid__title", "carbon-type-heading-03") }) { Text(doc.title) }
                    P({ classes("tile-grid__description", "carbon-type-body-compact-01") }) {
                        Text(doc.description)
                    }
                }
            }
        }
    }
}
