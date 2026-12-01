package com.zc.phonoplayer.core.media.mediastore

import org.junit.Assert.assertEquals
import org.junit.Test

class FolderOfTest {

    @Test
    fun `gives the folder from the top of shared storage`() {
        assertEquals("Music/Night Ferry/", folderOf("/storage/emulated/0/Music/Night Ferry/04 Harbour Lights.mp3"))
    }

    @Test
    fun `gives the folder from the top of a memory card`() {
        assertEquals("Music/", folderOf("/storage/1A2B-3C4D/Music/song.mp3"))
    }

    @Test
    fun `matches what Android 10 gives for an app's own folder`() {
        assertEquals(
            "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Audio/",
            folderOf("/storage/emulated/0/Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Audio/AUD-1.opus"),
        )
    }

    @Test
    fun `is empty for a file at the top of a volume, outside one, or unknown`() {
        assertEquals("", folderOf("/storage/emulated/0/song.mp3"))
        assertEquals("", folderOf("/data/local/tmp/song.mp3"))
        assertEquals("", folderOf(null))
    }
}
