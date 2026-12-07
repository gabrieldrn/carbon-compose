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

package com.gabrieldrn.carbon.catalog

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.createGraph
import com.gabrieldrn.carbon.catalog.BaseDestination.Companion.eq
import com.gabrieldrn.carbon.catalog.common.vertical_content_max_width
import com.gabrieldrn.carbon.catalog.home.HomeScreen

val navigationEnterScaleInTransition =
    scaleIn(initialScale = 0.9f) + fadeIn()

val navigationExitScaleOutTransition =
    scaleOut(targetScale = 0.9f) + fadeOut()

val navigationEnterSlideInTransition =
    slideInHorizontally(initialOffsetX = { it }) + fadeIn() // right to left

val navigationEnterSlideInInverseTransition =
    slideInHorizontally(initialOffsetX = { -it }) + fadeIn() // left to right

val navigationExitSlideOutTransition =
    slideOutHorizontally(targetOffsetX = { it }) + fadeOut() // left to right

val navigationExitSlideOutInverseTransition =
    slideOutHorizontally(targetOffsetX = { -it }) + fadeOut() // right to left

/**
 * Resolves the enter transition of the catalog's [NavHost], for both forward and backward
 * navigation (including predictive back).
 *
 * Transitions are resolved here, at the [NavHost] level, rather than per destination: the
 * [NavHost] only reads per-destination transitions for regular navigation, while predictive
 * back always falls back to the [NavHost]'s own `predictivePop*` transitions. Defining them in a
 * single place guarantees the same animation whether a back gesture is in progress or not.
 */
fun AnimatedContentTransitionScope<NavBackStackEntry>.catalogEnterTransition(): EnterTransition {
    val target = targetState.destination
    return when {
        target eq Destination.Home -> navigationEnterScaleInTransition
        target eq Destination.Settings -> navigationEnterSlideInTransition
        initialState.destination eq Destination.Home -> navigationEnterSlideInTransition
        else -> navigationEnterSlideInInverseTransition
    }
}

/**
 * Resolves the exit transition of the catalog's [NavHost]. See [catalogEnterTransition].
 */
fun AnimatedContentTransitionScope<NavBackStackEntry>.catalogExitTransition(): ExitTransition {
    val initial = initialState.destination
    return when {
        initial eq Destination.Home -> navigationExitScaleOutTransition
        initial eq Destination.Settings -> navigationExitSlideOutTransition
        targetState.destination eq Destination.Home -> navigationExitSlideOutTransition
        else -> navigationExitSlideOutInverseTransition
    }
}

@Composable
fun Modifier.destinationRootPadding(
    windowInsets: WindowInsets = LocalCatalogWindowInsets.current,
) = this.padding(
    windowInsets
        .add(WindowInsets.navigationBars)
        .only(WindowInsetsSides.Horizontal)
        .asPaddingValues()
)

@Composable
fun rememberNavGraph(
    navController: NavHostController,
    onOpenLink: (String) -> Unit
) = remember(navController) {
    navController.createGraph(startDestination = Destination.Home.route) {
        Destination
            .entries
            .filterNot { it.route.isEmpty() }
            .forEach { dest ->
                if (dest == Destination.Home) {
                    composable(route = Destination.Home.route) {
                        HomeScreen(
                            onTileClicked = { destination ->
                                destination.route
                                    .takeIf { it.isNotEmpty() }
                                    ?.let(navController::navigate)
                            },
                            onOpenLink = onOpenLink
                        )
                    }
                } else {
                    composable(route = dest.route) {
                        dest.content(
                            Modifier
                                .destinationRootPadding()
                                .sizeIn(maxWidth = vertical_content_max_width)
                        )
                    }
                }
            }
    }
}
