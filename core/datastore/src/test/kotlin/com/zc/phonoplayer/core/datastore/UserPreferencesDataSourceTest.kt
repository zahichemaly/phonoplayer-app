package com.zc.phonoplayer.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.model.ThemeMode
import com.zc.phonoplayer.core.model.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class UserPreferencesDataSourceTest {
    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val file: File by lazy { File(tmpFolder.root, "user_preferences.preferences_pb") }

    private fun TestScope.dataStore(scope: CoroutineScope = backgroundScope): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })

    @Test
    fun `nothing saved reads as the defaults`() = runTest {
        val dataSource = UserPreferencesDataSource(dataStore())

        assertEquals(UserPreferences(), dataSource.userPreferences.first())
    }

    @Test
    fun `saves each choice`() = runTest {
        val dataSource = UserPreferencesDataSource(dataStore())

        dataSource.setSongsSortOrder(SortOrder.Title)
        dataSource.setAlbumsSortOrder(AlbumSortOrder.Year)
        dataSource.setArtistsSortOrder(ArtistSortOrder.MostSongs)
        dataSource.setShuffleEnabled(true)
        dataSource.setRepeatMode(RepeatMode.One)
        dataSource.setShowRemainingTime(true)
        dataSource.setOnlyMusic(false)
        dataSource.setThemeMode(ThemeMode.Dark)
        dataSource.setTabs(tabsSongsFirst, hidden = setOf(NavigationTab.Playlists))

        assertEquals(
            UserPreferences(
                songsSortOrder = SortOrder.Title,
                albumsSortOrder = AlbumSortOrder.Year,
                artistsSortOrder = ArtistSortOrder.MostSongs,
                shuffleEnabled = true,
                repeatMode = RepeatMode.One,
                showRemainingTime = true,
                onlyMusic = false,
                themeMode = ThemeMode.Dark,
                tabOrder = tabsSongsFirst,
                hiddenTabs = setOf(NavigationTab.Playlists),
            ),
            dataSource.userPreferences.first(),
        )
    }

    @Test
    fun `choices are still there after a restart`() = runTest {
        val firstLaunch = Job()
        val before = UserPreferencesDataSource(dataStore(CoroutineScope(coroutineContext + firstLaunch)))
        before.setAlbumsSortOrder(AlbumSortOrder.Title)
        before.setRepeatMode(RepeatMode.All)
        firstLaunch.cancelAndJoin()

        val after = UserPreferencesDataSource(dataStore())

        val preferences = after.userPreferences.first()
        assertEquals(AlbumSortOrder.Title, preferences.albumsSortOrder)
        assertEquals(RepeatMode.All, preferences.repeatMode)
    }

    @Test
    fun `an album sort saved before albums had their own sort orders still reads`() = runTest {
        val dataStore = dataStore()
        dataStore.edit { it[AlbumsSortOrderKey] = "Artist" }

        val preferences = UserPreferencesDataSource(dataStore).userPreferences.first()

        assertEquals(AlbumSortOrder.Artist, preferences.albumsSortOrder)
    }

    @Test
    fun `a choice the app no longer knows reads as the default`() = runTest(UnconfinedTestDispatcher()) {
        val dataStore = dataStore()
        dataStore.edit { it[SongsSortOrderKey] = "Shortest" }

        val preferences = UserPreferencesDataSource(dataStore).userPreferences.first()

        assertEquals(UserPreferences().songsSortOrder, preferences.songsSortOrder)
    }

    @Test
    fun `a tab order keeps every tab once and adds the ones it was missing`() = runTest {
        val dataStore = dataStore()
        dataStore.edit { it[TabOrderKey] = "Artists,Radio,Artists,Home" }

        val preferences = UserPreferencesDataSource(dataStore).userPreferences.first()

        assertEquals(
            listOf(
                NavigationTab.Artists,
                NavigationTab.Home,
                NavigationTab.Songs,
                NavigationTab.Albums,
                NavigationTab.Playlists,
            ),
            preferences.tabOrder,
        )
    }

    @Test
    fun `hiding all but one tab reads as none hidden`() = runTest {
        val dataStore = dataStore()
        dataStore.edit { it[HiddenTabsKey] = "Home,Songs,Albums,Artists" }

        val preferences = UserPreferencesDataSource(dataStore).userPreferences.first()

        assertEquals(emptySet<NavigationTab>(), preferences.hiddenTabs)
    }

    @Test
    fun `showing every tab again saves an empty hidden set`() = runTest {
        val dataSource = UserPreferencesDataSource(dataStore())
        dataSource.setTabs(NavigationTab.entries, hidden = setOf(NavigationTab.Home))

        dataSource.setTabs(NavigationTab.entries, hidden = emptySet())

        assertEquals(emptySet<NavigationTab>(), dataSource.userPreferences.first().hiddenTabs)
    }

    private companion object {
        val tabsSongsFirst = listOf(
            NavigationTab.Songs,
            NavigationTab.Home,
            NavigationTab.Albums,
            NavigationTab.Artists,
            NavigationTab.Playlists,
        )
    }
}
