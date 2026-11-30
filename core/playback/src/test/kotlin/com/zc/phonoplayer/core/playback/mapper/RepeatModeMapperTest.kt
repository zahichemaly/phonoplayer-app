package com.zc.phonoplayer.core.playback.mapper

import androidx.media3.common.Player
import com.zc.phonoplayer.core.playback.RepeatMode
import org.junit.Assert.assertEquals
import org.junit.Test

class RepeatModeMapperTest {
    @Test
    fun `every repeat mode maps to the player's and back`() {
        RepeatMode.entries.forEach { mode ->
            assertEquals(mode, repeatModeOf(mode.toPlayerRepeatMode()))
        }
    }

    @Test
    fun `an unknown player mode reads as off`() {
        assertEquals(RepeatMode.Off, repeatModeOf(Player.REPEAT_MODE_OFF))
        assertEquals(RepeatMode.Off, repeatModeOf(-7))
    }
}
