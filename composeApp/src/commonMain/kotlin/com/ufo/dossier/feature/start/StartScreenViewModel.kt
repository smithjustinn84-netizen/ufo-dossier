package com.ufo.dossier.feature.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.repository.CaseRepository
import com.ufo.dossier.domain.repository.ScenarioCatalog
import com.ufo.dossier.feature.archive.components.ArchiveCaseStatus
import com.ufo.dossier.feature.archive.components.archiveStatusOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class StartScreenViewModel(
    private val scenarioCatalog: ScenarioCatalog,
    caseRepository: CaseRepository,
    private val audioRouter: TerminalAudioRouter,
) : ViewModel() {

    val uiState: StateFlow<StartScreenUiState> = combine(
        caseRepository.observeAllCaseStates(),
        audioRouter.isMuted,
    ) { savedStates, isMuted ->
        buildState(savedStates = savedStates, isMuted = isMuted)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(
            savedStates = emptyMap(),
            isMuted = audioRouter.isMuted.value,
        ),
    )

    fun toggleSoundMuted() {
        audioRouter.toggleMuted()
    }

    fun onStartArchiveTap() {
        audioRouter.onDirectiveTap()
    }

    fun onResumeCaseTap() {
        audioRouter.onArtifactInspectTap()
    }

    fun onRadarPingTap() {
        audioRouter.onRadarPing()
    }

    private fun buildState(
        savedStates: Map<String, CaseState>,
        isMuted: Boolean,
    ): StartScreenUiState {
        val scenarios = scenarioCatalog.all
        val statuses = scenarios.map { archiveStatusOf(savedStates[it.id]) }
        val activeScenario = scenarios.firstOrNull { scenario ->
            archiveStatusOf(savedStates[scenario.id]) == ArchiveCaseStatus.IN_PROGRESS
        }
        return StartScreenUiState(
            totalCases = scenarios.size,
            declassifiedCount = statuses.count { it == ArchiveCaseStatus.DECLASSIFIED },
            activeCount = statuses.count { it == ArchiveCaseStatus.IN_PROGRESS },
            caseStatuses = statuses,
            resumeScenario = activeScenario,
            isSoundMuted = isMuted,
        )
    }
}
