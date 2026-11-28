package com.ufo.dossier.core.testing

import com.ufo.dossier.core.audio.TerminalSoundEngine

/** Silent [TerminalSoundEngine] that only remembers the mute flag. */
class FakeSoundEngine : TerminalSoundEngine {
    private var muted = false
    override fun playDirectiveTap() = Unit
    override fun playTokenTick() = Unit
    override fun playRedactionReveal() = Unit
    override fun playArtifactInspect() = Unit
    override fun playCredibilityDrop() = Unit
    override fun playAnomalyAlert() = Unit
    override fun playGeigerBurst() = Unit
    override fun playCaseClosed() = Unit
    override fun setMuted(muted: Boolean) {
        this.muted = muted
    }

    override fun isMuted(): Boolean = muted
}
