package com.zc.phonoplayer.core.playback.queue

import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.SavedQueue
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.testing.data.testSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class RestoredQueueTest {

    private val songs = (1L..5L).map { testSong(it, duration = 3.minutes) }
    private val library = songs.associateBy(Song::id)

    private fun saved(
        currentIndex: Int,
        position: Duration = 42.seconds,
        shuffledOrder: List<Int>? = null,
    ) = SavedQueue(
        songIds = songs.map(Song::id),
        currentIndex = currentIndex,
        position = position,
        shuffledOrder = shuffledOrder,
        source = QueueSource.Album("Night Ferry"),
    )

    @Test
    fun `brings the queue back at the saved song and position`() {
        val restored = restoreQueue(saved(currentIndex = 2), library)!!

        assertEquals(songs, restored.songs)
        assertEquals(2, restored.startIndex)
        assertEquals(42.seconds, restored.position)
        assertEquals(QueueSource.Album("Night Ferry"), restored.source)
    }

    @Test
    fun `leaves out songs no longer in the library and keeps the place`() {
        val withoutFirst = library - SongId(1)

        val restored = restoreQueue(saved(currentIndex = 2), withoutFirst)!!

        assertEquals(songs.drop(1), restored.songs)
        assertEquals(1, restored.startIndex)
        assertEquals(42.seconds, restored.position)
    }

    @Test
    fun `picks up from the start of the next song when the saved one is gone`() {
        val restored = restoreQueue(saved(currentIndex = 2), library - SongId(3))!!

        assertEquals(SongId(4), restored.songs[restored.startIndex].id)
        assertEquals(Duration.ZERO, restored.position)
    }

    @Test
    fun `the next song is the next one in the shuffled order`() {
        val shuffled = listOf(4, 2, 0, 3, 1)

        val restored = restoreQueue(saved(currentIndex = 2, shuffledOrder = shuffled), library - SongId(3))!!

        // Song 3 (index 2) is gone; next in the shuffled order is index 0, song 1.
        assertEquals(SongId(1), restored.songs[restored.startIndex].id)
    }

    @Test
    fun `wraps round to the first song still there when the rest are gone`() {
        val onlyFirst = mapOf(SongId(1) to songs[0])

        val restored = restoreQueue(saved(currentIndex = 3), onlyFirst)!!

        assertEquals(listOf(songs[0]), restored.songs)
        assertEquals(0, restored.startIndex)
    }

    @Test
    fun `keeps the shuffled order, renumbered for the songs still there`() {
        val shuffled = listOf(4, 2, 0, 3, 1)

        val restored = restoreQueue(saved(currentIndex = 4, shuffledOrder = shuffled), library - SongId(3))!!

        // Index 2 is gone; 3 and 4 move down one.
        assertEquals(listOf(3, 0, 2, 1), restored.shuffledOrder)
    }

    @Test
    fun `a position past the end of the song starts it again`() {
        val restored = restoreQueue(saved(currentIndex = 0, position = 5.minutes), library)!!

        assertEquals(Duration.ZERO, restored.position)
    }

    @Test
    fun `nothing comes back when every song is gone`() {
        assertNull(restoreQueue(saved(currentIndex = 0), emptyMap()))
    }
}
