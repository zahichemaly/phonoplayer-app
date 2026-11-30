package com.zc.phonoplayer.core.playback

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class PlaybackProgressTest {

    @Test
    fun `fraction is the position over the duration`() {
        assertEquals(0.25f, PlaybackProgress(position = 30.seconds, duration = 120.seconds).fraction, TOLERANCE)
    }

    @Test
    fun `fraction is 0 while the duration is unknown`() {
        assertEquals(0f, PlaybackProgress(position = 30.seconds, duration = Duration.ZERO).fraction, TOLERANCE)
    }

    @Test
    fun `fraction stays within 0 and 1`() {
        assertEquals(1f, PlaybackProgress(position = 200.seconds, duration = 120.seconds).fraction, TOLERANCE)
    }

    private companion object {
        const val TOLERANCE = 1e-6f
    }
}
