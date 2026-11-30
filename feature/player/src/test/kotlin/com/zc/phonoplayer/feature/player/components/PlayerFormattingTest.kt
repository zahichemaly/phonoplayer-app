package com.zc.phonoplayer.feature.player.components

import com.zc.phonoplayer.core.playback.RepeatMode
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class PlayerFormattingTest {
    @Test
    fun `clock times are minutes and seconds, with hours from an hour`() {
        assertEquals("3:42", (3.minutes + 42.seconds).toClockTime(Locale.US))
        assertEquals("0:05", 5.seconds.toClockTime(Locale.US))
        assertEquals("1:02:07", (1.hours + 2.minutes + 7.seconds).toClockTime(Locale.US))
    }

    @Test
    fun `sample rates read in kilohertz`() {
        assertEquals("44.1", 44_100.toKilohertz(Locale.US))
        assertEquals("48", 48_000.toKilohertz(Locale.US))
        assertEquals("22.05", 22_050.toKilohertz(Locale.US))
        assertEquals("44,1", 44_100.toKilohertz(Locale.GERMANY))
    }

    @Test
    fun `repeat cycles off, all, one`() {
        assertEquals(RepeatMode.All, RepeatMode.Off.next())
        assertEquals(RepeatMode.One, RepeatMode.All.next())
        assertEquals(RepeatMode.Off, RepeatMode.One.next())
    }
}
