package com.ufo.dossier.di

import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.repository.ScenarioCatalog
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val domainModule: Module = module {
    singleOf(::CuratedScenarioCatalog) bind ScenarioCatalog::class
    singleOf(::CaseReducer)
}
