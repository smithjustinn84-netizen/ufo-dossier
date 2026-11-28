package com.ufo.dossier.core.audio

import java.io.BufferedInputStream
import java.io.InputStream
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem

/** Decoded interleaved stereo 16-bit PCM, held fully in memory. */
internal class PcmClip(val samples: ShortArray, val sampleRate: Int) {
    val frameCount: Int get() = samples.size / CHANNELS

    companion object {
        const val CHANNELS = 2

        /** Loads a PCM WAV (any rate, mono or stereo) through Java Sound and converts it to stereo 16-bit. */
        fun fromWav(stream: InputStream): PcmClip {
            AudioSystem.getAudioInputStream(BufferedInputStream(stream)).use { source ->
                val rate = source.format.sampleRate
                val target = AudioFormat(rate, 16, CHANNELS, true, false)
                val pcm = if (source.format.matches(target)) source else AudioSystem.getAudioInputStream(target, source)
                val bytes = pcm.readAllBytes()
                val samples = ShortArray(bytes.size / 2) { i ->
                    ((bytes[i * 2 + 1].toInt() shl 8) or (bytes[i * 2].toInt() and 0xFF)).toShort()
                }
                return PcmClip(samples, rate.toInt())
            }
        }
    }
}

internal fun loadAudioResource(name: String): InputStream =
    requireNotNull(PcmClip::class.java.getResourceAsStream("/$name")) { "Missing audio resource /$name" }
