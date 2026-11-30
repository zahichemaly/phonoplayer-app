package com.zc.phonoplayer.core.playback

import com.zc.phonoplayer.core.model.Song
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

/**
 * Plays music. ViewModels use this; the player itself lives in the playback
 * service, so playback continues when the app is in the background.
 *
 * Commands return at once and run in order. Starting playback replaces the
 * whole queue.
 */
public interface PlaybackController {
    /**
     * The current song and whether it's playing, or `null` while nothing is
     * queued. It doesn't change with the position; see [progress].
     */
    public val nowPlaying: StateFlow<NowPlaying?>

    /**
     * The current song's position and duration. While something plays and
     * this is collected it updates about four times a second; otherwise it
     * changes only on events such as a seek or a new song.
     */
    public val progress: StateFlow<PlaybackProgress>

    /**
     * Plays [songs] from [startIndex], keeping shuffle on or off as it is.
     * With shuffle on, the other songs follow in random order.
     */
    public fun play(songs: List<Song>, startIndex: Int)

    /** Turns shuffle off and plays [songs] in order from the first. */
    public fun playInOrder(songs: List<Song>)

    /** Turns shuffle on and plays [songs] in random order, from a random song. */
    public fun shuffle(songs: List<Song>)

    /** Pauses while playing; otherwise plays, from the start again if the queue had ended. */
    public fun togglePlayPause()

    public fun skipToNext()

    /** Goes to the previous song, or back to the start of this one when it's a few seconds in. */
    public fun skipToPrevious()

    public fun seekTo(position: Duration)
}
