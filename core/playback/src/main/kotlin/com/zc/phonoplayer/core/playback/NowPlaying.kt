package com.zc.phonoplayer.core.playback

import com.zc.phonoplayer.core.model.Song

/**
 * The song in the player.
 *
 * @property isPlaying whether playback is meant to be running: `true` while
 *   playing and during the brief buffering between songs, `false` once paused
 *   or when the queue has ended. Discs spin and Pause shows while it's `true`.
 */
public data class NowPlaying(
    val song: Song,
    val isPlaying: Boolean,
)
