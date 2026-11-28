// Sound effects, ambient music and haptics: the router plus Android (SoundPool/Media3) and
// desktop (javax.sound) engines. The clips live in src/androidMain/res/raw.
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
            api(projects.core.preferences)
            api(projects.domain)
            implementation(projects.core.common)
            implementation(libs.koin.compose)
        }
        androidMain.dependencies {
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.kotlinx.coroutines.android)
        }
        jvmMain {
            // Desktop reads the same SFX/music files as Android straight off the classpath, so the
            // APK doesn't ship them twice (commonMain composeResources would be packaged into it).
            resources.srcDir("src/androidMain/res/raw")
            dependencies {
                implementation(libs.concentus)
            }
        }
    }
}
