pluginManagement {
    includeBuild("./build-logic")
    repositories {
        google()
        // Google-hosted mirror of Maven Central, to avoid Central's rate limiting (403/429) on CI.
        maven("https://maven-central.storage-download.googleapis.com/maven2/") {
            name = "MavenCentralGoogleMirror"
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        // Google-hosted mirror of Maven Central, to avoid Central's rate limiting (403/429) on CI.
        maven("https://maven-central.storage-download.googleapis.com/maven2/") {
            name = "MavenCentralGoogleMirror"
        }
        mavenCentral()
    }
}

rootProject.name = "Carbon"

include(
    ":catalog",
    ":catalog-android",
    ":carbon",
    ":carbon-common",
    ":carbon-test",
    ":code-gen",
    "doc-parser",
    ":docs-website",
)
