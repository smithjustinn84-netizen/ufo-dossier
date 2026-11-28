package com.ufo.dossier.core.audio

import com.ufo.dossier.core.preferences.InMemoryTerminalPreferences
import com.ufo.dossier.core.preferences.TerminalPreferences
import com.ufo.dossier.domain.model.CaseScenario
import com.ufo.dossier.domain.model.CaseState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Semantic haptic cue emitted alongside audio feedback when investigation state transitions.
 */
enum class TerminalHapticCue {
    /** Crisp key click for hotspot taps, archive navigation, and controls. */
    DIRECTIVE_TAP,

    /** Light tactile tick for word extraction, lab calibration, or "Close (<=2)" feedback. */
    SPECIMEN_INSPECT,

    /** Positive confirmation pulse when a panel is declassified or the full case closes. */
    CONFIRM_DECLASSIFIED,

    /** Sharp warning pulse when a submitted panel has 3+ mistakes. */
    WARNING_ALERT,
}

/**
 * Summary of audio/haptic triggers evaluated from a v4.0 Freeze-Frame / Deduction transition.
 */
data class DataModelAudioCueResult(
    val panelSolved: Boolean = false,
    val panelClose: Boolean = false,
    val panelWrong: Boolean = false,
    val wordsExtracted: Boolean = false,
    val geigerTriggered: Boolean = false,
    val scanCompleted: Boolean = false,
    val caseClosed: Boolean = false,
    val slotsConfirmed: Boolean = false,
) {
    val primaryHapticCue: TerminalHapticCue?
        get() = when {
            caseClosed || panelSolved -> TerminalHapticCue.CONFIRM_DECLASSIFIED
            panelWrong -> TerminalHapticCue.WARNING_ALERT
            panelClose || geigerTriggered || wordsExtracted -> TerminalHapticCue.SPECIMEN_INSPECT
            else -> null
        }
}

/**
 * Routes UI actions, state transition diffs, mute state, and streaming chunks to [TerminalSoundEngine].
 */
