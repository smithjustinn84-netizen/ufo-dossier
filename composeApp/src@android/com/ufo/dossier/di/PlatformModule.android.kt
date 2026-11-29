package com.ufo.dossier.di

import com.ufo.dossier.core.audio.AndroidSoundPoolEngine
import com.ufo.dossier.core.audio.TerminalSoundEngine
import com.ufo.dossier.core.preferences.AndroidTerminalPreferencesFactory
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.data.local.AndroidDatabaseFactory
import com.ufo.dossier.data.local.DossierDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

actual val platformModule: Module = module {
    single<CoroutineDispatcher>(IO_DISPATCHER_QUALIFIER) { Dispatchers.IO }
    single<DossierDatabase> {
        AndroidDatabaseFactory.create(androidContext())
    }
    single<CaseDaoProvider> {
        // Captures applicationContext instead of Koin's Scope so Room database path lookup and
        // native SQLite driver loading run lazily on Dispatchers.IO inside RoomCaseRepository.
        val appContext = androidContext().applicationContext
        val lazyDatabase = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
            AndroidDatabaseFactory.create(appContext)
        }
        CaseDaoProvider { lazyDatabase.value.caseDao() }
    }
    single<TerminalPreferences> {
        AndroidTerminalPreferencesFactory.create(androidContext())
    }
    single<TerminalSoundEngine> {
        AndroidSoundPoolEngine(context = androidContext())
    } onClose { engine ->
        engine?.release()
    }
}
