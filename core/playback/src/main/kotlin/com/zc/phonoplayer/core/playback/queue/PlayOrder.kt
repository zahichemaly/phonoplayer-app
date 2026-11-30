package com.zc.phonoplayer.core.playback.queue

/** What a player's `getNextWindowIndex` returns after the last item. */
internal const val NO_INDEX: Int = -1

/**
 * The queue indices that play after [current], in order, following [next]
 * (the player's next index for an index, without repeat) until it runs out.
 * At most [limit] indices, so a cycle can't loop forever.
 */
internal fun playOrderAfter(current: Int, limit: Int, next: (Int) -> Int): List<Int> {
    val order = ArrayList<Int>()
    var index = next(current)
    while (index != NO_INDEX && order.size < limit) {
        order += index
        index = next(index)
    }
    return order
}

/** Every queue index in play order, from [first], following [next] like [playOrderAfter]. */
internal fun playOrderFrom(first: Int, limit: Int, next: (Int) -> Int): List<Int> =
    if (first == NO_INDEX) emptyList() else listOf(first) + playOrderAfter(first, limit - 1, next)

/**
 * [order] with the item that plays [from] songs after [current] moved to play
 * [to] songs after it. `null` when either position is outside what's left to play.
 */
internal fun movedAfterCurrent(order: List<Int>, current: Int, from: Int, to: Int): List<Int>? {
    val start = order.indexOf(current) + 1
    val remaining = order.size - start
    val valid = start > 0 && from in 0 until remaining && to in 0 until remaining
    return if (valid) order.toMutableList().apply { add(start + to, removeAt(start + from)) } else null
}
