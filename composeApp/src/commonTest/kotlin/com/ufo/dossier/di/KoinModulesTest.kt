package com.ufo.dossier.di

import com.ufo.dossier.core.audio.NoOpTerminalSoundEngine
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.audio.TerminalSoundEngine
import com.ufo.dossier.core.preferences.InMemoryTerminalPreferences
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.core.testing.InMemoryCaseDao
import com.ufo.dossier.data.local.CaseDao
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.repository.CaseRepository
import com.ufo.dossier.domain.repository.ScenarioCatalog
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.feature.archive.CaseArchiveViewModel
import com.ufo.dossier.feature.settings.SettingsViewModel
import com.ufo.dossier.feature.start.StartScreenViewModel
import com.ufo.dossier.feature.terminal.FieldTerminalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class KoinModulesTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun koinGraphResolvesAllSharedLayersAndScreenViewModels() = runTest(testDispatcher) {
        val testOverrides = module {
            single<TerminalSoundEngine> { NoOpTerminalSoundEngine }
            single<TerminalPreferences> { InMemoryTerminalPreferences() }
            single<CaseDao> { InMemoryCaseDao() }
        }

        val koinApp = koinApplication {
            allowOverride(true)
            modules(sharedModules + testOverrides)
        }
        val koin = koinApp.koin

        val catalog = koin.get<ScenarioCatalog>()
        val reducer = koin.get<CaseReducer>()
        val repository = koin.get<CaseRepository>()
        val preferences = koin.get<TerminalPreferences>()
        val audioRouter = koin.get<TerminalAudioRouter>()

        assertEquals(5, catalog.all.size)
        assertNotNull(reducer)
        assertNotNull(repository)
        assertNotNull(preferences)
        assertSame(audioRouter, koin.get<TerminalAudioRouter>())

        val startVm = koin.get<StartScreenViewModel>()
        val archiveVm = koin.get<CaseArchiveViewModel>()
        val settingsVm = koin.get<SettingsViewModel>()
        val terminalVm = koin.get<FieldTerminalViewModel> { parametersOf(CaseIds.HANGAR_18) }

        assertEquals(5, startVm.uiState.value.totalCases)
        assertEquals(5, archiveVm.uiState.value.scenarios.size)
        assertEquals(5, settingsVm.uiState.value.totalCases)
        assertEquals(CaseIds.HANGAR_18, terminalVm.uiState.value.scenario.id)

        koinApp.close()
    }
}
