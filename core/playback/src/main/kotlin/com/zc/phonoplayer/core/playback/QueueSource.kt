package com.zc.phonoplayer.core.playback

/**
 * What a queue was started from, for "Playing from …" on Now Playing and
 * "Next from …" on Queue.
 */
public sealed interface QueueSource {
    /** An album; [title] is `null` when the album has no title tag. */
    public data class Album(val title: String?) : QueueSource

    /** An artist's songs; [name] is `null` when the songs have no artist tag. */
    public data class Artist(val name: String?) : QueueSource

    /** The whole Songs list. */
    public data object AllSongs : QueueSource
}
