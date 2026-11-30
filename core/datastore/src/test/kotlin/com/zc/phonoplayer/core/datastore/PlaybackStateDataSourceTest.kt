package com.zc.phonoplayer.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.SavedQueue
import com.zc.phonoplayer.core.model.SongId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.time.Duration.Companion.seconds

class PlaybackStateDataSourceTest {
    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val file: File by lazy { File(tmpFolder.root, "playback_state.preferences_pb") }

    private fun TestScope.dataStore(scope: CoroutineScope = backgroundScope): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })

    private val queue = SavedQueue(
        songIds = listOf(SongId(12), SongId(7), SongId(30)),
        currentIndex = 1,
        position = 83.seconds,
        shuffledOrder = listOf(2, 1, 0),
        source = QueueSource.Artist("Nova Reyes"),
    )

    @Test
    fun `nothing saved is no queue`() = runTest {
        assertNull(PlaybackStateDataSource(dataStore()).savedQueue())
    }

    @Test
    fun `saves the whole queue`() = runTest {
        val dataSource = PlaybackStateDataSource(dataStore())

        dataSource.saveQueue(queue)

        assertEquals(queue, dataSource.savedQueue())
    }

    @Test
    fun `saves every kind of source, and none`() = runTest {
        val dataSource = PlaybackStateDataSource(dataStore())
        val sources = listOf(QueueSource.Album("Night Ferry"), QueueSource.Album(null), QueueSource.AllSongs, null)

        sources.forEach { source ->
            dataSource.saveQueue(queue.copy(source = source))
            assertEquals(source, dataSource.savedQueue()?.source)
        }
    }

    @Test
    fun `a new queue replaces the shuffled order and source of the old one`() = runTest {
        val dataSource = PlaybackStateDataSource(dataStore())
        dataSource.saveQueue(queue)

        dataSource.saveQueue(SavedQueue(listOf(SongId(1)), currentIndex = 0, position = 0.seconds))

        val saved = dataSource.savedQueue()!!
        assertNull(saved.shuffledOrder)
        assertNull(saved.source)
    }

    @Test
    fun `moving on updates only the song and position`() = runTest {
        val dataSource = PlaybackStateDataSource(dataStore())
        dataSource.saveQueue(queue)

        dataSource.savePosition(currentIndex = 2, position = 5.seconds)

        assertEquals(queue.copy(currentIndex = 2, position = 5.seconds), dataSource.savedQueue())
    }

    @Test
    fun `clearing forgets the queue`() = runTest {
        val dataSource = PlaybackStateDataSource(dataStore())
        dataSource.saveQueue(queue)

        dataSource.clear()

        assertNull(dataSource.savedQueue())
    }

    @Test
    fun `the queue is still there after a restart`() = runTest {
        val firstLaunch = Job()
        PlaybackStateDataSource(dataStore(CoroutineScope(coroutineContext + firstLaunch))).saveQueue(queue)
        firstLaunch.cancelAndJoin()

        assertEquals(queue, PlaybackStateDataSource(dataStore()).savedQueue())
    }

    @Test
    fun `a queue that doesn't add up reads as none`() = runTest {
        val dataStore = dataStore()
        val dataSource = PlaybackStateDataSource(dataStore)
        dataSource.saveQueue(queue)

        dataStore.edit { it[intPreferencesKey("queue_current_index")] = 9 }
        assertNull(dataSource.savedQueue())

        dataSource.saveQueue(queue)
        dataStore.edit { it[stringPreferencesKey("queue_song_ids")] = "12,x,30" }
        assertNull(dataSource.savedQueue())

        dataSource.saveQueue(queue)
        dataStore.edit { it[stringPreferencesKey("queue_shuffled_order")] = "0,0,1" }
        assertNull(dataSource.savedQueue())
    }
}
