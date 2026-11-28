package com.ufo.dossier.core.audio

import io.github.jaredmdobson.concentus.OpusDecoder
import java.io.ByteArrayOutputStream

/**
 * Decodes an Ogg Opus file (the score in `res/raw/mus_*.ogg`) to [PcmClip] at 48 kHz stereo.
 *
 * Java Sound can't read Opus, so this reads the Ogg pages itself and hands each packet to
 * Concentus, a pure-Java Opus decoder. The output is trimmed to exactly what the encoder fed
 * in: the header's pre-skip comes off the front, and the end stops at the last page's granule
 * position. Without the trim, every loop would pick up a gap of encoder padding.
 */
internal object OggOpusDecoder {
    private const val OPUS_RATE = 48_000
    private const val MAX_FRAME_SAMPLES = 5_760 // 120 ms at 48 kHz, the largest Opus packet.
    private const val PAGE_HEADER_SIZE = 27
    private const val LACING_CONTINUES = 255

    fun decode(bytes: ByteArray): PcmClip {
        val packets = mutableListOf<ByteArray>()
        var lastGranule = 0L
        val pending = ByteArrayOutputStream()
        var offset = 0
        while (offset + PAGE_HEADER_SIZE <= bytes.size) {
            require(bytes.ascii(offset, 4) == "OggS") { "Bad Ogg page at byte $offset" }
            val granule = bytes.leLong(offset + 6)
            val segmentCount = bytes[offset + 26].toInt() and 0xFF
            var dataOffset = offset + PAGE_HEADER_SIZE + segmentCount
            for (i in 0 until segmentCount) {
                val lacing = bytes[offset + PAGE_HEADER_SIZE + i].toInt() and 0xFF
                pending.write(bytes, dataOffset, lacing)
                dataOffset += lacing
                // A lacing value of 255 means the packet continues in the next segment (maybe the next page).
                if (lacing < LACING_CONTINUES) {
                    packets += pending.toByteArray()
                    pending.reset()
                }
            }
            if (granule >= 0) lastGranule = granule
            offset = dataOffset
        }

        val head = packets.firstOrNull() ?: error("Empty Ogg stream")
        require(head.ascii(0, 8) == "OpusHead") { "Not an Ogg Opus stream" }
        val channels = head[9].toInt() and 0xFF
        val preSkip = head.leShort(10)
        require(channels == 1 || channels == 2) { "Unsupported Opus channel count $channels" }

        val decoder = OpusDecoder(OPUS_RATE, channels)
        val frame = ShortArray(MAX_FRAME_SAMPLES * channels)
        val totalFrames = (lastGranule - preSkip).coerceAtLeast(0).toInt()
        val out = ShortArray(totalFrames * PcmClip.CHANNELS)
        var skip = preSkip
        var written = 0
        // packets[0] is OpusHead and packets[1] is OpusTags; audio starts at packets[2].
        for (packet in packets.drop(2)) {
            if (written >= totalFrames) break
            val decoded = decoder.decode(packet, 0, packet.size, frame, 0, MAX_FRAME_SAMPLES, false)
            val dropped = minOf(skip, decoded)
            skip -= dropped
            val keep = minOf(decoded - dropped, totalFrames - written)
            for (f in 0 until keep) {
                val src = (dropped + f) * channels
                val left = frame[src]
                val right = if (channels == 2) frame[src + 1] else left
                out[(written + f) * 2] = left
                out[(written + f) * 2 + 1] = right
            }
            written += keep
        }
        val samples = if (written == totalFrames) out else out.copyOf(written * PcmClip.CHANNELS)
        return PcmClip(samples, OPUS_RATE)
    }

    private fun ByteArray.ascii(at: Int, length: Int): String =
        if (at + length <= size) String(this, at, length, Charsets.US_ASCII) else ""

    private fun ByteArray.leShort(at: Int): Int = (this[at].toInt() and 0xFF) or ((this[at + 1].toInt() and 0xFF) shl 8)

    private fun ByteArray.leLong(at: Int): Long {
        var value = 0L
        for (i in 7 downTo 0) value = (value shl 8) or (this[at + i].toLong() and 0xFF)
        return value
    }
}
