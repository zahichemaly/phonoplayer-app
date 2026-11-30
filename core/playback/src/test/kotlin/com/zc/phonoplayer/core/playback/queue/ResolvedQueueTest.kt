package com.zc.phonoplayer.core.playback.queue

import androidx.media3.common.C
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.testing.data.testSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ResolvedQueueTest {

    private val library: Map<SongId, Song> = listOf(testSong(1), testSong(2), testSong(3)).associateBy(Song::id)

    @Test
    fun `keeps the requested order and duplicates`() {
        val queue = resolveQueue(ids(3, 1, 3), requestedStartIndex = 0, library)

        assertEquals(listOf(3L, 1L, 3L), queue.songs.map { it.id.value })
        assertEquals(0, queue.startIndex)
    }

    @Test
    fun `leaves out songs no longer in the library and keeps the start on the same song`() {
        val queue = resolveQueue(ids(9, 1, 8, 2), requestedStartIndex = 3, library)

        assertEquals(listOf(1L, 2L), queue.songs.map { it.id.value })
        assertEquals(1, queue.startIndex)
    }

    @Test
    fun `starts from the beginning when the start song is gone`() {
        val queue = resolveQueue(ids(1, 9, 2), requestedStartIndex = 1, library)

        assertEquals(listOf(1L, 2L), queue.songs.map { it.id.value })
        assertNull(queue.startIndex)
    }

    @Test
    fun `starts from the beginning when no start was asked for`() {
        val queue = resolveQueue(ids(1, 2), requestedStartIndex = C.INDEX_UNSET, library)

        assertNull(queue.startIndex)
    }

    @Test
    fun `leaves out items that aren't songs`() {
        val queue = resolveQueue(listOf(null, SongId(2)), requestedStartIndex = 1, library)

        assertEquals(listOf(2L), queue.songs.map { it.id.value })
        assertEquals(0, queue.startIndex)
    }

    private fun ids(vararg ids: Long): List<SongId?> = ids.map(::SongId)
}
