import org.jetbrains.kotlin.gradle.dsl.KotlinJsCompile
import org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

group = "com.gabrieldrn.docparser"
version = "unspecified"

kotlin {
    js {
        nodejs()
        binaries.executable()
    }

    sourceSets {
        jsMain.dependencies {
            implementation(npm("@carbon/themes", "11.87.0"))
        }
        jsTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

tasks.withType<KotlinJsCompile>().configureEach {
    compilerOptions {
        target = "es2015"
    }
}

// Snapshot tests compare the parser output against the JSON files currently used by :code-gen.
tasks.withType<KotlinJsTest>().configureEach {
    val resourcesDir = rootProject.layout.projectDirectory.dir("code-gen/src/main/resources")
    inputs.dir(resourcesDir)
    // Re-run tests when npm dependencies (e.g. @carbon/themes) change.
    inputs.file(rootProject.layout.projectDirectory.file("kotlin-js-store/yarn.lock"))
    environment("CODE_GEN_RESOURCES_DIR", resourcesDir.asFile.absolutePath)
}
