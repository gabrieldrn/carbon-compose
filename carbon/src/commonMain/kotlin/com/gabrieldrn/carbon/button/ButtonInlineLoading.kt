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

package com.gabrieldrn.carbon.button

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.gabrieldrn.carbon.foundation.motion.Motion
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale
import com.gabrieldrn.carbon.loading.inlineloading.InlineLoading
import com.gabrieldrn.carbon.loading.inlineloading.InlineLoadingState

private val inlineLoadingTransitionSpec = tween<Float>(
    durationMillis = Motion.Duration.fast01,
    easing = Motion.Entrance.productiveEasing
)

private val inlineLoadingContentTransform: ContentTransform =
    fadeIn(animationSpec = inlineLoadingTransitionSpec) togetherWith
        fadeOut(animationSpec = inlineLoadingTransitionSpec)

/**
 * Swaps the [button] with an [InlineLoading] indicator when [inlineLoadingState] is not
 * [InlineLoadingState.Inactive]. The indicator keeps the last known width of the button and the
 * height of [buttonSize] so that the surrounding layout doesn't shift.
 */
@Composable
internal fun ButtonInlineLoadingLayout(
    inlineLoadingState: InlineLoadingState,
    inlineLoadingLabel: String?,
    inlineLoadingContentDescription: String?,
    buttonSize: ButtonSize,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
    button: @Composable (Modifier) -> Unit,
) {
    var lastButtonWidthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    AnimatedContent(
        targetState = inlineLoadingState,
        modifier = modifier,
        transitionSpec = { inlineLoadingContentTransform },
        contentAlignment = Alignment.CenterStart,
        label = "Button inline loading"
    ) { state ->
        if (state == InlineLoadingState.Inactive) {
            button(
                Modifier.onSizeChanged { size ->
                    if (size.width > 0) lastButtonWidthPx = size.width
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .defaultMinSize(
                        minWidth = with(density) { lastButtonWidthPx.toDp() },
                        minHeight = buttonSize.heightDp()
                    )
                    .focusable(interactionSource = interactionSource)
                    .padding(start = SpacingScale.spacing05),
                contentAlignment = Alignment.CenterStart
            ) {
                InlineLoading(
                    state = state,
                    label = inlineLoadingLabel,
                    contentDescription = inlineLoadingContentDescription,
                )
            }
        }
    }
}
