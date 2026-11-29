package com.ufo.dossier.di

import com.ufo.dossier.core.audio.DesktopAmbientAudioEngine
import com.ufo.dossier.core.audio.TerminalAmbientEngine
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.dsl.onClose

actual val ambientAudioModule: Module = module {
    single<TerminalAmbientEngine> { DesktopAmbientAudioEngine(mixer = get()) } onClose { it?.release() }
}
