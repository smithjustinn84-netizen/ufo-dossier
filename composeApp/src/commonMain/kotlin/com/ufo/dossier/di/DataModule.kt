@file:Suppress("MatchingDeclarationName")

package com.ufo.dossier.di

import com.ufo.dossier.data.local.CaseDao
import com.ufo.dossier.data.local.DossierDatabase
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.domain.repository.CaseRepository
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun interface CaseDaoProvider {
    fun get(): CaseDao
}

val dataModule: Module = module {
    single<CaseDao> { get<DossierDatabase>().caseDao() }
    single<CaseRepository> {
        val daoProvider = getOrNull<CaseDaoProvider>()
            ?: get<CaseDao>().let { dao -> CaseDaoProvider { dao } }
        RoomCaseRepository(
            caseDaoProvider = daoProvider::get,
            scenarioCatalog = get(),
            json = get(),
            clockProvider = get(),
            workDispatcher = getOrNull<CoroutineDispatcher>(IO_DISPATCHER_QUALIFIER),
        )
    }
}
