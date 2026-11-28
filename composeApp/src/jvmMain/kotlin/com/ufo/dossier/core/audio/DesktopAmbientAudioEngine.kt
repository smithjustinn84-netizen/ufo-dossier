package com.ufo.dossier.core.audio

import com.ufo.dossier.core.logging.TerminalLogger
import io.github.jaredmdobson.concentus.OpusException
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Desktop [TerminalAmbientEngine] that loops the Opus score (`res/raw/mus_*.ogg`) through the
 * shared [DesktopAudioMixer].
 *
 * The behavior mirrors Android's `Media3AmbientAudioEngine`. Each [TerminalAmbientScene] gets its
 * own looping track, decoded the first time that scene plays. A scene change crossfades between
 * tracks. A track that has faded out pauses in place, so returning to it resumes mid-loop. Ducking
 * and muting scale every track. All state changes and fade steps run on one scheduler thread.
 */
internal class DesktopAmbientAudioEngine(private val mixer: DesktopAudioMixer) : TerminalAmbientEngine {

    private val scheduler: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor {
        Thread(it, "ufo-ambient-audio").apply { isDaemon = true }
    }
    private val muted = AtomicBoolean(false)
    private val ducked = AtomicBoolean(false)
    private val released = AtomicBoolean(false)
    private val shouldPlay = AtomicBoolean(false)

    @Volatile
    private var scene: TerminalAmbientScene = TerminalAmbientScene.TITLE

    // Accessed strictly on [scheduler].
    private val tracks = mutableMapOf<TerminalAmbientScene, LoopingVoice>()
    private val fadeLevels = mutableMapOf<TerminalAmbientScene, Float>()
    private var duckFactor: Float = 1f
    private var fadeFuture: ScheduledFuture<*>? = null

    override fun start() {
        if (released.get()) return
        shouldPlay.set(true)
        runOnScheduler {
            if (!shouldPlay.get()) return@runOnScheduler
            // Tracks caught mid-fade when playback paused resume alongside the active one.
            tracks.forEach { (trackScene, track) ->
                if (trackScene != scene && (fadeLevels[trackScene] ?: 0f) > 0f) track.playing = true
            }
            trackFor(scene)?.playing = true
            applyVolumes()
            scheduleFade()
        }
    }

    override fun pause() {
        shouldPlay.set(false)
        runOnScheduler {
            cancelFade()
            tracks.values.forEach { it.playing = false }
        }
    }

    override fun setScene(scene: TerminalAmbientScene) {
        if (this.scene == scene) return
        this.scene = scene
        runOnScheduler {
            if (!shouldPlay.get()) return@runOnScheduler
            trackFor(scene)?.playing = true
            scheduleFade()
        }
    }

    override fun setMuted(muted: Boolean) {
        this.muted.set(muted)
        runOnScheduler { applyVolumes() }
    }

    override fun setDucked(ducked: Boolean) {
        if (this.ducked.getAndSet(ducked) == ducked) return
        runOnScheduler {
            if (shouldPlay.get()) {
                scheduleFade()
            } else {
                duckFactor = if (ducked) DUCKED_VOLUME_MULTIPLIER else 1f
                applyVolumes()
            }
        }
    }

    override fun isMuted(): Boolean = muted.get()

    override fun release() {
        if (!released.compareAndSet(false, true)) return
        shouldPlay.set(false)
        try {
            scheduler.execute {
                tracks.values.forEach(mixer::remove)
                tracks.clear()
                fadeLevels.clear()
            }
        } catch (_: RejectedExecutionException) {
            // Already shut down.
        } finally {
            scheduler.shutdown()
        }
    }

