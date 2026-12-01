package com.zc.phonoplayer.core.testing.repository

import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.core.model.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * A [UserPreferencesRepository] in memory, starting from [initial] (the
 * defaults unless a test says otherwise). Saves apply at once.
 */
public class FakeUserPreferencesRepository(
    initial: UserPreferences = UserPreferences(),
) : UserPreferencesRepository {

    private val preferences = MutableStateFlow(initial)

    override val userPreferences: StateFlow<UserPreferences> = preferences

    override suspend fun setSongsSortOrder(sortOrder: SortOrder) {
        preferences.update { it.copy(songsSortOrder = sortOrder) }
    }

    override suspend fun setAlbumsSortOrder(sortOrder: AlbumSortOrder) {
        preferences.update { it.copy(albumsSortOrder = sortOrder) }
    }

    override suspend fun setArtistsSortOrder(sortOrder: ArtistSortOrder) {
        preferences.update { it.copy(artistsSortOrder = sortOrder) }
    }

    override suspend fun setShuffleEnabled(enabled: Boolean) {
        preferences.update { it.copy(shuffleEnabled = enabled) }
    }

    override suspend fun setRepeatMode(mode: RepeatMode) {
        preferences.update { it.copy(repeatMode = mode) }
    }

    override suspend fun setShowRemainingTime(show: Boolean) {
        preferences.update { it.copy(showRemainingTime = show) }
    }

    override suspend fun setOnlyMusic(onlyMusic: Boolean) {
        preferences.update { it.copy(onlyMusic = onlyMusic) }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        preferences.update { it.copy(themeMode = mode) }
    }

    override suspend fun setTabs(order: List<NavigationTab>, hidden: Set<NavigationTab>) {
        preferences.update {
            it.copy(tabOrder = NavigationTab.orderOf(order), hiddenTabs = NavigationTab.hiddenOf(hidden))
        }
    }
}
