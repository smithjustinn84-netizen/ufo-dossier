package com.ufo.dossier.domain.engine

import com.ufo.dossier.domain.model.CaseState

sealed interface CaseEvent {
    /** Switch active Freeze-Frame scene tableau. */
    data class SceneSelected(
        val sceneId: String,
    ) : CaseEvent

    /** Tap a reticle pin on a Freeze-Frame scene to read its note, pocket, speech bubble, or scan prompt. */
    data class HotspotInspected(
        val hotspotId: String,
    ) : CaseEvent

    /** Complete an integrated Lab forensic scan on a scene hotspot, unlocking its hidden text & words. */
    data class HotspotScanCompleted(
        val hotspotId: String,
    ) : CaseEvent

    /** Extract one or more highlighted words from an inspected/scanned hotspot into the Word Bank. */
    data class WordsExtracted(
        val hotspotId: String,
        val wordIds: List<String>,
    ) : CaseEvent

    /** Place or clear a Word Bank token inside a fill-in-the-blank deduction slot. */
    data class BlankWordAssigned(
        val panelId: String,
        val slotId: String,
        val wordId: String?,
    ) : CaseEvent

    /** Submit a completely filled deduction panel for "Two or Fewer" verification feedback. */
    data class PanelSubmitted(
        val panelId: String,
    ) : CaseEvent
}

data class ReductionResult(
    val newState: CaseState,
    val logSummary: String,
    val actionId: String,
    val recordInLog: Boolean = true,
    val stateMutated: Boolean = true,
)
