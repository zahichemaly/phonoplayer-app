package com.zc.phonoplayer.feature.welcome

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.zc.phonoplayer.core.data.permission.AudioPermission
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
internal class WelcomeViewModel @Inject constructor(
    private val audioPermission: AudioPermission,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** The runtime permission to request. */
    val permission: String get() = audioPermission.name

    val uiState: StateFlow<WelcomeUiState> = savedStateHandle.getStateFlow(UI_STATE_KEY, WelcomeUiState.CanRequest)

    /**
     * The system dialog returned.
     *
     * @param canAskAgain whether the system would show its dialog again
     *   (`shouldShowRequestPermissionRationale`). After a refusal, `false`
     *   means the person chose "Don't ask again".
     */
    fun onPermissionResult(granted: Boolean, canAskAgain: Boolean) {
        // Once granted, the app leaves this screen on its own.
        audioPermission.refresh()
        if (!granted) {
            savedStateHandle[UI_STATE_KEY] =
                if (canAskAgain) WelcomeUiState.Denied else WelcomeUiState.PermanentlyDenied
        }
    }

    private companion object {
        const val UI_STATE_KEY = "uiState"
    }
}
