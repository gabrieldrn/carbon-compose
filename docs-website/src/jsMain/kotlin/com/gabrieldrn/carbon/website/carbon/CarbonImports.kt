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

@file:Suppress("MatchingDeclarationName")

package com.gabrieldrn.carbon.website.carbon

// Side-effect imports of npm packages. Importing a web component module registers its custom
// elements (e.g. <cds-button>). Only the components used by the website are imported, to keep the
// bundle small.

@JsModule("@carbon/web-components/es/components/ui-shell/index.js")
@JsNonModule
private external val uiShellModule: dynamic

@JsModule("@carbon/web-components/es/components/button/index.js")
@JsNonModule
private external val buttonModule: dynamic

@JsModule("@carbon/web-components/es/components/link/index.js")
@JsNonModule
private external val linkModule: dynamic

@JsModule("@carbon/web-components/es/components/code-snippet/index.js")
@JsNonModule
private external val codeSnippetModule: dynamic

@JsModule("@carbon/web-components/es/components/tile/index.js")
@JsNonModule
private external val tileModule: dynamic

@JsModule("@carbon/web-components/es/components/notification/index.js")
@JsNonModule
private external val notificationModule: dynamic

@JsModule("@carbon/web-components/es/components/tabs/index.js")
@JsNonModule
private external val tabsModule: dynamic

@JsModule("@carbon/web-components/es/components/inline-loading/index.js")
@JsNonModule
private external val inlineLoadingModule: dynamic

/**
 * Loads the Carbon web components used by the website. Must be called once,
 * before the first composition.
 */
fun loadCarbonWebComponents() {
    // Referencing the modules is what keeps their imports in the bundle.
    arrayOf<Any?>(
        uiShellModule,
        buttonModule,
        linkModule,
        codeSnippetModule,
        tileModule,
        notificationModule,
        tabsModule,
        inlineLoadingModule,
    )
}
