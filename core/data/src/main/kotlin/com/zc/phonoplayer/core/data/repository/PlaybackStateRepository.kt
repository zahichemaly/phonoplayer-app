package com.zc.phonoplayer.core.data.repository

import com.zc.phonoplayer.core.model.SavedQueue
import kotlin.time.Duration

/**
 * The queue, its current song and the position, kept so playback can pick
 * up where it left off after the app or the device restarts.
 *
 * Saving never fails loudly: if the queue can't be written, the last saved
 * one stays.
 */
public interface PlaybackStateRepository {
    /** The queue as last saved, or `null` when there's none. */
    public suspend fun savedQueue(): SavedQueue?

    /** Saves [queue], or forgets the saved queue when it's `null`. */
    public suspend fun saveQueue(queue: SavedQueue?)

    /** Updates the saved queue's song and position, as playback moves on. */
    public suspend fun savePosition(currentIndex: Int, position: Duration)
}
