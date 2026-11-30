package com.zc.phonoplayer.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.SortOrder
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
        dataSource.setAlbumsSortOrder(SortOrder.Artist)
        dataSource.setArtistsSortOrder(ArtistSortOrder.MostSongs)
        dataSource.setShuffleEnabled(true)
        dataSource.setRepeatMode(RepeatMode.One)

        assertEquals(
            UserPreferences(
                songsSortOrder = SortOrder.Title,
                albumsSortOrder = SortOrder.Artist,
                artistsSortOrder = ArtistSortOrder.MostSongs,
                shuffleEnabled = true,
                repeatMode = RepeatMode.One,
            ),
            dataSource.userPreferences.first(),
        )
    }

    @Test
    fun `choices are still there after a restart`() = runTest {
        val firstLaunch = Job()
        val before = UserPreferencesDataSource(dataStore(CoroutineScope(coroutineContext + firstLaunch)))
        before.setAlbumsSortOrder(SortOrder.Title)
        before.setRepeatMode(RepeatMode.All)
        firstLaunch.cancelAndJoin()

        val after = UserPreferencesDataSource(dataStore())

        val preferences = after.userPreferences.first()
        assertEquals(SortOrder.Title, preferences.albumsSortOrder)
        assertEquals(RepeatMode.All, preferences.repeatMode)
    }

    @Test
    fun `a choice the app no longer knows reads as the default`() = runTest(UnconfinedTestDispatcher()) {
        val dataStore = dataStore()
        dataStore.edit { it[SongsSortOrderKey] = "Shortest" }

        val preferences = UserPreferencesDataSource(dataStore).userPreferences.first()

        assertEquals(UserPreferences().songsSortOrder, preferences.songsSortOrder)
    }
}
