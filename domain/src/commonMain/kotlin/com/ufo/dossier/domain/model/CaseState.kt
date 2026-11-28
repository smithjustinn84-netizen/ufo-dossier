package com.ufo.dossier.domain.model

import kotlinx.serialization.Serializable

/**
 * Pure serializable v4.0 state for Freeze-Frame Exploration, Word Bank Extraction,
 * and Fill-in-the-Blank Deduction with "Two or Fewer" verification feedback.
 */
@Serializable
data class CaseState(
    val schemaVersion: Int = 0, // Default 0 ensures legacy saves missing schemaVersion reset cleanly
    val caseId: String = DEFAULT_CASE_ID,
    val turnNumber: Int = 0,

    // Freeze-Frame Exploration
    val activeSceneId: String = "",
    val inspectedHotspotIds: Set<String> = emptySet(),
    val scannedHotspotIds: Set<String> = emptySet(),

    // Extracted Word Bank
    val collectedWordIds: List<String> = emptyList(),

    // Fill-in-the-Blank Deduction Panels
    val placedWords: Map<String, String> = emptyMap(), // slotId -> wordId
    val panelFeedback: Map<String, PanelFeedbackStatus> = emptyMap(), // panelId -> status
    val solvedPanelIds: Set<String> = emptySet(),
    // Blanks confirmed correct by a partial lock: they keep their word and can no longer be edited.
    val lockedSlotIds: Set<String> = emptySet(),
    val totalSubmissions: Int = 0,

    // Set once the player has read the case introduction; a reset brings it back.
    val introAcknowledged: Boolean = false,

    // Status & Completion
    val lastDispatchNote: String = "",
    val caseClosed: Boolean = false,
    val finalRank: CaseRank? = null,
    val finalScore: Int? = null, // 0..3 solved panels
    val verdictSummary: String? = null,
) {
    fun isPanelSolved(panelId: String): Boolean = panelId in solvedPanelIds

    fun isSlotLocked(slotId: String): Boolean = slotId in lockedSlotIds

    fun feedbackFor(panelId: String): PanelFeedbackStatus = if (isPanelSolved(panelId)) {
        PanelFeedbackStatus.SOLVED
    } else {
        panelFeedback[panelId] ?: PanelFeedbackStatus.UNCHECKED
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 4
        const val DEFAULT_CASE_ID = "incident_1994_hangar_18"
    }
}

data class TurnLogEntry(
    val id: Long = 0L,
    val caseId: String,
    val turnNumber: Int,
    val actionId: String,
    val summary: String,
    val timestampMillis: Long,
)
