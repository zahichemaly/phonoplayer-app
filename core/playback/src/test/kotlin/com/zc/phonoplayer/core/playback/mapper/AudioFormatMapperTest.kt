package com.zc.phonoplayer.core.playback.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AudioFormatMapperTest {
    @Test
    fun `common codecs get their usual names`() {
        assertEquals("FLAC", codecLabel("audio/flac"))
        assertEquals("MP3", codecLabel("audio/mpeg"))
        assertEquals("AAC", codecLabel("audio/mp4a-latm"))
        assertEquals("OPUS", codecLabel("audio/opus"))
        assertEquals("WAV", codecLabel("audio/raw"))
    }

    @Test
    fun `other codecs show their subtype in capitals`() {
        assertEquals("X-MS-WMA", codecLabel("audio/x-ms-wma"))
    }

    @Test
    fun `no or malformed type has no name`() {
        assertNull(codecLabel(null))
        assertNull(codecLabel("flac"))
        assertNull(codecLabel("audio/"))
    }
}
