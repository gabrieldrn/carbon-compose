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

package com.gabrieldrn.carbon.datepicker

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/**
 * Two-way binding between a [TextFieldState] and a date picker state holder, which exposes its
 * text through a pair of "field value" function and "field callback" property (e.g.
 * [SimpleDateInputState.updateFieldValue] and [SimpleDateInputState.updateFieldCallback]).
 *
 * - User edits go through [inputTransformation], which forwards the new text to the state holder so
 * it can parse it.
 * - Text pushed by the state holder (e.g. when a date is selected from the calendar menu) goes
 * through [updateField], which writes it into [textFieldState].
 *
 * State holders echo the typed text back through their field callback while they process it; the
 * echo is ignored as the [TextFieldState] is already being edited by the user at that point.
 */
internal class DateTextFieldSync(
    private val textFieldState: TextFieldState,
    private val onUserInput: (String) -> Unit,
) {

    private var isProcessingUserInput = false

    val inputTransformation: InputTransformation = InputTransformation {
        val newText = asCharSequence()
        if (!newText.contentEquals(originalText)) {
            isProcessingUserInput = true
            try {
                onUserInput(newText.toString())
            } finally {
                isProcessingUserInput = false
            }
        }
    }

    fun updateField(text: String) {
        if (isProcessingUserInput || textFieldState.text.contentEquals(text)) return
        textFieldState.setTextAndPlaceCursorAtEnd(text)
    }
}

/**
 * Remembers a [DateTextFieldSync] for [textFieldState], forwarding user edits to the latest
 * [onUserInput].
 */
@Composable
internal fun rememberDateTextFieldSync(
    textFieldState: TextFieldState,
    onUserInput: (String) -> Unit,
): DateTextFieldSync {
    val currentOnUserInput by rememberUpdatedState(onUserInput)
    return remember(textFieldState) {
        DateTextFieldSync(textFieldState) { currentOnUserInput(it) }
    }
}
