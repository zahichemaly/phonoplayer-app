package com.zc.phonoplayer.core.data.permission

import kotlinx.coroutines.flow.StateFlow

/**
 * Whether the app may read the audio files on the device, which the library
 * needs. The UI requests [name] and then calls [refresh].
 */
public interface AudioPermission {
    /**
     * The runtime permission to request on this device: `READ_MEDIA_AUDIO`
     * from Android 13, `READ_EXTERNAL_STORAGE` before.
     */
    public val name: String

    /** Whether [name] is granted, as of the last [refresh]. */
    public val isGranted: StateFlow<Boolean>

    /**
     * Checks the permission again. Call it when a permission request returns
     * and when the app resumes, since the user can grant access in Settings.
     */
    public fun refresh()
}
