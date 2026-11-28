package com.ufo.dossier.feature.settings

import app.cash.turbine.test
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.preferences.InMemoryTerminalPreferences
import com.ufo.dossier.core.preferences.TerminalSettings
import com.ufo.dossier.core.testing.FakeSoundEngine
import com.ufo.dossier.core.testing.InMemoryCaseDao
import com.ufo.dossier.core.testing.awaitMatching
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun settingsViewModelUpdatesPreferencesRestoresDefaultsAndPurgesArchive() = runTest(dispatcher) {
        val catalog = CuratedScenarioCatalog()
        val dao = InMemoryCaseDao()
        val repository = RoomCaseRepository(
            caseDao = dao,
            scenarioCatalog = catalog,
            clockProvider = { 1_700_000_000_000L },
        )
        val preferences = InMemoryTerminalPreferences()
        val audioRouter = TerminalAudioRouter(
            soundEngine = FakeSoundEngine(),
            preferences = preferences,
            scope = backgroundScope,
        )
        val reducer = CaseReducer()

        val settingsVm = SettingsViewModel(
            scenarioCatalog = catalog,
            caseRepository = repository,
            preferences = preferences,
            audioRouter = audioRouter,
        )

        val hangar = catalog.byId(CaseIds.HANGAR_18)
        val progressed = reducer.reduce(
            scenario = hangar,
            current = hangar.initialState(),
            event = CaseEvent.WordsExtracted(
                hotspotId = "hs_h18_morales_speech",
                wordIds = listOf("w_h18_morales"),
            ),
        ).newState
        repository.saveCaseState(progressed)

        settingsVm.uiState.test {
            val initial = awaitMatching { it.activeCount == 1 }
            assertEquals(catalog.all.size, initial.totalCases)
            assertEquals(1, initial.activeCount)
            assertEquals(0, initial.declassifiedCount)
            assertTrue(initial.hasAnySavedProgress)
            assertTrue(initial.isDefaultSettings)

            settingsVm.setSoundMuted(true)
            settingsVm.setMusicMuted(true)
            settingsVm.setHapticsEnabled(false)
            settingsVm.setCrtEffectsEnabled(false)
            settingsVm.setShowClueOutlinesByDefault(false)

            val customized = awaitMatching {
                it.settings == TerminalSettings(
                    isSoundMuted = true,
                    isHapticsEnabled = false,
                    isCrtEffectsEnabled = false,
                    isMusicMuted = true,
                    showClueOutlinesByDefault = false,
                )
            }
            assertFalse(customized.isDefaultSettings)

            // Purging archive clears case progress without resetting user settings
            settingsVm.resetAllCaseProgress()
            val afterPurge = awaitMatching { !it.hasAnySavedProgress }
            assertEquals(0, afterPurge.activeCount)
            assertEquals(0, afterPurge.declassifiedCount)
            assertFalse(afterPurge.isDefaultSettings)

            // Restoring defaults resets all settings back to factory values
            settingsVm.resetSettingsToDefaults()
            val afterRestore = awaitMatching { it.isDefaultSettings }
            assertEquals(TerminalSettings.Default, afterRestore.settings)
            assertFalse(audioRouter.isMuted.value)
            assertFalse(audioRouter.isMusicMuted.value)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
