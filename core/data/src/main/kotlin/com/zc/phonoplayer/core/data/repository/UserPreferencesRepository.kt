package com.zc.phonoplayer.core.data.repository

import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * The choices a person makes that last from one launch to the next: how each
 * list is sorted, shuffle and repeat, Now Playing's time, and the settings.
 *
 * Saving never fails loudly: if the choice can't be written, the previous one
 * stays and [userPreferences] doesn't change.
 */
public interface UserPreferencesRepository {
    /** The saved choices, defaults until something is saved. Emits again on each change. */
    public val userPreferences: Flow<UserPreferences>

    public suspend fun setSongsSortOrder(sortOrder: SortOrder)

    public suspend fun setAlbumsSortOrder(sortOrder: AlbumSortOrder)

    public suspend fun setArtistsSortOrder(sortOrder: ArtistSortOrder)

    public suspend fun setShuffleEnabled(enabled: Boolean)

    public suspend fun setRepeatMode(mode: RepeatMode)

    public suspend fun setShowRemainingTime(show: Boolean)

    public suspend fun setOnlyMusic(onlyMusic: Boolean)

    public suspend fun setThemeMode(mode: ThemeMode)

    /**
     * Saves the tabs' [order], completed with any tab it leaves out (see
     * [NavigationTab.orderOf]), and which are [hidden]: none if that would
     * leave fewer than [NavigationTab.MIN_SHOWN] shown.
     */
    public suspend fun setTabs(order: List<NavigationTab>, hidden: Set<NavigationTab>)
}
