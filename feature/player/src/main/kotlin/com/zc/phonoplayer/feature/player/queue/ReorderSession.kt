package com.zc.phonoplayer.feature.player.queue

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The up-next list while it's being reordered: it follows a drag row by row,
 * and works out the one move to report when the row is dropped, so the
 * player's queue changes once per drag.
 */
@Stable
internal class ReorderSession(items: List<QueueItem>) {
    var items: List<QueueItem> by mutableStateOf(items)
        private set

    private var dragFrom: Int? = null

    /**
     * Moves the row with [fromKey] to where the row with [toKey] is. `false`
     * when either key isn't a song row (the card or the section header).
     */
    fun move(fromKey: Any, toKey: Any): Boolean {
        val from = indexOf(fromKey)
        val to = indexOf(toKey)
        val moved = from >= 0 && to >= 0
        if (moved) items = items.toMutableList().apply { add(to, removeAt(from)) }
        return moved
    }

    /** The row with [key] was picked up. */
    fun start(key: Any) {
        dragFrom = indexOf(key)
    }

    /** The row with [key] was dropped: the move to make, or `null` when it's back where it started. */
    fun finish(key: Any): Pair<Int, Int>? {
        val from = dragFrom
        dragFrom = null
        val to = indexOf(key)
        val start = from?.takeIf { it >= 0 && to >= 0 && it != to }
        return start?.let { it to to }
    }

    private fun indexOf(key: Any): Int = items.indexOfFirst { it.key == key }
}
