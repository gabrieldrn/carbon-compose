import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication
import kotlinx.html.link
import kotlinx.html.script
import kotlinx.html.unsafe

/*
 * Documentation website of Carbon Compose, built with Kobweb (Compose HTML) and IBM's official
 * Carbon web components (@carbon/web-components).
 *
 * Component pages embed live demos rendered by the catalog wasm app, which is copied into the site
 * under /catalog/ (see syncCatalogApp).
 *
 * Run: ./gradlew :website:kobwebStart -t
 * Export: see website/README.md
 */
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kobweb.application)
    id("carbon.detekt")
}

detekt {
    source.from("src/jsMain/kotlin")
}

group = "com.gabrieldrn.carbon.website"
version = "1.0-SNAPSHOT"

val themeBootstrapScript = """
    (function () {
      try {
        var t = localStorage.getItem('carbon-docs-theme');
        if (!t) t = matchMedia('(prefers-color-scheme: dark)').matches ? 'g100' : 'white';
        var h = document.documentElement;
        h.className = h.className.replace(/\bcds--(white|g10|g90|g100)\b/g, '').trim();
        h.classList.add('cds--' + t);
      } catch (e) {}
    })();
""".trimIndent()

kobweb {
    app {
        index {
            description.set(
                "Carbon Design System implementation with Kotlin Multiplatform and " +
                    "Compose Multiplatform."
            )
            head.add {
                link(rel = "icon", href = "/carbon-compose/favicon.png")
                link(rel = "stylesheet", href = "/carbon-compose/site.css")
                // Applies the persisted (or system) Carbon theme before the first paint. Must match
                // `applyCarbonTheme` (storage key, `cds--<theme>` classes).
                script { unsafe { raw(themeBootstrapScript) } }
            }
        }
    }
}

// Catalog wasm app, served under /catalog/: used for the full catalog and the embedded demos.
val catalogAppDir = layout.buildDirectory.dir("generated/catalogApp")
val syncCatalogApp = tasks.register<Sync>("syncCatalogApp") {
    description = "Copies the catalog wasm distribution into the website public resources."
    dependsOn(":catalog:wasmJsBrowserDistribution")
    from(rootProject.layout.projectDirectory.dir("catalog/build/dist/wasmJs/productionExecutable"))
    into(catalogAppDir.map { it.dir("public/catalog") })
}

// IBM Plex fonts (Latin subset), served from /fonts/ and declared in site.css. Copied from the npm
// packages rather than bundled by webpack, as the Kobweb export only keeps the site script.
val fontsDir = layout.buildDirectory.dir("generated/fonts")
val syncFonts = tasks.register<Sync>("syncFonts") {
    description = "Copies IBM Plex fonts from npm packages into the website public resources."
    dependsOn(":kotlinNpmInstall")
    from(rootProject.layout.buildDirectory.dir("js/node_modules/@fontsource")) {
        include(
            "ibm-plex-sans/files/ibm-plex-sans-latin-400-normal.woff2",
            "ibm-plex-sans/files/ibm-plex-sans-latin-600-normal.woff2",
            "ibm-plex-mono/files/ibm-plex-mono-latin-400-normal.woff2",
        )
        eachFile { path = name }
    }
    includeEmptyDirs = false
    into(fontsDir.map { it.dir("public/fonts") })
}

kotlin {
    configAsKobwebApplication("website")

    sourceSets {
        jsMain {
            resources.srcDir(files(catalogAppDir).builtBy(syncCatalogApp))
            resources.srcDir(files(fontsDir).builtBy(syncFonts))
            dependencies {
                implementation(libs.compose.runtime)
                implementation(libs.compose.html.core)
                implementation(libs.kobweb.core)

                npm("@carbon/web-components", "2.69.0")
                npm("@carbon/themes", "11.87.0")
                npm("@carbon/icons", "11.93.0")
                npm("@carbon/type", "11.72.0")
                npm("@fontsource/ibm-plex-sans", "5.3.1")
                npm("@fontsource/ibm-plex-mono", "5.3.2")
            }
        }
    }
}
