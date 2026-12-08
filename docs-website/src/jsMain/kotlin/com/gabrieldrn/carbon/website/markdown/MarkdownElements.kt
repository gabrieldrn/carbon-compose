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

package com.gabrieldrn.carbon.website.markdown

import androidx.compose.runtime.Composable
import com.gabrieldrn.carbon.website.carbon.CdsCodeSnippet
import com.gabrieldrn.carbon.website.components.sitePath
import org.jetbrains.compose.web.attributes.ATarget
import org.jetbrains.compose.web.attributes.target
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.ContentBuilder
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Table
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLTableElement

// Markdown elements rendered with Carbon web components. Used by the code generated from markdown
// pages, see `kobweb.markdown.handlers` in the build script.

/** Fenced code block. */
@Composable
fun MarkdownCode(code: String) {
    CdsCodeSnippet(code)
}

/**
 * Inline link, styled as a Carbon inline link (see `.inline-link` in `site.css`). A plain anchor
 * is used rather than `<cds-link>`, whose template adds a trailing space within the underline.
 *
 * Site paths (starting with `/`) are prefixed with the site base path, e.g. `/components/` links
 * to `/carbon-compose/components/`. External links open in a new tab.
 */
@Composable
fun MarkdownLink(href: String, content: ContentBuilder<HTMLAnchorElement>) {
    A(
        href = if (href.startsWith("/")) sitePath(href) else href,
        attrs = {
            classes("inline-link")
            if (href.startsWith("http")) {
                target(ATarget.Blank)
                attr("rel", "noopener")
            }
        },
        content = content,
    )
}

/** Table, horizontally scrollable on small screens. */
@Composable
fun MarkdownTable(content: ContentBuilder<HTMLTableElement>) {
    Div({ classes("markdown-table") }) {
        Table(content = content)
    }
}
