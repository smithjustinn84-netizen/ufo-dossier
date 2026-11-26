package com.ufo.dossier.domain.repository

import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.TurnLogEntry
import kotlinx.coroutines.flow.Flow

interface CaseRepository {
    fun observeAllCaseStates(): Flow<Map<String, CaseState>>
    fun observeCaseState(scenario: CaseScenario): Flow<CaseState>
    suspend fun getOrInitializeCase(scenario: CaseScenario): CaseState
    suspend fun saveCaseState(state: CaseState)
    suspend fun appendTurnLog(entry: TurnLogEntry)
    fun observeTurnLogs(caseId: String): Flow<List<TurnLogEntry>>
    suspend fun resetCase(scenario: CaseScenario): CaseState
}
