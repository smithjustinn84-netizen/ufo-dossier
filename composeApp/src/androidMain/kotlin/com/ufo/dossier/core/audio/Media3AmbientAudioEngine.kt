package com.ufo.dossier.core.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.ufo.dossier.shared.R
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Android Jetpack Media3 [ExoPlayer] implementation of [TerminalAmbientEngine] that loops the
 * procedurally composed score (`res/raw/mus_*.ogg`) alongside SoundPool SFX.
 *
 * Each [TerminalAmbientScene] has its own lazily created looping player. Changing scene
 * crossfades between them; a track that has faded out is paused in place, so returning to it
 * picks the music up where it left off instead of restarting the loop.
 *
 * All [ExoPlayer] creation and control calls are dispatched onto Android's main [Looper] so
 * callers on any thread never trigger ExoPlayer's application-thread check.
 */
class Media3AmbientAudioEngine(
    context: Context,
) : TerminalAmbientEngine {

    private val appContext: Context = context.applicationContext
    private val mainHandler: Handler = Handler(Looper.getMainLooper())
    private val muted = AtomicBoolean(false)
    private val ducked = AtomicBoolean(false)
    private val released = AtomicBoolean(false)
    private val shouldPlay = AtomicBoolean(false)

    @Volatile
    private var scene: TerminalAmbientScene = TerminalAmbientScene.TITLE

    // Accessed strictly on Android's main looper.
    private val players = mutableMapOf<TerminalAmbientScene, ExoPlayer>()
    private val fadeLevels = mutableMapOf<TerminalAmbientScene, Float>()
    private var duckFactor: Float = 1f
    private var fadeScheduled = false

    private val fadeStep = object : Runnable {
        override fun run() {
            fadeScheduled = false
            if (released.get() || !shouldPlay.get()) return
            if (advanceFade()) scheduleFade()
        }
    }

    override fun start() {
        if (released.get()) return
        shouldPlay.set(true)
        runOnMainThread {
            if (released.get() || !shouldPlay.get()) return@runOnMainThread
            // Tracks caught mid-fade when playback was paused resume alongside the active one.
            players.forEach { (trackScene, player) ->
                if (trackScene != scene && (fadeLevels[trackScene] ?: 0f) > 0f) player.play()
            }
            playerFor(scene).play()
            applyVolumes()
            scheduleFade()
        }
    }

    override fun pause() {
        shouldPlay.set(false)
        runOnMainThread {
            if (released.get()) return@runOnMainThread
            mainHandler.removeCallbacks(fadeStep)
            fadeScheduled = false
            players.values.forEach { it.pause() }
        }
    }

    override fun setScene(scene: TerminalAmbientScene) {
        if (this.scene == scene) return
        this.scene = scene
        runOnMainThread {
            if (released.get() || !shouldPlay.get()) return@runOnMainThread
            playerFor(scene).play()
            scheduleFade()
        }
    }

    override fun setMuted(muted: Boolean) {
        this.muted.set(muted)
        runOnMainThread {
            if (released.get()) return@runOnMainThread
            applyVolumes()
        }
    }

    override fun setDucked(ducked: Boolean) {
        if (this.ducked.getAndSet(ducked) == ducked) return
        runOnMainThread {
            if (released.get()) return@runOnMainThread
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
        ducked.set(false)
        runOnMainThread {
            mainHandler.removeCallbacks(fadeStep)
            fadeScheduled = false
            duckFactor = 1f
            players.values.forEach { it.release() }
            players.clear()
            fadeLevels.clear()
        }
    }

    /** Moves every track and ducking envelope one step toward target. Returns true while still moving. */
    private fun advanceFade(): Boolean {
        val step = FADE_TICK_MS.toFloat() / CROSSFADE_MS
        var moving = false
        players.forEach { (trackScene, player) ->
            val target = if (trackScene == scene) 1f else 0f
            val current = fadeLevels[trackScene] ?: 0f
            val next = if (current < target) minOf(target, current + step) else maxOf(target, current - step)
            fadeLevels[trackScene] = next
            if (next != target) {
                moving = true
            } else if (target == 0f && player.playWhenReady) {
                player.pause()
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
            if (duckFactor != duckTarget) {
                moving = true
            }
        }
        applyVolumes()
        return moving
    }

    private fun scheduleFade() {
        if (fadeScheduled) return
        fadeScheduled = true
        mainHandler.postDelayed(fadeStep, FADE_TICK_MS)
    }

    private fun applyVolumes() {
        val master = if (muted.get()) 0f else duckFactor
        players.forEach { (trackScene, player) ->
            val level = fadeLevels[trackScene] ?: 0f
            // Squared for an approximately equal-loudness fade curve.
            player.volume = master * trackScene.baseVolume * level * level
        }
    }

    private fun playerFor(trackScene: TerminalAmbientScene): ExoPlayer {
        players[trackScene]?.let { player ->
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            return player
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_GAME)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        val mediaUri = "android.resource://${appContext.packageName}/${trackScene.rawRes}"

        return ExoPlayer.Builder(appContext)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ false)
            .build()
            .apply {
                repeatMode = Player.REPEAT_MODE_ONE
                volume = 0f
                setMediaItem(MediaItem.fromUri(mediaUri))
                prepare()
            }
            .also {
                players[trackScene] = it
                fadeLevels[trackScene] = 0f
            }
    }

    private val TerminalAmbientScene.rawRes: Int
        get() = when (this) {
            TerminalAmbientScene.TITLE -> R.raw.mus_title_theme
            TerminalAmbientScene.INVESTIGATION -> R.raw.mus_investigation
        }

    private val TerminalAmbientScene.baseVolume: Float
        get() = when (this) {
            TerminalAmbientScene.TITLE -> TITLE_VOLUME
            TerminalAmbientScene.INVESTIGATION -> INVESTIGATION_VOLUME
        }

    private fun runOnMainThread(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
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
