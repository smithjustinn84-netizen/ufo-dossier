package com.ufo.dossier.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.lib(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow { IllegalArgumentException("No library '$alias' in libs.versions.toml") }

internal val Project.kotlinMultiplatform: KotlinMultiplatformExtension
    get() = extensions.getByType<KotlinMultiplatformExtension>()

/** The `kotlin { android { } }` target that the AGP KMP library plugin adds. */
internal fun Project.kmpAndroid(configure: KotlinMultiplatformAndroidLibraryTarget.() -> Unit) {
    (kotlinMultiplatform as ExtensionAware).extensions
        .configure(KotlinMultiplatformAndroidLibraryTarget::class.java) { configure() }
}

/** `:core:audio` → `com.ufo.dossier.core.audio`; every module gets a unique Android namespace. */
internal val Project.defaultNamespace: String
    get() = "com.ufo.dossier" + path.replace(':', '.').replace('-', '.')
