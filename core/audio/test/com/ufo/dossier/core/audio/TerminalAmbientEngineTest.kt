package com.ufo.dossier.core.audio

import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class RecordingAmbientEngine : TerminalAmbientEngine {
    val events = mutableListOf<String>()
    private var muted = false
    var isPlaying: Boolean = false
        private set
    var isReleased: Boolean = false
        private set

    override fun start() {
        if (isReleased) return
        isPlaying = true
        events += "start"
    }

    override fun pause() {
        if (isReleased) return
        isPlaying = false
        events += "pause"
    }

    override fun setMuted(muted: Boolean) {
        this.muted = muted
        events += "muted:$muted"
    }

    override fun setScene(scene: TerminalAmbientScene) {
        events += "scene:$scene"
    }

    override fun setDucked(ducked: Boolean) {
        events += "ducked:$ducked"
    }

    override fun isMuted(): Boolean = muted

    override fun release() {
        isReleased = true
        isPlaying = false
        events += "release"
    }
}

private class ToggleableTestSoundEngine : TerminalSoundEngine {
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

@OptIn(ExperimentalCoroutinesApi::class)
class TerminalAmbientEngineTest {

    @Test
    fun noOpAmbientEngineRemainsMutedAndHandlesAllOperationsSafely() {
        assertTrue(NoOpTerminalAmbientEngine.isMuted())

        NoOpTerminalAmbientEngine.start()
        NoOpTerminalAmbientEngine.setMuted(false)
        NoOpTerminalAmbientEngine.setDucked(true)
        NoOpTerminalAmbientEngine.setDucked(false)
        NoOpTerminalAmbientEngine.pause()
        NoOpTerminalAmbientEngine.setMuted(true)
        NoOpTerminalAmbientEngine.release()

        assertTrue(NoOpTerminalAmbientEngine.isMuted())
    }

    @Test
    fun duckingRecordsTransitionsOnAmbientEngine() {
        val engine = RecordingAmbientEngine()
        engine.start()
        engine.setDucked(true)
        engine.setDucked(false)
        assertEquals(listOf("start", "ducked:true", "ducked:false"), engine.events)
    }

    @Test
    fun lifecycleEventsStartAndPauseAmbientEngine() {
        val engine = RecordingAmbientEngine()

        handleAmbientLifecycleEvent(engine, Lifecycle.Event.ON_CREATE)
        assertFalse(engine.isPlaying)
        assertTrue(engine.events.isEmpty())

        handleAmbientLifecycleEvent(engine, Lifecycle.Event.ON_START)
        assertTrue(engine.isPlaying)
        assertEquals(listOf("start"), engine.events)

        handleAmbientLifecycleEvent(engine, Lifecycle.Event.ON_RESUME)
        handleAmbientLifecycleEvent(engine, Lifecycle.Event.ON_PAUSE)
        assertEquals(listOf("start"), engine.events)

        handleAmbientLifecycleEvent(engine, Lifecycle.Event.ON_STOP)
        assertFalse(engine.isPlaying)
        assertEquals(listOf("start", "pause"), engine.events)

        engine.release()
        assertTrue(engine.isReleased)
        handleAmbientLifecycleEvent(engine, Lifecycle.Event.ON_START)
        assertFalse(engine.isPlaying)
        assertEquals(listOf("start", "pause", "release"), engine.events)
    }

    @Test
    fun audioRouterMuteStateSynchronizesWithAmbientEngine() = runTest {
        val soundEngine = ToggleableTestSoundEngine()
        val router = TerminalAudioRouter(
            soundEngine = soundEngine,
            scope = backgroundScope,
        )
        val ambientEngine = RecordingAmbientEngine()

        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            router.isMuted.collect { muted ->
                ambientEngine.setMuted(muted)
            }
        }

        assertFalse(ambientEngine.isMuted())
        assertEquals(listOf("muted:false"), ambientEngine.events)

        handleAmbientLifecycleEvent(ambientEngine, Lifecycle.Event.ON_START)
        assertTrue(ambientEngine.isPlaying)

        router.toggleMuted()
        assertTrue(router.isMuted.value)
        assertTrue(ambientEngine.isMuted())

        router.setMuted(false)
        assertFalse(router.isMuted.value)
        assertFalse(ambientEngine.isMuted())

        handleAmbientLifecycleEvent(ambientEngine, Lifecycle.Event.ON_STOP)
        assertFalse(ambientEngine.isPlaying)

        assertEquals(
            listOf("muted:false", "start", "muted:true", "muted:false", "pause"),
            ambientEngine.events,
        )

        job.cancel()
    }
}
