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
import com.gabrieldrn.carbon.website.carbon.CarbonIcon
import com.gabrieldrn.carbon.website.carbon.CdsCodeSnippet
import com.gabrieldrn.carbon.website.carbon.CdsLink
import com.gabrieldrn.carbon.website.data.ComponentDoc
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul

/**
 * Template of a component page: usage snippet and API reference. The title, description and live
 * demo are rendered by the site layout, so that the demo frame is kept across component pages.
 */
@Composable
fun ComponentPage(doc: ComponentDoc) {
    H2({ classes("section-title", "carbon-type-heading-04") }) { Text("Usage") }
    CdsCodeSnippet(doc.usage)

    H2({ classes("section-title", "carbon-type-heading-04") }) { Text("API reference") }
    Ul({ classes("api-list") }) {
        doc.apiReferences.forEach { reference ->
            Li {
                CdsLink(
                    href = apiReferencePath("carbon/${reference.path}"),
                    label = reference.name,
                    icon = CarbonIcon.ArrowUpRight,
                )
            }
        }
    }
}
