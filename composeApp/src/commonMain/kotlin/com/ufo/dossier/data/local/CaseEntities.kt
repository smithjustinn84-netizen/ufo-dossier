package com.ufo.dossier.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "case_state")
data class CaseStateEntity(
    @PrimaryKey val caseId: String,
    val turnNumber: Int,
    val stateJson: String,
    val updatedAtMillis: Long,
)

@Entity(tableName = "case_truth")
data class CaseTruthEntity(
    @PrimaryKey val caseId: String,
    val truthJson: String,
    val createdAtMillis: Long,
)

@Entity(tableName = "turn_history")
data class TurnHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val caseId: String,
    val turnNumber: Int,
    val actionId: String,
    val summary: String,
    val timestampMillis: Long,
)
