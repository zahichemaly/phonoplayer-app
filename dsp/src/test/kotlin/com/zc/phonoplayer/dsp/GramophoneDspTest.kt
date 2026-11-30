package com.zc.phonoplayer.dsp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

class GramophoneDspTest {

    private val fs = 48_000

    @Test
    fun bypassOutputsInputDelayedBitExact() {
        val dsp = GramophoneDsp(fs, 2).apply { params = GramophoneParams(enabled = false) }
        val input = whiteNoise(frames = fs, channels = 2, amp = 0.95)
        val output = input.copyOf().also { dsp.process(it, fs) }

        val lag = dsp.latencyFrames
        for (f in 0 until fs - lag) {
            for (ch in 0 until 2) {
                assertEquals(input[f * 2 + ch], output[(f + lag) * 2 + ch], 0f)
            }
        }
    }

    @Test
    fun zeroIntensityIsTransparent() {
        val dsp = GramophoneDsp(fs, 2).apply { params = GramophoneParams(intensity = 0f) }
        val input = sine(hz = 440.0, frames = fs, channels = 2, amp = 0.5)
        val output = input.copyOf().also { dsp.process(it, fs) }

        val lag = dsp.latencyFrames
        var maxError = 0.0
        for (i in 0 until (fs - lag) * 2) {
            maxError = maxOf(maxError, abs(output[i + lag * 2] - input[i]).toDouble())
        }
        assertTrue("max error $maxError", maxError < 1e-5)
    }

    @Test
    fun fullStrengthStaysFiniteAndInRange() {
        val everything = GramophoneParams(
            intensity = 1f, mono = 1f, tone = 1f, horn = 1f, drive = 1f,
            wow = 1f, hiss = 1f, crackle = 1f, rpm = 16f,
        )
        for (rate in intArrayOf(8_000, 44_100, 96_000, 192_000)) {
            for (channels in 1..2) {
                val dsp = GramophoneDsp(rate, channels).apply { params = everything }
                val buf = whiteNoise(frames = rate * 2, channels = channels, amp = 1.0)
                dsp.process(buf, rate * 2)
                for (v in buf) {
                    assertTrue("non-finite at $rate Hz", v.isFinite())
                    assertTrue("$v out of range at $rate Hz", abs(v) <= 1f)
                }
            }
        }
    }

    @Test
    fun fullMonoCancelsPureSideSignal() {
        val dsp = GramophoneDsp(fs, 2).apply {
            params = GramophoneParams(hiss = 0f, crackle = 0f, loudnessMatch = false)
        }
        val buf = sine(hz = 440.0, frames = fs, channels = 2, amp = 0.5, invertRight = true)
        dsp.process(buf, fs)
        assertTrue(rms(buf, fromFrame = fs / 2, channels = 2) < 1e-6)
    }

    @Test
    fun bandLimitRemovesLowFrequencies() {
        val narrow = GramophoneParams(
            tone = 1f, horn = 0f, drive = 0f, wow = 0f, hiss = 0f, crackle = 0f, loudnessMatch = false,
        )
        fun rmsAt(hz: Double): Double {
            val dsp = GramophoneDsp(fs, 1).apply { params = narrow }
            val buf = sine(hz = hz, frames = fs, channels = 1, amp = 0.5)
            dsp.process(buf, fs)
            return rms(buf, fromFrame = fs / 2, channels = 1)
        }
        val low = rmsAt(60.0)
        val mid = rmsAt(1_000.0)
        assertTrue("60 Hz $low vs 1 kHz $mid", low < mid * 0.01)
    }

    @Test
    fun noiseOnlyWhenEnabled() {
        val quiet = GramophoneDsp(fs, 1).apply { params = GramophoneParams(hiss = 0f, crackle = 0f) }
        val silent = FloatArray(fs).also { quiet.process(it, fs) }
        assertTrue(silent.all { abs(it) < 1e-12f })

        val noisy = GramophoneDsp(fs, 1).apply { params = GramophoneParams(hiss = 0.5f, crackle = 0.5f) }
        val hiss = FloatArray(fs).also { noisy.process(it, fs) }
        assertTrue(rms(hiss, fromFrame = 0, channels = 1) > 1e-3)
    }

    private fun sine(hz: Double, frames: Int, channels: Int, amp: Double, invertRight: Boolean = false) =
        FloatArray(frames * channels).also { buf ->
            for (f in 0 until frames) {
                val v = (amp * sin(2 * PI * hz * f / fs)).toFloat()
                for (ch in 0 until channels) buf[f * channels + ch] = if (invertRight && ch == 1) -v else v
            }
        }

    private fun whiteNoise(frames: Int, channels: Int, amp: Double): FloatArray {
        val random = Random(42)
        return FloatArray(frames * channels) { ((random.nextDouble() * 2 - 1) * amp).toFloat() }
    }

    private fun rms(buf: FloatArray, fromFrame: Int, channels: Int): Double {
        var sum = 0.0
        for (i in fromFrame * channels until buf.size) sum += buf[i].toDouble() * buf[i]
        return sqrt(sum / (buf.size - fromFrame * channels))
    }
}
