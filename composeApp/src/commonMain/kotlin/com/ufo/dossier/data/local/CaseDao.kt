package com.ufo.dossier.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM case_state")
    fun observeAllCaseStates(): Flow<List<CaseStateEntity>>

    @Query("SELECT * FROM case_state WHERE caseId = :caseId LIMIT 1")
    fun observeCaseState(caseId: String): Flow<CaseStateEntity?>

    @Query("SELECT * FROM case_state WHERE caseId = :caseId LIMIT 1")
    suspend fun getCaseState(caseId: String): CaseStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCaseState(entity: CaseStateEntity)

    @Query("SELECT * FROM case_truth WHERE caseId = :caseId LIMIT 1")
    suspend fun getCaseTruth(caseId: String): CaseTruthEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCaseTruthIfAbsent(entity: CaseTruthEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTurnHistory(entity: TurnHistoryEntity)

    @Query("SELECT * FROM turn_history WHERE caseId = :caseId ORDER BY id DESC")
    fun observeTurnHistory(caseId: String): Flow<List<TurnHistoryEntity>>

    @Query("DELETE FROM case_state WHERE caseId = :caseId")
    suspend fun deleteCaseState(caseId: String)

    @Query("DELETE FROM turn_history WHERE caseId = :caseId")
    suspend fun deleteTurnHistory(caseId: String)
}
