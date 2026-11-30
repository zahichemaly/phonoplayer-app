package com.zc.phonoplayer.core.playback.queue

import androidx.media3.common.C
import androidx.media3.exoplayer.source.ShuffleOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class StartFirstShuffleOrderTest {

    @Test
    fun `a new queue starts with the start song and plays every song once`() {
        val order = StartFirstShuffleOrder(random = Random(1)).cloneAndSet(10, 4)

        val playOrder = order.playOrder()

        assertEquals(4, playOrder.first())
        assertEquals((0 until 10).toList(), playOrder.sorted())
    }

    @Test
    fun `shuffles the songs after the start song`() {
        val inOrder = listOf(4) + (0 until 10).filter { it != 4 }

        val orders = (1L..5L).map { seed ->
            StartFirstShuffleOrder(random = Random(seed)).cloneAndSet(10, 4).playOrder()
        }

        assertTrue(orders.any { it != inOrder })
        assertNotEquals(orders[0], orders[1])
    }

    @Test
    fun `without a start song the order is random but complete`() {
        val order = StartFirstShuffleOrder(random = Random(1)).cloneAndSet(6, C.INDEX_UNSET)

        assertEquals((0 until 6).toList(), order.playOrder().sorted())
        assertTrue(order is StartFirstShuffleOrder)
    }

    @Test
    fun `stays a start-first order when songs are added, moved or removed`() {
        val order = StartFirstShuffleOrder(random = Random(1)).cloneAndSet(5, 0)

        val changed = order.cloneAndInsert(5, 3).cloneAndMove(0, 2, 4).cloneAndRemove(1, 2)

        assertTrue(changed is StartFirstShuffleOrder)
        assertEquals((0 until 7).toList(), changed.playOrder().sorted())
        assertEquals(2, changed.cloneAndSet(7, 2).firstIndex)
    }

    @Test
    fun `starting with the current song keeps it first`() {
        val order = StartFirstShuffleOrder.startingWith(firstIndex = 3, length = 8, random = Random(7))

        assertEquals(3, order.firstIndex)
        assertEquals((0 until 8).toList(), order.playOrder().sorted())
    }

    @Test
    fun `an order built from a play order plays in that order`() {
        val order = StartFirstShuffleOrder.inPlayOrder(listOf(3, 0, 4, 1, 2), random = Random(1))

        assertEquals(listOf(3, 0, 4, 1, 2), order.playOrder())
    }

    @Test
    fun `a saved order is used for the next queue of its length`() {
        val saved = listOf(2, 0, 3, 1)
        val current = StartFirstShuffleOrder(length = 0, random = Random(1))

        val order = StartFirstShuffleOrder.withNextQueueOrder(current, saved).cloneAndSet(4, 0)

        assertEquals(saved, order.playOrder())
    }

    @Test
    fun `a saved order is used once`() {
        val saved = listOf(2, 0, 3, 1)
        val restored = StartFirstShuffleOrder.withNextQueueOrder(StartFirstShuffleOrder(), saved).cloneAndSet(4, 0)

        val next = restored.cloneAndSet(4, 3)

        assertEquals(3, next.playOrder().first())
    }

    @Test
    fun `a saved order is ignored for a queue of another length`() {
        val order = StartFirstShuffleOrder.withNextQueueOrder(StartFirstShuffleOrder(), listOf(1, 0)).cloneAndSet(5, 4)

        assertEquals(4, order.playOrder().first())
        assertEquals((0 until 5).toList(), order.playOrder().sorted())
    }

    @Test
    fun `an empty queue has no songs`() {
        val order = StartFirstShuffleOrder().cloneAndClear()

        assertEquals(0, order.length)
        assertEquals(C.INDEX_UNSET, order.firstIndex)
    }

    /** The song indices in the order they play, following the order from its first song. */
    private fun ShuffleOrder.playOrder(): List<Int> {
        val first = firstIndex.takeIf { it != C.INDEX_UNSET }
        return generateSequence(first) { index -> getNextIndex(index).takeIf { it != C.INDEX_UNSET } }.toList()
    }
}
