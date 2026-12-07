/*
 * Copyright 2024 Gabriel Derrien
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

package com.gabrieldrn.docparser

@JsModule("@carbon/themes")
@JsNonModule
external val carbonThemes: dynamic

@JsModule("fs")
@JsNonModule
external val fs: dynamic

val themes = listOf("g10", "g90", "g100", "white")
val componentsDeclarations = listOf(
    "buttonTokens",
    "tagTokens",
    "notificationTokens",
    "contentSwitcherTokens",
    "statusTokens",
)
val aiComponents = listOf("ai", "chat")

/**
 * Fallback values for component tokens absent from `@carbon/themes` for some themes, keyed by token
 * name then theme name.
 *
 * Empty since `@carbon/themes` 11.87.0, which provides every component token for every theme.
 */
val missingTokens = emptyMap<String, Map<String, String>>()

/**
 * Corrections for component tokens whose `@carbon/themes` value doesn't match the official
 * documentation, keyed by token name then theme name. Values take precedence over the package.
 *
 * Empty since `@carbon/themes` 11.87.0, which matches the documentation. Before updating the
 * package, compare its values with
 * [the website](https://carbondesignsystem.com/building-blocks/foundations/color/tokens#component-tokens)
 * and add corrections here if needed.
 */
val adjustedTokens = emptyMap<String, Map<String, String>>()

fun String.hasCamelCasePrefix(prefix: String) =
    equals(prefix, ignoreCase = false) ||
        substring(0, prefix.length) == prefix &&
        get(prefix.length).isUpperCase()

fun entries(obj: dynamic) = js("Object.entries(obj)") as Array<dynamic>

fun String.formatColor(): String {
    fun formatHex(hex: String) = js("hex.toString(16).padStart(2, '0')") as String
    return when {
        startsWith("#") -> replace("#", "#FF")

        startsWith("rgb(") -> removeSurrounding("rgb(", ")")
            .split(" ")
            .filterNot { it == "/" }
            .map {
                if (it.endsWith("%")) {
                    (it.removeSuffix("%").toFloat() / 100 * 255).toInt()
                } else {
                    it.toInt()
                }
                    .toString(16)
                    .let(::formatHex)
            }
            .let { (r, g, b, a) -> "#$a$r$g$b" }

        startsWith("rgba(") -> removeSurrounding("rgba(", ")")
            .split(", ")
            .map {
                if (it.contains(".")) {
                    (it.toFloat() * 255).toInt()
                } else {
                    it.toInt()
                }
                    .toString(16)
                    .let(::formatHex)
            }
            .let { (r, g, b, a) -> "#$a$r$g$b" }

        else -> error("Unexpected color format")
    }
        .uppercase()
}

fun Map<String, String>.filterAndFormatTokens() =
    filter { (_, v) -> v.startsWith("#") || v.startsWith("rgba(") || v.startsWith("rgb(") }
        .mapValues { (_, v) -> v.formatColor() }

@Suppress("UNCHECKED_CAST")
fun Map<String, Any>.formatToString(): String {
    return map {
        val value = when (val v = it.value) {
            is String -> "\"$v\""
            is Map<*, *> -> (v as? Map<String, Any>)?.formatToString()
                ?: error("Unexpected value type")
            else -> error("Unexpected value type")
        }

        "\"${it.key}\":$value"
    }
        .joinToString(separator = ",", prefix = "{", postfix = "}")
}

/**
 * Regroups every color token of the [themeName] theme, including component and AI tokens grouped
 * into sub-objects.
 */
fun buildThemeTokens(themeName: String): Map<String, Any> {
    val themeObject = carbonThemes[themeName]
    var themeTokens = entries(themeObject)
        .associate { it[0] as String to it[1] }
        .filter { (_, v) -> v is String }
        .filterAndFormatTokens()

    // region Move AI tokens to sub-objects

    val aiTokens = themeTokens.filterKeys {
        aiComponents.any { component -> it.hasCamelCasePrefix(component) }
    }

    val aiComponents = aiComponents
        .associateWith { component ->
            aiTokens.filterKeys { it.hasCamelCasePrefix(component) }
        }
        .mapKeys { (k, _) -> k + "Colors" }

    // Remove AI tokens from the core tokens
    themeTokens = themeTokens.filter {
        !aiTokens.keys.contains(it.key)
    }

    // endregion

    // region Get regular components tokens

    // color reference in component for the white theme are mapped to "whiteTheme".
    val themeNameForComponents = if (themeName == "white") "whiteTheme" else themeName

    val components = componentsDeclarations
        .associateWith { component ->
            entries(carbonThemes[component])
                .associate { it[0] as String to it[1] }
                .mapValues { (k, v) ->
                    val value = adjustedTokens[k]?.get(themeName) ?: v[themeNameForComponents]

                    if (js("value === undefined") as Boolean) {
                        missingTokens[k]?.get(themeName)
                            ?: error("Missing token for $k in $themeName")
                    } else {
                        value as String
                    }
                }
                .filterAndFormatTokens()
        }
        .mapKeys { (k, _) -> k.replace("Tokens", "Colors") }

    // endregion

    return themeTokens
        .toMutableMap<String, Any>()
        .apply {
            putAll(components)
            putAll(aiComponents)
        }
}

/**
 * Regroups every color token for each theme and component and extract them as JSON files.
 *
 * The JSON are written to the resources folder of the code-gen module to generate the theme classes
 * implementations.
 */
fun main() {
    themes.forEach { themeName ->
        val asJson = buildThemeTokens(themeName).formatToString()

        fs.writeFile(
            "../../../../code-gen/src/main/resources/$themeName.json",
            asJson
        ) { err: dynamic ->
            if (err != null) console.error("Error writing file: $err")
        }

        console.log("Theme $themeName processed")
    }
}
