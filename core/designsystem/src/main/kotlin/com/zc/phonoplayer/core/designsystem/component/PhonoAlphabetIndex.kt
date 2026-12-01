package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.zc.phonoplayer.core.designsystem.R
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface
import kotlin.math.roundToInt

/**
 * An A–Z index down the side of a long list. Touch a letter, or drag along
 * the strip, to jump: [onLetterSelect] gets the position in [letters] of the
 * letter under the finger each time it changes, never a dimmed one (it moves
 * on to the next letter that has items). While touched, a brass bubble shows
 * the letter beside the finger, with a light tick on each change.
 *
 * The letters share the height they're given, getting smaller on short
 * screens. Screen readers treat the strip as one control: swipe up or down to
 * move between letters.
 */
@Composable
public fun PhonoAlphabetIndex(
    letters: List<PhonoIndexLetter>,
    onLetterSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val currentLetters by rememberUpdatedState(letters)
    val currentOnSelect by rememberUpdatedState(onLetterSelect)
    val touch = remember { IndexTouch() }
    val select: (Int) -> Unit = remember(touch, haptics) {
        { target ->
            currentLetters.nearestEnabled(target)?.let { letter ->
                if (letter != touch.touched) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                touch.touched = letter
                touch.current = letter
                currentOnSelect(letter)
            }
        }
    }
    BoxWithConstraints(
        modifier = modifier
            .width(PhonoAlphabetIndexWidth)
            .fillMaxHeight()
            .dragToSelect(touch, letterCount = { currentLetters.size }, select = select)
            .indexSemantics(
                description = stringResource(R.string.phono_alphabet_index),
                letters = letters,
                current = touch.current,
                select = { target ->
                    select(target)
                    touch.touched = null
                },
            ),
    ) {
        val cell = if (letters.isEmpty()) 0.dp else maxHeight / letters.size
        val fontSize = with(LocalDensity.current) { min(cell * LETTER_FILL, MaxLetterSize).toSp() }
        LetterColumn(letters = letters, highlighted = touch.touched, fontSize = fontSize)
        touch.touched?.let { letter -> LetterBubble(label = letters[letter].label, centerY = { touch.touchY }) }
    }
}

/** How wide the strip is; lists leave this much room at the end for it. */
public val PhonoAlphabetIndexWidth: Dp = 24.dp

/** What the strip remembers about the finger. */
@Stable
private class IndexTouch {
    /** The letter under the finger while it's down. */
    var touched by mutableStateOf<Int?>(null)

    /** Where the finger is, for the bubble. */
    var touchY by mutableFloatStateOf(0f)

    /** The letter last jumped to, for screen readers. */
    var current by mutableStateOf<Int?>(null)
}

/** Picks the letter under the finger as it goes down and as it drags, until it lifts. */
private fun Modifier.dragToSelect(
    touch: IndexTouch,
    letterCount: () -> Int,
    select: (Int) -> Unit,
): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown()
        down.consume()
        var y = down.position.y
        do {
            touch.touchY = y
            val count = letterCount()
            if (count > 0) select((y / size.height * count).toInt().coerceIn(0, count - 1))
            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
            change.consume()
            y = change.position.y
        } while (change.pressed)
        touch.touched = null
    }
}

/**
 * One adjustable control for screen readers, in place of the letters inside
 * it: swipe up or down to move between letters.
 */
private fun Modifier.indexSemantics(
    description: String,
    letters: List<PhonoIndexLetter>,
    current: Int?,
    select: (Int) -> Unit,
): Modifier = clearAndSetSemantics {
    val last = (letters.size - 1).coerceAtLeast(0)
    val position = current ?: letters.indexOfFirst { it.enabled }.coerceAtLeast(0)
    contentDescription = description
    letters.getOrNull(position)?.let { stateDescription = it.label }
    progressBarRangeInfo = ProgressBarRangeInfo(
        current = position.toFloat(),
        range = 0f..last.coerceAtLeast(1).toFloat(),
        steps = (letters.size - 2).coerceAtLeast(0),
    )
    setProgress { target ->
        select(target.roundToInt().coerceIn(0, last))
        true
    }
}

/** The letters, sharing the height; the [highlighted] one in brass, dimmed ones faint. */
@Composable
private fun LetterColumn(
    letters: List<PhonoIndexLetter>,
    highlighted: Int?,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val style = MaterialTheme.typography.labelSmall.copy(
        fontSize = fontSize,
        lineHeight = fontSize,
        letterSpacing = 0.sp,
        fontWeight = FontWeight.Bold,
    )
    Column(modifier = modifier.fillMaxHeight()) {
        letters.forEachIndexed { index, letter ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val color = when {
                    index == highlighted -> MaterialTheme.colorScheme.primary
                    letter.enabled -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = DIMMED_ALPHA)
                }
                Text(text = letter.label, color = color, style = style, maxLines = 1)
            }
        }
    }
}

/** The big brass letter beside the finger, centered on [centerY] and clear of the strip. */
@Composable
private fun LetterBubble(
    label: String,
    centerY: () -> Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .offset {
                // Centered on the strip's middle, then moved left by half the
                // bubble, the gap and half the strip, so it sits clear of it.
                IntOffset(
                    x = -(BubbleSize / 2 + BubbleGap + PhonoAlphabetIndexWidth / 2).roundToPx(),
                    y = (centerY() - BubbleSize.toPx() / 2).roundToInt(),
                )
            }
            // Wider than the strip it's drawn from, so it ignores the strip's width.
            .requiredSize(BubbleSize)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

/** The enabled letter at [target], or the next one down, or failing that the nearest one up. */
private fun List<PhonoIndexLetter>.nearestEnabled(target: Int): Int? =
    (target until size).firstOrNull { this[it].enabled } ?: (target downTo 0).firstOrNull { this[it].enabled }

private val MaxLetterSize = 11.dp
private val BubbleSize = 56.dp
private val BubbleGap = 16.dp

/** How much of a letter's share of the height the letter itself fills. */
private const val LETTER_FILL = 0.8f
private const val DIMMED_ALPHA = 0.35f

@PreviewLightDark
@Composable
private fun PhonoAlphabetIndexPreview() {
    PhonoPreviewSurface {
        Box(modifier = Modifier.height(360.dp)) {
            PhonoAlphabetIndex(
                letters = listOf("#").plus(('A'..'Z').map(Char::toString)).plus("…")
                    .map { PhonoIndexLetter(it, enabled = it !in setOf("Q", "X", "Z")) },
                onLetterSelect = {},
            )
        }
    }
}
