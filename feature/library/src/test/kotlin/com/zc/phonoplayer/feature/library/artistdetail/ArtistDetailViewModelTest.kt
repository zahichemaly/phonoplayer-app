package com.zc.phonoplayer.feature.library.artistdetail

import app.cash.turbine.test
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.testing.data.testAlbum
import com.zc.phonoplayer.core.testing.data.testArtist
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
import kotlin.time.Duration.Companion.minutes

@OptIn(ExperimentalCoroutinesApi::class)
class ArtistDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()
    private val playback = FakePlaybackController()

    private val artist = testArtist(id = 5, name = "Nova Reyes", albumCount = 2, songCount = 3)
    private val newerAlbum = testAlbum(id = 2, title = "Lunar Bloom", artistId = 5)
    private val olderAlbum = testAlbum(id = 1, title = "Afterglow", artistId = 5)
    private val newerFirst = testSong(id = 21, artistId = 5, albumId = 2, duration = 3.minutes)
    private val newerSecond = testSong(id = 22, artistId = 5, albumId = 2, duration = 4.minutes)
    private val olderFirst = testSong(id = 11, artistId = 5, albumId = 1, duration = 5.minutes)
    private val someoneElse = testSong(id = 31, artistId = 6, albumId = 3)

    private fun sendLibrary() {
        repository.sendArtists(listOf(artist, testArtist(id = 6)))
        repository.sendAlbums(listOf(newerAlbum, olderAlbum, testAlbum(id = 3, artistId = 6)))
        repository.sendSongs(listOf(newerFirst, newerSecond, olderFirst, someoneElse))
    }

    @Test
    fun `is loading until the library emits, then shows the artist, their albums and their songs`() = runTest {
        val viewModel = ArtistDetailViewModel(artistId = 5, repository, playback)

        viewModel.uiState.test {
            assertEquals(ArtistDetailUiState.Loading, awaitItem())

            sendLibrary()

            val state = expectMostRecentItem() as ArtistDetailUiState.Success
            assertEquals(artist, state.artist)
            assertEquals(listOf(newerAlbum, olderAlbum), state.albums)
            assertEquals(listOf(newerFirst, newerSecond, olderFirst), state.songs)
            assertEquals(12.minutes, state.duration)
        }
    }

    @Test
    fun `says the artist isn't found when they're not in the library`() = runTest {
        val viewModel = ArtistDetailViewModel(artistId = 99, repository, playback)
        collect(viewModel)

        sendLibrary()

        assertEquals(ArtistDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = ArtistDetailViewModel(artistId = 5, UnreadableArtists(), playback)
        collect(viewModel)

        assertEquals(ArtistDetailUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `play queues the artist's songs as listed from the first, with shuffle off`() = runTest {
        playback.shuffle(listOf(someoneElse), QueueSource.AllSongs)
        val viewModel = loadedViewModel()

        viewModel.onPlayClick()

        assertEquals(listOf(newerFirst, newerSecond, olderFirst), playback.queuedSongs)
        assertEquals(0, playback.currentIndex)
        assertFalse(playback.shuffleEnabled)
        assertEquals(QueueSource.Artist("Nova Reyes"), playback.queue.value.source)
    }

    @Test
    fun `shuffle queues the artist's songs with shuffle on`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onShuffleClick()

        assertEquals(setOf(newerFirst, newerSecond, olderFirst), playback.queuedSongs.toSet())
        assertTrue(playback.shuffleEnabled)
        assertEquals(QueueSource.Artist("Nova Reyes"), playback.queue.value.source)
    }

    @Test
    fun `a song plays the artist's songs from that one, keeping shuffle as it is`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onSongClick(olderFirst)

        assertEquals(olderFirst, playback.nowPlaying.value?.song)
        assertEquals(2, playback.currentIndex)
        assertFalse(playback.shuffleEnabled)
    }

    @Test
    fun `marks the song in the player and its album`() = runTest {
        val viewModel = loadedViewModel()

        playback.play(listOf(newerSecond), startIndex = 0, QueueSource.AllSongs)

        val state = viewModel.uiState.value as ArtistDetailUiState.Success
        assertEquals(SongId(22), state.nowPlayingSongId)
        assertEquals(AlbumId(2), state.nowPlayingAlbumId)
        assertTrue(state.isPlaying)
    }

    private fun TestScope.loadedViewModel(): ArtistDetailViewModel {
        val viewModel = ArtistDetailViewModel(artistId = 5, repository, playback)
        collect(viewModel)
        sendLibrary()
        return viewModel
    }

    private fun TestScope.collect(viewModel: ArtistDetailViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    /** A library whose artists can't be read. */
    private class UnreadableArtists : LibraryRepository by FakeLibraryRepository() {
        override fun observeArtist(id: ArtistId): Flow<Artist?> = flow { throw IOException("unreadable") }
    }
}
