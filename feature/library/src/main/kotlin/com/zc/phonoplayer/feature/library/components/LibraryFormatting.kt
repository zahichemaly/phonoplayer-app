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
