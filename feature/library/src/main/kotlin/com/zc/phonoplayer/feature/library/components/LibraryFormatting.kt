package com.zc.phonoplayer.feature.library.components

import java.text.NumberFormat
import java.util.Locale
import kotlin.time.Duration

/** A track length as `m:ss`, or `h:mm:ss` from an hour: "3:58", "1:02:07". */
internal fun Duration.toTrackTime(locale: Locale = Locale.getDefault()): String =
    toComponents { hours, minutes, seconds, _ ->
        if (hours > 0) {
            String.format(locale, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(locale, "%d:%02d", minutes, seconds)
        }
    }

/** A count with the locale's digit grouping: "1,284". */
internal fun Int.toCountText(locale: Locale = Locale.getDefault()): String =
    NumberFormat.getIntegerInstance(locale).format(this)

/**
 * A total length in whole hours and minutes, to the nearest minute, and at
 * least a minute when there's any music at all: 41:29 is 0 h 41 min, 72:30 is
 * 1 h 13 min.
 */
internal fun Duration.toHoursAndMinutes(): Pair<Int, Int> {
    val rounded = ((inWholeSeconds + HALF_MINUTE_SECONDS) / SECONDS_PER_MINUTE)
        .let { if (isPositive()) it.coerceAtLeast(1) else 0 }
    return (rounded / MINUTES_PER_HOUR).toInt() to (rounded % MINUTES_PER_HOUR).toInt()
}

private const val SECONDS_PER_MINUTE = 60L
private const val HALF_MINUTE_SECONDS = 30L
private const val MINUTES_PER_HOUR = 60L
