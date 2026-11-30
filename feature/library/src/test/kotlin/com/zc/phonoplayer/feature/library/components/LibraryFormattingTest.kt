package com.zc.phonoplayer.feature.library.components

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class LibraryFormattingTest {
    @Test
    fun `track times under an hour are minutes and seconds`() {
        assertEquals("3:58", (3.minutes + 58.seconds).toTrackTime(Locale.US))
        assertEquals("0:05", 5.seconds.toTrackTime(Locale.US))
    }

    @Test
    fun `track times from an hour include hours`() {
        assertEquals("1:02:07", (1.hours + 2.minutes + 7.seconds).toTrackTime(Locale.US))
    }

    @Test
    fun `track times drop milliseconds`() {
        assertEquals("4:05", (4.minutes + 5.seconds + 999.milliseconds).toTrackTime(Locale.US))
    }

    @Test
    fun `counts use the locale's digit grouping`() {
        assertEquals("1,284", 1284.toCountText(Locale.US))
        assertEquals("1.284", 1284.toCountText(Locale.GERMANY))
    }

    @Test
    fun `total times round to the nearest minute`() {
        assertEquals(0 to 41, (41.minutes + 29.seconds).toHoursAndMinutes())
        assertEquals(0 to 42, (41.minutes + 30.seconds).toHoursAndMinutes())
    }

    @Test
    fun `total times from an hour split into hours and minutes`() {
        assertEquals(1 to 13, (72.minutes + 30.seconds).toHoursAndMinutes())
        assertEquals(2 to 0, 2.hours.toHoursAndMinutes())
    }

    @Test
    fun `a few seconds of music still make a minute`() {
        assertEquals(0 to 1, 12.seconds.toHoursAndMinutes())
        assertEquals(0 to 0, Duration.ZERO.toHoursAndMinutes())
    }
}
