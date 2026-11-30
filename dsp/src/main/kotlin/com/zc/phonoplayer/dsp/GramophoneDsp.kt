package com.zc.phonoplayer.dsp

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Makes music sound as if it were played on an acoustic gramophone (78 rpm shellac).
 *
 * Signal path:
 * ```
 * input ─ wow & flutter (modulated delay) ─ collapse to mono ─ saturation
 *       ─ horn filter (band-limit + resonances) ─ loudness match ─┐
 * surface noise (hiss, crackle, pops, once-per-turn tick)         ├─ soft limiter ─ crossfade with dry ─ output
 *       ─ its own copy of the horn filter ─────────────────────────┘
 * ```
 * The noise is added after loudness matching so its level stays put while the music
 * gain adapts, and it goes through the horn filter so it sounds like it came out of
 * the same horn.
 *
 * [params] may be set from any thread. [process] and [reset] must be called from the
 * same (audio) thread.
 */
class GramophoneDsp(
    val sampleRate: Int,
    val channels: Int,
    seed: Long = 0x2545F4914F6CDD1DL,
) {
    init {
        require(sampleRate > 0) { "sampleRate must be positive" }
        require(channels > 0) { "channels must be positive" }
    }

    @Volatile
    var params: GramophoneParams = GramophoneParams()

    private val fs = sampleRate.toDouble()

    /** Fixed delay, in frames, between input and output, bypassed or not. */
    val latencyFrames: Int = (BASE_DELAY_SEC * fs).roundToInt().coerceAtLeast(4)

    // Delay lines holding the raw input, one per channel.
    private val ringSize = Integer.highestOneBit((RING_SEC * fs).toInt().coerceAtLeast(64)) shl 1
    private val mask = ringSize - 1
    private val ring = Array(channels) { FloatArray(ringSize) }
    private var writePos = 0
    private val wet = DoubleArray(channels)

    private val musicFilters = Array(channels) { HornFilter() }
    private val noiseFilter = HornFilter()
    private val dryWeighting = Array(channels) { LoudnessWeighting(fs) }
    private val wetWeighting = Array(channels) { LoudnessWeighting(fs) }

    // Effective stage strengths (amount × intensity), smoothed towards the params.
    private var primed = false
    private var width = 1.0
    private var tone = 0.0
    private var horn = 0.0
    private var drive = 0.0
    private var wow = 0.0
    private var hiss = 0.0
    private var crackle = 0.0
    private var configuredTone = Double.NaN
    private var configuredHorn = Double.NaN
    private var mix = 1.0

    private var rotationPhase = 0.0
    private var flutterPhase = 0.0

    private var rng = if (seed == 0L) 1L else seed
    private var crackleState = 0.0
    private var popState = 0.0
    private var tickState = 0.0
    private val crackleDecay = exp(-1.0 / (0.00025 * fs))
    private val popDecay = exp(-1.0 / (0.0015 * fs))
    private val tickDecay = exp(-1.0 / (0.0004 * fs))

    private var dryMeanSquare = 0.0
    private var wetMeanSquare = 0.0
    private var gain = 1.0
    private var gainTarget = 1.0

    /**
     * Processes [frames] interleaved frames of [buffer] in place, starting at frame
     * [offsetFrames]. Samples are floats in -1..1.
     */
    fun process(buffer: FloatArray, frames: Int, offsetFrames: Int = 0) {
        var done = 0
        while (done < frames) {
            val n = min(BLOCK_FRAMES, frames - done)
            processBlock(buffer, offsetFrames + done, n)
            done += n
        }
    }

    /** Clears audio history (delay lines, filter states, noise tails), for example after a seek. */
    fun reset() {
        for (line in ring) line.fill(0f)
        musicFilters.forEach { it.reset() }
        noiseFilter.reset()
        dryWeighting.forEach { it.reset() }
        wetWeighting.forEach { it.reset() }
        crackleState = 0.0
        popState = 0.0
        tickState = 0.0
    }

    private fun processBlock(buf: FloatArray, offsetFrames: Int, n: Int) {
        val p = params
        updateStages(p, n)

        val c = channels
        val mixTarget = if (p.enabled) 1.0 else 0.0
        val mixStep = 1.0 / (CROSSFADE_SEC * fs)

        val rotationHz = p.rpm.toDouble().coerceIn(MIN_RPM, MAX_RPM) / 60.0
        val rotationInc = rotationHz / fs
        val flutterInc = FLUTTER_HZ / fs
        val baseDelay = latencyFrames.toDouble()
        // A delay swinging by D seconds at f Hz bends pitch by about 2πfD.
        val wowDepth = min(WOW_MAX_DEVIATION * wow / (2 * PI * rotationHz) * fs, 0.8 * baseDelay)
        val flutterDepth = FLUTTER_MAX_DEVIATION * wow / (2 * PI * FLUTTER_HZ) * fs

        val hissAmp = HISS_MAX * hiss * SQRT3
        val crackleChance = CRACKLE_MAX_RATE * crackle / fs
        val popChance = POP_MAX_RATE * crackle / fs
        val tickAmp = TICK_MAX * crackle

        val k = 1 + 4 * drive
        val bias = 0.12 * drive // a little asymmetry adds even harmonics
        val tanhK = tanh(k)
        val tanhBias = tanh(k * bias)

        val gainFrom = gain
        val gainStep = (gainTarget - gainFrom) / n
        var dryAcc = 0.0
        var wetAcc = 0.0

        for (i in 0 until n) {
            val frame = (offsetFrames + i) * c

            rotationPhase += rotationInc
            var tick = false
            if (rotationPhase >= 1.0) {
                rotationPhase -= 1.0
                tick = true
            }
            flutterPhase += flutterInc
            if (flutterPhase >= 1.0) flutterPhase -= 1.0
            val rotationSin = sin(2 * PI * rotationPhase)

            // Wow & flutter: read the delay line at a slowly moving position.
            val delay = baseDelay + wowDepth * rotationSin + flutterDepth * sin(2 * PI * flutterPhase)
            val delayInt = delay.toInt()
            val delayFrac = delay - delayInt

            writePos = (writePos + 1) and mask
            var mid = 0.0
            for (ch in 0 until c) {
                val line = ring[ch]
                line[writePos] = buf[frame + ch]
                val v = readCubic(line, delayInt, delayFrac)
                wet[ch] = v
                mid += v
            }
            mid /= c

            // Surface noise, mono.
            if (crackle > 0.0) {
                if (next01() < crackleChance) {
                    val r = next01()
                    crackleState += randomSign() * (0.02 + 0.33 * r * r * r) * crackle
                }
                if (next01() < popChance) popState += randomSign() * (0.25 + 0.35 * next01()) * crackle
                if (tick) tickState += tickAmp * (0.85 + 0.3 * next01())
            }
            var rawNoise = crackleState + popState + tickState
            if (hissAmp > 0.0) rawNoise += nextBipolar() * hissAmp * (1 + 0.25 * rotationSin)
            crackleState *= crackleDecay
            popState *= popDecay
            tickState *= tickDecay
            val noise = noiseFilter.process(rawNoise)

            mix = if (abs(mixTarget - mix) <= mixStep) mixTarget else mix + if (mixTarget > mix) mixStep else -mixStep
            val g = gainFrom + gainStep * (i + 1)

            for (ch in 0 until c) {
                var x = mid + width * (wet[ch] - mid)
                if (drive > DRIVE_EPS) {
                    val saturated = (tanh(k * (x + bias)) - tanhBias) / tanhK
                    x += drive * (saturated - x)
                }
                x = musicFilters[ch].process(x + ANTI_DENORMAL)

                val dry = ring[ch][(writePos - latencyFrames) and mask].toDouble()
                val weightedDry = dryWeighting[ch].process(dry)
                val weightedWet = wetWeighting[ch].process(x)
                dryAcc += weightedDry * weightedDry
                wetAcc += weightedWet * weightedWet

                val y = softLimit(x * g + noise)
                buf[frame + ch] = when (mix) {
                    0.0 -> dry
                    1.0 -> y
                    else -> dry + (y - dry) * mix
                }.toFloat()
            }
        }

        gain = gainTarget
        updateLoudnessMatch(p, dryAcc / (n * c), wetAcc / (n * c), n)
    }

    private fun updateStages(p: GramophoneParams, n: Int) {
        val intensity = p.intensity.unit()
        val targetWidth = 1.0 - p.mono.unit() * intensity
        val targetTone = p.tone.unit() * intensity
        val targetHorn = p.horn.unit() * intensity
        val targetDrive = p.drive.unit() * intensity
        val targetWow = p.wow.unit() * intensity
        val targetHiss = p.hiss.unit() * intensity
        val targetCrackle = p.crackle.unit() * intensity

        if (!primed) {
            width = targetWidth
            tone = targetTone
            horn = targetHorn
            drive = targetDrive
            wow = targetWow
            hiss = targetHiss
            crackle = targetCrackle
            mix = if (p.enabled) 1.0 else 0.0
            primed = true
        } else {
            val step = n / (SMOOTHING_SEC * fs)
            width = approach(width, targetWidth, step)
            tone = approach(tone, targetTone, step)
            horn = approach(horn, targetHorn, step)
            drive = approach(drive, targetDrive, step)
            wow = approach(wow, targetWow, step)
            hiss = approach(hiss, targetHiss, step)
            crackle = approach(crackle, targetCrackle, step)
        }

        if (tone != configuredTone || horn != configuredHorn) {
            musicFilters.forEach { it.configure(fs, tone, horn) }
            noiseFilter.configure(fs, tone, horn)
            configuredTone = tone
            configuredHorn = horn
        }
    }

    private fun updateLoudnessMatch(p: GramophoneParams, dryBlock: Double, wetBlock: Double, n: Int) {
        val a = 1 - exp(-n / (LOUDNESS_TAU_SEC * fs))
        dryMeanSquare += a * (dryBlock - dryMeanSquare)
        wetMeanSquare += a * (wetBlock - wetMeanSquare)
        gainTarget = when {
            !p.loudnessMatch -> 1.0
            dryMeanSquare > SILENCE_MEAN_SQUARE && wetMeanSquare > 1e-12 ->
                sqrt(dryMeanSquare / wetMeanSquare).coerceIn(MIN_GAIN, MAX_GAIN)
            else -> gainTarget // hold through silence
        }
    }

    /** Catmull-Rom read [delayInt] + [frac] frames behind the write position. */
    private fun readCubic(line: FloatArray, delayInt: Int, frac: Double): Double {
        val i0 = writePos - delayInt
        val x0 = line[i0 and mask].toDouble()
        if (frac == 0.0) return x0
        val xm1 = line[(i0 + 1) and mask].toDouble()
        val x1 = line[(i0 - 1) and mask].toDouble()
        val x2 = line[(i0 - 2) and mask].toDouble()
        val c1 = 0.5 * (x1 - xm1)
        val c2 = xm1 - 2.5 * x0 + 2 * x1 - 0.5 * x2
        val c3 = 0.5 * (x2 - xm1) + 1.5 * (x0 - x1)
        return ((c3 * frac + c2) * frac + c1) * frac + x0
    }

    private fun nextLong(): Long {
        var x = rng
        x = x xor (x shl 13)
        x = x xor (x ushr 7)
        x = x xor (x shl 17)
        rng = x
        return x
    }

    private fun next01(): Double = (nextLong() ushr 11) * (1.0 / (1L shl 53))

    private fun nextBipolar(): Double = next01() * 2 - 1

    private fun randomSign(): Double = if (nextLong() < 0) -1.0 else 1.0

    private companion object {
        const val BLOCK_FRAMES = 256
        const val BASE_DELAY_SEC = 0.003
        const val RING_SEC = 0.012
        const val CROSSFADE_SEC = 0.03
        const val SMOOTHING_SEC = 0.15
        const val MIN_RPM = 16.0
        const val MAX_RPM = 90.0
        const val FLUTTER_HZ = 7.3
        const val WOW_MAX_DEVIATION = 0.006
        const val FLUTTER_MAX_DEVIATION = 0.0012
        const val HISS_MAX = 0.06
        const val CRACKLE_MAX_RATE = 45.0
        const val POP_MAX_RATE = 0.6
        const val TICK_MAX = 0.3
        const val LOUDNESS_TAU_SEC = 1.0
        const val MIN_GAIN = 0.5
        const val MAX_GAIN = 4.0
        const val SILENCE_MEAN_SQUARE = 1e-7
        const val LIMIT_KNEE = 0.8
        const val ANTI_DENORMAL = 1e-20
        const val DRIVE_EPS = 1e-4
        val SQRT3 = sqrt(3.0)

        fun Float.unit(): Double = coerceIn(0f, 1f).toDouble()

        fun approach(current: Double, target: Double, step: Double): Double =
            if (abs(target - current) <= step) target else current + if (target > current) step else -step

        fun softLimit(x: Double): Double {
            val a = abs(x)
            if (a <= LIMIT_KNEE) return x
            val y = LIMIT_KNEE + (1 - LIMIT_KNEE) * tanh((a - LIMIT_KNEE) / (1 - LIMIT_KNEE))
            return if (x < 0) -y else y
        }
    }
}

