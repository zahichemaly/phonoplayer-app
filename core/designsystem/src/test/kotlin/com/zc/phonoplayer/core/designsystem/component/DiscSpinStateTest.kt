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
class DiscSpinStateTest {

    private val clock = BroadcastFrameClock()
    private val state = DiscSpinState()

    @Test
    fun `turns with each frame while spinning`() = runTest {
        val spin = launch(clock) { state.spin() }

        frameAt(millis = 0)
        frameAt(millis = 450)

        assertEquals(90f, state.angle, TOLERANCE)
        spin.cancel()
    }

    @Test
    fun `freezes at its current angle when it stops`() = runTest {
        val spin = launch(clock) { state.spin() }
        frameAt(millis = 0)
        frameAt(millis = 450)

        spin.cancel()
        runCurrent()
        frameAt(millis = 5_000)

        assertEquals(90f, state.angle, TOLERANCE)
    }

    @Test
    fun `resumes from the frozen angle without jumping`() = runTest {
        val first = launch(clock) { state.spin() }
        frameAt(millis = 0)
        frameAt(millis = 450)
        first.cancel()
        runCurrent()

        val second = launch(clock) { state.spin() }
        frameAt(millis = 60_000) // first frame after resuming only sets the baseline
        assertEquals(90f, state.angle, TOLERANCE)
        frameAt(millis = 60_450)

        assertEquals(180f, state.angle, TOLERANCE)
        second.cancel()
    }

    @Test
    fun `stays still when the animator duration scale is 0`() = runTest {
        val animationsOff = object : MotionDurationScale {
            override val scaleFactor: Float = 0f
        }
        val spin = launch(clock + animationsOff) { state.spin() }

        frameAt(millis = 0)
        frameAt(millis = 450)
        frameAt(millis = 900)

        assertEquals(0f, state.angle, TOLERANCE)
        spin.cancel()
    }

    private fun TestScope.frameAt(millis: Long) {
        runCurrent()
        clock.sendFrame(millis * 1_000_000L)
        runCurrent()
    }

    private companion object {
        const val TOLERANCE = 0.01f
    }
}
