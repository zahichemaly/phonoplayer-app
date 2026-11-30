package com.zc.phonoplayer.feature.player.queue

import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.playback.RepeatMode

internal sealed interface QueueUiState {
    /** Nothing is queued; the screen closes. */
    data object Empty : QueueUiState

    /**
     * The current song and what plays after it.
     *
     * @property upNext in play order; a song can be queued twice, so each item has its own key.
     */
    data class Ready(
        val current: Song,
        val isPlaying: Boolean,
        val upNext: List<QueueItem>,
        val source: QueueSource?,
        val shuffleEnabled: Boolean,
        val repeatMode: RepeatMode,
    ) : QueueUiState
}

/** A song in the up-next list, with a key that stays unique when a song is queued more than once. */
internal data class QueueItem(
    val key: String,
    val song: Song,
)

/** Keys each song by its ID and how many times it has come up so far. */
internal fun List<Song>.toQueueItems(): List<QueueItem> {
    val seen = HashMap<Long, Int>()
    return map { song ->
        val occurrence = seen.merge(song.id.value, 1) { count, one -> count + one } ?: 1
        QueueItem(key = "${song.id.value}:$occurrence", song = song)
    }
}
