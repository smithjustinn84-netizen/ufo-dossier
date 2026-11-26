package com.ufo.dossier.di

import com.ufo.dossier.core.audio.AndroidSoundPoolEngine
import com.ufo.dossier.core.audio.TerminalSoundEngine
import com.ufo.dossier.core.preferences.AndroidTerminalPreferencesFactory
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.data.local.AndroidDatabaseFactory
import com.ufo.dossier.data.local.DossierDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

actual val platformModule: Module = module {
    single<DossierDatabase> {
        AndroidDatabaseFactory.create(androidContext())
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
