package com.zc.phonoplayer.feature.library.albumdetail

import app.cash.turbine.test
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.testing.data.testAlbum
import com.zc.phonoplayer.core.testing.data.testSong
import com.zc.phonoplayer.core.testing.playback.FakePlaybackController
import com.zc.phonoplayer.core.testing.repository.FakeLibraryRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()
    private val playback = FakePlaybackController()

    private val album = testAlbum(id = 2, title = "Lunar Bloom", songCount = 3)
    private val first = testSong(id = 21, albumId = 2, trackNumber = 1)
    private val second = testSong(id = 22, albumId = 2, trackNumber = 2)
    private val third = testSong(id = 23, albumId = 2, trackNumber = 3)
    private val otherAlbumSong = testSong(id = 11, albumId = 1)

    private fun sendLibrary() {
        repository.sendAlbums(listOf(testAlbum(id = 1), album))
        repository.sendSongs(listOf(third, otherAlbumSong, first, second))
    }

    @Test
    fun `is loading until the library emits, then shows the album and its songs in track order`() = runTest {
        val viewModel = AlbumDetailViewModel(albumId = 2, repository, playback)

        viewModel.uiState.test {
            assertEquals(AlbumDetailUiState.Loading, awaitItem())

            sendLibrary()

            assertEquals(AlbumDetailUiState.Success(album, listOf(first, second, third)), awaitItem())
        }
    }

    @Test
    fun `says the album isn't found when it's not in the library`() = runTest {
        val viewModel = AlbumDetailViewModel(albumId = 99, repository, playback)
        collect(viewModel)

        sendLibrary()

        assertEquals(AlbumDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = AlbumDetailViewModel(albumId = 2, UnreadableAlbums(), playback)
        collect(viewModel)

        assertEquals(AlbumDetailUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `play queues the album in track order from the first song, with shuffle off`() = runTest {
        playback.shuffle(listOf(otherAlbumSong), QueueSource.AllSongs)
        val viewModel = loadedViewModel()

        viewModel.onPlayClick()

        assertEquals(listOf(first, second, third), playback.queuedSongs)
        assertEquals(0, playback.currentIndex)
        assertFalse(playback.shuffleEnabled)
        assertEquals(QueueSource.Album("Lunar Bloom"), playback.queue.value.source)
    }

    @Test
    fun `shuffle queues the album with shuffle on`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onShuffleClick()

        assertEquals(setOf(first, second, third), playback.queuedSongs.toSet())
        assertTrue(playback.shuffleEnabled)
        assertEquals(QueueSource.Album("Lunar Bloom"), playback.queue.value.source)
    }

    @Test
    fun `a track plays the album from that track, keeping shuffle as it is`() = runTest {
        playback.shuffle(listOf(otherAlbumSong), QueueSource.AllSongs)
        val viewModel = loadedViewModel()

        viewModel.onSongClick(second)

        assertEquals(second, playback.nowPlaying.value?.song)
        assertEquals(setOf(first, second, third), playback.queuedSongs.toSet())
        assertTrue(playback.shuffleEnabled)
    }

    @Test
    fun `marks the song in the player and turns the record while it plays`() = runTest {
        val viewModel = loadedViewModel()

        playback.play(listOf(second), startIndex = 0, QueueSource.AllSongs)

        val state = viewModel.uiState.value as AlbumDetailUiState.Success
        assertEquals(SongId(22), state.nowPlayingSongId)
        assertTrue(state.isAlbumPlaying)

        playback.togglePlayPause()

        assertFalse((viewModel.uiState.value as AlbumDetailUiState.Success).isAlbumPlaying)
    }

    @Test
    fun `another album's song doesn't turn the record`() = runTest {
        val viewModel = loadedViewModel()

        playback.play(listOf(otherAlbumSong), startIndex = 0, QueueSource.AllSongs)

        assertFalse((viewModel.uiState.value as AlbumDetailUiState.Success).isAlbumPlaying)
    }

    @Test
    fun `nothing plays before the album has loaded`() = runTest {
        val viewModel = AlbumDetailViewModel(albumId = 2, repository, playback)
        collect(viewModel)

        viewModel.onPlayClick()

        assertTrue(playback.queuedSongs.isEmpty())
    }

    private fun TestScope.loadedViewModel(): AlbumDetailViewModel {
        val viewModel = AlbumDetailViewModel(albumId = 2, repository, playback)
        collect(viewModel)
        sendLibrary()
        return viewModel
    }

    private fun TestScope.collect(viewModel: AlbumDetailViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    /** A library whose albums can't be read. */
    private class UnreadableAlbums : LibraryRepository by FakeLibraryRepository() {
        override fun observeAlbum(id: AlbumId): Flow<Album?> = flow { throw IOException("unreadable") }

        override fun observeAlbumSongs(id: AlbumId): Flow<List<Song>> = flow { throw IOException("unreadable") }
    }
}
