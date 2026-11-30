package com.zc.phonoplayer.feature.library.albums

import app.cash.turbine.test
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.UserPreferences
import com.zc.phonoplayer.core.testing.data.testAlbum
import com.zc.phonoplayer.core.testing.data.testSong
import com.zc.phonoplayer.core.testing.playback.FakePlaybackController
import com.zc.phonoplayer.core.testing.repository.FakeLibraryRepository
import com.zc.phonoplayer.core.testing.repository.FakeUserPreferencesRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import com.zc.phonoplayer.feature.library.FailingLibraryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()
    private val playback = FakePlaybackController()
    private val preferences = FakeUserPreferencesRepository()

    private val older = testAlbum(
        id = 1,
        title = "Lunar Bloom",
        artist = "Nova Reyes",
        dateAdded = Instant.ofEpochSecond(100),
    )
    private val newer = testAlbum(
        id = 2,
        title = "Copper Hours",
        artist = "The Arcadians",
        dateAdded = Instant.ofEpochSecond(200),
    )

    @Test
    fun `is loading until the library emits`() = runTest {
        val viewModel = AlbumsViewModel(repository, playback, preferences)

        viewModel.uiState.test {
            assertEquals(AlbumsUiState.Loading, awaitItem())

            repository.sendAlbums(listOf(older, newer))

            assertEquals(AlbumsUiState.Success(listOf(newer, older), AlbumSortOrder.RecentlyAdded), awaitItem())
        }
    }

    @Test
    fun `changing the sort order sorts the albums again`() = runTest {
        val viewModel = AlbumsViewModel(repository, playback, preferences)
        collect(viewModel)
        repository.sendAlbums(listOf(older, newer))

        viewModel.onSortOrderChange(AlbumSortOrder.Artist)

        assertEquals(AlbumsUiState.Success(listOf(older, newer), AlbumSortOrder.Artist), viewModel.uiState.value)
        assertEquals(AlbumSortOrder.Artist, preferences.userPreferences.value.albumsSortOrder)
    }

    @Test
    fun `sorts by year, newest first`() = runTest {
        val viewModel = AlbumsViewModel(repository, playback, preferences)
        collect(viewModel)
        val fromTheNineties = testAlbum(id = 3, year = 1996)
        repository.sendAlbums(listOf(fromTheNineties, older.copy(year = 2024), newer.copy(year = 2011)))

        viewModel.onSortOrderChange(AlbumSortOrder.Year)

        assertEquals(
            listOf(older.copy(year = 2024), newer.copy(year = 2011), fromTheNineties),
            (viewModel.uiState.value as AlbumsUiState.Success).albums,
        )
    }

    @Test
    fun `starts from the saved sort order`() = runTest {
        val saved = FakeUserPreferencesRepository(UserPreferences(albumsSortOrder = AlbumSortOrder.Title))
        val viewModel = AlbumsViewModel(repository, playback, saved)
        collect(viewModel)

        repository.sendAlbums(listOf(older, newer))

        assertEquals(AlbumsUiState.Success(listOf(newer, older), AlbumSortOrder.Title), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = AlbumsViewModel(FailingLibraryRepository(), playback, preferences)
        collect(viewModel)

        assertEquals(AlbumsUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `marks the album of the song in the player`() = runTest {
        val viewModel = AlbumsViewModel(repository, playback, preferences)
        collect(viewModel)
        repository.sendAlbums(listOf(older, newer))

        playback.play(listOf(testSong(id = 3, albumId = 2)), startIndex = 0, QueueSource.AllSongs)

        assertEquals(
            AlbumsUiState.Success(
                listOf(newer, older),
                AlbumSortOrder.RecentlyAdded,
                nowPlayingAlbumId = AlbumId(2),
                isPlaying = true,
            ),
            viewModel.uiState.value,
        )
    }

    private fun TestScope.collect(viewModel: AlbumsViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }
}
