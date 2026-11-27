package com.ufo.dossier.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import com.ufo.dossier.shared.R
import java.util.EnumMap
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

/**
 * Android low-latency [SoundPool] implementation of [TerminalSoundEngine] backed by the
 * 12 procedurally synthesized stereo 1990s field-terminal WAV assets in `res/raw/`.
 *
 * High-frequency cues (taps, ticks, word pickups) are played with a few percent of random
 * pitch variation so rapid repeats sound like a physical mechanism rather than one sample.
 *
 * All [SoundPool] construction, raw-resource loading (`openRawResourceFd`), playback, pause,
 * and native thread teardown (`release`) are serialized on a dedicated background thread so
 * cold start and UI interactions never block Android's main thread on asset I/O or AudioFlinger IPC.
 */
class AndroidSoundPoolEngine(
    context: Context,
    private val clockMillis: () -> Long = SystemClock::elapsedRealtime,
    private val random: Random = Random.Default,
    private val executor: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "ufo-soundpool-io").apply { isDaemon = true }
    },
) : TerminalSoundEngine {

    private enum class SoundCue(val rawResId: Int) {
        DIRECTIVE_TAP(R.raw.sfx_directive_tap),
        TOKEN_TICK(R.raw.sfx_token_tick),
        REDACTION_REVEAL(R.raw.sfx_redaction_unblack),
        ARTIFACT_INSPECT(R.raw.sfx_artifact_inspect),
        CREDIBILITY_DROP(R.raw.sfx_credibility_drop),
        ANOMALY_ALERT(R.raw.sfx_anomaly_alert),
        GEIGER_BURST(R.raw.sfx_geiger_burst),
        CASE_CLOSED(R.raw.sfx_case_closed),
        RADAR_PING(R.raw.sfx_radar_ping),
        NEAR_MISS(R.raw.sfx_near_miss),
        WORD_EXTRACT(R.raw.sfx_word_extract),
        INSTRUMENT_LOCK(R.raw.sfx_instrument_lock),
    }

    private val appContext = context.applicationContext
    private val muted = AtomicBoolean(false)
    private val released = AtomicBoolean(false)
    private val lastTokenTickMs = AtomicLong(-TOKEN_TICK_MIN_INTERVAL_MS)
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()

    // Accessed strictly on [executor].
    private var soundPool: SoundPool? = null
    private val sampleIds = EnumMap<SoundCue, Int>(SoundCue::class.java)

    init {
        executeIfActive {
            if (released.get()) return@executeIfActive
            val pool = SoundPool.Builder()
                .setMaxStreams(MAX_STREAMS)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .build()
                .apply {
                    setOnLoadCompleteListener { _, sampleId, status ->
                        if (status == 0 && !released.get()) {
                            loadedSampleIds.add(sampleId)
                        }
                    }
                }
            soundPool = pool
            for (cue in SoundCue.entries) {
                if (released.get()) {
                    loadedSampleIds.clear()
                    sampleIds.clear()
                    pool.release()
                    soundPool = null
                    return@executeIfActive
                }
                sampleIds[cue] = pool.load(appContext, cue.rawResId, 1)
            }
        }
    }

    override fun playDirectiveTap() {
        playIfReady(cue = SoundCue.DIRECTIVE_TAP, volume = 0.80f, priority = 1, pitchJitter = 0.04f)
    }

    override fun playTokenTick() {
        if (muted.get() || released.get()) return
        val now = clockMillis()
        val previous = lastTokenTickMs.get()
        if (now - previous < TOKEN_TICK_MIN_INTERVAL_MS) return
        if (!lastTokenTickMs.compareAndSet(previous, now)) return
        playIfReady(cue = SoundCue.TOKEN_TICK, volume = 0.24f, priority = 0, pitchJitter = 0.07f)
    }

    override fun playRelayClick() {
        playIfReady(cue = SoundCue.TOKEN_TICK, volume = 0.36f, priority = 1, pitchJitter = 0.04f)
    }

    override fun playRedactionReveal() {
        playIfReady(cue = SoundCue.REDACTION_REVEAL, volume = 0.90f, priority = 2)
    }

    override fun playArtifactInspect() {
        playIfReady(cue = SoundCue.ARTIFACT_INSPECT, volume = 0.82f, priority = 1, pitchJitter = 0.03f)
    }

    override fun playCredibilityDrop() {
        playIfReady(cue = SoundCue.CREDIBILITY_DROP, volume = 0.88f, priority = 2)
    }

    override fun playAnomalyAlert() {
        playIfReady(cue = SoundCue.ANOMALY_ALERT, volume = 0.85f, priority = 2)
    }

    override fun playGeigerBurst() {
        playIfReady(cue = SoundCue.GEIGER_BURST, volume = 0.78f, priority = 1, pitchJitter = 0.05f)
    }

    override fun playCaseClosed() {
        playIfReady(cue = SoundCue.CASE_CLOSED, volume = 0.95f, priority = 3)
    }

    override fun playRadarPing() {
        playIfReady(cue = SoundCue.RADAR_PING, volume = 0.70f, priority = 1)
    }

    override fun playNearMiss() {
        playIfReady(cue = SoundCue.NEAR_MISS, volume = 0.80f, priority = 2)
    }

    override fun playWordExtract() {
        playIfReady(cue = SoundCue.WORD_EXTRACT, volume = 0.62f, priority = 1, pitchJitter = 0.05f)
    }

    override fun playInstrumentLock() {
        playIfReady(cue = SoundCue.INSTRUMENT_LOCK, volume = 0.78f, priority = 2)
    }

    override fun setMuted(muted: Boolean) {
        this.muted.set(muted)
        if (muted && !released.get()) {
            executeIfActive {
                if (this.muted.get() && !released.get()) {
                    soundPool?.autoPause()
                }
            }
        }
    }

    override fun isMuted(): Boolean = muted.get()

    override fun release() {
        if (released.compareAndSet(false, true)) {
            loadedSampleIds.clear()
            try {
                executor.execute {
                    loadedSampleIds.clear()
                    sampleIds.clear()
                    soundPool?.release()
                    soundPool = null
                }
            } catch (_: RejectedExecutionException) {
                // Executor was already shut down.
            } finally {
                executor.shutdown()
            }
        }
    }

    private fun playIfReady(
        cue: SoundCue,
        volume: Float,
        priority: Int,
        pitchJitter: Float = 0f,
    ) {
        if (muted.get() || released.get()) return
        executeIfActive {
            if (muted.get() || released.get()) return@executeIfActive
            val pool = soundPool ?: return@executeIfActive
            val sampleId = sampleIds[cue] ?: 0
            if (sampleId == 0 || sampleId !in loadedSampleIds) return@executeIfActive
            val rate = if (pitchJitter > 0f) 1f + (random.nextFloat() * 2f - 1f) * pitchJitter else 1f
            pool.play(
                sampleId,
                volume,
                volume,
                priority,
                0,
                rate,
            )
        }
    }

    private fun executeIfActive(block: () -> Unit) {
        if (released.get()) return
        try {
            executor.execute(block)
        } catch (_: RejectedExecutionException) {
            // Engine was released concurrently.
        }
    }

    companion object {
        const val MAX_STREAMS = 6
        const val TOKEN_TICK_MIN_INTERVAL_MS = 75L
    }
}
