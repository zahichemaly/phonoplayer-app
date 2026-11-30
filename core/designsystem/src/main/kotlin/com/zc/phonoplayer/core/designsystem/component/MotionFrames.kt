package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first

/**
 * Calls [onFrame] on every frame until the calling coroutine is cancelled,
 * with the nanoseconds since the previous frame and the system animator
 * duration scale. The first frame, and the first after animations come back
 * on, only set the baseline. While the scale is 0 (animations off) it asks
 * for no frames and [onFrame] isn't called.
 *
 * For endless motion that follows the music: run it while playing and cancel
 * it on pause, which freezes whatever [onFrame] drives.
 */
internal suspend fun animateFrames(onFrame: (elapsedNanos: Long, durationScale: Float) -> Unit) {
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
            if (lastFrameNanos != NO_FRAME) onFrame(frameNanos - lastFrameNanos, scale)
            lastFrameNanos = frameNanos
        }
    }
}

private const val NO_FRAME = Long.MIN_VALUE
