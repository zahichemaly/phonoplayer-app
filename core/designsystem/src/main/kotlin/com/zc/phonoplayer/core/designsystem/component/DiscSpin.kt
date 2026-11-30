package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first

/** Rotation math for a record turning at 33⅓ rpm. */
internal object DiscSpin {
    /** One turn every 1.8 s: 60 s / 33⅓ turns. */
    const val TURN_MILLIS: Long = 1_800L

    /**
     * The angle after [elapsedNanos] of spinning from [angleDegrees], in
     * degrees in `[0, 360)`.
     *
     * [durationScale] is the system animator duration scale: 2 turns at half
     * speed, and 0 (animations off) holds the angle.
     */
    fun advance(
        angleDegrees: Float,
        elapsedNanos: Long,
        durationScale: Float,
        turnMillis: Long = TURN_MILLIS,
    ): Float {
        // `!(durationScale > 0f)` is also true for NaN.
        if (elapsedNanos <= 0L || turnMillis <= 0L || !(durationScale > 0f)) {
            return normalize(angleDegrees)
        }
        val turns = elapsedNanos / (turnMillis * NANOS_PER_MILLI * durationScale.toDouble())
        // Keep only the fraction of a turn so long gaps don't lose precision.
        val degrees = (turns % 1.0) * FULL_TURN
        return normalize((angleDegrees + degrees).toFloat())
    }

    fun normalize(angleDegrees: Float): Float {
        val wrapped = angleDegrees % FULL_TURN.toFloat()
        val positive = if (wrapped < 0f) wrapped + FULL_TURN.toFloat() else wrapped
        return if (positive >= FULL_TURN.toFloat()) 0f else positive
    }

    private const val FULL_TURN = 360.0
    private const val NANOS_PER_MILLI = 1_000_000.0
}

/**
 * The current angle of a disc's rotating layer. Read [angle] in the draw or
 * layer phase (for example in `graphicsLayer { }`) so turning the record
 * doesn't recompose anything.
 */
@Stable
internal class DiscSpinState(initialAngle: Float = 0f) {
    var angle: Float by mutableFloatStateOf(DiscSpin.normalize(initialAngle))
        private set

    /**
     * Turns the disc one frame at a time until the calling coroutine is
     * cancelled, which freezes it at its current angle. While the animator
     * duration scale is 0 it holds still and asks for no frames.
     */
    suspend fun spin() {
        val durationScale = currentCoroutineContext()[MotionDurationScale]
        var lastFrameNanos = NO_FRAME
        while (true) {
            val scale = durationScale?.scaleFactor ?: 1f
            if (scale <= 0f) {
                // Animations are off. Wait for them to come back, if the
                // platform reports changes; otherwise stay frozen.
                snapshotFlow { durationScale?.scaleFactor ?: 1f }.first { it > 0f }
                lastFrameNanos = NO_FRAME
                continue
            }
            withInfiniteAnimationFrameNanos { frameNanos ->
                if (lastFrameNanos != NO_FRAME) {
                    angle = DiscSpin.advance(angle, frameNanos - lastFrameNanos, scale)
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    private companion object {
        const val NO_FRAME = Long.MIN_VALUE
    }
}

/** A [DiscSpinState] that turns while [spinning] and freezes when it stops. */
@Composable
internal fun rememberDiscSpinState(spinning: Boolean): DiscSpinState {
    val state = remember { DiscSpinState() }
    LaunchedEffect(state, spinning) {
        if (spinning) state.spin()
    }
    return state
}
