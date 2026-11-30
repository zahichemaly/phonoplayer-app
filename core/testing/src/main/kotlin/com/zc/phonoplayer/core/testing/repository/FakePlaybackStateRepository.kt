package com.zc.phonoplayer.core.testing.repository

import com.zc.phonoplayer.core.data.repository.PlaybackStateRepository
import com.zc.phonoplayer.core.model.SavedQueue
import kotlin.time.Duration

/** A [PlaybackStateRepository] in memory, starting from [saved]. */
public class FakePlaybackStateRepository(
    saved: SavedQueue? = null,
) : PlaybackStateRepository {

    /** The queue as last saved. */
    public var saved: SavedQueue? = saved
        private set

    override suspend fun savedQueue(): SavedQueue? = saved

    override suspend fun saveQueue(queue: SavedQueue?) {
        saved = queue
    }

    override suspend fun savePosition(currentIndex: Int, position: Duration) {
        saved = saved
            ?.takeIf { currentIndex in it.songIds.indices }
            ?.copy(currentIndex = currentIndex, position = position)
    }
}
