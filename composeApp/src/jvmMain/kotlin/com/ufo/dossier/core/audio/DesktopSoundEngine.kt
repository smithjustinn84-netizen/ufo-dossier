package com.ufo.dossier.core.audio

import com.ufo.dossier.core.logging.TerminalLogger
import java.io.IOException
import java.util.EnumMap
import java.util.concurrent.ConcurrentLinkedDeque
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import javax.sound.sampled.UnsupportedAudioFileException
import kotlin.random.Random

/**
 * Desktop [TerminalSoundEngine]: the same 12 WAV cues as Android's `AndroidSoundPoolEngine`,
 * loaded from the classpath (`res/raw` is a jvmMain resource dir) and played through the shared
 * [DesktopAudioMixer].
 *
 * Volumes, pitch jitter, the token-tick rate limit, and the six-stream cap all match the Android
 * engine, so the two decks sound alike. Clips decode on a background thread at startup. A cue
 * fired before its clip has loaded is skipped, the same as SoundPool.
 */
internal class DesktopSoundEngine(
    private val mixer: DesktopAudioMixer,
    private val clockMillis: () -> Long = { System.nanoTime() / 1_000_000 },
    private val random: Random = Random.Default,
) : TerminalSoundEngine {

    private enum class SoundCue(val fileName: String) {
        DIRECTIVE_TAP("sfx_directive_tap.wav"),
        TOKEN_TICK("sfx_token_tick.wav"),
        REDACTION_REVEAL("sfx_redaction_unblack.wav"),
        ARTIFACT_INSPECT("sfx_artifact_inspect.wav"),
        CREDIBILITY_DROP("sfx_credibility_drop.wav"),
        ANOMALY_ALERT("sfx_anomaly_alert.wav"),
        GEIGER_BURST("sfx_geiger_burst.wav"),
        CASE_CLOSED("sfx_case_closed.wav"),
        RADAR_PING("sfx_radar_ping.wav"),
        NEAR_MISS("sfx_near_miss.wav"),
        WORD_EXTRACT("sfx_word_extract.wav"),
        INSTRUMENT_LOCK("sfx_instrument_lock.wav"),
    }

    private val muted = AtomicBoolean(false)
    private val released = AtomicBoolean(false)
    private val lastTokenTickMs = AtomicLong(-TOKEN_TICK_MIN_INTERVAL_MS)
    private val clips = EnumMap<SoundCue, PcmClip>(SoundCue::class.java)
    private val active = ConcurrentLinkedDeque<OneShotVoice>()

    init {
        val loader = Executors.newSingleThreadExecutor { Thread(it, "ufo-sfx-loader").apply { isDaemon = true } }
        loader.execute {
            for (cue in SoundCue.entries) {
                if (released.get()) break
                try {
                    val clip = loadAudioResource(cue.fileName).use(PcmClip::fromWav)
                    synchronized(clips) { clips[cue] = clip }
                } catch (e: IOException) {
                    TerminalLogger.w("Could not read ${cue.fileName}: ${e.message}")
                } catch (e: UnsupportedAudioFileException) {
                    TerminalLogger.w("Could not decode ${cue.fileName}: ${e.message}")
                } catch (e: IllegalArgumentException) {
                    TerminalLogger.w("Could not decode ${cue.fileName}: ${e.message}")
                }
            }
        }
        loader.shutdown()
    }

    override fun playDirectiveTap() = play(SoundCue.DIRECTIVE_TAP, volume = 0.80f, priority = 1, pitchJitter = 0.04f)

    override fun playTokenTick() {
        if (muted.get() || released.get()) return
        val now = clockMillis()
        val previous = lastTokenTickMs.get()
        if (now - previous < TOKEN_TICK_MIN_INTERVAL_MS) return
        if (!lastTokenTickMs.compareAndSet(previous, now)) return
        play(SoundCue.TOKEN_TICK, volume = 0.24f, priority = 0, pitchJitter = 0.07f)
    }

    override fun playRelayClick() = play(SoundCue.TOKEN_TICK, volume = 0.36f, priority = 1, pitchJitter = 0.04f)

    override fun playRedactionReveal() = play(SoundCue.REDACTION_REVEAL, volume = 0.90f, priority = 2)

    override fun playArtifactInspect() = play(
        SoundCue.ARTIFACT_INSPECT,
        volume = 0.82f,
        priority = 1,
        pitchJitter = 0.03f,
    )

    override fun playCredibilityDrop() = play(SoundCue.CREDIBILITY_DROP, volume = 0.88f, priority = 2)

    override fun playAnomalyAlert() = play(SoundCue.ANOMALY_ALERT, volume = 0.85f, priority = 2)

    override fun playGeigerBurst() = play(SoundCue.GEIGER_BURST, volume = 0.78f, priority = 1, pitchJitter = 0.05f)

    override fun playCaseClosed() = play(SoundCue.CASE_CLOSED, volume = 0.95f, priority = 3)

    override fun playRadarPing() = play(SoundCue.RADAR_PING, volume = 0.70f, priority = 1)

    override fun playNearMiss() = play(SoundCue.NEAR_MISS, volume = 0.80f, priority = 2)

    override fun playWordExtract() = play(SoundCue.WORD_EXTRACT, volume = 0.62f, priority = 1, pitchJitter = 0.05f)

    override fun playInstrumentLock() = play(SoundCue.INSTRUMENT_LOCK, volume = 0.78f, priority = 2)

    override fun setMuted(muted: Boolean) {
        this.muted.set(muted)
        if (muted) stopAll()
    }

    override fun isMuted(): Boolean = muted.get()

    override fun release() {
        if (released.compareAndSet(false, true)) stopAll()
    }

    private fun play(cue: SoundCue, volume: Float, priority: Int, pitchJitter: Float = 0f) {
        if (muted.get() || released.get()) return
        val clip = synchronized(clips) { clips[cue] } ?: return
        active.removeIf { it.stopped }
        if (active.size >= MAX_STREAMS) {
            // Like SoundPool: steal the oldest stream of equal or lower priority, or drop this cue.
            val victim = active.filter { it.priority <= priority }.minByOrNull { it.priority } ?: return
            victim.stopped = true
            active.remove(victim)
        }
        val rate = if (pitchJitter > 0f) 1f + (random.nextFloat() * 2f - 1f) * pitchJitter else 1f
        val voice = OneShotVoice(clip, volume, rate, priority)
        active.addLast(voice)
        mixer.add(voice)
    }

    private fun stopAll() {
        active.forEach { it.stopped = true }
        active.clear()
    }

    companion object {
        const val MAX_STREAMS = 6
        const val TOKEN_TICK_MIN_INTERVAL_MS = 75L
    }
}
