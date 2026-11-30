package com.zc.phonoplayer.core.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

class DiscSpinTest {

    @Test
    fun `one turn takes 1_8 seconds`() {
        assertEquals(90f, DiscSpin.advance(0f, millis(450), durationScale = 1f), TOLERANCE)
        assertEquals(180f, DiscSpin.advance(0f, millis(900), durationScale = 1f), TOLERANCE)
        assertEquals(0f, DiscSpin.advance(0f, millis(1_800), durationScale = 1f), TOLERANCE)
    }

    @Test
    fun `turns 33 and a third times a minute`() {
        // 33⅓ whole turns leave the record a third of a turn further on.
        val angle = DiscSpin.advance(0f, millis(60_000), durationScale = 1f)

        assertEquals(120f, angle, TOLERANCE)
    }

    @Test
    fun `continues from the current angle`() {
        assertEquals(130f, DiscSpin.advance(40f, millis(450), durationScale = 1f), TOLERANCE)
    }

    @Test
    fun `wraps the angle into 0 to 360`() {
        assertEquals(10f, DiscSpin.advance(350f, millis(100), durationScale = 1f), TOLERANCE)
        assertEquals(330f, DiscSpin.normalize(-30f), TOLERANCE)
        assertEquals(0f, DiscSpin.normalize(720f), TOLERANCE)
    }

    @Test
    fun `holds the angle when animations are off`() {
        assertEquals(42f, DiscSpin.advance(42f, millis(5_000), durationScale = 0f), TOLERANCE)
    }

    @Test
    fun `turns at half speed when animations run twice as long`() {
        assertEquals(90f, DiscSpin.advance(0f, millis(900), durationScale = 2f), TOLERANCE)
    }

    @Test
    fun `ignores time that doesn't move forward`() {
        assertEquals(42f, DiscSpin.advance(42f, elapsedNanos = 0L, durationScale = 1f), TOLERANCE)
        assertEquals(42f, DiscSpin.advance(42f, elapsedNanos = -millis(100), durationScale = 1f), TOLERANCE)
    }

    @Test
    fun `stays precise after hours of playback`() {
        // 3 hours = 6000 whole turns.
        val angle = DiscSpin.advance(15f, millis(3 * 60 * 60 * 1_000L), durationScale = 1f)

        assertEquals(15f, angle, TOLERANCE)
    }

    private fun millis(value: Long): Long = value * 1_000_000L

    private fun millis(value: Int): Long = millis(value.toLong())

    private companion object {
        const val TOLERANCE = 0.01f
    }
}
