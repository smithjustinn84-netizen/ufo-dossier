package com.ufo.dossier.core.audio

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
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
 * All [ExoPlayer] creation, crossfade stepping, control, and blocking [ExoPlayer.release] calls
 * are serialized onto a dedicated [HandlerThread] looper rather than Android's main thread so
 * startup, scene transitions, and audio teardown never stall UI input or frame rendering.
 */
class Media3AmbientAudioEngine(context: Context) : TerminalAmbientEngine {

    private val appContext: Context = context.applicationContext
    private val playbackThread: HandlerThread = HandlerThread("ufo-ambient-audio").apply {
        isDaemon = true
        start()
    }
    private val playbackLooper: Looper = playbackThread.looper
    private val playbackHandler: Handler = Handler(playbackLooper)
    private val muted = AtomicBoolean(false)
    private val ducked = AtomicBoolean(false)
    private val released = AtomicBoolean(false)
    private val shouldPlay = AtomicBoolean(false)

    @Volatile
    private var scene: TerminalAmbientScene = TerminalAmbientScene.TITLE

    // Accessed strictly on [playbackLooper].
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
        runOnPlaybackThread {
            if (released.get() || !shouldPlay.get()) return@runOnPlaybackThread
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
        runOnPlaybackThread {
            if (released.get()) return@runOnPlaybackThread
            playbackHandler.removeCallbacks(fadeStep)
            fadeScheduled = false
            players.values.forEach { it.pause() }
        }
    }

    override fun setScene(scene: TerminalAmbientScene) {
        if (this.scene == scene) return
        this.scene = scene
        runOnPlaybackThread {
            if (released.get() || !shouldPlay.get()) return@runOnPlaybackThread
            playerFor(scene).play()
            scheduleFade()
        }
    }

    override fun setMuted(muted: Boolean) {
        this.muted.set(muted)
        runOnPlaybackThread {
            if (released.get()) return@runOnPlaybackThread
            applyVolumes()
        }
    }

    override fun setDucked(ducked: Boolean) {
        if (this.ducked.getAndSet(ducked) == ducked) return
        runOnPlaybackThread {
            if (released.get()) return@runOnPlaybackThread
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
        playbackHandler.post {
            playbackHandler.removeCallbacks(fadeStep)
            fadeScheduled = false
            duckFactor = 1f
            players.values.forEach { it.release() }
            players.clear()
            fadeLevels.clear()
            playbackThread.quitSafely()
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
        if (fadeScheduled || released.get()) return
        fadeScheduled = true
        playbackHandler.postDelayed(fadeStep, FADE_TICK_MS)
    }

    private fun applyVolumes() {
        val master = if (muted.get()) 0f else duckFactor
        players.forEach { (trackScene, player) ->
            val level = fadeLevels[trackScene] ?: 0f
            // Squared for an approximately equal-loudness fade curve.
            player.volume = master * trackScene.baseVolume * level * level
        }
    }

    // ExoPlayer.Builder.setLooper is @UnstableApi in Media3.
    @OptIn(UnstableApi::class)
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
            .setLooper(playbackLooper)
            // Second argument: handleAudioFocus = false.
            .setAudioAttributes(audioAttributes, false)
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

    private fun runOnPlaybackThread(block: () -> Unit) {
        if (released.get() || !playbackThread.isAlive) return
        if (Looper.myLooper() == playbackLooper) {
            block()
        } else {
            playbackHandler.post(block)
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
