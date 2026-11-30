package com.zc.phonoplayer.core.playback.queue

import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.SavedQueue
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import kotlin.time.Duration

/**
 * A saved queue brought back, with the songs no longer in the library left out.
 *
 * @property startIndex the song in [songs] to pick up from.
 * @property position where in that song.
 * @property shuffledOrder the saved shuffled order, as indices into [songs],
 *   or `null` when the queue wasn't shuffled.
 */
internal data class RestoredQueue(
    val songs: List<Song>,
    val startIndex: Int,
    val position: Duration,
    val shuffledOrder: List<Int>?,
    val source: QueueSource?,
)

/**
 * Brings back [saved] with the songs still in [library], or `null` when none
 * of them are.
 *
 * It picks up from the saved song at the saved position. If that song is
 * gone, it picks up from the start of the next one still there, in the order
 * the queue was playing in. A position past the end of the song (the file
 * was replaced) starts the song again.
 */
internal fun restoreQueue(saved: SavedQueue, library: Map<SongId, Song>): RestoredQueue? {
    // Where each saved index ends up in the restored queue; -1 for a song that's gone.
    val newIndex = IntArray(saved.songIds.size) { -1 }
    val songs = ArrayList<Song>(saved.songIds.size)
    saved.songIds.forEachIndexed { index, id ->
        val song = library[id] ?: return@forEachIndexed
        newIndex[index] = songs.size
        songs += song
    }
    if (songs.isEmpty()) return null

    val playOrder = saved.shuffledOrder ?: saved.songIds.indices.toList()
    val currentAt = playOrder.indexOf(saved.currentIndex)
    val fromCurrent = playOrder.drop(currentAt) + playOrder.take(currentAt)
    val start = fromCurrent.first { newIndex[it] >= 0 }
    val startSong = songs[newIndex[start]]
    val position = when {
        start != saved.currentIndex -> Duration.ZERO
        startSong.duration.isPositive() && saved.position >= startSong.duration -> Duration.ZERO
        else -> saved.position
    }
    return RestoredQueue(
        songs = songs,
        startIndex = newIndex[start],
        position = position,
        shuffledOrder = saved.shuffledOrder?.map { newIndex[it] }?.filter { it >= 0 },
        source = saved.source,
    )
}