class TerminalAudioRouter(
    private val soundEngine: TerminalSoundEngine,
    private val preferences: TerminalPreferences = InMemoryTerminalPreferences(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val _isMuted = MutableStateFlow(soundEngine.isMuted())
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isMusicMuted = MutableStateFlow(false)
    val isMusicMuted: StateFlow<Boolean> = _isMusicMuted.asStateFlow()

    private val pendingLocalMute = MutableStateFlow<Boolean?>(null)
    private val pendingLocalMusicMute = MutableStateFlow<Boolean?>(null)

    init {
        scope.launch {
            preferences.settings
                .map { it.isSoundMuted }
                .distinctUntilChanged()
                .collect { persistedMuted ->
                    val pending = pendingLocalMute.value
                    if (pending == null || pending == persistedMuted) {
                        soundEngine.setMuted(persistedMuted)
                        _isMuted.value = persistedMuted
                    }
                }
        }
        scope.launch {
            preferences.settings
                .map { it.isMusicMuted }
                .distinctUntilChanged()
                .collect { persistedMusicMuted ->
                    val pending = pendingLocalMusicMute.value
                    if (pending == null || pending == persistedMusicMuted) {
                        _isMusicMuted.value = persistedMusicMuted
                    }
                }
        }
        scope.launch {
            pendingLocalMute
                .filterNotNull()
                .collect { muted ->
                    preferences.setSoundMuted(muted)
                    pendingLocalMute.compareAndSet(muted, null)
                }
        }
        scope.launch {
            pendingLocalMusicMute
                .filterNotNull()
                .collect { muted ->
                    preferences.setMusicMuted(muted)
                    pendingLocalMusicMute.compareAndSet(muted, null)
                }
        }
    }

    fun setMuted(muted: Boolean) {
        soundEngine.setMuted(muted)
        _isMuted.value = muted
        pendingLocalMute.value = muted
    }

    fun toggleMuted() {
        val nextMuted = !_isMuted.value
        setMuted(nextMuted)
        if (!nextMuted) {
            onDirectiveTap()
        }
    }

    fun setMusicMuted(muted: Boolean) {
        _isMusicMuted.value = muted
        pendingLocalMusicMute.value = muted
    }

    fun toggleMusicMuted() {
        setMusicMuted(!_isMusicMuted.value)
        onDirectiveTap()
    }

    fun onDirectiveTap() {
        soundEngine.playDirectiveTap()
    }

    fun onArtifactInspectTap() {
        soundEngine.playArtifactInspect()
    }

    fun onTokenTick() {
        soundEngine.playTokenTick()
    }

    fun onRelayClick() {
        soundEngine.playRelayClick()
    }

    fun onGeigerCue() {
        soundEngine.playGeigerBurst()
    }

    fun onAnomalyAlert() {
        soundEngine.playAnomalyAlert()
    }

    fun onRadarPing() {
        soundEngine.playRadarPing()
    }

    fun onInstrumentLock() {
        soundEngine.playInstrumentLock()
    }

    fun onSplashUnlock() {
        soundEngine.playRedactionReveal()
    }

    fun onStreamingChunk(chunk: String) {
        if (chunk.any { !it.isWhitespace() }) {
            soundEngine.playTokenTick()
        }
    }

    fun onDataModelUpdate(
        scenario: CaseScenario,
        previous: CaseState,
        updated: CaseState,
        actionId: String = "",
        scheduleDelayed: (delayMs: Long, action: () -> Unit) -> Unit = { _, action -> action() },
    ): DataModelAudioCueResult {
        val caseClosed = updated.caseClosed && !previous.caseClosed
        val panelSolved = updated.solvedPanelIds.size > previous.solvedPanelIds.size
        val panelClose = actionId.startsWith("panel_close:")
        val panelWrong = actionId.startsWith("panel_wrong:")
        val wordsExtracted = updated.collectedWordIds.size > previous.collectedWordIds.size
        val slotsConfirmed = updated.lockedSlotIds.size > previous.lockedSlotIds.size

        val newlyScannedIds = updated.scannedHotspotIds.filter { it !in previous.scannedHotspotIds }
        val scanCompleted = newlyScannedIds.isNotEmpty()
        val geigerTriggered = newlyScannedIds.any { id ->
            val assetKey = scenario.hotspotById(id)?.second?.artifactAssetKey.orEmpty()
            isGeigerSensitiveArtifact(id, assetKey)
        }

        if (caseClosed) {
            soundEngine.playCaseClosed()
            return DataModelAudioCueResult(
                panelSolved = true,
                caseClosed = true,
            )
        }

        if (panelSolved) {
            soundEngine.playRedactionReveal()
        } else if (panelClose) {
            soundEngine.playNearMiss()
        } else if (panelWrong) {
            soundEngine.playCredibilityDrop()
        } else if (geigerTriggered) {
            scheduleDelayed(80L) { soundEngine.playGeigerBurst() }
        } else if (scanCompleted) {
            soundEngine.playArtifactInspect()
        } else if (wordsExtracted) {
            soundEngine.playWordExtract()
        }
        // A partial lock lands after the verdict cue, with the lab "locked in" clunk.
        if (slotsConfirmed && !panelSolved) {
            scheduleDelayed(CONFIRM_CUE_DELAY_MS) { soundEngine.playInstrumentLock() }
        }

        return DataModelAudioCueResult(
            panelSolved = panelSolved,
            panelClose = panelClose,
            panelWrong = panelWrong,
            wordsExtracted = wordsExtracted,
            geigerTriggered = geigerTriggered,
            scanCompleted = scanCompleted,
            caseClosed = false,
            slotsConfirmed = slotsConfirmed,
        )
    }

    companion object {
        private const val CONFIRM_CUE_DELAY_MS = 420L
        private val GEIGER_KEYWORDS = listOf("geiger", "burn_ring", "metamaterial", "soil", "radiation")

        fun isGeigerSensitiveArtifact(id: String, assetKey: String): Boolean {
            val haystack = "$id $assetKey".lowercase()
            return GEIGER_KEYWORDS.any { it in haystack }
        }
    }
}
