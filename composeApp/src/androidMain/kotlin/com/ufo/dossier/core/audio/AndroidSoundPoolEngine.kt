package com.ufo.dossier.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import com.ufo.dossier.shared.R
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

/**
 * Android low-latency [SoundPool] implementation of [TerminalSoundEngine] backed by the
 * 12 procedurally synthesized stereo 1990s field-terminal WAV assets in `res/raw/`.
 *
 * High-frequency cues (taps, ticks, word pickups) are played with a few percent of random
 * pitch variation so rapid repeats sound like a physical mechanism rather than one sample.
 */
class AndroidSoundPoolEngine(
    context: Context,
    private val clockMillis: () -> Long = SystemClock::elapsedRealtime,
    private val random: Random = Random.Default,
) : TerminalSoundEngine {

    private val appContext = context.applicationContext
    private val muted = AtomicBoolean(false)
    private val released = AtomicBoolean(false)
    private val lastTokenTickMs = AtomicLong(-TOKEN_TICK_MIN_INTERVAL_MS)
    private val loadedSampleIds = ConcurrentHashMap.newKeySet<Int>()

    private val soundPool: SoundPool = SoundPool.Builder()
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
                if (status == 0) {
                    loadedSampleIds.add(sampleId)
                }
            }
        }

    private val directiveTapId = soundPool.load(appContext, R.raw.sfx_directive_tap, 1)
    private val tokenTickId = soundPool.load(appContext, R.raw.sfx_token_tick, 1)
    private val redactionRevealId = soundPool.load(appContext, R.raw.sfx_redaction_unblack, 1)
    private val artifactInspectId = soundPool.load(appContext, R.raw.sfx_artifact_inspect, 1)
    private val credibilityDropId = soundPool.load(appContext, R.raw.sfx_credibility_drop, 1)
    private val anomalyAlertId = soundPool.load(appContext, R.raw.sfx_anomaly_alert, 1)
    private val geigerBurstId = soundPool.load(appContext, R.raw.sfx_geiger_burst, 1)
    private val caseClosedId = soundPool.load(appContext, R.raw.sfx_case_closed, 1)
    private val radarPingId = soundPool.load(appContext, R.raw.sfx_radar_ping, 1)
    private val nearMissId = soundPool.load(appContext, R.raw.sfx_near_miss, 1)
    private val wordExtractId = soundPool.load(appContext, R.raw.sfx_word_extract, 1)
    private val instrumentLockId = soundPool.load(appContext, R.raw.sfx_instrument_lock, 1)

    override fun playDirectiveTap() {
        playIfReady(sampleId = directiveTapId, volume = 0.80f, priority = 1, pitchJitter = 0.04f)
    }

    override fun playTokenTick() {
        if (muted.get() || released.get()) return
        val now = clockMillis()
        val previous = lastTokenTickMs.get()
        if (now - previous < TOKEN_TICK_MIN_INTERVAL_MS) return
        if (!lastTokenTickMs.compareAndSet(previous, now)) return
        playIfReady(sampleId = tokenTickId, volume = 0.24f, priority = 0, pitchJitter = 0.07f)
    }

    override fun playRelayClick() {
        playIfReady(sampleId = tokenTickId, volume = 0.36f, priority = 1, pitchJitter = 0.04f)
    }

    override fun playRedactionReveal() {
        playIfReady(sampleId = redactionRevealId, volume = 0.90f, priority = 2)
    }

    override fun playArtifactInspect() {
        playIfReady(sampleId = artifactInspectId, volume = 0.82f, priority = 1, pitchJitter = 0.03f)
    }

    override fun playCredibilityDrop() {
        playIfReady(sampleId = credibilityDropId, volume = 0.88f, priority = 2)
    }

    override fun playAnomalyAlert() {
        playIfReady(sampleId = anomalyAlertId, volume = 0.85f, priority = 2)
    }

    override fun playGeigerBurst() {
        playIfReady(sampleId = geigerBurstId, volume = 0.78f, priority = 1, pitchJitter = 0.05f)
    }

    override fun playCaseClosed() {
        playIfReady(sampleId = caseClosedId, volume = 0.95f, priority = 3)
    }

    override fun playRadarPing() {
        playIfReady(sampleId = radarPingId, volume = 0.70f, priority = 1)
    }

    override fun playNearMiss() {
        playIfReady(sampleId = nearMissId, volume = 0.80f, priority = 2)
    }

    override fun playWordExtract() {
        playIfReady(sampleId = wordExtractId, volume = 0.62f, priority = 1, pitchJitter = 0.05f)
    }

    override fun playInstrumentLock() {
        playIfReady(sampleId = instrumentLockId, volume = 0.78f, priority = 2)
    }

    override fun setMuted(muted: Boolean) {
        this.muted.set(muted)
        if (muted && !released.get()) {
            soundPool.autoPause()
        }
    }

    override fun isMuted(): Boolean = muted.get()

    override fun release() {
        if (released.compareAndSet(false, true)) {
            loadedSampleIds.clear()
            soundPool.release()
        }
    }

    private fun playIfReady(
        sampleId: Int,
        volume: Float,
        priority: Int,
        pitchJitter: Float = 0f,
    ) {
        if (muted.get() || released.get()) return
        if (sampleId == 0 || sampleId !in loadedSampleIds) return
        val rate = if (pitchJitter > 0f) 1f + (random.nextFloat() * 2f - 1f) * pitchJitter else 1f
        soundPool.play(
            sampleId,
            volume,
            volume,
            priority,
            0,
            rate,
        )
    }

    companion object {
        const val MAX_STREAMS = 6
        const val TOKEN_TICK_MIN_INTERVAL_MS = 75L
    }
}
