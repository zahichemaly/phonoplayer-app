package com.zc.phonoplayer.core.playback.effect

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.AudioProcessor.StreamMetadata
import com.zc.phonoplayer.dsp.GramophoneDsp
import com.zc.phonoplayer.dsp.GramophoneParams
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

class GramophoneAudioProcessorTest {

    @Test
    fun `while off, passes 16-bit audio through unchanged after the DSP's fixed delay`() {
        val processor = GramophoneAudioProcessor().apply { params = GramophoneParams(enabled = false) }
        processor.configure(AudioFormat(SAMPLE_RATE, CHANNELS, C.ENCODING_PCM_16BIT))
        processor.flush(StreamMetadata.DEFAULT)
        val input = stereoTone(frames = 4_096)

        processor.queueInput(input.toByteBuffer())
        val output = processor.output.toShorts()

        val lag = GramophoneDsp(SAMPLE_RATE, CHANNELS).latencyFrames * CHANNELS
        assertEquals(input.size, output.size)
        for (i in lag until input.size) {
            assertEquals("sample $i", input[i - lag], output[i])
        }
    }

    @Test
    fun `is active for 16-bit audio`() {
        val processor = GramophoneAudioProcessor()

        processor.configure(AudioFormat(SAMPLE_RATE, CHANNELS, C.ENCODING_PCM_16BIT))

        assertTrue(processor.isActive)
    }

    @Test
    fun `leaves other encodings alone`() {
        val processor = GramophoneAudioProcessor()

        processor.configure(AudioFormat(SAMPLE_RATE, CHANNELS, C.ENCODING_PCM_FLOAT))

        assertFalse(processor.isActive)
    }

    /** A 440 Hz tone at about -9 dBFS on the left, 660 Hz on the right. */
    private fun stereoTone(frames: Int): ShortArray = ShortArray(frames * CHANNELS) { i ->
        val frame = i / CHANNELS
        val hz = if (i % CHANNELS == 0) 440.0 else 660.0
        (sin(2 * PI * hz * frame / SAMPLE_RATE) * 12_000).roundToInt().toShort()
    }

    private fun ShortArray.toByteBuffer(): ByteBuffer =
        ByteBuffer.allocateDirect(size * 2).order(ByteOrder.nativeOrder()).apply {
            this@toByteBuffer.forEach(::putShort)
            flip()
        }

    private fun ByteBuffer.toShorts(): ShortArray {
        val shorts = order(ByteOrder.nativeOrder()).asShortBuffer()
        return ShortArray(shorts.remaining()).also(shorts::get)
    }

    private companion object {
        const val SAMPLE_RATE = 44_100
        const val CHANNELS = 2
    }
}
