package com.zc.phonoplayer.feature.library.albums

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.testing.data.testAlbum
import com.zc.phonoplayer.core.testing.data.testSong
import com.zc.phonoplayer.core.testing.playback.FakePlaybackController
import com.zc.phonoplayer.core.testing.repository.FakeLibraryRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import com.zc.phonoplayer.feature.library.FailingLibraryRepository
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()
    private val playback = FakePlaybackController()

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
        val viewModel = AlbumsViewModel(repository, playback, SavedStateHandle())

        viewModel.uiState.test {
            assertEquals(AlbumsUiState.Loading, awaitItem())

            repository.sendAlbums(listOf(older, newer))

            assertEquals(AlbumsUiState.Success(listOf(newer, older), SortOrder.RecentlyAdded), awaitItem())
        }
    }

    @Test
    fun `changing the sort order sorts the albums again`() = runTest {
        val viewModel = AlbumsViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        repository.sendAlbums(listOf(older, newer))

        viewModel.onSortOrderChange(SortOrder.Artist)

        assertEquals(AlbumsUiState.Success(listOf(older, newer), SortOrder.Artist), viewModel.uiState.value)
    }

    @Test
    fun `starts from the saved sort order`() = runTest {
        val viewModel = AlbumsViewModel(repository, playback, SavedStateHandle(mapOf("sortOrder" to SortOrder.Title)))
        collect(viewModel)

        repository.sendAlbums(listOf(older, newer))

        assertEquals(AlbumsUiState.Success(listOf(newer, older), SortOrder.Title), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = AlbumsViewModel(FailingLibraryRepository(), playback, SavedStateHandle())
        collect(viewModel)

        assertEquals(AlbumsUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `tapping an album plays its songs in track order from the first, with shuffle off`() = runTest {
        val secondTrack = testSong(id = 3, albumId = 2, trackNumber = 2)
        val firstTrack = testSong(id = 4, albumId = 2, trackNumber = 1)
        repository.sendSongs(listOf(secondTrack, testSong(id = 5, albumId = 1), firstTrack))
        playback.shuffle(listOf(testSong(id = 9)), QueueSource.AllSongs)
        val viewModel = AlbumsViewModel(repository, playback, SavedStateHandle())

        viewModel.onAlbumClick(newer)

        assertEquals(listOf(firstTrack, secondTrack), playback.queuedSongs)
        assertEquals(0, playback.currentIndex)
        assertFalse(playback.shuffleEnabled)
        assertEquals(QueueSource.Album(newer.title), playback.queue.value.source)
    }

    @Test
    fun `marks the album of the song in the player`() = runTest {
        val viewModel = AlbumsViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        repository.sendAlbums(listOf(older, newer))

        playback.play(listOf(testSong(id = 3, albumId = 2)), startIndex = 0, QueueSource.AllSongs)

        assertEquals(
            AlbumsUiState.Success(
                listOf(newer, older),
                SortOrder.RecentlyAdded,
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
