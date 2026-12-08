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
import org.jetbrains.compose.web.dom.Span

// Icons from the official @carbon/icons package. Each module default-exports an icon descriptor:
// `{ elem: "svg", attrs: {...}, content: [{ elem: "path", attrs: {...} }, ...] }`.

@JsModule("@carbon/icons/es/light/20.js")
@JsNonModule
private external val lightIcon: dynamic

@JsModule("@carbon/icons/es/asleep/20.js")
@JsNonModule
private external val asleepIcon: dynamic

@JsModule("@carbon/icons/es/launch/16.js")
@JsNonModule
private external val launchIcon: dynamic

@JsModule("@carbon/icons/es/arrow--right/16.js")
@JsNonModule
private external val arrowRightIcon: dynamic

@JsModule("@carbon/icons/es/arrow--up-right/16.js")
@JsNonModule
private external val arrowUpRightIcon: dynamic

/** Carbon icons used by the website. */
internal enum class CarbonIcon(internal val module: () -> dynamic) {
    Light({ lightIcon }),
    Asleep({ asleepIcon }),
    Launch({ launchIcon }),
    ArrowRight({ arrowRightIcon }),
    ArrowUpRight({ arrowUpRightIcon }),
}

/**
 * Renders a Carbon [icon] as an inline SVG.
 *
 * @param icon Icon to render.
 * @param slot Slot of the parent web component the icon is rendered in, if any (e.g. `icon`).
 */
@Composable
internal fun CarbonIconView(icon: CarbonIcon, slot: String? = null) {
    val svg = remember(icon) { svgMarkup(icon.module().default) }
    Span(
        attrs = {
            slot?.let { attr("slot", it) }
            classes("carbon-icon")
            ref { element ->
                element.innerHTML = svg
                onDispose { }
            }
        }
    )
}

private fun dynamicKeys(obj: dynamic): Array<String> =
    js("Object").keys(obj).unsafeCast<Array<String>>()

/** Serializes an icon descriptor node to SVG markup. Descriptors only hold trusted constants. */
private fun svgMarkup(node: dynamic): String {
    val elem = node.elem.unsafeCast<String>()
    val attrs = node.attrs
    val attributes = dynamicKeys(attrs).joinToString("") { name -> """ $name="${attrs[name]}"""" }
    val children = (node.content?.unsafeCast<Array<Any?>>() ?: emptyArray())
        .joinToString("") { svgMarkup(it) }
    val ariaHidden = if (elem == "svg") """ aria-hidden="true" focusable="false"""" else ""
    return "<$elem$attributes$ariaHidden>$children</$elem>"
}
