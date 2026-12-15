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

package com.gabrieldrn.carbon.loading.inlineloading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.gabrieldrn.carbon.Carbon
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale
import com.gabrieldrn.carbon.icons.CheckmarkFilledIcon
import com.gabrieldrn.carbon.icons.ErrorFilledIcon
import com.gabrieldrn.carbon.loading.SmallLoadingSpinner

private val inlineLoadingIndicatorSize = 16.dp

// Inline loading arc angle, as seen on Carbon web implementations.
private const val INLINE_LOADING_SPINNER_SWEEP_ANGLE = 60f

/**
 * # Inline loading
 *
 * Inline loading provides immediate feedback that a short-running action is being processed.
 *
 * (From [Inline loading documentation](https://carbondesignsystem.com/components/inline-loading/usage))
 *
 * @param modifier The modifier to apply to the component.
 * @param state The visual state to display.
 * @param label Optional visible text describing the current state.
 * @param contentDescription Optional accessibility description announced when [label] is omitted.
 */
@Composable
public fun InlineLoading(
    modifier: Modifier = Modifier,
    state: InlineLoadingState = InlineLoadingState.Active,
    label: String? = null,
    contentDescription: String? = null,
) {
    Row(
        modifier = modifier
            .inlineLoadingContainerSemantics(state = state)
            .testTag(InlineLoadingTestTags.CONTAINER),
        horizontalArrangement = Arrangement.spacedBy(SpacingScale.spacing03),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (state != InlineLoadingState.Inactive) {
            InlineLoadingIndicator(
                state = state,
                modifier = Modifier
                    .inlineLoadingIndicatorSemantics(
                        exposeDescription = label == null,
                        contentDescription = contentDescription
                            ?: state.defaultContentDescription()
                    )
                    .testTag(InlineLoadingTestTags.ICON)
            )
        }

        if (label != null) {
            BasicText(
                text = label,
                style = Carbon.typography.bodyCompact01.copy(color = Carbon.theme.textSecondary),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag(InlineLoadingTestTags.TEXT)
            )
        }
    }
}

private fun Modifier.inlineLoadingContainerSemantics(
    state: InlineLoadingState
): Modifier = semantics(mergeDescendants = true) {
    liveRegion = when (state) {
        InlineLoadingState.Inactive,
        InlineLoadingState.Active -> LiveRegionMode.Polite
        InlineLoadingState.Finished,
        InlineLoadingState.Error -> LiveRegionMode.Assertive
    }
}

private fun Modifier.inlineLoadingIndicatorSemantics(
    exposeDescription: Boolean,
    contentDescription: String?
): Modifier = if (exposeDescription && contentDescription != null) {
    semantics {
        this.contentDescription = contentDescription
    }
} else {
    this
}

@Composable
private fun InlineLoadingIndicator(
    state: InlineLoadingState,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        when (state) {
            InlineLoadingState.Inactive -> Unit
            InlineLoadingState.Active -> SmallLoadingSpinner(
                sweepAngle = INLINE_LOADING_SPINNER_SWEEP_ANGLE
            )
            InlineLoadingState.Finished -> CheckmarkFilledIcon(
                size = inlineLoadingIndicatorSize,
                tint = Carbon.theme.supportSuccess
            )
            InlineLoadingState.Error -> ErrorFilledIcon(
                size = inlineLoadingIndicatorSize,
                tint = Carbon.theme.supportError
            )
        }
    }
}

private fun InlineLoadingState.defaultContentDescription(): String? = when (this) {
    InlineLoadingState.Inactive -> null
    InlineLoadingState.Active -> "loading"
    InlineLoadingState.Finished -> "finished"
    InlineLoadingState.Error -> "error"
}

private class InlineLoadingStateParameterProvider : PreviewParameterProvider<InlineLoadingState> {
    override val values: Sequence<InlineLoadingState> = InlineLoadingState.entries.asSequence()
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun InlineLoadingPreview(
    @PreviewParameter(InlineLoadingStateParameterProvider::class) state: InlineLoadingState
) {
    CarbonDesignSystem {
        InlineLoading(
            state = state,
            label = when (state) {
                InlineLoadingState.Inactive -> "Inactive"
                InlineLoadingState.Active -> "Loading"
                InlineLoadingState.Finished -> "Finished"
                InlineLoadingState.Error -> "Error"
            }
        )
    }
}
