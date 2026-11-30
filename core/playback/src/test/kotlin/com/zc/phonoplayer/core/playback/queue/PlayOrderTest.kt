package com.zc.phonoplayer.core.playback.queue

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayOrderTest {
    /** A shuffled play order 3, 0, 4, 1, 2 over five songs, as a player's next-index function. */
    private val shuffled = listOf(3, 0, 4, 1, 2)
    private val nextShuffled = { index: Int -> shuffled.getOrNull(shuffled.indexOf(index) + 1) ?: NO_INDEX }
    private val nextInOrder = { index: Int -> if (index < 4) index + 1 else NO_INDEX }

    @Test
    fun `the songs after the current one follow the player's next index`() {
        assertEquals(listOf(4, 1, 2), playOrderAfter(current = 0, limit = 5, next = nextShuffled))
        assertEquals(listOf(3, 4), playOrderAfter(current = 2, limit = 5, next = nextInOrder))
    }

    @Test
    fun `nothing follows the last song`() {
        assertEquals(emptyList<Int>(), playOrderAfter(current = 2, limit = 5, next = nextShuffled))
    }

    @Test
    fun `a looping next index stops at the limit`() {
        val loop = { index: Int -> (index + 1) % 3 }

        assertEquals(listOf(1, 2, 0), playOrderAfter(current = 0, limit = 3, next = loop))
    }

    @Test
    fun `the whole order starts from the first song`() {
        assertEquals(shuffled, playOrderFrom(first = 3, limit = 5, next = nextShuffled))
        assertEquals(emptyList<Int>(), playOrderFrom(first = NO_INDEX, limit = 5, next = nextShuffled))
    }

    @Test
    fun `moving after the current song reorders only what's left to play`() {
        // Current is 0; up next is 4, 1, 2. Move 2 (up next position 2) to the front.
        assertEquals(listOf(3, 0, 2, 4, 1), movedAfterCurrent(shuffled, current = 0, from = 2, to = 0))
        // And 4 (position 0) to the end.
        assertEquals(listOf(3, 0, 1, 2, 4), movedAfterCurrent(shuffled, current = 0, from = 0, to = 2))
    }

    @Test
    fun `positions outside what's left to play are ignored`() {
        assertNull(movedAfterCurrent(shuffled, current = 0, from = 3, to = 0))
        assertNull(movedAfterCurrent(shuffled, current = 0, from = 0, to = -1))
        assertNull(movedAfterCurrent(shuffled, current = 9, from = 0, to = 1))
    }
}
