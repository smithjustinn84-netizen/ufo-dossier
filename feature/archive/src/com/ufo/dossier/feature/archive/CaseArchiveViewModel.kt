package com.ufo.dossier.feature.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.domain.repository.CaseRepository
import com.ufo.dossier.domain.repository.ScenarioCatalog
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class CaseArchiveViewModel(
    private val scenarioCatalog: ScenarioCatalog,
    caseRepository: CaseRepository,
    private val audioRouter: TerminalAudioRouter,
) : ViewModel() {

    val uiState: StateFlow<CaseArchiveUiState> = combine(
        caseRepository.observeAllCaseStates(),
        audioRouter.isMuted,
    ) { savedStates, isMuted ->
        CaseArchiveUiState(
            scenarios = scenarioCatalog.all,
            savedStates = savedStates,
            recentCaseIds = savedStates.keys.toList(),
            isSoundMuted = isMuted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CaseArchiveUiState(
            scenarios = scenarioCatalog.all,
            isSoundMuted = audioRouter.isMuted.value,
        ),
    )

    fun toggleSoundMuted() {
        audioRouter.toggleMuted()
    }

    fun onCaseOpened() {
        audioRouter.onArtifactInspectTap()
    }

    fun onSettingsOpened() {
        audioRouter.onDirectiveTap()
    }
}
