// Game rules: models, reducer, lab-puzzle logic, curated scenarios, repository contracts.
// Pure Kotlin: no Compose, no Koin, no Android.
plugins {
    id("ufo.kmp.library")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
