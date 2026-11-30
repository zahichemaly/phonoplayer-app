package com.zc.phonoplayer.core.playback.mapper

import androidx.media3.common.MediaMetadata
import com.zc.phonoplayer.core.playback.QueueSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QueueSourceMapperTest {
    @Test
    fun `an album survives the trip through playlist metadata`() {
        val source = QueueSource.Album("Night Ferry")

        assertEquals(source, source.toPlaylistMetadata().toQueueSource())
    }

    @Test
    fun `an album without a title stays untitled`() {
        val source = QueueSource.Album(null)

        assertEquals(source, source.toPlaylistMetadata().toQueueSource())
    }

    @Test
    fun `an artist survives the trip through playlist metadata`() {
        val source = QueueSource.Artist("Nova Reyes")

        assertEquals(source, source.toPlaylistMetadata().toQueueSource())
    }

    @Test
    fun `an unknown artist stays unnamed`() {
        val source = QueueSource.Artist(null)

        assertEquals(source, source.toPlaylistMetadata().toQueueSource())
    }

    @Test
    fun `all songs survives the trip through playlist metadata`() {
        assertEquals(QueueSource.AllSongs, QueueSource.AllSongs.toPlaylistMetadata().toQueueSource())
    }

    @Test
    fun `a queue set by someone else has no source`() {
        assertNull(MediaMetadata.EMPTY.toQueueSource())
    }
}
