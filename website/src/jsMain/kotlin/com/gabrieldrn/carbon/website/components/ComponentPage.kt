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
import com.gabrieldrn.carbon.website.carbon.CdsCodeSnippet
import com.gabrieldrn.carbon.website.carbon.CdsLink
import com.gabrieldrn.carbon.website.data.ComponentDoc
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul

/** Template of a component page: description, live demo, usage snippet and API reference. */
@Composable
fun ComponentPage(doc: ComponentDoc) {
    SiteLayout(title = doc.title) {
        H1({ classes("page-title", "carbon-type-productive-heading-05") }) { Text(doc.title) }
        P({ classes("page-lede", "carbon-type-body-01") }) { Text(doc.description) }

        ComponentDemo(doc)

        H2({ classes("section-title", "carbon-type-heading-04") }) { Text("Usage") }
        CdsCodeSnippet(doc.usage)

        H2({ classes("section-title", "carbon-type-heading-04") }) { Text("API reference") }
        Ul({ classes("api-list", "carbon-type-body-01") }) {
            doc.apiReferences.forEach { reference ->
                Li {
                    CdsLink(
                        href = sitePath("/api/carbon/${reference.path}"),
                        label = reference.name,
                    )
                }
            }
        }
    }
}
