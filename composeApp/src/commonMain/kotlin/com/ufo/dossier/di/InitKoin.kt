package com.ufo.dossier.di

import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

val sharedModules: List<Module> = listOf(
    coreModule,
    domainModule,
    dataModule,
    featureModule,
)

val appModules: List<Module> = listOf(platformModule, ambientAudioModule) + sharedModules

fun initKoin(config: KoinAppDeclaration? = null): KoinApplication =
    startKoin {
        config?.invoke(this)
        modules(appModules)
    }
