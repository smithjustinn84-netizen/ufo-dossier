package com.ufo.dossier.core.preferences

import com.ufo.dossier.core.audio.TerminalAudioRouter
import com.ufo.dossier.core.audio.TerminalSoundEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class TestMuteSoundEngine : TerminalSoundEngine {
    private var muted = false
    val tapCount: Int get() = _tapCount
    private var _tapCount = 0

    override fun playDirectiveTap() {
        if (!muted) _tapCount++
    }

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

@OptIn(ExperimentalCoroutinesApi::class)
class TerminalPreferencesTest {

    @Test
    fun inMemoryPreferencesUpdatesAllSettingFields() = runTest {
        val preferences = InMemoryTerminalPreferences()
        assertEquals(
            TerminalSettings(
                isSoundMuted = false,
                isHapticsEnabled = true,
                isCrtEffectsEnabled = true,
            ),
            preferences.settings.first(),
        )

        preferences.setSoundMuted(true)
        preferences.setMusicMuted(true)
        preferences.setHapticsEnabled(false)
        preferences.setCrtEffectsEnabled(false)
        preferences.setShowClueOutlinesByDefault(false)

        assertEquals(
            TerminalSettings(
                isSoundMuted = true,
                isHapticsEnabled = false,
                isCrtEffectsEnabled = false,
                isMusicMuted = true,
                showClueOutlinesByDefault = false,
            ),
            preferences.settings.first(),
        )
        assertFalse(preferences.settings.first().isDefault)

        preferences.resetToDefaults()
        assertEquals(TerminalSettings.Default, preferences.settings.first())
        assertTrue(preferences.settings.first().isDefault)
    }

    @Test
    fun audioRouterPersistsMusicMuteStateAndSyncsExternalChanges() = runTest {
        val preferences = InMemoryTerminalPreferences(
            initialSettings = TerminalSettings(isMusicMuted = true),
        )
        val engine = TestMuteSoundEngine()
        val router = TerminalAudioRouter(
            soundEngine = engine,
            preferences = preferences,
            scope = backgroundScope,
        )
        runCurrent()

        assertTrue(router.isMusicMuted.value)
        assertFalse(router.isMuted.value)

        router.setMusicMuted(false)
        assertFalse(router.isMusicMuted.value)
        runCurrent()
        assertFalse(preferences.settings.first().isMusicMuted)

        router.toggleMusicMuted()
        assertTrue(router.isMusicMuted.value)
        runCurrent()
        assertTrue(preferences.settings.first().isMusicMuted)

        preferences.setMusicMuted(false)
        runCurrent()
        assertFalse(router.isMusicMuted.value)
    }

    @Test
    fun audioRouterSyncsInitialPersistedMuteState() = runTest {
        val preferences = InMemoryTerminalPreferences(
            initialSettings = TerminalSettings(isSoundMuted = true),
        )
        val engine = TestMuteSoundEngine()
        val router = TerminalAudioRouter(
            soundEngine = engine,
            preferences = preferences,
            scope = backgroundScope,
        )
        runCurrent()

        assertTrue(router.isMuted.value)
        assertTrue(engine.isMuted())
    }

    @Test
    fun audioRouterPersistsSetMutedAndToggleMutedUpdates() = runTest {
        val preferences = InMemoryTerminalPreferences()
        val engine = TestMuteSoundEngine()
        val router = TerminalAudioRouter(
            soundEngine = engine,
            preferences = preferences,
            scope = backgroundScope,
        )
        runCurrent()

        assertFalse(router.isMuted.value)
        assertFalse(preferences.settings.first().isSoundMuted)

        router.setMuted(true)
        assertTrue(router.isMuted.value)
        assertTrue(engine.isMuted())
        runCurrent()
        assertTrue(preferences.settings.first().isSoundMuted)

        router.toggleMuted()
        assertFalse(router.isMuted.value)
        assertFalse(engine.isMuted())
        assertEquals(1, engine.tapCount)
        runCurrent()
        assertFalse(preferences.settings.first().isSoundMuted)

        router.toggleMuted()
        assertTrue(router.isMuted.value)
        assertTrue(engine.isMuted())
        runCurrent()
        assertTrue(preferences.settings.first().isSoundMuted)
    }

    @Test
    fun audioRouterSyncsExternalPreferenceChangesAfterLocalToggle() = runTest {
        val preferences = InMemoryTerminalPreferences()
        val engine = TestMuteSoundEngine()
        val router = TerminalAudioRouter(
            soundEngine = engine,
            preferences = preferences,
            scope = backgroundScope,
        )
        runCurrent()

        router.setMuted(true)
        runCurrent()
        assertTrue(router.isMuted.value)
        assertTrue(preferences.settings.first().isSoundMuted)

        preferences.setSoundMuted(false)
        runCurrent()
        assertFalse(router.isMuted.value)
        assertFalse(engine.isMuted())
    }
}
