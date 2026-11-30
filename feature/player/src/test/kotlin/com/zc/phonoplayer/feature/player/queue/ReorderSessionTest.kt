package com.zc.phonoplayer.feature.player.queue

import com.zc.phonoplayer.core.testing.data.testSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ReorderSessionTest {
    private val items = (1L..4L).map { testSong(id = it) }.toQueueItems()
    private val session = ReorderSession(items)

    @Test
    fun `a drag across three rows is one move`() {
        val key = items[0].key
        session.start(key)

        session.move(key, items[1].key)
        session.move(key, items[2].key)
        session.move(key, items[3].key)

        assertEquals(0 to 3, session.finish(key))
        assertEquals(listOf(items[1], items[2], items[3], items[0]), session.items)
    }

    @Test
    fun `a row dropped where it started is no move`() {
        val key = items[1].key
        session.start(key)
        session.move(key, items[2].key)
        // And back: the row that's now where it began is items[2].
        session.move(key, items[2].key)

        assertNull(session.finish(key))
    }

    @Test
    fun `rows that aren't songs can't be swapped with`() {
        assertFalse(session.move(items[0].key, "header"))
        assertEquals(items, session.items)
    }
}
