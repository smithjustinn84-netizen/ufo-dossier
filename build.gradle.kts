import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidKotlinMultiplatformLibrary) apply false
    alias(libs.plugins.androidLint) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.detekt)
}

// Static analysis: detekt (code smells + ktlint formatting + Compose rules). See docs/linting.md.
// `./gradlew detekt -PdetektAutoCorrect=true` applies the auto-fixable (formatting) findings.
val detektAutoCorrect = providers.gradleProperty("detektAutoCorrect").map { it.toBoolean() }.orElse(false)

allprojects {
    apply(plugin = "dev.detekt")

    extensions.configure<DetektExtension> {
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        buildUponDefaultConfig.set(true)
        parallel.set(true)
        autoCorrect.set(detektAutoCorrect)
        source.setFrom(
            fileTree(projectDir) {
                include("src/**/*.kt", "*.kts")
                exclude("**/build/**", "**/generated/**")
            },
        )
    }

    dependencies {
        "detektPlugins"(rootProject.libs.detekt.ktlint.wrapper)
        "detektPlugins"(rootProject.libs.compose.rules.detekt)
    }

    tasks.withType<Detekt>().configureEach {
        reports {
            html.required.set(true)
            sarif.required.set(true)
            checkstyle.required.set(false)
            markdown.required.set(false)
        }
    }
}

// One entry point for every static check: detekt on all projects + Android Lint on the app and
// every KMP module (each applies com.android.lint through the ufo.kmp.library convention).
tasks.register("lintAll") {
    group = "verification"
    description = "Runs detekt on every project and Android Lint on :androidApp and every KMP module."
    dependsOn(allprojects.map { "${it.path}:detekt".replace("::", ":") })
    dependsOn(":androidApp:lintDebug")
    subprojects.forEach { sub ->
        sub.pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
            dependsOn("${sub.path}:lintAndroidMain")
        }
    }
}
