package com.ufo.dossier.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * Base for every KMP module: Kotlin Multiplatform with the AGP KMP Android target and a desktop
 * `jvm` target, Android Lint,
 * host tests with JaCoCo coverage, and the shared test libraries. See docs/linting.md and
 * docs/testing.md.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")
        pluginManager.apply("com.android.lint")

        kmpAndroid {
            namespace = defaultNamespace
            compileSdk {
                version = release(COMPILE_SDK) {
                    minorApiLevel = COMPILE_SDK_MINOR
                }
            }
            minSdk = MIN_SDK

            withHostTest {
                isIncludeAndroidResources = false
                enableCoverage = true
            }

            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }

            lint {
                abortOnError = true
                lintConfig = rootProject.file("config/lint/lint.xml")
                htmlReport = true
                sarifReport = true
            }
        }

        with(kotlinMultiplatform) {
            // Desktop (macOS/Windows/Linux); the launcher lives in :desktopApp.
            jvm {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }
            compilerOptions {
                freeCompilerArgs.add("-Xexpect-actual-classes")
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(libs.lib("kotlin-test"))
                implementation(libs.lib("kotlinx-coroutines-test"))
                implementation(libs.lib("turbine"))
            }
            sourceSets.getByName("androidHostTest").dependencies {
                implementation(libs.lib("junit"))
            }
        }
    }

    private companion object {
        const val COMPILE_SDK = 37
        const val COMPILE_SDK_MINOR = 1
        const val MIN_SDK = 26
    }
}
