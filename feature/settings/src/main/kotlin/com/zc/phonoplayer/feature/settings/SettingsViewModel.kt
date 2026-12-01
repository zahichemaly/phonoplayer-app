package com.zc.phonoplayer.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Reads and saves the settings. Switches and the theme save as soon as
 * they change; the tabs save when the Manage tabs dialog is saved.
 */
@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = userPreferencesRepository.userPreferences
        .map { preferences ->
            SettingsUiState.Ready(
                onlyMusic = preferences.onlyMusic,
                themeMode = preferences.themeMode,
                tabOrder = preferences.tabOrder,
                hiddenTabs = preferences.hiddenTabs,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SettingsUiState.Loading)

    fun onOnlyMusicChange(onlyMusic: Boolean) {
        viewModelScope.launch { userPreferencesRepository.setOnlyMusic(onlyMusic) }
    }

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch { userPreferencesRepository.setThemeMode(mode) }
    }

    /** The Manage tabs dialog was saved with this order, and these tabs hidden. */
    fun onTabsChange(order: List<NavigationTab>, hidden: Set<NavigationTab>) {
        viewModelScope.launch { userPreferencesRepository.setTabs(order, hidden) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
