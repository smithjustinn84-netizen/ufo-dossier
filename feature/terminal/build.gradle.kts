plugins {
    id("ufo.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.material3.adaptive)
        }
    }
}
