package com.ufo.dossier.di

import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.time.ClockProvider
import com.ufo.dossier.core.time.SystemClockProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

internal val APPLICATION_SCOPE_QUALIFIER = named("ApplicationScope")
internal val IO_DISPATCHER_QUALIFIER = named("IoDispatcher")

val coreModule: Module = module {
    single<Json> {
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
    single<ClockProvider> { SystemClockProvider }
    single<CoroutineScope>(APPLICATION_SCOPE_QUALIFIER) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    } onClose { scope ->
        scope?.cancel()
    }
    single<TerminalAudioRouter> {
        TerminalAudioRouter(
            soundEngine = get(),
            preferences = get(),
            scope = get(APPLICATION_SCOPE_QUALIFIER),
        )
    }
}
