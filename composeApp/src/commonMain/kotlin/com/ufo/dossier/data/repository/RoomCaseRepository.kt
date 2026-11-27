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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class RoomCaseRepository(
    private val caseDao: CaseDao,
    private val scenarioCatalog: ScenarioCatalog,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    },
    private val clockProvider: ClockProvider = SystemClockProvider,
) : CaseRepository {

    override fun observeAllCaseStates(): Flow<Map<String, CaseState>> =
        caseDao.observeAllCaseStates().map { entities ->
            entities.sortedByDescending { it.updatedAtMillis }.mapNotNull { entity ->
                val scenario = scenarioCatalog.findById(entity.caseId) ?: run {
                    TerminalLogger.w("Skipping persisted state for unknown case '${entity.caseId}'")
                    return@mapNotNull null
                }
                entity.caseId to entity.decodeOrFallback(scenario)
            }.toMap()
        }

    override fun observeCaseState(scenario: CaseScenario): Flow<CaseState> =
        caseDao.observeCaseState(scenario.id).map { entity ->
            entity?.decodeOrFallback(scenario) ?: scenario.initialState()
        }

    override suspend fun getOrInitializeCase(scenario: CaseScenario): CaseState {
        val existing = caseDao.getCaseState(scenario.id)
        if (existing != null) {
            val decoded = existing.decodeOrFallback(scenario)
            if (decoded.schemaVersion >= CaseState.CURRENT_SCHEMA_VERSION &&
                decoded.activeSceneId.isNotBlank()
            ) {
                return decoded
            }
            TerminalLogger.w(
                "Reinitializing case '${scenario.id}' after fallback decode " +
                    "(schemaVersion=${decoded.schemaVersion}, activeSceneId='${decoded.activeSceneId}')",
            )
        }
        val initial = scenario.initialState()
        saveCaseState(initial)
        return initial
    }

    override suspend fun saveCaseState(state: CaseState) {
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

    override suspend fun appendTurnLog(entry: TurnLogEntry) {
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
        caseDao.observeTurnHistory(caseId).map { rows ->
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

    override suspend fun resetCase(scenario: CaseScenario): CaseState {
        TerminalLogger.w("Resetting case '${scenario.id}' to initial state")
        caseDao.deleteTurnHistory(scenario.id)
        caseDao.deleteCaseState(scenario.id)
        val fresh = scenario.initialState()
        saveCaseState(fresh)
        return fresh
    }

    override suspend fun resetAllCases() {
        TerminalLogger.w("Purging persisted progress for all ${scenarioCatalog.all.size} cases")
        scenarioCatalog.all.forEach { scenario ->
            caseDao.deleteTurnHistory(scenario.id)
            caseDao.deleteCaseState(scenario.id)
        }
    }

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
