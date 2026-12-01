package com.zc.phonoplayer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.permission.AudioPermission
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Gates the app on access to audio files, and gives it its theme and tab order. */
@HiltViewModel
internal class MainViewModel @Inject constructor(
    private val audioPermission: AudioPermission,
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = audioPermission.isGranted
        .map(MainUiState::from)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            // The permission is known synchronously, so Welcome never flashes for granted users.
            initialValue = MainUiState.from(audioPermission.isGranted.value),
        )

    /**
     * The theme and the tabs' order, `null` for the moment it takes to read
     * them at launch. The app waits for them, so it never opens on the wrong
     * tab or flashes the wrong theme. Reading can't get stuck: a file that
     * can't be read gives the defaults.
     */
    val appSettings: StateFlow<AppSettings?> = userPreferencesRepository.userPreferences
        .map { preferences -> AppSettings(themeMode = preferences.themeMode, tabOrder = preferences.tabOrder) }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null,
        )

    /** The app came to the foreground; access may have changed in Settings meanwhile. */
    fun onResume() {
        audioPermission.refresh()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
