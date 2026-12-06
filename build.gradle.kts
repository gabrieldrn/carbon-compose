import com.gabrieldrn.carbon.Configuration

buildscript {
    repositories {
        google()
        // Google-hosted mirror of Maven Central, to avoid Central's rate limiting (403/429) on CI.
        maven("https://maven-central.storage-download.googleapis.com/maven2/") {
            name = "MavenCentralGoogleMirror"
        }
        mavenCentral()
    }
}

plugins {
    alias(libs.plugins.jetbrains.compose) apply false
    alias(libs.plugins.jetbrains.compose.hotReload) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.binaryCompatibilityValidator)
    alias(libs.plugins.vanniktech.publish.plugin)
    alias(libs.plugins.dokka)
}

apiValidation {
    // Sub-projects excluded from API validation
    ignoredProjects.addAll(listOf("catalog", "catalog-android", "code-gen"))
}

dokka {
    moduleName.set("Carbon Compose")
    moduleVersion.set("v${Configuration.versionName}")

    pluginsConfiguration.html {
        customStyleSheets.from(
            project.rootDir.resolve("docs/dokka-custom-styles.css"),
            project.rootDir.resolve("docs/dokka-custom-logo-styles.css")
        )
        customAssets.from(
            project.rootDir.resolve("docs/assets/carbon_docs_icon.png")
        )
    }
}

dependencies {
    dokka(project(":carbon"))
    dokka(project(":carbon-common"))
    dokka(project(":carbon-test"))
}
