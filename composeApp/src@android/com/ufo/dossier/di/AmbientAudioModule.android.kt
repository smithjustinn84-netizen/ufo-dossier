package com.ufo.dossier.di

import com.ufo.dossier.core.audio.Media3AmbientAudioEngine
import com.ufo.dossier.core.audio.TerminalAmbientEngine
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

actual val ambientAudioModule: Module = module {
    single<TerminalAmbientEngine> {
        Media3AmbientAudioEngine(context = androidContext())
    } onClose { engine ->
        engine?.release()
    }
}
