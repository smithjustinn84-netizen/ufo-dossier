package com.ufo.dossier.di

import com.ufo.dossier.data.local.CaseDao
import com.ufo.dossier.data.local.DossierDatabase
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.domain.repository.CaseRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val dataModule: Module = module {
    single<CaseDao> { get<DossierDatabase>().caseDao() }
    singleOf(::RoomCaseRepository) bind CaseRepository::class
}
