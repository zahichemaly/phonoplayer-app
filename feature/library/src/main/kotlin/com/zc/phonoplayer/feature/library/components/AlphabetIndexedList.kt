package com.zc.phonoplayer.feature.library.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoAlphabetIndex
import com.zc.phonoplayer.core.designsystem.component.PhonoAlphabetIndexWidth
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBarsDefaults
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme

/**
 * A tab's list with the A–Z index down its end edge when there are [letters]
 * (the list is sorted by name). The strip runs from below the header items
 * ([headerHeight]) to above the floating bars. [content], the list, gets the
 * room to leave at its end for the strip (0 without one); its header items
 * keep their full width with [extendEnd].
 *
 * @param onJump scrolls to the item at this position among the list's rows
 *   (not counting the header items).
 */
@Composable
internal fun AlphabetIndexedList(
    letters: ListLetters?,
    headerHeight: ListHeaderHeight,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (endRoom: Dp) -> Unit,
) {
    Box(modifier = modifier) {
        content(if (letters != null) IndexRoom else 0.dp)
        // Until the header is measured, the strip would start at the top, over the header.
        if (letters != null && headerHeight.total > 0) {
            val header = with(LocalDensity.current) { headerHeight.total.toDp() }
            val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            PhonoAlphabetIndex(
                letters = letters.letters,
                onLetterSelect = { letter -> letters.startOf(letter)?.let(onJump) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(
                        end = StripEndPadding,
                        top = PhonoTheme.spacing.medium + header,
                        bottom = navigationBar + PhonoFloatingBarsDefaults.ContentBottomPadding,
                    ),
            )
        }
    }
}

/**
 * Lets a header item keep the list's full width when the list leaves [extra]
 * room at its end for the A–Z index, so the title, buttons and sort chip line
 * up with the other tabs.
 */
internal fun Modifier.extendEnd(extra: Dp): Modifier = if (extra == 0.dp) {
    this
} else {
    layout { measurable, constraints ->
        val extraPx = extra.roundToPx()
        val placeable = measurable.measure(
            constraints.copy(minWidth = constraints.minWidth + extraPx, maxWidth = constraints.maxWidth + extraPx),
        )
        // Placed from the start edge, so the extra width reaches into the room at the end.
        layout(constraints.maxWidth, placeable.height) { placeable.placeRelative(0, 0) }
    }
}

/** The strip's distance from the screen edge. */
private val StripEndPadding = 8.dp

/** What a list leaves at its end for the strip, on top of its usual margin. */
private val IndexRoom = PhonoAlphabetIndexWidth
