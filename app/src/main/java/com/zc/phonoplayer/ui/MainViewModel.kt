package com.zc.phonoplayer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.permission.AudioPermission
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Gates the app on access to audio files. */
@HiltViewModel
internal class MainViewModel @Inject constructor(
    private val audioPermission: AudioPermission,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = audioPermission.isGranted
        .map(MainUiState::from)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            // The permission is known synchronously, so Welcome never flashes for granted users.
            initialValue = MainUiState.from(audioPermission.isGranted.value),
        )

    /** The app came to the foreground; access may have changed in Settings meanwhile. */
    fun onResume() {
        audioPermission.refresh()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
