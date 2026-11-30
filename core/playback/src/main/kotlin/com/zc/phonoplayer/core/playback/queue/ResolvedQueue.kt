package com.zc.phonoplayer.core.playback.queue

import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId

/**
 * A queue a controller asked for, with the songs that are no longer in the
 * library left out.
 *
 * @property startIndex where to start in [songs], or `null` to start from the
 *   beginning at position 0: no start was asked for, or the start song is gone.
 */
internal data class ResolvedQueue(
    val songs: List<Song>,
    val startIndex: Int?,
)

/**
 * Turns [requested] song IDs (`null` for an item that isn't a song) into
 * [library] songs, keeping their order and duplicates, and moves
 * [requestedStartIndex] to the same song in the shorter list.
 */
internal fun resolveQueue(
    requested: List<SongId?>,
    requestedStartIndex: Int,
    library: Map<SongId, Song>,
): ResolvedQueue {
    val songs = ArrayList<Song>(requested.size)
    var startIndex: Int? = null
    requested.forEachIndexed { index, id ->
        val song = id?.let(library::get) ?: return@forEachIndexed
        if (index == requestedStartIndex) startIndex = songs.size
        songs += song
    }
    return ResolvedQueue(songs, startIndex)
}
