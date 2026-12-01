package com.zc.phonoplayer.feature.library.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged

/**
 * The height of the header items above a tab's rows (title, buttons, sort
 * chip), so the A–Z index can start below them. Each header item reports its
 * height with [headerItem]; the total doesn't change as the list scrolls, so
 * the strip stays put.
 *
 * It's saved with the screen: a list that comes back scrolled down (from
 * another tab, Now Playing, a rotation) has its header off screen, where it
 * can't be measured again.
 */
@Stable
internal class ListHeaderHeight {
    private val heights = mutableStateMapOf<String, Int>()

    /** The header items' total height in pixels; 0 until they're measured. */
    val total: Int
        get() = heights.values.sum()

    fun report(key: String, height: Int) {
        heights[key] = height
    }

    companion object {
        val Saver: Saver<ListHeaderHeight, Any> = mapSaver(
            save = { it.heights.toMap() },
            restore = { saved ->
                ListHeaderHeight().apply { saved.forEach { (key, height) -> heights[key] = height as Int } }
            },
        )
    }
}

@Composable
internal fun rememberListHeaderHeight(): ListHeaderHeight =
    rememberSaveable(saver = ListHeaderHeight.Saver) { ListHeaderHeight() }

/** Reports this header item's height to [headerHeight], as [key]. */
internal fun Modifier.headerItem(headerHeight: ListHeaderHeight, key: String): Modifier =
    onSizeChanged { headerHeight.report(key, it.height) }
