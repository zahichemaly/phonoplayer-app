package com.zc.phonoplayer.feature.settings

import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.ThemeMode

/** What Settings shows. */
internal sealed interface SettingsUiState {
    /** The saved settings haven't been read yet (a moment at most). */
    data object Loading : SettingsUiState

    data class Ready(
        val onlyMusic: Boolean,
        val themeMode: ThemeMode,
        val tabOrder: List<NavigationTab>,
        val hiddenTabs: Set<NavigationTab> = emptySet(),
    ) : SettingsUiState
}
