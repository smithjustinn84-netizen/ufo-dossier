package com.ufo.dossier.feature.start

import app.cash.turbine.test
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.testing.FakeSoundEngine
import com.ufo.dossier.core.testing.InMemoryCaseDao
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.start.StartScreenViewModel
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
class StartScreenViewModelTest {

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
}
