package com.ufo.dossier.di

import com.ufo.dossier.core.audio.NoOpTerminalSoundEngine
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.audio.TerminalSoundEngine
import com.ufo.dossier.core.preferences.InMemoryTerminalPreferences
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.data.local.CaseDao
import com.ufo.dossier.data.local.CaseStateEntity
import com.ufo.dossier.data.local.CaseTruthEntity
import com.ufo.dossier.data.local.TurnHistoryEntity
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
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

internal class InMemoryCaseDao : CaseDao {
    private val states = MutableStateFlow<Map<String, CaseStateEntity>>(emptyMap())
    private val truths = mutableMapOf<String, CaseTruthEntity>()
    private val history = MutableStateFlow<List<TurnHistoryEntity>>(emptyList())
    private var nextLogId = 1L

    override fun observeAllCaseStates(): Flow<List<CaseStateEntity>> =
        states.map { it.values.toList() }

    override fun observeCaseState(caseId: String): Flow<CaseStateEntity?> =
        states.map { it[caseId] }

    override suspend fun getCaseState(caseId: String): CaseStateEntity? =
        states.value[caseId]

    override suspend fun upsertCaseState(entity: CaseStateEntity) {
        states.update { it + (entity.caseId to entity) }
    }

    override suspend fun getCaseTruth(caseId: String): CaseTruthEntity? = truths[caseId]

    override suspend fun insertCaseTruthIfAbsent(entity: CaseTruthEntity) {
        truths.putIfAbsent(entity.caseId, entity)
    }

    override suspend fun insertTurnHistory(entity: TurnHistoryEntity) {
        val assigned = if (entity.id == 0L) entity.copy(id = nextLogId++) else entity
        history.update { listOf(assigned) + it }
    }

    override fun observeTurnHistory(caseId: String): Flow<List<TurnHistoryEntity>> =
        history.map { rows -> rows.filter { it.caseId == caseId }.sortedByDescending { it.id } }

    override suspend fun deleteCaseState(caseId: String) {
        states.update { it - caseId }
    }

    override suspend fun deleteTurnHistory(caseId: String) {
        history.update { rows -> rows.filterNot { it.caseId == caseId } }
    }
}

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

        assertEquals(4, catalog.all.size)
        assertNotNull(reducer)
        assertNotNull(repository)
        assertNotNull(preferences)
        assertSame(audioRouter, koin.get<TerminalAudioRouter>())

        val startVm = koin.get<StartScreenViewModel>()
        val archiveVm = koin.get<CaseArchiveViewModel>()
        val settingsVm = koin.get<SettingsViewModel>()
        val terminalVm = koin.get<FieldTerminalViewModel> { parametersOf(CaseIds.HANGAR_18) }

        assertEquals(4, startVm.uiState.value.totalCases)
        assertEquals(4, archiveVm.uiState.value.scenarios.size)
        assertEquals(4, settingsVm.uiState.value.totalCases)
        assertEquals(CaseIds.HANGAR_18, terminalVm.uiState.value.scenario.id)

        koinApp.close()
    }
}
