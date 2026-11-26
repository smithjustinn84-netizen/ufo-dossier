package com.ufo.dossier.feature.start

import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.feature.archive.components.ArchiveCaseStatus

data class StartScreenUiState(
    val totalCases: Int = 0,
    val declassifiedCount: Int = 0,
    val activeCount: Int = 0,
    val caseStatuses: List<ArchiveCaseStatus> = emptyList(),
    val resumeScenario: CaseScenario? = null,
    val isSoundMuted: Boolean = false,
) {
    val allDeclassified: Boolean
        get() = totalCases > 0 && declassifiedCount >= totalCases

    val hasAnyProgress: Boolean
        get() = activeCount > 0 || declassifiedCount > 0
}
