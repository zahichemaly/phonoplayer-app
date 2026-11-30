package com.zc.phonoplayer.core.testing.permission

import com.zc.phonoplayer.core.data.permission.AudioPermission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** An [AudioPermission] that tests grant or deny with [setGranted]. */
public class FakeAudioPermission(granted: Boolean = true) : AudioPermission {

    override val name: String = "android.permission.READ_MEDIA_AUDIO"

    private val granted = MutableStateFlow(granted)
    override val isGranted: StateFlow<Boolean> = this.granted.asStateFlow()

    /** How many times [refresh] was called. */
    public var refreshCount: Int = 0
        private set

    public fun setGranted(granted: Boolean) {
        this.granted.value = granted
    }

    override fun refresh() {
        refreshCount++
    }
}
