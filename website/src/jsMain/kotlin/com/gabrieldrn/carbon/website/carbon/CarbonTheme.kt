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

import kotlinx.browser.document
import kotlinx.browser.localStorage

/** Bindings to the `@carbon/themes` npm package (Carbon's official theme tokens). */
@JsModule("@carbon/themes")
@JsNonModule
private external object CarbonThemesModule {
    val white: dynamic
    val g10: dynamic
    val g90: dynamic
    val g100: dynamic

    // Component tokens, as `{ token: { whiteTheme, g10, g90, g100 } }`
    val buttonTokens: dynamic
    val tagTokens: dynamic
    val notificationTokens: dynamic
    val contentSwitcherTokens: dynamic
    val statusTokens: dynamic

    @Suppress("UnusedParameter")
    fun formatTokenName(token: String): String
}

/**
 * Bindings to the `@carbon/type` npm package (Carbon's official type tokens), as
 * `{ fontSize, fontWeight, lineHeight, letterSpacing, ... }`.
 */
@JsModule("@carbon/type")
@JsNonModule
private external object CarbonTypeModule {
    val body01: dynamic
    val bodyCompact01: dynamic
    val heading03: dynamic
    val heading04: dynamic
    val productiveHeading05: dynamic
    val expressiveHeading05: dynamic
    val label01: dynamic
    val code02: dynamic
}

/**
 * Carbon themes, matching the themes available in Carbon Compose.
 *
 * @property id Short identifier, shared with the catalog embedded demos (`?theme=<id>`).
 * @property isDark Whether the theme is a dark theme.
 * @param componentTokensKey Key of the theme in `@carbon/themes` component tokens.
 */
enum class CarbonTheme(
    val id: String,
    val isDark: Boolean,
    private val componentTokensKey: String,
) {
    White("white", isDark = false, componentTokensKey = "whiteTheme"),
    G10("g10", isDark = false, componentTokensKey = "g10"),
    G90("g90", isDark = true, componentTokensKey = "g90"),
    G100("g100", isDark = true, componentTokensKey = "g100");

    /** Carbon "theme zone" class, as in `@carbon/styles` (e.g. `cds--g100`). */
    val cssClass: String get() = "cds--$id"

    internal val tokens: dynamic
        get() = when (this) {
            White -> CarbonThemesModule.white
            G10 -> CarbonThemesModule.g10
            G90 -> CarbonThemesModule.g90
            G100 -> CarbonThemesModule.g100
        }

    internal fun componentToken(token: dynamic): Any? = token[componentTokensKey]

    companion object {
        /** Theme used for light mode. */
        val Light: CarbonTheme = White

        /** Theme used for dark mode. */
        val Dark: CarbonTheme = G100

        fun fromId(id: String?): CarbonTheme? = entries.firstOrNull { it.id == id }
    }
}

private const val THEME_STORAGE_KEY = "carbon-docs-theme"
private const val STYLE_ELEMENT_ID = "carbon-themes"

/** Returns the theme currently applied to the document. */
fun currentCarbonTheme(): CarbonTheme {
    val classList = document.documentElement?.classList ?: return CarbonTheme.Light
    return CarbonTheme.entries.firstOrNull { classList.contains(it.cssClass) } ?: CarbonTheme.Light
}

/**
 * Applies [theme] to the whole document, and persists it. The persisted theme is restored before
 * the first paint by the inline script added to `<head>` in `website/build.gradle.kts`.
 */
fun applyCarbonTheme(theme: CarbonTheme) {
    val root = document.documentElement ?: return
    CarbonTheme.entries.forEach { root.classList.remove(it.cssClass) }
    root.classList.add(theme.cssClass)
    localStorage.setItem(THEME_STORAGE_KEY, theme.id)
}

/**
 * Injects CSS custom properties (`--cds-*`) for every Carbon theme, generated from
 * `@carbon/themes`, plus type scale utility classes (`carbon-type-*`) from `@carbon/type`.
 *
 * This replaces the theme and type parts of the `@carbon/styles` stylesheet: the web components
 * bundle their own styles and only need the `--cds-*` variables of the current theme.
 */
fun injectCarbonThemeStyles() {
    if (document.getElementById(STYLE_ELEMENT_ID) != null) return
    val style = document.createElement("style")
    style.id = STYLE_ELEMENT_ID
    style.textContent = buildString {
        CarbonTheme.entries.forEach { theme -> appendThemeRule(theme) }
        appendTypeClasses()
    }
    document.head?.appendChild(style)
}

private val componentTokenGroups: List<dynamic>
    get() = listOf(
        CarbonThemesModule.buttonTokens,
        CarbonThemesModule.tagTokens,
        CarbonThemesModule.notificationTokens,
        CarbonThemesModule.contentSwitcherTokens,
        CarbonThemesModule.statusTokens,
    )

private fun keysOf(obj: dynamic): Array<String> = js("Object").keys(obj).unsafeCast<Array<String>>()

private fun StringBuilder.appendThemeRule(theme: CarbonTheme) {
    append(".${theme.cssClass}{color-scheme:${if (theme.isDark) "dark" else "light"};")
    val tokens = theme.tokens
    keysOf(tokens).forEach { token ->
        val value = tokens[token]
        if (jsTypeOf(value) == "string") appendVariable(token, value.unsafeCast<String>())
    }
    componentTokenGroups.forEach { group ->
        keysOf(group).forEach { token ->
            val value = theme.componentToken(group[token])
            if (jsTypeOf(value) == "string") appendVariable(token, value.unsafeCast<String>())
        }
    }
    appendContextualLayerTokens()
    append("}")
}

/**
 * Contextual layer tokens (`--cds-layer`, `--cds-field`, ...) used by the web components. They are
 * defined by the layer classes of `@carbon/styles`; here they map to the first layer.
 */
private val contextualLayerTokens = listOf(
    "layer", "layer-hover", "layer-active", "layer-selected", "layer-selected-hover",
    "layer-accent", "layer-accent-hover", "layer-accent-active", "layer-background", "field",
    "field-hover", "border-subtle", "border-subtle-selected", "border-strong", "border-tile",
)

private fun StringBuilder.appendContextualLayerTokens() {
    contextualLayerTokens.forEach { append("--cds-$it:var(--cds-$it-01);") }
}

private fun StringBuilder.appendVariable(token: String, value: String) {
    append("--cds-${CarbonThemesModule.formatTokenName(token)}:$value;")
}

private fun StringBuilder.appendTypeClasses() {
    mapOf(
        "body-01" to CarbonTypeModule.body01,
        "body-compact-01" to CarbonTypeModule.bodyCompact01,
        "heading-03" to CarbonTypeModule.heading03,
        "heading-04" to CarbonTypeModule.heading04,
        "productive-heading-05" to CarbonTypeModule.productiveHeading05,
        "expressive-heading-05" to CarbonTypeModule.expressiveHeading05,
        "label-01" to CarbonTypeModule.label01,
        "code-02" to CarbonTypeModule.code02,
    ).forEach { (name, typeToken) ->
        append(".carbon-type-$name{")
        keysOf(typeToken).forEach { property ->
            val value = typeToken[property]
            // Skip nested values, e.g. fluid type breakpoints.
            if (jsTypeOf(value) == "string" || jsTypeOf(value) == "number") {
                append("${property.toKebabCase()}:$value;")
            }
        }
        append("}")
    }
}

private fun String.toKebabCase(): String =
    replace(Regex("([a-z0-9])([A-Z])"), "$1-$2").lowercase()