    /** Moves every track and the duck envelope one step toward target. Returns true while still moving. */
    private fun advanceFade(): Boolean {
        val step = FADE_TICK_MS.toFloat() / CROSSFADE_MS
        var moving = false
        tracks.forEach { (trackScene, track) ->
            val target = if (trackScene == scene) 1f else 0f
            val current = fadeLevels[trackScene] ?: 0f
            val next = if (current < target) minOf(target, current + step) else maxOf(target, current - step)
            fadeLevels[trackScene] = next
            if (next != target) {
                moving = true
            } else if (target == 0f && track.playing) {
                track.playing = false
            }
        }
        val duckTarget = if (ducked.get()) DUCKED_VOLUME_MULTIPLIER else 1f
        if (duckFactor != duckTarget) {
            val duckStep = (1f - DUCKED_VOLUME_MULTIPLIER) * (FADE_TICK_MS.toFloat() / DUCK_FADE_MS)
            duckFactor = if (duckFactor < duckTarget) {
                minOf(duckTarget, duckFactor + duckStep)
            } else {
                maxOf(duckTarget, duckFactor - duckStep)
            }
            if (duckFactor != duckTarget) moving = true
        }
        applyVolumes()
        return moving
    }

    private fun scheduleFade() {
        if (fadeFuture != null || released.get()) return
        fadeFuture = try {
            scheduler.schedule(::fadeStep, FADE_TICK_MS, TimeUnit.MILLISECONDS)
        } catch (_: RejectedExecutionException) {
            null
        }
    }

    private fun cancelFade() {
        fadeFuture?.cancel(false)
        fadeFuture = null
    }

    private fun fadeStep() {
        fadeFuture = null
        if (released.get() || !shouldPlay.get()) return
        if (advanceFade()) scheduleFade()
    }

    private fun applyVolumes() {
        val master = if (muted.get()) 0f else duckFactor
        tracks.forEach { (trackScene, track) ->
            val level = fadeLevels[trackScene] ?: 0f
            // Squared for an approximately equal-loudness fade curve.
            track.targetGain = master * trackScene.baseVolume * level * level
        }
    }

    /** Returns [trackScene]'s track, decoding it on first use (about a second, on this thread). */
    private fun trackFor(trackScene: TerminalAmbientScene): LoopingVoice? {
        tracks[trackScene]?.let { return it }
        val clip = decodeTrack(trackScene.fileName)
        if (clip == null || released.get()) return null
        return LoopingVoice(clip).also {
            tracks[trackScene] = it
            fadeLevels[trackScene] = 0f
            mixer.add(it)
        }
    }

    private fun decodeTrack(fileName: String): PcmClip? = try {
        OggOpusDecoder.decode(loadAudioResource(fileName).use { it.readBytes() })
    } catch (e: IOException) {
        TerminalLogger.w("Could not read $fileName: ${e.message}")
        null
    } catch (e: OpusException) {
        TerminalLogger.w("Could not decode $fileName: ${e.message}")
        null
    } catch (e: IllegalArgumentException) {
        TerminalLogger.w("Could not decode $fileName: ${e.message}")
        null
    }

    private val TerminalAmbientScene.fileName: String
        get() = when (this) {
            TerminalAmbientScene.TITLE -> "mus_title_theme.ogg"
            TerminalAmbientScene.INVESTIGATION -> "mus_investigation.ogg"
        }

    private val TerminalAmbientScene.baseVolume: Float
        get() = when (this) {
            TerminalAmbientScene.TITLE -> TITLE_VOLUME
            TerminalAmbientScene.INVESTIGATION -> INVESTIGATION_VOLUME
        }

    private fun runOnScheduler(block: () -> Unit) {
        if (released.get()) return
        try {
            scheduler.execute { if (!released.get()) block() }
        } catch (_: RejectedExecutionException) {
            // Released concurrently.
        }
    }

    companion object {
        const val TITLE_VOLUME = 0.42f
        const val INVESTIGATION_VOLUME = 0.30f
        const val DUCKED_VOLUME_MULTIPLIER = 0.42f
        const val CROSSFADE_MS = 1_800L
        const val DUCK_FADE_MS = 280L
        const val FADE_TICK_MS = 40L
    }
}
