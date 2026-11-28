package com.ufo.dossier.core.audio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OggOpusDecoderTest {
    @Test
    fun titleThemeDecodesToExactlySixtyFourSeconds() {
        val clip = decode("mus_title_theme.ogg")
        assertEquals(48_000, clip.sampleRate)
        assertEquals(64 * 48_000, clip.frameCount)
    }

    @Test
    fun investigationThemeDecodesToExactlyNinetySixSeconds() {
        val clip = decode("mus_investigation.ogg")
        assertEquals(96 * 48_000, clip.frameCount)
    }

    @Test
    fun decodedAudioIsNotSilent() {
        val clip = decode("mus_title_theme.ogg")
        assertTrue(clip.samples.any { it.toInt() != 0 })
    }

    private fun decode(name: String) = OggOpusDecoder.decode(loadAudioResource(name).use { it.readBytes() })
}
