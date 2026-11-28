package com.ufo.dossier.feature.archive

import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState

data class CaseArchiveUiState(
    val scenarios: List<CaseScenario> = emptyList(),
    val savedStates: Map<String, CaseState> = emptyMap(),
    /** Case ids, most recently played first. */
    val recentCaseIds: List<String> = emptyList(),
    val isSoundMuted: Boolean = false,
) {
    val sealedCount: Int
        get() = scenarios.count { savedStates[it.id]?.caseClosed == true }
}
