import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.ufo.dossier.app"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.ufo.dossier.app"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing comes from the environment (CI secrets, see docs/ci.md). Without
    // UFO_KEYSTORE_PATH, assembleRelease still builds, just unsigned.
    val releaseKeystore = providers.environmentVariable("UFO_KEYSTORE_PATH").orNull
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = providers.environmentVariable("UFO_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("UFO_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("UFO_KEY_PASSWORD").get()
            }
        }
    }

    buildTypes {
        release {
            if (releaseKeystore != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        // Compose Preview Screenshot Testing (src/screenshotTest). The screens live in the
        // KMP library modules (:feature:*, :core:*), whose DSL has no screenshotTests, so the
        // suite renders them here.
        screenshotTests.create("screenshotTest") {
            engineVersion = libs.versions.screenshot.get()
            targetVariants.add("debug")

            dependencies {
                implementation(libs.androidx.compose.ui.tooling)
                implementation(libs.screenshot.validation.api)
                // ui-tooling 1.13 looks up animation-core 1.13 tooling classes; the CMP-resolved
                // animation-core is older, which crashes preview rendering of animated screens.
                implementation(libs.androidx.compose.animation.core)
            }
        }
    }

    // Android Lint for the app module; each KMP module has its own (lintAndroidMain). See docs/linting.md.
    lint {
        abortOnError = true
        lintConfig = rootProject.file("config/lint/lint.xml")
        htmlReport = true
        sarifReport = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(projects.composeApp)
    // Screens and components whose previews the screenshot suite (src/screenshotTest) wraps, and
    // that `android preview list "?:androidApp" --all` picks up.
    implementation(projects.core.common)
    implementation(projects.core.designsystem)
    implementation(projects.core.ui)
    implementation(projects.feature.start)
    implementation(projects.feature.archive)
    implementation(projects.feature.terminal)
    implementation(projects.feature.settings)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.koin.android)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.leakcanary.android)

    // End-to-end Compose UI tests (src/androidTest) on an emulator/device.
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
