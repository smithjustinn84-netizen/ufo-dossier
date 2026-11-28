package com.ufo.dossier.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * A `:feature:*` module: Compose UI + a Koin-injected ViewModel, on top of the core UI stack and
 * the domain. Features never depend on each other; shared pieces go down into `:core:*`/`:domain`.
 */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("ufo.kmp.compose")

        kotlinMultiplatform.sourceSets.getByName("commonMain").dependencies {
            implementation(project(":domain"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:ui"))
            implementation(project(":core:audio"))
            implementation(project(":core:preferences"))
            implementation(project(":core:common"))
            implementation(libs.lib("jetbrains-lifecycle-viewmodel-compose"))
            implementation(libs.lib("koin-core"))
            implementation(libs.lib("koin-compose"))
            implementation(libs.lib("koin-compose-viewmodel"))
        }
        kotlinMultiplatform.sourceSets.getByName("commonTest").dependencies {
            implementation(project(":core:testing"))
        }
    }
}
