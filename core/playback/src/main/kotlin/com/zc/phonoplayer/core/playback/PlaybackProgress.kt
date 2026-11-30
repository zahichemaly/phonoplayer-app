package com.zc.phonoplayer.core.playback

import kotlin.time.Duration

/**
 * How far into the current song playback is.
 *
 * @property duration the song's length, or [Duration.ZERO] while unknown.
 */
public data class PlaybackProgress(
    val position: Duration,
    val duration: Duration,
) {
    /** [position] as a fraction of [duration], from 0 to 1; 0 while the duration is unknown. */
    public val fraction: Float
        get() = if (duration.isPositive()) (position / duration).toFloat().coerceIn(0f, 1f) else 0f

    public companion object {
        /** Nothing played yet. */
        public val Zero: PlaybackProgress = PlaybackProgress(Duration.ZERO, Duration.ZERO)
    }
}
