package com.ufo.dossier.feature.start

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.repository.CaseRepository
import com.ufo.dossier.domain.repository.ScenarioCatalog
import com.ufo.dossier.feature.archive.components.ArchiveCaseStatus
import com.ufo.dossier.feature.archive.components.archiveStatusOf
import com.ufo.dossier.feature.archive.components.mostRecentInProgress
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
        buildState(savedStates = savedStates, recentCaseIds = savedStates.keys.toList(), isMuted = isMuted)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(
            savedStates = emptyMap(),
            recentCaseIds = emptyList(),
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
        recentCaseIds: List<String>,
        isMuted: Boolean,
    ): StartScreenUiState {
        val scenarios = scenarioCatalog.all
        val statuses = scenarios.map { archiveStatusOf(savedStates[it.id]) }
        // Same pick as the archive's highlighted card: the in-progress case played most recently.
        val activeScenario = mostRecentInProgress(scenarios, savedStates, recentCaseIds)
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
