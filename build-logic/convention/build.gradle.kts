import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.ufo.dossier.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// compileOnly: the root build puts these plugins on the classpath (`apply false`), so the
// convention plugins compile against them without loading a second copy.
dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.composeCompiler.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "ufo.kmp.library"
            implementationClass = "com.ufo.dossier.buildlogic.KmpLibraryConventionPlugin"
        }
        register("kmpCompose") {
            id = "ufo.kmp.compose"
            implementationClass = "com.ufo.dossier.buildlogic.KmpComposeConventionPlugin"
        }
        register("kmpFeature") {
            id = "ufo.kmp.feature"
            implementationClass = "com.ufo.dossier.buildlogic.KmpFeatureConventionPlugin"
        }
    }
}
