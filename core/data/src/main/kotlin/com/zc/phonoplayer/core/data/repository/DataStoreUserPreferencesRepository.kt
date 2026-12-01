package com.zc.phonoplayer.core.data.repository

import com.zc.phonoplayer.core.datastore.UserPreferencesDataSource
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import java.io.IOException
import javax.inject.Inject

/** The user's preferences, saved on the device with DataStore. */
internal class DataStoreUserPreferencesRepository @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserPreferencesRepository {

    override val userPreferences: Flow<UserPreferences> = dataSource.userPreferences

    override suspend fun setSongsSortOrder(sortOrder: SortOrder) = save { dataSource.setSongsSortOrder(sortOrder) }

    override suspend fun setAlbumsSortOrder(sortOrder: AlbumSortOrder) =
        save { dataSource.setAlbumsSortOrder(sortOrder) }

    override suspend fun setArtistsSortOrder(sortOrder: ArtistSortOrder) =
        save { dataSource.setArtistsSortOrder(sortOrder) }

    override suspend fun setShuffleEnabled(enabled: Boolean) = save { dataSource.setShuffleEnabled(enabled) }

    override suspend fun setRepeatMode(mode: RepeatMode) = save { dataSource.setRepeatMode(mode) }

    override suspend fun setShowRemainingTime(show: Boolean) = save { dataSource.setShowRemainingTime(show) }

    override suspend fun setOnlyMusic(onlyMusic: Boolean) = save { dataSource.setOnlyMusic(onlyMusic) }

    override suspend fun setThemeMode(mode: ThemeMode) = save { dataSource.setThemeMode(mode) }

    override suspend fun setTabs(order: List<NavigationTab>, hidden: Set<NavigationTab>) =
        save { dataSource.setTabs(order, hidden) }

    /** A choice that can't be written (disk full, storage gone) is dropped: the previous one stays. */
    private suspend fun save(write: suspend () -> Unit) {
        try {
            write()
        } catch (ignored: IOException) {
            // Nothing else depends on it, and the user can choose again.
        }
    }
}
