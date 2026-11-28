package com.ufo.dossier.core.testing

import com.ufo.dossier.data.local.CaseDao
import com.ufo.dossier.data.local.CaseStateEntity
import com.ufo.dossier.data.local.CaseTruthEntity
import com.ufo.dossier.data.local.TurnHistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Host-test stand-in for Room's [CaseDao]. InMemoryCaseDaoContractTest holds it to the same
 * contract that the device CaseDaoTest checks against real SQLite: keep the three in step.
 */
class InMemoryCaseDao : CaseDao {
    private val states = MutableStateFlow<Map<String, CaseStateEntity>>(emptyMap())
    private val truths = mutableMapOf<String, CaseTruthEntity>()
    private val history = MutableStateFlow<List<TurnHistoryEntity>>(emptyList())
    private var nextLogId = 1L

    override fun observeAllCaseStates(): Flow<List<CaseStateEntity>> = states.map { it.values.toList() }

    override fun observeCaseState(caseId: String): Flow<CaseStateEntity?> = states.map { it[caseId] }

    override suspend fun getCaseState(caseId: String): CaseStateEntity? = states.value[caseId]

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
