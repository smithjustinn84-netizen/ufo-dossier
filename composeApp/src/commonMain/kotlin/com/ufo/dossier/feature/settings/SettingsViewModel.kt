package com.ufo.dossier.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.core.preferences.TerminalSettings
import com.ufo.dossier.domain.model.CaseState
import com.ufo.dossier.domain.repository.CaseRepository
import com.ufo.dossier.domain.repository.ScenarioCatalog
import com.ufo.dossier.feature.archive.components.ArchiveCaseStatus
import com.ufo.dossier.feature.archive.components.archiveStatusOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val scenarioCatalog: ScenarioCatalog,
    private val caseRepository: CaseRepository,
    private val preferences: TerminalPreferences,
    private val audioRouter: TerminalAudioRouter,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferences.settings,
        caseRepository.observeAllCaseStates(),
        audioRouter.isMuted,
        audioRouter.isMusicMuted,
    ) { persisted, savedStates, isSoundMuted, isMusicMuted ->
        buildState(
            settings = persisted.copy(
                isSoundMuted = isSoundMuted,
                isMusicMuted = isMusicMuted,
            ),
            savedStates = savedStates,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState(
            settings = TerminalSettings(
                isSoundMuted = audioRouter.isMuted.value,
                isMusicMuted = audioRouter.isMusicMuted.value,
            ),
            savedStates = emptyMap(),
        ),
    )

    fun setSoundMuted(muted: Boolean) {
        audioRouter.setMuted(muted)
        if (!muted) {
            audioRouter.onDirectiveTap()
        }
    }

    fun toggleSoundMuted() {
        audioRouter.toggleMuted()
    }

    fun setMusicMuted(muted: Boolean) {
        audioRouter.setMusicMuted(muted)
        audioRouter.onDirectiveTap()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        audioRouter.onDirectiveTap()
        viewModelScope.launch {
            preferences.setHapticsEnabled(enabled)
        }
    }

    fun setCrtEffectsEnabled(enabled: Boolean) {
        audioRouter.onDirectiveTap()
        viewModelScope.launch {
            preferences.setCrtEffectsEnabled(enabled)
        }
    }

    fun setShowClueOutlinesByDefault(enabled: Boolean) {
        audioRouter.onDirectiveTap()
        viewModelScope.launch {
            preferences.setShowClueOutlinesByDefault(enabled)
        }
    }

    fun testAudioPing() {
        audioRouter.onRadarPing()
    }

    fun resetSettingsToDefaults() {
        val defaults = TerminalSettings.Default
        audioRouter.setMuted(defaults.isSoundMuted)
        audioRouter.setMusicMuted(defaults.isMusicMuted)
        audioRouter.onRelayClick()
        viewModelScope.launch {
            preferences.resetToDefaults()
        }
    }

    fun resetAllCaseProgress() {
        audioRouter.onAnomalyAlert()
        viewModelScope.launch {
            caseRepository.resetAllCases()
        }
    }

    fun onNavigateBack() {
        audioRouter.onDirectiveTap()
    }

    private fun buildState(
        settings: TerminalSettings,
        savedStates: Map<String, CaseState>,
    ): SettingsUiState {
        val scenarios = scenarioCatalog.all
        val statuses = scenarios.map { archiveStatusOf(savedStates[it.id]) }
        return SettingsUiState(
            settings = settings,
            totalCases = scenarios.size,
            declassifiedCount = statuses.count { it == ArchiveCaseStatus.DECLASSIFIED },
            activeCount = statuses.count { it == ArchiveCaseStatus.IN_PROGRESS },
            caseStatuses = statuses,
        )
    }
}
