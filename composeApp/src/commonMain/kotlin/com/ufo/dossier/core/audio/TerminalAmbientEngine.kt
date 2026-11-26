package com.ufo.dossier.core.audio

/**
 * Which looping score track the [TerminalAmbientEngine] should be playing.
 */
enum class TerminalAmbientScene {
    /** Title / case-archive theme: pads, bell motif, and sequencer arpeggio. */
    TITLE,

    /** Sparse in-case underscore that stays out of the way of deduction. */
    INVESTIGATION,
}

/**
 * Multiplatform interface for the looping 1990s field-terminal score and room tone.
 *
 * Runs alongside [TerminalSoundEngine] SFX so continuous background music can loop
 * seamlessly, crossfade between [TerminalAmbientScene]s, and respond to app
 * foreground/background lifecycle and global mute toggles.
 */
interface TerminalAmbientEngine {
    /** Starts or resumes seamless ambient playback. */
    fun start()

    /** Crossfades to [scene]'s track. Safe to call before [start]; the scene is remembered. */
    fun setScene(scene: TerminalAmbientScene) {}

    /**
     * Smoothly attenuates (ducks) ambient playback while a focused foreground interaction such as
     * a forensic lab scan is active, restoring full scene volume when [ducked] becomes `false`.
     */
    fun setDucked(ducked: Boolean) {}

    /** Pauses ambient playback (for example, when the app moves to the background). */
    fun pause()

    /** Enables or silences ambient output without tearing down the player. */
    fun setMuted(muted: Boolean)

    /** Returns whether ambient playback is currently muted. */
    fun isMuted(): Boolean = false

    /** Releases underlying platform player resources when the owning scope is closed. */
    fun release() {}
}

/**
 * Silent fallback ambient engine used by Compose Previews, unit tests, and unsupported targets.
 */
object NoOpTerminalAmbientEngine : TerminalAmbientEngine {
    override fun start() = Unit
    override fun pause() = Unit
    override fun setMuted(muted: Boolean) = Unit
    override fun setDucked(ducked: Boolean) = Unit
    override fun isMuted(): Boolean = true
    override fun release() = Unit
}
