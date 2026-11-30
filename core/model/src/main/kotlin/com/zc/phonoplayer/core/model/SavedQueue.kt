package com.zc.phonoplayer.core.model

import kotlin.time.Duration

/**
 * The queue as it was when the app last saved it, to pick up where the
 * person left off.
 *
 * @property songIds the queue in its own order, not shuffled. Never empty.
 * @property currentIndex the song in [songIds] that was playing or paused.
 * @property position how far into that song.
 * @property shuffledOrder the order the queue was playing in while shuffle
 *   was on, as indices into [songIds] (each exactly once); `null` when shuffle
 *   was off.
 * @property source what the queue was started from, or `null` when unknown.
 */
public data class SavedQueue(
    val songIds: List<SongId>,
    val currentIndex: Int,
    val position: Duration,
    val shuffledOrder: List<Int>? = null,
    val source: QueueSource? = null,
) {
    init {
        require(songIds.isNotEmpty()) { "A saved queue has at least one song" }
        require(currentIndex in songIds.indices) { "currentIndex $currentIndex is outside ${songIds.indices}" }
        require(shuffledOrder == null || shuffledOrder.sorted() == songIds.indices.toList()) {
            "shuffledOrder must list each index of songIds once"
        }
    }
}