/** Band-limit (4th-order high- and low-pass) plus horn/soundbox resonances. */
internal class HornFilter {
    private val hp1 = Biquad()
    private val hp2 = Biquad()
    private val lp1 = Biquad()
    private val lp2 = Biquad()
    private val peaks = Array(RESONANCES.size) { Biquad() }
    private var toneOn = false
    private var hornOn = false

    fun configure(fs: Double, tone: Double, horn: Double) {
        toneOn = tone > EPS
        if (toneOn) {
            val highPassHz = HP_START_HZ * (HP_END_HZ / HP_START_HZ).pow(tone)
            val lowPassHz = min(LP_START_HZ * (LP_END_HZ / LP_START_HZ).pow(tone), 0.45 * fs)
            hp1.highpass(fs, highPassHz, BUTTERWORTH_Q1)
            hp2.highpass(fs, highPassHz, BUTTERWORTH_Q2)
            lp1.lowpass(fs, lowPassHz, BUTTERWORTH_Q1)
            lp2.lowpass(fs, lowPassHz, BUTTERWORTH_Q2)
        }
        hornOn = horn > EPS
        if (hornOn) {
            RESONANCES.forEachIndexed { i, r ->
                peaks[i].peaking(fs, min(r.hz, 0.45 * fs), r.q, r.gainDb * horn)
            }
        }
    }

