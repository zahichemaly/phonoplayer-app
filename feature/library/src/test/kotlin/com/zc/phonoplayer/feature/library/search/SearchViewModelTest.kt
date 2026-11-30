package com.zc.phonoplayer.feature.library.search

import androidx.lifecycle.SavedStateHandle
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.SearchResults
import com.zc.phonoplayer.core.model.SongId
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()
    private val playback = FakePlaybackController()

    private val harbour = testSong(id = 1, title = "Harbour Lights")
    private val harbourWall = testSong(id = 2, title = "Harbour Wall")
    private val fog = testSong(id = 3, title = "Fog Signal")

    private fun sendLibrary() {
        repository.sendSongs(listOf(harbour, harbourWall, fog))
        repository.sendAlbums(listOf(testAlbum(id = 1, title = "Night Ferry")))
        repository.sendArtists(listOf(testArtist(id = 1, name = "The Brass Room")))
    }

    @Test
    fun `is idle until something is typed`() = runTest {
        val viewModel = SearchViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        sendLibrary()

        assertEquals(SearchUiState.Idle, viewModel.uiState.value)

        viewModel.onQueryChange("   ")

        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun `shows what matches as the person types`() = runTest {
        val viewModel = SearchViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        sendLibrary()

        viewModel.onQueryChange("harbour ")

        val state = viewModel.uiState.value as SearchUiState.Results
        assertEquals("harbour", state.query)
        assertEquals(listOf(harbour, harbourWall), state.results.songs)
    }

    @Test
    fun `says when nothing matches`() = runTest {
        val viewModel = SearchViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        sendLibrary()

        viewModel.onQueryChange("zzz")

        assertTrue((viewModel.uiState.value as SearchUiState.Results).results.isEmpty)
    }

    @Test
    fun `a song plays the matching songs from that one`() = runTest {
        val viewModel = SearchViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        sendLibrary()
        viewModel.onQueryChange("harbour")

        viewModel.onSongClick(harbourWall)

        assertEquals(listOf(harbour, harbourWall), playback.queuedSongs)
        assertEquals(harbourWall, playback.nowPlaying.value?.song)
        assertEquals(QueueSource.AllSongs, playback.queue.value.source)
    }

    @Test
    fun `marks the song in the player`() = runTest {
        val viewModel = SearchViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        sendLibrary()
        viewModel.onQueryChange("harbour")

        playback.play(listOf(harbour), startIndex = 0, QueueSource.AllSongs)

        assertEquals(SongId(1), (viewModel.uiState.value as SearchUiState.Results).nowPlayingSongId)
    }

    @Test
    fun `keeps the query in saved state`() = runTest {
        val savedState = SavedStateHandle()
        SearchViewModel(repository, playback, savedState).onQueryChange("fog")

        val restored = SearchViewModel(repository, playback, SavedStateHandle(mapOf("query" to savedState["query"])))
        collect(restored)
        sendLibrary()

        assertEquals("fog", restored.query.value)
        assertEquals(listOf(fog), (restored.uiState.value as SearchUiState.Results).results.songs)
    }

    @Test
    fun `shows an error when the library can't be searched`() = runTest {
        val viewModel = SearchViewModel(UnsearchableLibrary(), playback, SavedStateHandle())
        collect(viewModel)

        viewModel.onQueryChange("harbour")

        assertEquals(SearchUiState.Error, viewModel.uiState.value)
    }

    private fun TestScope.collect(viewModel: SearchViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }

    /** A library that can't be searched. */
    private class UnsearchableLibrary : LibraryRepository by FakeLibraryRepository() {
        override fun search(query: String): Flow<SearchResults> = flow { throw IOException("unreadable") }
    }
}
