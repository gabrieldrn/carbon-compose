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

package com.gabrieldrn.carbon.catalog.embed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import com.gabrieldrn.carbon.CarbonDesignSystem
import com.gabrieldrn.carbon.foundation.color.Gray100Theme
import com.gabrieldrn.carbon.foundation.color.Gray10Theme
import com.gabrieldrn.carbon.foundation.color.Gray90Theme
import com.gabrieldrn.carbon.foundation.color.Theme
import com.gabrieldrn.carbon.foundation.color.WhiteTheme
import com.gabrieldrn.carbon.foundation.color.layerBackground
import com.gabrieldrn.carbon.foundation.spacing.SpacingScale

/**
 * Resolves a Carbon theme from its short identifier (`white`, `g10`, `g90`, `g100`), as used by
 * the documentation website. Defaults to [WhiteTheme].
 */
fun embedThemeFromId(id: String?): Theme = when (id?.lowercase()) {
    "g10" -> Gray10Theme
    "g90" -> Gray90Theme
    "g100" -> Gray100Theme
    else -> WhiteTheme
}

/** Finds the embedded demo whose catalog destination matches [route]. */
fun findEmbeddedDemo(route: String?): EmbeddedDemo? =
    embeddedDemos.entries.firstOrNull { (destination, _) -> destination.route == route }?.value

/**
 * Hosts an [EmbeddedDemo] without any catalog chrome (header, navigation, parameters).
 *
 * The demo is measured with an unbounded height so that the embedding page can resize its frame
 * to fit the content, reported in dp (equal to CSS pixels on web) via [onContentHeightChanged].
 */
@Composable
fun EmbeddedDemoHost(
    demo: EmbeddedDemo,
    theme: Theme,
    onContentHeightChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    CarbonDesignSystem(theme = theme) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .layerBackground()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(align = Alignment.Top, unbounded = true)
                    .onSizeChanged { size ->
                        onContentHeightChanged(with(density) { size.height.toDp().value })
                    }
                    .heightIn(min = demo.minHeight)
                    .padding(SpacingScale.spacing05)
            ) {
                demo.content()
            }
        }
    }
}
