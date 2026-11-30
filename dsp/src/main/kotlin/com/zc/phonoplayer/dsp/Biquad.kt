package com.zc.phonoplayer.dsp

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Second-order IIR filter (transposed direct form II) with coefficients from the
 * RBJ Audio EQ Cookbook. Coefficients can change between calls without resetting state.
 */
internal class Biquad {
    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0
    private var z1 = 0.0
    private var z2 = 0.0

    fun process(x: Double): Double {
        val y = b0 * x + z1
        z1 = b1 * x - a1 * y + z2
        z2 = b2 * x - a2 * y
        return y
    }

    fun reset() {
        z1 = 0.0
        z2 = 0.0
    }

    fun lowpass(fs: Double, f: Double, q: Double) {
        val w = 2 * PI * f / fs
        val c = cos(w)
        val alpha = sin(w) / (2 * q)
        set(b0 = (1 - c) / 2, b1 = 1 - c, b2 = (1 - c) / 2, a0 = 1 + alpha, a1 = -2 * c, a2 = 1 - alpha)
    }

    fun highpass(fs: Double, f: Double, q: Double) {
        val w = 2 * PI * f / fs
        val c = cos(w)
        val alpha = sin(w) / (2 * q)
        set(b0 = (1 + c) / 2, b1 = -(1 + c), b2 = (1 + c) / 2, a0 = 1 + alpha, a1 = -2 * c, a2 = 1 - alpha)
    }

    fun peaking(fs: Double, f: Double, q: Double, gainDb: Double) {
        val a = 10.0.pow(gainDb / 40)
        val w = 2 * PI * f / fs
        val c = cos(w)
        val alpha = sin(w) / (2 * q)
        set(
            b0 = 1 + alpha * a, b1 = -2 * c, b2 = 1 - alpha * a,
            a0 = 1 + alpha / a, a1 = -2 * c, a2 = 1 - alpha / a,
        )
    }

    fun highShelf(fs: Double, f: Double, gainDb: Double) {
        val a = 10.0.pow(gainDb / 40)
        val w = 2 * PI * f / fs
        val c = cos(w)
        val alpha = sin(w) / 2 * sqrt(2.0) // shelf slope S = 1
        val sa = 2 * sqrt(a) * alpha
        set(
            b0 = a * ((a + 1) + (a - 1) * c + sa),
            b1 = -2 * a * ((a - 1) + (a + 1) * c),
            b2 = a * ((a + 1) + (a - 1) * c - sa),
            a0 = (a + 1) - (a - 1) * c + sa,
            a1 = 2 * ((a - 1) - (a + 1) * c),
            a2 = (a + 1) - (a - 1) * c - sa,
        )
    }

    private fun set(b0: Double, b1: Double, b2: Double, a0: Double, a1: Double, a2: Double) {
        this.b0 = b0 / a0
        this.b1 = b1 / a0
        this.b2 = b2 / a0
        this.a1 = a1 / a0
        this.a2 = a2 / a0
    }
}
