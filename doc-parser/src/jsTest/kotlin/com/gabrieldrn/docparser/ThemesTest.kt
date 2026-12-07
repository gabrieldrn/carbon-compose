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
    fun buildThemeTokens_buttonTokens_matchOfficialValues() {
        // Values from https://carbondesignsystem.com/building-blocks/foundations/color/tokens#component-tokens
        // Older @carbon/themes releases didn't match the website for these tokens and were
        // corrected through `adjustedTokens`. If this test fails after a package update, compare
        // with the website and add the needed corrections to `adjustedTokens`.
        val expected = mapOf(
            "buttonPrimaryHover" to listOf("#FF0050E6", "#FF0050E6", "#FF0050E6", "#FF0050E6"),
            "buttonSecondaryHover" to listOf("#FF474747", "#FF474747", "#FF5E5E5E", "#FF5E5E5E"),
            "buttonTertiaryHover" to listOf("#FF0050E6", "#FF0050E6", "#FFF4F4F4", "#FFF4F4F4"),
            "buttonDangerHover" to listOf("#FFB81921", "#FFB81921", "#FFB81921", "#FFB81921"),
            "buttonDisabled" to listOf("#FFC6C6C6", "#FFC6C6C6", "#4C8D8D8D", "#4C8D8D8D"),
        )
        val themeOrder = listOf("white", "g10", "g90", "g100")

        themeOrder.forEachIndexed { index, theme ->
            val buttonColors = buildThemeTokens(theme).group("buttonColors")
            expected.forEach { (token, values) ->
                assertEquals(values[index], buttonColors[token], "$token in $theme")
            }
        }
    }

    @Test
    fun buildThemeTokens_contentSwitcherAndStatusTokens_areExtracted() {
        // contentSwitcherBackground, contentSwitcherSelected, statusRed, statusYellowOutline
        val expected = mapOf(
            "white" to listOf("#FFE0E0E0", "#FFFFFFFF", "#FFDA1E28", "#FF8E6A00"),
            "g10" to listOf("#FFE0E0E0", "#FFFFFFFF", "#FFDA1E28", "#FF8E6A00"),
            "g90" to listOf("#00000000", "#3D8D8D8D", "#FFFA4D56", "#FFF1C21B"),
            "g100" to listOf("#00000000", "#3D8D8D8D", "#FFFA4D56", "#FFF1C21B"),
        )

        expected.forEach { (theme, colors) ->
            val tokens = buildThemeTokens(theme)
            val contentSwitcher = tokens.group("contentSwitcherColors")
            val status = tokens.group("statusColors")

            assertEquals(colors[0], contentSwitcher["contentSwitcherBackground"], theme)
            assertEquals(colors[1], contentSwitcher["contentSwitcherSelected"], theme)
            assertEquals(colors[2], status["statusRed"], theme)
            assertEquals(colors[3], status["statusYellowOutline"], theme)
        }
    }

    @Test
    fun buildThemeTokens_notificationActionHover_isDefinedForAllThemes() {
        // Missing from older @carbon/themes releases for dark themes, then provided through
        // `missingTokens`.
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
