package com.ufo.dossier.di

import com.ufo.dossier.core.audio.DesktopAudioMixer
import com.ufo.dossier.core.audio.DesktopSoundEngine
import com.ufo.dossier.core.audio.TerminalSoundEngine
import com.ufo.dossier.core.preferences.DesktopTerminalPreferencesFactory
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.data.local.DesktopDatabaseFactory
import com.ufo.dossier.data.local.DossierDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

actual val platformModule: Module = module {
    single<CoroutineDispatcher>(IO_DISPATCHER_QUALIFIER) { Dispatchers.IO }
    single<DossierDatabase> { DesktopDatabaseFactory.create() } onClose { it?.close() }
    single<CaseDaoProvider> {
        // Resolved lazily so the native SQLite driver loads on Dispatchers.IO inside RoomCaseRepository.
        val lazyDatabase = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { get<DossierDatabase>() }
        CaseDaoProvider { lazyDatabase.value.caseDao() }
    }
    single<TerminalPreferences> { DesktopTerminalPreferencesFactory.create() }
    // One output line shared by SFX and the score (see ambientAudioModule).
    single { DesktopAudioMixer() } onClose { it?.release() }
    single<TerminalSoundEngine> { DesktopSoundEngine(mixer = get()) } onClose { it?.release() }
}
