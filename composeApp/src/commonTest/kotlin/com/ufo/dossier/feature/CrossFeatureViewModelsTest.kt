package com.ufo.dossier.feature

import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.testing.FakeSoundEngine
import com.ufo.dossier.core.testing.InMemoryCaseDao
import com.ufo.dossier.data.repository.RoomCaseRepository
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.scenario.CaseIds
import com.ufo.dossier.domain.scenario.CuratedScenarioCatalog
import com.ufo.dossier.feature.archive.CaseArchiveViewModel
import com.ufo.dossier.feature.start.StartScreenViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
class CrossFeatureViewModelsTest {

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
}
