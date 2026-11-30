package com.zc.phonoplayer.feature.player.components

import com.zc.phonoplayer.core.playback.RepeatMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.time.Duration

/** A position or length as `m:ss`, or `h:mm:ss` from an hour: "3:42", "1:02:07". */
internal fun Duration.toClockTime(locale: Locale = Locale.getDefault()): String =
    toComponents { hours, minutes, seconds, _ ->
        if (hours > 0) {
            String.format(locale, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(locale, "%d:%02d", minutes, seconds)
        }
    }

/** A sample rate in kHz as people write it: 44100 → "44.1", 48000 → "48". */
internal fun Int.toKilohertz(locale: Locale = Locale.getDefault()): String =
    NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 2 }.format(this / HZ_PER_KHZ)

/** A count with the locale's digit grouping: "1,284". */
internal fun Int.toCountText(locale: Locale = Locale.getDefault()): String =
    NumberFormat.getIntegerInstance(locale).format(this)

/** The mode after this one when Repeat is tapped: off, all, one, off. */
internal fun RepeatMode.next(): RepeatMode = when (this) {
    RepeatMode.Off -> RepeatMode.All
    RepeatMode.All -> RepeatMode.One
    RepeatMode.One -> RepeatMode.Off
}

private const val HZ_PER_KHZ = 1000.0
