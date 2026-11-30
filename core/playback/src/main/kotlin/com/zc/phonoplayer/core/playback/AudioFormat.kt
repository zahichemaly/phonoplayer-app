package com.zc.phonoplayer.core.playback

/**
 * The current song's audio format, as decoded by the player.
 *
 * @property codec a short codec name such as "FLAC", "MP3" or "AAC", or `null` when unknown.
 * @property sampleRateHz the sample rate, or `null` when unknown.
 */
public data class AudioFormat(
    val codec: String?,
    val sampleRateHz: Int?,
)
