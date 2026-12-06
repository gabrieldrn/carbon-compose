plugins {
    `kotlin-dsl`
}

repositories {
    // Google-hosted mirror of Maven Central, to avoid Central's rate limiting (403/429) on CI.
    maven("https://maven-central.storage-download.googleapis.com/maven2/") {
        name = "MavenCentralGoogleMirror"
    }
    mavenCentral()
}
