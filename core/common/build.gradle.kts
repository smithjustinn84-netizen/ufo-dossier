// Platform-neutral basics: clock, logging, desktop app directories. No Compose.
plugins {
    id("ufo.kmp.library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kermit)
        }
    }
}
