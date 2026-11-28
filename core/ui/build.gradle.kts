// Shared UI plumbing: case art registry (+ drawables), keyboard shortcuts, back handling,
// state savers, status colours, form-factor previews and the shared preview fixtures.
plugins {
    id("ufo.kmp.compose")
}

kotlin {
    android {
        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.designsystem)
            api(projects.domain)
            implementation(projects.core.preferences)
        }
        androidMain.dependencies {
            implementation(libs.androidx.navigationevent)
            implementation(libs.androidx.navigationevent.compose)
        }
        jvmMain.dependencies {
            // JetBrains' navigationevent-compose fork matches CMP's desktop window; Google's desktop
            // artifact needs a newer compose-ui host.
            implementation(libs.jetbrains.navigationevent.compose)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.ufo.dossier.resources"
    generateResClass = always
}
