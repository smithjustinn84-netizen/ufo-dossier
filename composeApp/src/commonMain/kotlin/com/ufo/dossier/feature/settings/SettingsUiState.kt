package com.ufo.dossier.feature.settings

import com.ufo.dossier.core.preferences.TerminalSettings
import com.ufo.dossier.feature.archive.components.ArchiveCaseStatus

data class SettingsUiState(
    val settings: TerminalSettings = TerminalSettings.Default,
    val totalCases: Int = 0,
    val declassifiedCount: Int = 0,
    val activeCount: Int = 0,
    val caseStatuses: List<ArchiveCaseStatus> = emptyList(),
) {
    val unopenedCount: Int
        get() = (totalCases - declassifiedCount - activeCount).coerceAtLeast(0)

    val hasAnySavedProgress: Boolean
        get() = declassifiedCount > 0 || activeCount > 0

    val allDeclassified: Boolean
        get() = totalCases > 0 && declassifiedCount == totalCases

    val isDefaultSettings: Boolean
        get() = settings.isDefault
}
