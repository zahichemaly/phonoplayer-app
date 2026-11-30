package com.zc.phonoplayer.core.data.permission

import org.junit.Assert.assertEquals
import org.junit.Test

class AudioPermissionTest {

    @Test
    fun `asks for READ_MEDIA_AUDIO from Android 13`() {
        assertEquals("android.permission.READ_MEDIA_AUDIO", audioPermissionFor(sdkInt = 33))
    }

    @Test
    fun `asks for READ_EXTERNAL_STORAGE before Android 13`() {
        assertEquals("android.permission.READ_EXTERNAL_STORAGE", audioPermissionFor(sdkInt = 32))
    }
}
