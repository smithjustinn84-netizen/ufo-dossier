package com.ufo.dossier.feature.terminal

import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.model.TurnLogEntry

data class FieldTerminalUiState(
    val scenario: CaseScenario,
    val caseState: CaseState = scenario.initialState(),
    val turnLogs: List<TurnLogEntry> = emptyList(),
    val scrollToTopEpoch: Int = 0,
    val isSoundMuted: Boolean = false,
    /** False only for the placeholder emitted before the saved case has been read. */
    val isLoaded: Boolean = false,
) {
    /**
     * The opening transmission shows until the player has read it. Opening a case auto-inspects
     * its first clue, so "fresh" means nothing collected or solved yet, not turn 0; that also
     * keeps saves from before the intro existed from being interrupted mid-case.
     */
    val showIntro: Boolean
        get() = isLoaded &&
            scenario.introduction.isNotEmpty() &&
            !caseState.introAcknowledged &&
            caseState.collectedWordIds.isEmpty() &&
            caseState.solvedPanelIds.isEmpty()
}
