package com.zc.phonoplayer.core.playback

/**
 * What a queue was started from, for "Playing from …" on Now Playing and
 * "Next from …" on Queue.
 */
public sealed interface QueueSource {
    /** An album; [title] is `null` when the album has no title tag. */
    public data class Album(val title: String?) : QueueSource

    /** The whole Songs list. */
    public data object AllSongs : QueueSource
}
