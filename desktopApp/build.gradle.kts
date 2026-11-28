import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(projects.composeApp)
    implementation(compose.desktop.currentOs)
    implementation(libs.jetbrains.compose.ui)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.koin.core)
}

compose.desktop {
    application {
        mainClass = "com.ufo.dossier.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "UFO Dossier"
            // jpackage requires MAJOR > 0; tracks androidApp's versionName 0.2.0.
            packageVersion = "1.2.0"
            description = "UFO Dossier field terminal"
            vendor = "UFO Dossier"
            // JDK modules for the trimmed runtime, from `./gradlew :desktopApp:suggestRuntimeModules`.
            modules("java.instrument", "jdk.unsupported")

            // Rendered from androidApp's adaptive launcher vectors (background + foreground).
            macOS {
                iconFile.set(project.file("icons/app_icon.icns"))
                bundleID = "com.ufo.dossier.desktop"
            }
            windows {
                iconFile.set(project.file("icons/app_icon.ico"))
                menuGroup = "UFO Dossier"
            }
            linux {
                iconFile.set(project.file("icons/app_icon.png"))
            }
        }
    }
}
