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

package com.gabrieldrn.carbon.website.components

import com.varabyte.kobweb.navigation.BasePath

/** Name of the website. */
const val SITE_NAME: String = "Carbon Compose"

/** GitHub repository of the project. */
const val REPOSITORY_URL: String = "https://github.com/gabrieldrn/carbon-compose"

/** Absolute path of a site page, including the site base path. */
fun sitePath(path: String): String = BasePath.prependTo(path)

/**
 * Absolute path of a page of the API reference (Dokka), from its [path] relative to the reference
 * root, e.g. `carbon/com.gabrieldrn.carbon/-carbon-design-system.html`.
 */
fun apiReferencePath(path: String): String = sitePath("/api/$path")
