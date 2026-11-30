package com.zc.phonoplayer.core.data.repository

import com.zc.phonoplayer.core.datastore.PlaybackStateDataSource
import com.zc.phonoplayer.core.model.SavedQueue
import java.io.IOException
import javax.inject.Inject
import kotlin.time.Duration

/** The playback state, saved on the device with DataStore. */
internal class DataStorePlaybackStateRepository @Inject constructor(
    private val dataSource: PlaybackStateDataSource,
) : PlaybackStateRepository {

    override suspend fun savedQueue(): SavedQueue? = dataSource.savedQueue()

    override suspend fun saveQueue(queue: SavedQueue?) = save {
        if (queue == null) dataSource.clear() else dataSource.saveQueue(queue)
    }

    override suspend fun savePosition(currentIndex: Int, position: Duration) =
        save { dataSource.savePosition(currentIndex, position) }

    /** A write that fails (disk full, storage gone) is dropped: the last saved state stays. */
    private suspend fun save(write: suspend () -> Unit) {
        try {
            write()
        } catch (ignored: IOException) {
            // Playback goes on; the next save tries again.
        }
    }
}
