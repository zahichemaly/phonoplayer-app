package com.zc.phonoplayer.dsp

/**
 * Settings for [GramophoneDsp].
 *
 * Every stage amount is 0..1. The strength a stage actually applies is
 * `stage amount × intensity`, so [intensity] is the one knob a listener needs and the
 * stage amounts define the character of the preset. At intensity 0 the effect is
 * transparent apart from a fixed 3 ms delay.
 */
data class GramophoneParams(
    /** false = bypass (dry signal), crossfaded over ~30 ms for clean A/B switching. */
    val enabled: Boolean = true,
    /** Master amount, 0 = clean, 1 = full preset. */
    val intensity: Float = 1f,
    /** How much the stereo image collapses to mono (acoustic records were mono). */
    val mono: Float = 1f,
    /** Bandwidth narrowing: 0.8 ≈ 220 Hz–3.7 kHz, 1.0 ≈ 400 Hz–2.5 kHz. */
    val tone: Float = 0.8f,
    /** Horn and soundbox resonances (mid-range "honk"). */
    val horn: Float = 0.6f,
    /** Needle and soundbox saturation. */
    val drive: Float = 0.35f,
    /** Wow (once per turn) and flutter (spring motor). 1.0 = 0.6% pitch deviation. */
    val wow: Float = 0.4f,
    /** Continuous shellac surface hiss. */
    val hiss: Float = 0.45f,
    /** Random crackle and pops, plus a scratch that ticks once per turn. */
    val crackle: Float = 0.4f,
    /** Disc speed. Sets the wow rate and the once-per-turn tick. */
    val rpm: Float = 78f,
    /** Keep the processed music at the same perceived loudness as the original. */
    val loudnessMatch: Boolean = true,
)
