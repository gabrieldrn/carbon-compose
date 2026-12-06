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

package com.gabrieldrn.docparser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

class ThemesTest {

    private val colorRegex = Regex("^#[0-9A-F]{8}$")

    private val expectedGroups = componentsDeclarations.map { it.replace("Tokens", "Colors") } +
        aiComponents.map { it + "Colors" }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any>.group(name: String): Map<String, String> =
        this[name] as? Map<String, String> ?: fail("Missing group $name")

    private fun readSnapshot(themeName: String): String {
        val dir = js("process.env.CODE_GEN_RESOURCES_DIR") as String?
            ?: fail("CODE_GEN_RESOURCES_DIR is not set")
        return fs.readFileSync("$dir/$themeName.json", "utf8") as String
    }

    // region Color formatting

    @Test
    fun formatColor_hex_isPrefixedWithOpaqueAlphaAndUppercased() {
        assertEquals("#FF0F62FE", "#0f62fe".formatColor())
    }

    @Test
    fun formatColor_rgbWithPercentAlpha_isConvertedToArgb() {
        assertEquals("#4C8D8D8D", "rgb(141 141 141 / 30%)".formatColor())
    }

    @Test
    fun formatColor_rgba_isConvertedToArgb() {
        assertEquals("#4C8D8D8D", "rgba(141, 141, 141, 0.3)".formatColor())
        assertEquals("#00FFFFFF", "rgba(255, 255, 255, 0)".formatColor())
    }

    @Test
    fun filterAndFormatTokens_nonColorValues_areDropped() {
        val tokens = mapOf(
            "color" to "#ffffff",
            "spacing" to "1rem",
            "fluid" to "2vw",
        ).filterAndFormatTokens()

        assertEquals(mapOf("color" to "#FFFFFFFF"), tokens)
    }

    // endregion

    // region Generated output

    @Test
    fun buildThemeTokens_white_matchesCodeGenSnapshot() = assertMatchesSnapshot("white")

    @Test
    fun buildThemeTokens_g10_matchesCodeGenSnapshot() = assertMatchesSnapshot("g10")

    @Test
    fun buildThemeTokens_g90_matchesCodeGenSnapshot() = assertMatchesSnapshot("g90")

    @Test
    fun buildThemeTokens_g100_matchesCodeGenSnapshot() = assertMatchesSnapshot("g100")

    private fun assertMatchesSnapshot(themeName: String) {
        assertEquals(
            expected = readSnapshot(themeName),
            actual = buildThemeTokens(themeName).formatToString(),
            message = "Generated tokens for $themeName differ from the :code-gen JSON. " +
                "Run :doc-parser:jsNodeProductionRun if the change is intended."
        )
    }

    @Test
    fun buildThemeTokens_allThemes_exposeSameTokens() {
        // :code-gen generates a single Theme interface, every theme must define the same tokens.
        val tokensByTheme = themes.associateWith { theme ->
            val tokens = buildThemeTokens(theme)
            val core = tokens.filterKeys { it !in expectedGroups }.keys
            val groups = expectedGroups.associateWith { tokens.group(it).keys }
            core to groups
        }

        val (refCore, refGroups) = tokensByTheme.getValue(themes.first())
        tokensByTheme.forEach { (theme, value) ->
            val (core, groups) = value
            assertEquals(refCore, core, "Core tokens of $theme differ from ${themes.first()}")
            expectedGroups.forEach { group ->
                assertEquals(
                    refGroups[group],
                    groups[group],
                    "$group tokens of $theme differ from ${themes.first()}"
                )
            }
        }
    }

    @Test
    fun buildThemeTokens_allThemes_containNonEmptyComponentGroups() {
        themes.forEach { theme ->
            val tokens = buildThemeTokens(theme)
            expectedGroups.forEach { group ->
                assertTrue(tokens.group(group).isNotEmpty(), "$group is empty in $theme")
            }
        }
    }

    @Test
    fun buildThemeTokens_allThemes_onlyContainArgbColors() {
        themes.forEach { theme ->
            val tokens = buildThemeTokens(theme)
            val allValues = tokens.filterKeys { it !in expectedGroups } +
                expectedGroups.flatMap { tokens.group(it).entries.map { e -> e.toPair() } }

            allValues.forEach { (key, value) ->
                assertTrue(
                    value is String && colorRegex.matches(value),
                    "$key in $theme is not an #AARRGGBB color: $value"
                )
            }
        }
    }

    @Test
    fun buildThemeTokens_adjustedTokens_overrideCarbonValues() {
        adjustedTokens.forEach { (token, valuesByTheme) ->
            valuesByTheme.forEach { (theme, expected) ->
                assertEquals(
                    expected = expected.formatColor(),
                    actual = buildThemeTokens(theme).group("buttonColors")[token],
                    message = "$token in $theme"
                )
            }
        }
    }

    @Test
    fun buildThemeTokens_notificationActionHover_isDefinedForAllThemes() {
        // Historically missing from @carbon/themes for dark themes.
        val expected = mapOf(
            "white" to "#FFFFFFFF",
            "g10" to "#FFFFFFFF",
            "g90" to "#FF474747",
            "g100" to "#FF333333",
        )

        expected.forEach { (theme, color) ->
            assertEquals(
                expected = color,
                actual = buildThemeTokens(theme)
                    .group("notificationColors")["notificationActionHover"],
                message = "notificationActionHover in $theme"
            )
        }
    }

    // endregion
}
