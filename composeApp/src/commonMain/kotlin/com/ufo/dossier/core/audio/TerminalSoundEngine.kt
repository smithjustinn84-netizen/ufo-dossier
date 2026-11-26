package com.ufo.dossier.core.audio

/**
 * Multiplatform sound-effects interface for the 1990s UAP field-terminal audio deck.
 *
 * Platform implementations map these semantic investigation events to low-latency
 * native audio players (e.g., Android `SoundPool`).
 */
interface TerminalSoundEngine {
    /** Tactile mechanical microswitch key press for field directives and terminal controls. */
    fun playDirectiveTap()

    /** Ultra-subtle CRT teletype/relay tick for A2UI token streaming (rate-limited by implementation). */
    fun playTokenTick()

    /** Subtle unthrottled relay click for mode switches and opening dossier sheets. */
    fun playRelayClick() = playTokenTick()

    /** Heavy magnetic tape clunk + ascending phosphor sweep when a `[REDACTED]` block is declassified. */
    fun playRedactionReveal()

    /** Crisp manila folder slide + metallic latch click when inspecting an evidence specimen. */
    fun playArtifactInspect()

    /** Tense low-frequency descending analog pulse when witness credibility decreases. */
    fun playCredibilityDrop()

    /** 1990s radar/sonar double-ping when threat escalates to `ANOMALOUS` or containment triggers. */
    fun playAnomalyAlert()

    /** Randomized cluster of sharp Geiger-Muller clicks for radioactive/anomalous physical exhibits. */
    fun playGeigerBurst()

    /** Heavy ink-stamp thud ("CLASSIFIED / FILED") + three-note analog synth chord on case seal. */
    fun playCaseClosed()

    /** Single deep-scope sonar ping with receding echoes for radar sweeps and title-screen contacts. */
    fun playRadarPing() = playAnomalyAlert()

    /** Unresolved two-note query when a deduction panel is close (2 or fewer mistakes) but not verified. */
    fun playNearMiss() = playAnomalyAlert()

    /** Paper nick + rising chirp when keywords are lifted from a hotspot into the word bank. */
    fun playWordExtract() = playTokenTick()

    /** Relay clack + converging tones when a lab-bench instrument locks onto its signal. */
    fun playInstrumentLock() = playGeigerBurst()

    /** Enables or disables all sound playback. */
    fun setMuted(muted: Boolean)

    /** Returns whether audio playback is currently muted. */
    fun isMuted(): Boolean = false

    /** Releases underlying platform audio resources when the owning scope is closed. */
    fun release() {}
}

/**
 * Silent fallback engine used by Compose Previews, unit tests, and unsupported targets.
 */
object NoOpTerminalSoundEngine : TerminalSoundEngine {
    override fun playDirectiveTap() = Unit
    override fun playTokenTick() = Unit
    override fun playRelayClick() = Unit
    override fun playRedactionReveal() = Unit
    override fun playArtifactInspect() = Unit
    override fun playCredibilityDrop() = Unit
    override fun playAnomalyAlert() = Unit
    override fun playGeigerBurst() = Unit
    override fun playCaseClosed() = Unit
    override fun playRadarPing() = Unit
    override fun playNearMiss() = Unit
    override fun playWordExtract() = Unit
    override fun playInstrumentLock() = Unit
    override fun setMuted(muted: Boolean) = Unit
    override fun isMuted(): Boolean = true
}
