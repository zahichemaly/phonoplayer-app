package com.zc.phonoplayer.core.playback

import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.Song

/**
 * The queue around the current song.
 *
 * @property upNext the songs after the current one, in the order they play:
 *   the shuffled order while [shuffleEnabled]. It ends at the end of the
 *   queue, even when [repeatMode] would start it again.
 * @property next the song that plays after the current one ends or is
 *   skipped: the first of [upNext], or the first of the queue again when
 *   [repeatMode] is [RepeatMode.All] and this is the last song.
 * @property source what the queue was started from, or `null` when unknown.
 */
public data class QueueState(
    val upNext: List<Song>,
    val next: Song?,
    val source: QueueSource?,
    val shuffleEnabled: Boolean,
    val repeatMode: RepeatMode,
) {
    public companion object {
        /** Nothing queued. */
        public val Empty: QueueState = QueueState(
            upNext = emptyList(),
            next = null,
            source = null,
            shuffleEnabled = false,
            repeatMode = RepeatMode.Off,
        )
    }
}
