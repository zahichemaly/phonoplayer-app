package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.animation.core.EaseInOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.R
import com.zc.phonoplayer.core.designsystem.preview.PhonoPreviewSurface

/**
 * Three bars rising and falling: the "now playing" mark that takes the place
 * of a song's duration in lists. They move while [playing] and freeze where
 * they are when it turns `false`, like a paused record. They hold still when
 * the system animator duration scale is 0.
 *
 * Read by TalkBack as "Now playing". Heights change in the draw phase, so
 * the bars don't recompose while they move.
 */
@Composable
public fun PhonoEqualizerBars(
    playing: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val state = remember { EqualizerState() }
    LaunchedEffect(state, playing) {
        if (playing) state.animate()
    }
    val description = stringResource(R.string.phono_now_playing)
    Spacer(
        modifier = modifier
            .size(width = BarWidth * BAR_COUNT + BarGap * (BAR_COUNT - 1), height = MaxBarHeight)
            .semantics { contentDescription = description }
            .drawBehind {
                val barWidth = BarWidth.toPx()
                val step = barWidth + BarGap.toPx()
                val minHeight = MinBarHeight.toPx()
                val radius = CornerRadius(BarCorner.toPx())
                val elapsedNanos = state.elapsedNanos
                repeat(BAR_COUNT) { index ->
                    val height = minHeight + (size.height - minHeight) * EqualizerMotion.level(index, elapsedNanos)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(index * step, size.height - height),
                        size = Size(barWidth, height),
                        cornerRadius = radius,
                    )
                }
            },
    )
}

/** The bars' motion, from the canvas: each bar eases up for 0.9 s and down for 0.9 s, 0.3 s apart. */
internal object EqualizerMotion {
    const val HALF_CYCLE_NANOS: Long = 900_000_000L
    const val STAGGER_NANOS: Long = 300_000_000L

    /**
     * How high bar [index] stands after [elapsedNanos] of motion, from 0 (its
     * lowest) to 1 (full height). Bar `i` is `i × 0.3 s` ahead of the first.
     */
    fun level(index: Int, elapsedNanos: Long): Float {
        val period = 2 * HALF_CYCLE_NANOS
        val t = Math.floorMod(elapsedNanos + index * STAGGER_NANOS, period)
        val rising = if (t < HALF_CYCLE_NANOS) t else period - t
        return EaseInOut.transform(rising.toFloat() / HALF_CYCLE_NANOS)
    }
}

/** How long the bars have moved, in animation time. Read it in the draw phase. */
@Stable
internal class EqualizerState {
    var elapsedNanos: Long by mutableLongStateOf(0L)
        private set

    /** Moves the bars until cancelled, which freezes them. */
    suspend fun animate() {
        animateFrames { frameNanos, durationScale ->
            elapsedNanos += (frameNanos / durationScale).toLong()
        }
    }
}

private const val BAR_COUNT = 3
private val BarWidth = 3.dp
private val BarGap = 2.dp
private val BarCorner = 2.dp
private val MinBarHeight = 3.dp
private val MaxBarHeight = 14.dp

@PreviewLightDark
@Composable
private fun PhonoEqualizerBarsPreview() {
    PhonoPreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            PhonoEqualizerBars(playing = true)
            PhonoEqualizerBars(playing = false)
        }
    }
}
