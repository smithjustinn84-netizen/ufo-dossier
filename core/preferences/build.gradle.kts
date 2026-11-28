// Player settings (DataStore). No Compose.
plugins {
    id("ufo.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(libs.kotlinx.coroutines.core)
            api(libs.androidx.datastore.preferences.core)
        }
    }
}
