package com.ufo.dossier.feature.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.audio.TerminalHapticCue
import com.ufo.dossier.core.time.ClockProvider
import com.ufo.dossier.core.time.SystemClockProvider
import com.ufo.dossier.domain.engine.CaseEvent
import com.ufo.dossier.domain.engine.CaseReducer
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.TurnLogEntry
import com.ufo.dossier.domain.repository.CaseRepository
import com.ufo.dossier.domain.repository.ScenarioCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FieldTerminalViewModel(
    caseId: String,
    scenarioCatalog: ScenarioCatalog,
    private val caseRepository: CaseRepository,
    private val caseReducer: CaseReducer,
    private val audioRouter: TerminalAudioRouter,
    private val clockProvider: ClockProvider = SystemClockProvider,
) : ViewModel() {

    private val scenario: CaseScenario = scenarioCatalog.byId(caseId)

    private val scrollToTopRequests = MutableStateFlow(0)
    private val eventMutex = Mutex()

    private val _hapticCues = MutableSharedFlow<TerminalHapticCue>(extraBufferCapacity = 8)
    val hapticCues: SharedFlow<TerminalHapticCue> = _hapticCues.asSharedFlow()

    val uiState: StateFlow<FieldTerminalUiState> = combine(
        caseRepository.observeCaseState(scenario),
        caseRepository.observeTurnLogs(scenario.id),
        scrollToTopRequests,
        audioRouter.isMuted,
    ) { caseState, turnLogs, scrollToTopEpoch, isMuted ->
        FieldTerminalUiState(
            scenario = scenario,
            caseState = caseState,
            turnLogs = turnLogs,
            scrollToTopEpoch = scrollToTopEpoch,
            isSoundMuted = isMuted,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FieldTerminalUiState(
            scenario = scenario,
            isSoundMuted = audioRouter.isMuted.value,
        ),
    )

    init {
        viewModelScope.launch {
            caseRepository.getOrInitializeCase(scenario)
        }
    }

    fun toggleSoundMuted() {
        audioRouter.toggleMuted()
    }

    fun playDirectiveTap() {
        audioRouter.onDirectiveTap()
    }

    fun playTokenTick() {
        audioRouter.onTokenTick()
    }

    fun playRelayClick() {
        audioRouter.onRelayClick()
    }

    fun playGeigerCue() {
        audioRouter.onGeigerCue()
    }

    fun playInstrumentLock() {
        audioRouter.onInstrumentLock()
    }

    fun playAnomalyAlert() {
        audioRouter.onAnomalyAlert()
    }

    fun onNavigateBack() {
        audioRouter.onDirectiveTap()
    }

    fun onStreamingChunk(chunk: String) {
        audioRouter.onStreamingChunk(chunk)
    }

    fun onEvent(event: CaseEvent) {
        when (event) {
            is CaseEvent.SceneSelected,
            is CaseEvent.HotspotInspected,
            -> audioRouter.onDirectiveTap()

            is CaseEvent.BlankWordAssigned -> audioRouter.onTokenTick()

            is CaseEvent.HotspotScanCompleted -> audioRouter.onArtifactInspectTap()

            is CaseEvent.WordsExtracted,
            is CaseEvent.PanelSubmitted,
            -> Unit // Handled cleanly via state-diff cues
        }
        viewModelScope.launch {
            // Read-reduce-save must not interleave, or a quick second tap reduces a stale state
            // and overwrites the first one's result.
            val (current, reduced) = eventMutex.withLock {
                val current = caseRepository.getOrInitializeCase(scenario)
                val reduced = caseReducer.reduce(scenario, current, event)
                if (reduced.newState != current) {
                    caseRepository.saveCaseState(reduced.newState)
                }
                current to reduced
            }
            if (!reduced.stateMutated) return@launch
            if (reduced.recordInLog && reduced.logSummary.isNotBlank()) {
                caseRepository.appendTurnLog(
                    TurnLogEntry(
                        caseId = scenario.id,
                        turnNumber = reduced.newState.turnNumber,
                        actionId = reduced.actionId,
                        summary = reduced.logSummary,
                        timestampMillis = clockProvider.nowMillis(),
                    ),
                )
            }
            val cueResult = audioRouter.onDataModelUpdate(
                scenario = scenario,
                previous = current,
                updated = reduced.newState,
                actionId = reduced.actionId,
                scheduleDelayed = { delayMs, action ->
                    viewModelScope.launch {
                        delay(delayMs)
                        action()
                    }
                },
            )
            cueResult.primaryHapticCue?.let { cue ->
                _hapticCues.tryEmit(cue)
            }
        }
    }

    fun acknowledgeIntro() {
        audioRouter.onDirectiveTap()
        viewModelScope.launch {
            eventMutex.withLock {
                val current = caseRepository.getOrInitializeCase(scenario)
                if (!current.introAcknowledged) {
                    caseRepository.saveCaseState(current.copy(introAcknowledged = true))
                }
            }
        }
    }

    fun resetActiveCase() {
        audioRouter.onDirectiveTap()
        viewModelScope.launch {
            caseRepository.resetCase(scenario)
            scrollToTopRequests.update { it + 1 }
        }
    }
}
