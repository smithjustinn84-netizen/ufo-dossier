// App shell: navigation between the feature screens (FieldTerminalApp) and the Koin graph that
// wires every module together. Screens and logic live in :feature:*, :core:*, :domain and :data.
plugins {
    id("ufo.kmp.compose")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    android {
        namespace = "com.ufo.dossier.shared"
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)
            api(projects.core.designsystem)
            implementation(projects.core.preferences)
            implementation(projects.core.audio)
            implementation(projects.core.ui)
            implementation(projects.domain)
            implementation(projects.data)
            implementation(projects.feature.start)
            implementation(projects.feature.archive)
            implementation(projects.feature.terminal)
            implementation(projects.feature.settings)

            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.navigation3.ui)
            implementation(libs.androidx.navigation3.runtime)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            implementation(libs.kotlinx.serialization.json)
        }

        commonTest.dependencies {
            implementation(projects.core.testing)
            implementation(libs.koin.test)
        }

        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.koin.android)
        }

        jvmMain.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}
