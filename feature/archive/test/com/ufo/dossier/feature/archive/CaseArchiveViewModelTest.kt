package com.ufo.dossier.feature.archive

import app.cash.turbine.test
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.testing.FakeSoundEngine
import com.ufo.dossier.core.testing.InMemoryCaseDao
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.archive.CaseArchiveViewModel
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
class CaseArchiveViewModelTest {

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
}
