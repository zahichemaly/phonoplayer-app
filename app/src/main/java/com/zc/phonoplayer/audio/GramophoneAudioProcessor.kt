package com.zc.phonoplayer.audio

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.zc.phonoplayer.dsp.GramophoneDsp
import com.zc.phonoplayer.dsp.GramophoneParams
import java.nio.ByteBuffer
import kotlin.math.roundToInt

/**
 * Runs [GramophoneDsp] inside ExoPlayer's audio sink, on decoded 16-bit PCM, just before
 * it reaches the AudioTrack. It works the same for every file format and every output
 * (speaker, wired, Bluetooth).
 *
 * The processor always stays in the chain. "Off" is handled inside the DSP as a
 * crossfaded bypass, because adding or removing processors at runtime causes dropouts.
 */
@OptIn(UnstableApi::class)
class GramophoneAudioProcessor : BaseAudioProcessor() {

    /** Read on the playback thread, written from the UI. */
    @Volatile
    var params: GramophoneParams = GramophoneParams()

    private var dsp: GramophoneDsp? = null
    private var scratch = FloatArray(0)

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        // DefaultAudioSink converts integer PCM to 16-bit before custom processors unless
        // float output is enabled, which this app doesn't do. Anything else passes through.
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) return AudioFormat.NOT_SET
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val samples = inputBuffer.remaining() / 2
        if (samples == 0) return
        val format = inputAudioFormat
        val dsp = dsp ?: GramophoneDsp(format.sampleRate, format.channelCount).also { dsp = it }

        if (scratch.size < samples) scratch = FloatArray(samples)
        val buf = scratch
        for (i in 0 until samples) buf[i] = inputBuffer.getShort() / 32_768f

        dsp.params = params
        dsp.process(buf, samples / format.channelCount)

        val output = replaceOutputBuffer(samples * 2)
        for (i in 0 until samples) {
            output.putShort((buf[i] * 32_768f).roundToInt().coerceIn(-32_768, 32_767).toShort())
        }
        output.flip()
    }

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        // Called on seeks and when a new format becomes active.
        val format = inputAudioFormat
        val current = dsp
        dsp = when {
            format == AudioFormat.NOT_SET -> null
            current != null && current.sampleRate == format.sampleRate && current.channels == format.channelCount ->
                current.also { it.reset() }
            else -> GramophoneDsp(format.sampleRate, format.channelCount)
        }
    }

    override fun onReset() {
        dsp = null
        scratch = FloatArray(0)
    }
}
