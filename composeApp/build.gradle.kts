import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.androidLint)
}

kotlin {
    android {
        namespace = "com.ufo.dossier.shared"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 26

        androidResources {
            enable = true
        }

        withHostTest {
            isIncludeAndroidResources = false
            // JaCoCo coverage for host tests (see docs/testing.md for the report task and path).
            enableCoverage = true
        }

        // Instrumented tests (real SQLite + Room migrations) run on an emulator/device.
        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        // Android Lint (`./gradlew :composeApp:lintAndroidMain`). See docs/linting.md.
        lint {
            abortOnError = true
            lintConfig = rootProject.file("config/lint/lint.xml")
            htmlReport = true
            sarifReport = true
        }
    }

    // Desktop (macOS/Windows/Linux) target; the launcher lives in :desktopApp.
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.runtime)
            implementation(libs.jetbrains.compose.foundation)
            implementation(libs.jetbrains.compose.material3)
            implementation(libs.jetbrains.compose.material3.adaptive)
            implementation(libs.jetbrains.compose.ui)
            implementation(libs.jetbrains.compose.resources)
            implementation(libs.jetbrains.compose.ui.tooling.preview)
            // Publishes androidx.compose.ui.tooling.preview.Preview for every target (not only Android).
            implementation(libs.jetbrains.compose.ui.tooling.preview.mpp)

            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)

            implementation(libs.jetbrains.navigation3.ui)
            implementation(libs.androidx.navigation3.runtime)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)

            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.androidx.datastore.preferences.core)

            implementation(libs.kermit)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.koin.test)
            implementation(libs.turbine)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.compose.ui)
            implementation(libs.androidx.compose.ui.tooling.preview)
            implementation(libs.androidx.media3.exoplayer)
            // Android-only: on desktop, navigation3-ui brings JetBrains' navigationevent-compose fork,
            // which matches CMP's window. Google's desktop artifact needs a newer compose-ui host.
            implementation(libs.androidx.navigationevent)
            implementation(libs.androidx.navigationevent.compose)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.koin.android)
        }

        jvmMain {
            // Desktop reads the same SFX/music files as Android straight off the classpath, so the
            // APK doesn't ship them twice (commonMain composeResources would be packaged into it).
            resources.srcDir("src/androidMain/res/raw")
            dependencies {
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.concentus)
            }
        }

        jvmTest.dependencies {
            // Skia natives, so shader tests can compile and render SkSL off-screen.
            implementation(compose.desktop.currentOs)
        }

        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.koin.test)
            implementation(libs.turbine)
        }

        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.androidx.room.testing)
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.ufo.dossier.resources"
    generateResClass = always
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspJvm", libs.androidx.room.compiler)
    androidRuntimeClasspath(libs.androidx.compose.ui.tooling)
}
