package com.ufo.dossier.core.audio

import com.ufo.dossier.core.logging.TerminalLogger
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.LineUnavailableException
import javax.sound.sampled.SourceDataLine

/** One sound source that the [DesktopAudioMixer] pulls stereo frames from. */
internal interface MixerVoice {
    /** Adds [frames] interleaved stereo frames into [out] (range -1..1). Returns false once finished. */
    fun mixInto(out: FloatArray, frames: Int): Boolean
}

/**
 * Software mixer that feeds one Java Sound [SourceDataLine] for all desktop audio (SFX and score).
 *
 * Mixing in software gives per-voice volume and pitch on every platform: Java Sound's
 * `FloatControl`s for gain and sample rate are optional and vary by OS. A daemon thread renders
 * [BLOCK_FRAMES]-frame blocks. The line's small buffer keeps output latency near 40 ms. While no
 * voice is active, the thread idles instead of writing silence.
 *
 * If no audio device is available, the mixer logs once and every voice is dropped silently.
 */
class DesktopAudioMixer {
    private val voices = CopyOnWriteArrayList<MixerVoice>()
    private val released = AtomicBoolean(false)
    private val wake = Object()
    private val thread = Thread(::run, "ufo-audio-mixer").apply {
        isDaemon = true
        priority = Thread.MAX_PRIORITY
        start()
    }

    internal fun add(voice: MixerVoice) {
        if (released.get()) return
        voices += voice
        synchronized(wake) { wake.notifyAll() }
    }

    internal fun remove(voice: MixerVoice) {
        voices -= voice
    }

    internal fun removeIf(predicate: (MixerVoice) -> Boolean) {
        voices.removeIf(predicate)
    }

    val voiceCount: Int get() = voices.size

    fun release() {
        if (!released.compareAndSet(false, true)) return
        voices.clear()
        synchronized(wake) { wake.notifyAll() }
        thread.join(JOIN_TIMEOUT_MS)
    }

    private fun run() {
        val line = openLine() ?: run {
            voices.clear()
            released.set(true)
            return
        }
        val mix = FloatArray(BLOCK_FRAMES * CHANNELS)
        val bytes = ByteArray(BLOCK_FRAMES * CHANNELS * 2)
        try {
            line.start()
            while (!released.get()) {
                if (voices.isEmpty()) {
                    synchronized(wake) { if (voices.isEmpty() && !released.get()) wake.wait(IDLE_WAIT_MS) }
                    continue
                }
                mix.fill(0f)
                for (voice in voices) {
                    if (!voice.mixInto(mix, BLOCK_FRAMES)) voices.remove(voice)
                }
                for (i in mix.indices) {
                    val sample = (mix[i].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt()
                    bytes[i * 2] = sample.toByte()
                    bytes[i * 2 + 1] = (sample shr 8).toByte()
                }
                line.write(bytes, 0, bytes.size)
            }
        } finally {
            line.stop()
            line.flush()
            line.close()
        }
    }

    private fun openLine(): SourceDataLine? = try {
        val format = AudioFormat(SAMPLE_RATE.toFloat(), 16, CHANNELS, true, false)
        AudioSystem.getSourceDataLine(format).apply { open(format, BLOCK_FRAMES * CHANNELS * 2 * LINE_BLOCKS) }
    } catch (e: LineUnavailableException) {
        TerminalLogger.w("Desktop audio disabled: no output line (${e.message})")
        null
    } catch (e: IllegalArgumentException) {
        TerminalLogger.w("Desktop audio disabled: unsupported format (${e.message})")
        null
    }

    companion object {
        const val SAMPLE_RATE = 48_000
        const val CHANNELS = 2
        const val BLOCK_FRAMES = 480 // 10 ms
        private const val LINE_BLOCKS = 4
        private const val IDLE_WAIT_MS = 250L
        private const val JOIN_TIMEOUT_MS = 500L
    }
}

/**
 * Plays a [PcmClip] once at [volume], resampled by linear interpolation so clips at any sample
 * rate play at the mixer's rate. [rate] values other than 1 shift pitch (SFX jitter).
 */
internal class OneShotVoice(private val clip: PcmClip, private val volume: Float, rate: Float, val priority: Int) :
    MixerVoice {
    private val step = rate.toDouble() * clip.sampleRate / DesktopAudioMixer.SAMPLE_RATE
    private var position = 0.0

    /** Set to cut the voice off, and set by the voice itself once the clip has played out. */
    @Volatile
    var stopped = false

    override fun mixInto(out: FloatArray, frames: Int): Boolean {
        if (stopped) return false
        val samples = clip.samples
        val lastFrame = clip.frameCount - 1
        for (f in 0 until frames) {
            val index = position.toInt()
            if (index >= lastFrame) {
                stopped = true
                return false
            }
            val frac = (position - index).toFloat()
            val i = index * 2
            out[f * 2] += lerp(samples[i], samples[i + 2], frac) * volume
            out[f * 2 + 1] += lerp(samples[i + 1], samples[i + 3], frac) * volume
            position += step
        }
        return true
    }
}

/**
 * Loops a 48 kHz [PcmClip] without gaps, holding its position while paused, so that coming back to
 * a track resumes it mid-loop. The gain ramps across each block to avoid zipper noise.
 */
internal class LoopingVoice(private val clip: PcmClip) : MixerVoice {
    init {
        require(clip.sampleRate == DesktopAudioMixer.SAMPLE_RATE) { "Looping tracks must be 48 kHz" }
    }

    @Volatile
    var targetGain = 0f

    @Volatile
    var playing = false

    private var gain = 0f
    private var frame = 0

    override fun mixInto(out: FloatArray, frames: Int): Boolean {
        if (!playing) return true
        val start = gain
        val end = targetGain
        val samples = clip.samples
        val total = clip.frameCount
        for (f in 0 until frames) {
            val g = start + (end - start) * f / frames
            out[f * 2] += samples[frame * 2] * PCM_SCALE * g
            out[f * 2 + 1] += samples[frame * 2 + 1] * PCM_SCALE * g
            frame = if (frame + 1 == total) 0 else frame + 1
        }
        gain = end
        return true
    }
}

private const val PCM_SCALE = 1f / 32_768f

private fun lerp(a: Short, b: Short, t: Float): Float = (a + (b - a) * t) * PCM_SCALE