    fun process(x: Double): Double {
        var y = x
        if (toneOn) y = lp2.process(lp1.process(hp2.process(hp1.process(y))))
        if (hornOn) for (peak in peaks) y = peak.process(y)
        return y
    }

    fun reset() {
        hp1.reset()
        hp2.reset()
        lp1.reset()
        lp2.reset()
        peaks.forEach { it.reset() }
    }

    private class Resonance(val hz: Double, val q: Double, val gainDb: Double)

    private companion object {
        const val EPS = 1e-4
        const val HP_START_HZ = 20.0
        const val HP_END_HZ = 400.0
        const val LP_START_HZ = 18_000.0
        const val LP_END_HZ = 2_500.0
        const val BUTTERWORTH_Q1 = 0.5411961
        const val BUTTERWORTH_Q2 = 1.3065630

        // First guesses at a horn gramophone's coloration, to be tuned by ear.
        val RESONANCES = arrayOf(
            Resonance(hz = 650.0, q = 1.4, gainDb = 5.0),
            Resonance(hz = 1_400.0, q = 2.0, gainDb = 7.0),
            Resonance(hz = 2_600.0, q = 3.0, gainDb = 5.0),
        )
    }
}

/** Rough ITU-R BS.1770 K-weighting, so loudness matching follows what the ear hears. */
internal class LoudnessWeighting(fs: Double) {
    private val shelf = Biquad().apply { highShelf(fs, 1_681.0, 4.0) }
    private val highPass = Biquad().apply { highpass(fs, 38.0, 0.5) }

    fun process(x: Double): Double = highPass.process(shelf.process(x))

    fun reset() {
        shelf.reset()
        highPass.reset()
    }
}
