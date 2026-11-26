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
)
