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

package com.gabrieldrn.carbon.textinput

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.icons.viewIcon
import com.gabrieldrn.carbon.icons.viewOffIcon
import com.gabrieldrn.carbon.test.semantics.assertHasImageVector
import com.gabrieldrn.carbon.test.semantics.isReadOnly
import kotlin.test.Test

class PasswordInputTest {

    private val _viewIcon = viewIcon
    private val _viewOffIcon = viewOffIcon

    private val textFieldState = TextFieldState()
    private var _passwordHidden by mutableStateOf(false)
    private var _placeholderText by mutableStateOf("")
    private var _helperText by mutableStateOf("")
    private var _state by mutableStateOf(TextInputState.Enabled)

    @Test
    @Suppress("CognitiveComplexMethod", "NestedBlockDepth")
    fun passwordInput_validateLayout() = runComposeUiTest {
        setContent {
            CarbonDesignSystem {
                PasswordInput(
                    label = "Label",
                    textFieldState = textFieldState,
                    passwordHidden = _passwordHidden,
                    onPasswordHiddenChange = {},
                    state = _state,
                    placeholderText = _placeholderText,
                    helperText = _helperText,
                )
            }
        }

        forEachParameter { value, passwordHidden, placeholderText, helperText, state ->

            textFieldState.setTextAndPlaceCursorAtEnd(value)
            _passwordHidden = passwordHidden
            _placeholderText = placeholderText
            _helperText = helperText
            _state = state

            runGlobalTextInputLayoutAssertions(
                label = "Label",
                helperText = helperText,
                state = state
            )

            if (value.isEmpty()) {
                onNodeWithTag(TextInputTestTags.PLACEHOLDER, useUnmergedTree = true).run {
                    if (placeholderText.isNotEmpty()) {
                        assertIsDisplayed()
                        assertTextEquals(placeholderText)
                    } else {
                        assertTextEquals("")
                    }
                }
            } else {
                onNodeWithTag(TextInputTestTags.PLACEHOLDER, useUnmergedTree = true)
                    .assertDoesNotExist()

                // The secure field exposes the real text and reports obfuscation separately.
                onNode(
                    SemanticsMatcher.keyIsDefined(SemanticsProperties.Password),
                    useUnmergedTree = true
                )
                    .assertIsDisplayed()
                    .assert(hasText(examplePassword))
                    .assert(
                        SemanticsMatcher.expectValue(
                            SemanticsProperties.IsPasswordObfuscated,
                            passwordHidden
                        )
                    )
            }

            onNodeWithTag(TextInputTestTags.CLICKABLE_TRAILING_ICON, useUnmergedTree = true)
                .assertIsDisplayed()
                .run {
                    if (passwordHidden) {
                        assertHasImageVector(_viewIcon.name)
                    } else {
                        assertHasImageVector(_viewOffIcon.name)
                    }
                }
        }
    }

    @Test
    fun passwordInput_validateSemantics() = runComposeUiTest {
        setContent {
            CarbonDesignSystem {
                PasswordInput(
                    // The label is not parameterized as it's a mandatory element.
                    label = "Label",
                    textFieldState = textFieldState,
                    passwordHidden = _passwordHidden,
                    onPasswordHiddenChange = {},
                    placeholderText = _placeholderText,
                    helperText = _helperText,
                    state = _state,
                    // Size is not tested as only one size is technically supported
                )
            }
        }

        forEachParameter { value, passwordHidden, placeholderText, helperText, state ->

            textFieldState.setTextAndPlaceCursorAtEnd(value)
            _passwordHidden = passwordHidden
            _placeholderText = placeholderText
            _helperText = helperText
            _state = state

            // Field state
            onNodeWithTag(TextInputTestTags.FIELD, useUnmergedTree = true).run {
                when (state) {
                    TextInputState.Disabled -> assertIsNotEnabled()
                    TextInputState.ReadOnly -> {
                        assert(isFocusable())
                        assert(isReadOnly())
                    }
                    else -> assertIsEnabled()
                }
                if (helperText.isNotEmpty()) {
                    hasStateDescription(helperText)
                }
            }
        }
    }

    private fun forEachParameter(
        testBlock: (String, Boolean, String, String, TextInputState) -> Unit
    ) = com.gabrieldrn.carbon.forEachParameter(
        arrayOf("", examplePassword),
        arrayOf(true, false),
        arrayOf("", "Placeholder"),
        arrayOf("", "Helper"),
        TextInputState.entries.toTypedArray(),
        testBlock
    )

    companion object {
        const val examplePassword = "S0mePa55word%"
    }
}
