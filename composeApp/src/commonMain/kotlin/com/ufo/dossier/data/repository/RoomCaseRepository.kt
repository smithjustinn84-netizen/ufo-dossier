package com.ufo.dossier.data.repository

import com.ufo.dossier.core.logging.TerminalLogger
import com.ufo.dossier.core.time.ClockProvider
import com.ufo.dossier.core.time.SystemClockProvider
import com.ufo.dossier.data.local.CaseDao
import com.ufo.dossier.data.local.CaseStateEntity
import com.ufo.dossier.data.local.TurnHistoryEntity
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.TurnLogEntry
import com.ufo.dossier.domain.repository.CaseRepository
import com.ufo.dossier.domain.repository.ScenarioCatalog
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class RoomCaseRepository(
    private val caseDaoProvider: () -> CaseDao,
    private val scenarioCatalog: ScenarioCatalog,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    },
    private val clockProvider: ClockProvider = SystemClockProvider,
    private val workDispatcher: CoroutineDispatcher? = null,
) : CaseRepository {

    constructor(
        caseDao: CaseDao,
        scenarioCatalog: ScenarioCatalog,
        json: Json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        },
        clockProvider: ClockProvider = SystemClockProvider,
        workDispatcher: CoroutineDispatcher? = null,
    ) : this(
        caseDaoProvider = { caseDao },
        scenarioCatalog = scenarioCatalog,
        json = json,
        clockProvider = clockProvider,
        workDispatcher = workDispatcher,
    )

    // Lazily resolved on [workDispatcher] so database path lookup and native SQLite driver loading
    // never execute synchronously on the main thread when ViewModels are instantiated.
    private val caseDao: CaseDao by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        caseDaoProvider()
    }

    override fun observeAllCaseStates(): Flow<Map<String, CaseState>> =
        flow { emitAll(caseDao.observeAllCaseStates()) }
            .map { entities ->
                entities.sortedByDescending { it.updatedAtMillis }.mapNotNull { entity ->
                    val scenario = scenarioCatalog.findById(entity.caseId) ?: run {
                        TerminalLogger.w("Skipping persisted state for unknown case '${entity.caseId}'")
                        return@mapNotNull null
                    }
                    entity.caseId to entity.decodeOrFallback(scenario)
                }.toMap()
            }
            .applyWorkDispatcher()

    override fun observeCaseState(scenario: CaseScenario): Flow<CaseState> =
        flow { emitAll(caseDao.observeCaseState(scenario.id)) }
            .map { entity ->
                entity?.decodeOrFallback(scenario) ?: scenario.initialState()
            }
            .applyWorkDispatcher()

    override suspend fun getOrInitializeCase(scenario: CaseScenario): CaseState = runOffMain {
        val existing = caseDao.getCaseState(scenario.id)
        if (existing != null) {
            val decoded = existing.decodeOrFallback(scenario)
            if (decoded.schemaVersion >= CaseState.CURRENT_SCHEMA_VERSION &&
                decoded.activeSceneId.isNotBlank()
            ) {
                return@runOffMain decoded
            }
            TerminalLogger.w(
                "Reinitializing case '${scenario.id}' after fallback decode " +
                    "(schemaVersion=${decoded.schemaVersion}, activeSceneId='${decoded.activeSceneId}')",
            )
        }
        val initial = scenario.initialState()
        saveCaseStateInternal(initial)
        initial
    }

    override suspend fun saveCaseState(state: CaseState) = runOffMain {
        saveCaseStateInternal(state)
    }

    override suspend fun appendTurnLog(entry: TurnLogEntry) = runOffMain {
        caseDao.insertTurnHistory(
            TurnHistoryEntity(
                id = entry.id,
                caseId = entry.caseId,
                turnNumber = entry.turnNumber,
                actionId = entry.actionId,
                summary = entry.summary,
                timestampMillis = entry.timestampMillis,
            ),
        )
    }

    override fun observeTurnLogs(caseId: String): Flow<List<TurnLogEntry>> =
        flow { emitAll(caseDao.observeTurnHistory(caseId)) }
            .map { rows ->
                rows.map { row ->
                    TurnLogEntry(
                        id = row.id,
                        caseId = row.caseId,
                        turnNumber = row.turnNumber,
                        actionId = row.actionId,
                        summary = row.summary,
                        timestampMillis = row.timestampMillis,
                    )
                }
            }
            .applyWorkDispatcher()

    override suspend fun resetCase(scenario: CaseScenario): CaseState = runOffMain {
        TerminalLogger.w("Resetting case '${scenario.id}' to initial state")
        caseDao.deleteTurnHistory(scenario.id)
        caseDao.deleteCaseState(scenario.id)
        val fresh = scenario.initialState()
        saveCaseStateInternal(fresh)
        fresh
    }

    override suspend fun resetAllCases() = runOffMain {
        TerminalLogger.w("Purging persisted progress for all ${scenarioCatalog.all.size} cases")
        scenarioCatalog.all.forEach { scenario ->
            caseDao.deleteTurnHistory(scenario.id)
            caseDao.deleteCaseState(scenario.id)
        }
    }

    private suspend fun saveCaseStateInternal(state: CaseState) {
        val encoded = json.encodeToString(CaseState.serializer(), state)
        caseDao.upsertCaseState(
            CaseStateEntity(
                caseId = state.caseId,
                turnNumber = state.turnNumber,
                stateJson = encoded,
                updatedAtMillis = clockProvider.nowMillis(),
            ),
        )
    }

    private suspend fun <T> runOffMain(block: suspend () -> T): T =
        if (workDispatcher != null) withContext(workDispatcher) { block() } else block()

    private fun <T> Flow<T>.applyWorkDispatcher(): Flow<T> =
        if (workDispatcher != null) flowOn(workDispatcher) else this

    private fun CaseStateEntity.decodeOrFallback(scenario: CaseScenario): CaseState =
        runCatching {
            val decoded = json.decodeFromString(CaseState.serializer(), stateJson)
            if (decoded.schemaVersion < CaseState.CURRENT_SCHEMA_VERSION ||
                decoded.activeSceneId.isBlank()
            ) {
                TerminalLogger.w(
                    "Persisted case '${scenario.id}' incompatible " +
                        "(schemaVersion=${decoded.schemaVersion}, activeSceneId='${decoded.activeSceneId}'); " +
                        "falling back to initial state",
                )
                scenario.initialState()
            } else {
                decoded
            }
        }.getOrElse { error ->
            TerminalLogger.e(
                "Failed to decode persisted case '${scenario.id}'; falling back to initial state",
                error,
            )
            scenario.initialState()
        }
}
