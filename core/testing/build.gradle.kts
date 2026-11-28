// Fakes shared by host tests in several modules (commonTest dependency only).
plugins {
    id("ufo.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.data)
            api(projects.core.audio)
            api(projects.core.preferences)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.turbine)
        }
    }
}
