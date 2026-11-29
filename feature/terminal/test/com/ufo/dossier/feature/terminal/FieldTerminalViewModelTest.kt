package com.ufo.dossier.feature.terminal

import app.cash.turbine.test
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.audio.TerminalHapticCue
import com.ufo.dossier.core.testing.FakeSoundEngine
import com.ufo.dossier.core.testing.InMemoryCaseDao
import com.ufo.dossier.core.testing.awaitMatching
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.terminal.FieldTerminalUiState
import com.ufo.dossier.feature.terminal.FieldTerminalViewModel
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
class FieldTerminalViewModelTest {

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
}
