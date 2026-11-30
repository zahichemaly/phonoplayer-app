package com.zc.phonoplayer.dsp

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Minimal WAV reader/writer for the offline renderer. */
internal object Wav {

    /** Interleaved float samples in -1..1. */
    class Audio(val sampleRate: Int, val channels: Int, val samples: FloatArray) {
        val frames: Int get() = samples.size / channels
    }

    private const val FORMAT_PCM = 1
    private const val FORMAT_FLOAT = 3
    private const val FORMAT_EXTENSIBLE = 0xFFFE

    /** Reads 8/16/24/32-bit integer PCM or 32-bit float WAV, including WAVE_FORMAT_EXTENSIBLE. */
    fun read(file: File): Audio {
        val buf = ByteBuffer.wrap(file.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
        require(buf.remaining() >= 12 && tag(buf, 0) == "RIFF" && tag(buf, 8) == "WAVE") { "${file.name} is not a WAV file" }

        var format = -1
        var channels = 0
        var sampleRate = 0
        var bits = 0
        var dataOffset = -1
        var dataSize = 0
        var pos = 12
        while (pos + 8 <= buf.limit()) {
            val id = tag(buf, pos)
            val size = buf.getInt(pos + 4)
            val body = pos + 8
            when (id) {
                "fmt " -> {
                    format = buf.getShort(body).toInt() and 0xFFFF
                    channels = buf.getShort(body + 2).toInt()
                    sampleRate = buf.getInt(body + 4)
                    bits = buf.getShort(body + 14).toInt()
                    if (format == FORMAT_EXTENSIBLE && size >= 26) format = buf.getShort(body + 24).toInt() and 0xFFFF
                }
                "data" -> {
                    dataOffset = body
                    dataSize = minOf(size.toLong() and 0xFFFFFFFFL, (buf.limit() - body).toLong()).toInt()
                }
            }
            pos = body + size + (size and 1) // chunks are padded to even sizes
        }
        require(format != -1 && dataOffset >= 0) { "${file.name}: missing fmt or data chunk" }
        require(channels > 0 && sampleRate > 0) { "${file.name}: bad format header" }

        val bytesPerSample = bits / 8
        val count = dataSize / bytesPerSample / channels * channels
        val samples = FloatArray(count)
        for (i in 0 until count) {
            val at = dataOffset + i * bytesPerSample
            samples[i] = when {
                format == FORMAT_FLOAT && bits == 32 -> buf.getFloat(at)
                format == FORMAT_PCM && bits == 16 -> buf.getShort(at) / 32_768f
                format == FORMAT_PCM && bits == 24 -> {
                    val v = (buf.get(at).toInt() and 0xFF) or
                        ((buf.get(at + 1).toInt() and 0xFF) shl 8) or
                        (buf.get(at + 2).toInt() shl 16)
                    v / 8_388_608f
                }
                format == FORMAT_PCM && bits == 32 -> buf.getInt(at) / 2_147_483_648f
                format == FORMAT_PCM && bits == 8 -> ((buf.get(at).toInt() and 0xFF) - 128) / 128f
                else -> throw IllegalArgumentException("${file.name}: unsupported WAV format $format, $bits-bit")
            }
        }
        return Audio(sampleRate, channels, samples)
    }

    /** Writes 16-bit PCM. */
    fun write16(file: File, audio: Audio) {
        val dataSize = audio.samples.size * 2
        val buf = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)
        buf.put("RIFF".toByteArray()).putInt(36 + dataSize).put("WAVE".toByteArray())
        buf.put("fmt ".toByteArray()).putInt(16)
            .putShort(FORMAT_PCM.toShort())
            .putShort(audio.channels.toShort())
            .putInt(audio.sampleRate)
            .putInt(audio.sampleRate * audio.channels * 2)
            .putShort((audio.channels * 2).toShort())
            .putShort(16)
        buf.put("data".toByteArray()).putInt(dataSize)
        for (s in audio.samples) buf.putShort(Math.round(s * 32_768f).coerceIn(-32_768, 32_767).toShort())
        file.absoluteFile.parentFile?.mkdirs()
        file.writeBytes(buf.array())
    }

    private fun tag(buf: ByteBuffer, at: Int): String =
        String(ByteArray(4) { buf.get(at + it) }, Charsets.US_ASCII)
}
