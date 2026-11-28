plugins {
    id("ufo.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.jetbrains.compose.material3.adaptive)
        }
        // Compose UI interaction tests (gestures) run headless on the desktop JVM.
        jvmTest.dependencies {
            implementation(libs.jetbrains.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}
