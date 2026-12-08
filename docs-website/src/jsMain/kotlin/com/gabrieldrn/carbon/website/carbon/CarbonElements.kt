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

package com.gabrieldrn.carbon.website.carbon

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.jetbrains.compose.web.attributes.AttrsScope
import org.jetbrains.compose.web.dom.AttrBuilderContext
import org.jetbrains.compose.web.dom.ContentBuilder
import org.jetbrains.compose.web.dom.ElementBuilder
import org.jetbrains.compose.web.dom.TagElement
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement

// Thin Compose HTML wrappers over Carbon web components (@carbon/web-components).
// Attributes mirror the custom elements' attributes; see https://web-components.carbondesignsystem.com

/** Renders the custom element [tag]. */
@Composable
internal fun CarbonElement(
    tag: String,
    attrs: AttrBuilderContext<HTMLElement>? = null,
    content: ContentBuilder<HTMLElement>? = null,
) {
    TagElement(
        elementBuilder = remember(tag) { ElementBuilder.createBuilder<HTMLElement>(tag) },
        applyAttrs = attrs,
        content = content,
    )
}

/** Sets a boolean attribute, as expected by Lit-based custom elements (present means true). */
internal fun AttrsScope<*>.booleanAttr(name: String, value: Boolean) {
    if (value) attr(name, "")
}

/** Kinds of `<cds-button>`. */
internal enum class CdsButtonKind(val value: String) {
    Primary("primary"),
    Secondary("secondary"),
    Tertiary("tertiary"),
    Ghost("ghost"),
}

/** `<cds-button>`, rendered as a link when [href] is set. */
@Composable
internal fun CdsButton(
    label: String,
    href: String? = null,
    kind: CdsButtonKind = CdsButtonKind.Primary,
    openInNewTab: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
) = CarbonElement(
    "cds-button",
    attrs = {
        attr("kind", kind.value)
        href?.let { attr("href", it) }
        if (openInNewTab) {
            attr("target", "_blank")
            attr("rel", "noopener")
        }
    },
) {
    Text(label)
    icon?.invoke()
}

/** `<cds-link>`, with an optional trailing [icon]. */
@Composable
internal fun CdsLink(
    href: String,
    label: String,
    inline: Boolean = false,
    icon: CarbonIcon? = null,
) = CdsLink(href = href, inline = inline) {
    Text(label)
    icon?.let { CarbonIconView(it, slot = "icon") }
}

/** `<cds-link>` with custom [content]. */
@Composable
internal fun CdsLink(href: String, inline: Boolean = false, content: ContentBuilder<HTMLElement>) =
    CarbonElement(
        "cds-link",
        attrs = {
            attr("href", href)
            booleanAttr("inline", inline)
            if (href.startsWith("http")) {
                attr("target", "_blank")
                attr("rel", "noopener")
            }
        },
        content = content,
    )

/** `<cds-inline-loading>`: active loading indicator with a [label]. */
@Composable
internal fun CdsInlineLoading(label: String) = CarbonElement(
    "cds-inline-loading",
    attrs = { attr("status", "active") },
    content = { Text(label) },
)

/** `<cds-code-snippet type="multi">`: multi-line code block with a copy button. */
@Composable
internal fun CdsCodeSnippet(code: String) = CarbonElement(
    "cds-code-snippet",
    attrs = {
        attr("type", "multi")
        attr("feedback", "Copied!")
    },
    content = { Text(code) },
)

/** `<cds-clickable-tile>`. */
@Composable
internal fun CdsClickableTile(href: String, content: ContentBuilder<HTMLElement>) =
    CarbonElement("cds-clickable-tile", attrs = { attr("href", href) }, content = content)

/** `<cds-inline-notification>`, non-dismissible. */
@Composable
internal fun CdsInlineNotification(kind: String, title: String, subtitle: String) = CarbonElement(
    "cds-inline-notification",
    attrs = {
        attr("kind", kind)
        attr("title", title)
        attr("subtitle", subtitle)
        booleanAttr("low-contrast", true)
        booleanAttr("hide-close-button", true)
    },
)
