package com.ufo.dossier.feature

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.audio.TerminalHapticCue
import com.ufo.dossier.core.audio.TerminalSoundEngine
import com.ufo.dossier.core.preferences.InMemoryTerminalPreferences
import com.ufo.dossier.core.preferences.TerminalSettings
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.di.InMemoryCaseDao
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.archive.CaseArchiveViewModel
import com.ufo.dossier.feature.settings.SettingsViewModel
import com.ufo.dossier.feature.start.StartScreenViewModel
import com.ufo.dossier.feature.terminal.FieldTerminalUiState
import com.ufo.dossier.feature.terminal.FieldTerminalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class FakeSoundEngine : TerminalSoundEngine {
    private var muted = false
    override fun playDirectiveTap() = Unit
    override fun playTokenTick() = Unit
    override fun playRedactionReveal() = Unit
    override fun playArtifactInspect() = Unit
    override fun playCredibilityDrop() = Unit
    override fun playAnomalyAlert() = Unit
    override fun playGeigerBurst() = Unit
    override fun playCaseClosed() = Unit
    override fun setMuted(muted: Boolean) {
        this.muted = muted
    }

    override fun isMuted(): Boolean = muted
}

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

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
    fun archiveAndTerminalViewModelsShareMuteAndPersistedCaseProgress() = runTest(dispatcher) {
        val catalog = CuratedScenarioCatalog()
        val dao = InMemoryCaseDao()
        val repository = RoomCaseRepository(
            caseDao = dao,
            scenarioCatalog = catalog,
            clockProvider = { 1_700_000_000_000L },
        )
        val audioRouter = TerminalAudioRouter(FakeSoundEngine())
        val reducer = CaseReducer()

        val startVm = StartScreenViewModel(
            scenarioCatalog = catalog,
            caseRepository = repository,
            audioRouter = audioRouter,
        )
        val archiveVm = CaseArchiveViewModel(
            scenarioCatalog = catalog,
            caseRepository = repository,
            audioRouter = audioRouter,
        )
        val terminalVm = FieldTerminalViewModel(
            caseId = CaseIds.HANGAR_18,
            scenarioCatalog = catalog,
            caseRepository = repository,
            caseReducer = reducer,
            audioRouter = audioRouter,
            clockProvider = { 1_700_000_000_500L },
        )

        val startSub = backgroundScope.launch { startVm.uiState.collect() }
        val archiveSub = backgroundScope.launch { archiveVm.uiState.collect() }
        val terminalSub = backgroundScope.launch { terminalVm.uiState.collect() }

        advanceUntilIdle()

        assertFalse(startVm.uiState.value.isSoundMuted)
        assertFalse(archiveVm.uiState.value.isSoundMuted)
        assertFalse(terminalVm.uiState.value.isSoundMuted)
        assertEquals(null, startVm.uiState.value.resumeScenario)
        assertEquals(0, startVm.uiState.value.activeCount)

        startVm.toggleSoundMuted()
        assertTrue(startVm.uiState.value.isSoundMuted)
        assertTrue(archiveVm.uiState.value.isSoundMuted)
        assertTrue(terminalVm.uiState.value.isSoundMuted)

        terminalVm.onEvent(
            CaseEvent.WordsExtracted(
                hotspotId = "hs_h18_morales_speech",
                wordIds = listOf("w_h18_morales", "w_h18_0211z"),
            ),
        )
        advanceUntilIdle()

        val updatedCase = terminalVm.uiState.value.caseState
        assertEquals(listOf("w_h18_morales", "w_h18_0211z"), updatedCase.collectedWordIds)
        assertEquals(1, terminalVm.uiState.value.turnLogs.size)
        assertEquals(1, archiveVm.uiState.value.savedStates[CaseIds.HANGAR_18]?.turnNumber)
        assertEquals(1, startVm.uiState.value.activeCount)
        assertEquals(CaseIds.HANGAR_18, startVm.uiState.value.resumeScenario?.id)

        startSub.cancel()
        archiveSub.cancel()
        terminalSub.cancel()
    }

    @Test
    fun startScreenViewModelEmitsReactiveMuteAndResumeTransitions() = runTest(dispatcher) {
        val catalog = CuratedScenarioCatalog()
        val dao = InMemoryCaseDao()
        val repository = RoomCaseRepository(
            caseDao = dao,
            scenarioCatalog = catalog,
            clockProvider = { 1_700_000_000_000L },
        )
        val audioRouter = TerminalAudioRouter(FakeSoundEngine())
        val reducer = CaseReducer()
        val startVm = StartScreenViewModel(
            scenarioCatalog = catalog,
            caseRepository = repository,
            audioRouter = audioRouter,
        )

        startVm.uiState.test {
            val initial = awaitItem()
            assertEquals(catalog.all.size, initial.totalCases)
            assertEquals(0, initial.activeCount)
            assertEquals(null, initial.resumeScenario)
            assertFalse(initial.isSoundMuted)

            startVm.toggleSoundMuted()
            val muted = awaitItem()
            assertTrue(muted.isSoundMuted)

            val scenario = catalog.byId(CaseIds.HANGAR_18)
            val progressed = reducer.reduce(
                scenario = scenario,
                current = scenario.initialState(),
                event = CaseEvent.WordsExtracted(
                    hotspotId = "hs_h18_morales_speech",
                    wordIds = listOf("w_h18_morales"),
                ),
            ).newState
            repository.saveCaseState(progressed)

            val active = awaitItem()
            assertEquals(1, active.activeCount)
            assertEquals(CaseIds.HANGAR_18, active.resumeScenario?.id)
            assertTrue(active.hasAnyProgress)
            assertTrue(active.isSoundMuted)

            startVm.toggleSoundMuted()
            val unmuted = awaitItem()
            assertFalse(unmuted.isSoundMuted)
            assertEquals(CaseIds.HANGAR_18, unmuted.resumeScenario?.id)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun caseArchiveViewModelEmitsReactiveProgressAcrossMultipleCases() = runTest(dispatcher) {
        val catalog = CuratedScenarioCatalog()
        val dao = InMemoryCaseDao()
        val repository = RoomCaseRepository(
            caseDao = dao,
            scenarioCatalog = catalog,
            clockProvider = { 1_700_000_000_000L },
        )
        val audioRouter = TerminalAudioRouter(FakeSoundEngine())
        val reducer = CaseReducer()
        val archiveVm = CaseArchiveViewModel(
            scenarioCatalog = catalog,
            caseRepository = repository,
            audioRouter = audioRouter,
        )

        archiveVm.uiState.test {
            val initial = awaitItem()
            assertEquals(catalog.all.size, initial.scenarios.size)
            assertTrue(initial.savedStates.isEmpty())
            assertFalse(initial.isSoundMuted)

            archiveVm.toggleSoundMuted()
            val muted = awaitItem()
            assertTrue(muted.isSoundMuted)

            val hangar = catalog.byId(CaseIds.HANGAR_18)
            val hangarUpdated = reducer.reduce(
                scenario = hangar,
                current = hangar.initialState(),
                event = CaseEvent.WordsExtracted(
                    hotspotId = "hs_h18_morales_speech",
                    wordIds = listOf("w_h18_morales"),
                ),
            ).newState
            repository.saveCaseState(hangarUpdated)

            val afterHangar = awaitItem()
            assertEquals(1, afterHangar.savedStates[CaseIds.HANGAR_18]?.turnNumber)
            assertEquals(null, afterHangar.savedStates[CaseIds.RENDLESHAM_CORRIDOR])

            val rendlesham = catalog.byId(CaseIds.RENDLESHAM_CORRIDOR)
            val rendleshamScanned = reducer.reduce(
                scenario = rendlesham,
                current = rendlesham.initialState(),
                event = CaseEvent.HotspotScanCompleted("hs_rc_geiger_scan"),
            ).newState
            repository.saveCaseState(rendleshamScanned)

            val afterRendlesham = awaitItem()
            assertEquals(1, afterRendlesham.savedStates[CaseIds.HANGAR_18]?.turnNumber)
            assertEquals(1, afterRendlesham.savedStates[CaseIds.RENDLESHAM_CORRIDOR]?.turnNumber)
            assertTrue(
                "hs_rc_geiger_scan" in afterRendlesham.savedStates[CaseIds.RENDLESHAM_CORRIDOR]!!.scannedHotspotIds,
            )

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun fieldTerminalViewModelEmitsReactiveSceneScanResetAndHapticFlows() = runTest(dispatcher) {
        val catalog = CuratedScenarioCatalog()
        val dao = InMemoryCaseDao()
        val repository = RoomCaseRepository(
            caseDao = dao,
            scenarioCatalog = catalog,
            clockProvider = { 1_700_000_000_000L },
        )
        val audioRouter = TerminalAudioRouter(FakeSoundEngine())
        val reducer = CaseReducer()
        val rendlesham = catalog.byId(CaseIds.RENDLESHAM_CORRIDOR)
        val secondSceneId = rendlesham.scenes[1].id

        val terminalVm = FieldTerminalViewModel(
            caseId = CaseIds.RENDLESHAM_CORRIDOR,
            scenarioCatalog = catalog,
            caseRepository = repository,
            caseReducer = reducer,
            audioRouter = audioRouter,
            clockProvider = { 1_700_000_000_500L },
        )

        terminalVm.uiState.test {
            val initial = awaitItem()
            assertEquals(CaseIds.RENDLESHAM_CORRIDOR, initial.scenario.id)
            assertEquals(rendlesham.scenes.first().id, initial.caseState.activeSceneId)
            assertFalse(initial.isSoundMuted)
            assertEquals(0, initial.scrollToTopEpoch)

            terminalVm.toggleSoundMuted()
            val muted = awaitItem()
            assertTrue(muted.isSoundMuted)

            terminalVm.onEvent(CaseEvent.SceneSelected(secondSceneId))
            val switchedScene = awaitItem()
            assertEquals(secondSceneId, switchedScene.caseState.activeSceneId)

            terminalVm.onEvent(CaseEvent.HotspotScanCompleted("hs_rc_geiger_scan"))
            val afterScan = awaitMatching {
                "hs_rc_geiger_scan" in it.caseState.scannedHotspotIds && it.turnLogs.size == 1
            }
            assertEquals(1, afterScan.caseState.turnNumber)
            assertEquals(1, afterScan.turnLogs.size)

            terminalVm.resetActiveCase()
            val afterReset = awaitMatching {
                it.scrollToTopEpoch == 1 &&
                    it.caseState.scannedHotspotIds.isEmpty() &&
                    it.turnLogs.isEmpty()
            }
            assertEquals(rendlesham.scenes.first().id, afterReset.caseState.activeSceneId)
            assertEquals(0, afterReset.caseState.turnNumber)

            cancelAndIgnoreRemainingEvents()
        }

        val hangarVm = FieldTerminalViewModel(
            caseId = CaseIds.HANGAR_18,
            scenarioCatalog = catalog,
            caseRepository = repository,
            caseReducer = reducer,
            audioRouter = audioRouter,
            clockProvider = { 1_700_000_001_000L },
        )
        hangarVm.hapticCues.test {
            hangarVm.onEvent(
                CaseEvent.WordsExtracted(
                    hotspotId = "hs_h18_morales_speech",
                    wordIds = listOf("w_h18_morales"),
                ),
            )
            assertEquals(TerminalHapticCue.SPECIMEN_INSPECT, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun terminalShowsIntroOnFreshCaseUntilAcknowledgedAndAgainAfterReset() = runTest(dispatcher) {
        val catalog = CuratedScenarioCatalog()
        val repository = RoomCaseRepository(
            caseDao = InMemoryCaseDao(),
            scenarioCatalog = catalog,
            clockProvider = { 1_700_000_000_000L },
        )
        val terminalVm = FieldTerminalViewModel(
            caseId = CaseIds.HIGH_PLAINS_MESA,
            scenarioCatalog = catalog,
            caseRepository = repository,
            caseReducer = CaseReducer(),
            audioRouter = TerminalAudioRouter(FakeSoundEngine()),
            clockProvider = { 1_700_000_000_500L },
        )

        // The placeholder emitted before the save is read must never flash the intro.
        assertFalse(FieldTerminalUiState(scenario = catalog.byId(CaseIds.HIGH_PLAINS_MESA)).showIntro)

        terminalVm.uiState.test {
            awaitMatching { it.isLoaded && it.showIntro }

            // Opening a case auto-inspects its first clue; that alone must not hide the intro.
            val firstHotspot = catalog.byId(CaseIds.HIGH_PLAINS_MESA).allHotspots.first().id
            terminalVm.onEvent(CaseEvent.HotspotInspected(firstHotspot))
            val inspected = awaitMatching { firstHotspot in it.caseState.inspectedHotspotIds }
            assertTrue(inspected.showIntro)

            terminalVm.acknowledgeIntro()
            val acknowledged = awaitMatching { it.caseState.introAcknowledged }
            assertFalse(acknowledged.showIntro)

            terminalVm.resetActiveCase()
            awaitMatching { it.scrollToTopEpoch == 1 && it.showIntro }

            cancelAndIgnoreRemainingEvents()
        }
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

    private suspend fun <T> ReceiveTurbine<T>.awaitMatching(maxSteps: Int = 8, predicate: (T) -> Boolean): T {
        repeat(maxSteps) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
        error("Expected flow emission matching predicate within $maxSteps items")
    }
}
