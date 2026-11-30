package com.zc.phonoplayer.core.playback.queue

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.source.ShuffleOrder
import androidx.media3.exoplayer.source.ShuffleOrder.DefaultShuffleOrder
import java.util.Random

/**
 * A random shuffle order that starts with the song playback starts from.
 *
 * ExoPlayer's [DefaultShuffleOrder] plays from the start song to the end of a
 * random order, which skips every song that landed before it. When a queue is
 * set, ExoPlayer asks for a new order through [cloneAndSet] with the start
 * index; this order puts that song first and the rest in random order, so the
 * whole queue plays. Every copy is a [StartFirstShuffleOrder] too.
 *
 * To bring back a saved shuffled queue in the order it was playing, set
 * [withNextQueueOrder] just before the queue: the next queue of that length
 * gets the saved order instead of a random one.
 */
@OptIn(UnstableApi::class)
internal class StartFirstShuffleOrder private constructor(
    private val order: ShuffleOrder,
    private val random: Random,
    /** The order for the next queue set, if it has this many songs; used once. */
    private val nextQueueOrder: List<Int>? = null,
) : ShuffleOrder {

    /** A random order of [length] songs. */
    constructor(length: Int = 0, random: Random = Random()) :
        this(DefaultShuffleOrder(length, random.nextLong()), random)

    override fun getLength(): Int = order.length

    override fun getNextIndex(index: Int): Int = order.getNextIndex(index)

    override fun getPreviousIndex(index: Int): Int = order.getPreviousIndex(index)

    override fun getLastIndex(): Int = order.lastIndex

    override fun getFirstIndex(): Int = order.firstIndex

    override fun cloneAndInsert(insertionIndex: Int, insertionCount: Int): ShuffleOrder =
        wrap(order.cloneAndInsert(insertionIndex, insertionCount))

    override fun cloneAndRemove(indexFrom: Int, indexToExclusive: Int): ShuffleOrder =
        wrap(order.cloneAndRemove(indexFrom, indexToExclusive))

    override fun cloneAndMove(indexFrom: Int, indexToExclusive: Int, newIndexFrom: Int): ShuffleOrder =
        wrap(order.cloneAndMove(indexFrom, indexToExclusive, newIndexFrom))

    override fun cloneAndClear(): ShuffleOrder = wrap(order.cloneAndClear())

    override fun cloneAndSet(insertionCount: Int, startIndex: Int): ShuffleOrder = when {
        nextQueueOrder?.size == insertionCount -> inPlayOrder(nextQueueOrder, random)
        startIndex in 0 until insertionCount -> startingWith(startIndex, insertionCount, random)
        else -> StartFirstShuffleOrder(insertionCount, random)
    }

    private fun wrap(order: ShuffleOrder): ShuffleOrder = StartFirstShuffleOrder(order, random)

    companion object {
        /** A random order of [length] songs that starts with [firstIndex]. */
        fun startingWith(firstIndex: Int, length: Int, random: Random = Random()): StartFirstShuffleOrder {
            require(firstIndex in 0 until length) { "firstIndex $firstIndex is outside 0 until $length" }
            val rest = (0 until length).filter { it != firstIndex }.shuffled(random)
            val shuffled = IntArray(length)
            shuffled[0] = firstIndex
            rest.forEachIndexed { i, index -> shuffled[i + 1] = index }
            return StartFirstShuffleOrder(DefaultShuffleOrder(shuffled, random.nextLong()), random)
        }

        /** An order that plays the queue's indices as [playOrder] lists them. */
        fun inPlayOrder(playOrder: List<Int>, random: Random = Random()): StartFirstShuffleOrder =
            StartFirstShuffleOrder(DefaultShuffleOrder(playOrder.toIntArray(), random.nextLong()), random)

        /**
         * [current] as it is, except that the next queue set with as many
         * songs as [playOrder] plays in [playOrder], not a new random order.
         */
        fun withNextQueueOrder(
            current: ShuffleOrder,
            playOrder: List<Int>,
            random: Random = Random(),
        ): StartFirstShuffleOrder = StartFirstShuffleOrder(current, random, nextQueueOrder = playOrder)
    }
}
