package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EqualizerBarsTest {

    private val clock = BroadcastFrameClock()
    private val state = EqualizerState()

    @Test
    fun `a bar rises for 0_9 s, then falls for 0_9 s`() {
        assertEquals(0f, EqualizerMotion.level(index = 0, elapsedNanos = 0), TOLERANCE)
        assertEquals(0.5f, EqualizerMotion.level(index = 0, elapsedNanos = millis(450)), TOLERANCE)
        assertEquals(1f, EqualizerMotion.level(index = 0, elapsedNanos = millis(900)), TOLERANCE)
        assertEquals(0.5f, EqualizerMotion.level(index = 0, elapsedNanos = millis(1_350)), TOLERANCE)
        assertEquals(0f, EqualizerMotion.level(index = 0, elapsedNanos = millis(1_800)), TOLERANCE)
    }

    @Test
    fun `each bar is 0_3 s ahead of the one before`() {
        val first = EqualizerMotion.level(index = 0, elapsedNanos = millis(600))

        assertEquals(first, EqualizerMotion.level(index = 1, elapsedNanos = millis(300)), TOLERANCE)
        assertEquals(first, EqualizerMotion.level(index = 2, elapsedNanos = 0), TOLERANCE)
    }

    @Test
    fun `moves with each frame while playing`() = runTest {
        val animation = launch(clock) { state.animate() }

        frameAt(millis = 0)
        frameAt(millis = 450)

        assertEquals(millis(450), state.elapsedNanos)
        animation.cancel()
    }

    @Test
    fun `freezes where it is when paused`() = runTest {
        val animation = launch(clock) { state.animate() }
        frameAt(millis = 0)
        frameAt(millis = 450)

        animation.cancel()
        runCurrent()
        frameAt(millis = 5_000)

        assertEquals(millis(450), state.elapsedNanos)
    }

    @Test
    fun `moves at half speed when animations are scaled 2x`() = runTest {
        val slow = object : MotionDurationScale {
            override val scaleFactor: Float = 2f
        }
        val animation = launch(clock + slow) { state.animate() }

        frameAt(millis = 0)
        frameAt(millis = 900)

        assertEquals(millis(450), state.elapsedNanos)
        animation.cancel()
    }

    @Test
    fun `holds still when the animator duration scale is 0`() = runTest {
        val animationsOff = object : MotionDurationScale {
            override val scaleFactor: Float = 0f
        }
        val animation = launch(clock + animationsOff) { state.animate() }

        frameAt(millis = 0)
        frameAt(millis = 450)

        assertEquals(0L, state.elapsedNanos)
        animation.cancel()
    }

    private fun TestScope.frameAt(millis: Long) {
        runCurrent()
        clock.sendFrame(millis(millis))
        runCurrent()
    }

    private fun millis(millis: Long): Long = millis * 1_000_000L

    private companion object {
        const val TOLERANCE = 1e-4f
    }
}
