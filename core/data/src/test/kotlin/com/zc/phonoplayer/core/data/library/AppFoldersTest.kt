package com.zc.phonoplayer.core.data.library

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFoldersTest {

    @Test
    fun `apps' own folders belong to apps`() {
        assertTrue(isAppFolder("Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Audio/"))
        assertTrue(isAppFolder("Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Documents/"))
        assertTrue(isAppFolder("Android/data/org.telegram.messenger/files/Telegram/Telegram Audio/"))
    }

    @Test
    fun `WhatsApp's and Telegram's old folders at the top of storage belong to apps`() {
        assertTrue(isAppFolder("WhatsApp/Media/WhatsApp Voice Notes/202401/"))
        assertTrue(isAppFolder("WhatsApp Business/Media/WhatsApp Audio/"))
        assertTrue(isAppFolder("Telegram/Telegram Audio/"))
    }

    @Test
    fun `ignores case`() {
        assertTrue(isAppFolder("ANDROID/MEDIA/com.whatsapp/"))
    }

    @Test
    fun `music folders don't, even when named after an app`() {
        assertFalse(isAppFolder("Music/Utsu-P/"))
        assertFalse(isAppFolder("Download/"))
        assertFalse(isAppFolder("Music/WhatsApp/"))
        assertFalse(isAppFolder(""))
    }
}
