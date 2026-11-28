package com.ufo.dossier.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** [KmpLibraryConventionPlugin] plus Compose Multiplatform and the libraries every UI module uses. */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("ufo.kmp.library")
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        kotlinMultiplatform.sourceSets.getByName("commonMain").dependencies {
            implementation(libs.lib("jetbrains-compose-runtime"))
            implementation(libs.lib("jetbrains-compose-foundation"))
            implementation(libs.lib("jetbrains-compose-material3"))
            implementation(libs.lib("jetbrains-compose-ui"))
            implementation(libs.lib("jetbrains-compose-resources"))
            implementation(libs.lib("jetbrains-compose-ui-tooling-preview"))
            // Publishes androidx.compose.ui.tooling.preview.Preview for every target (not only Android).
            implementation(libs.lib("jetbrains-compose-ui-tooling-preview-mpp"))
            implementation(libs.lib("jetbrains-lifecycle-runtime-compose"))
            implementation(libs.lib("kotlinx-coroutines-core"))
        }
        kotlinMultiplatform.sourceSets.getByName("androidMain").dependencies {
            implementation(libs.lib("androidx-compose-ui-tooling-preview"))
        }
        // Lets Android Studio and the `android` CLI render this module's @Preview functions.
        dependencies {
            "androidRuntimeClasspath"(libs.lib("androidx-compose-ui-tooling"))
        }
    }
}
