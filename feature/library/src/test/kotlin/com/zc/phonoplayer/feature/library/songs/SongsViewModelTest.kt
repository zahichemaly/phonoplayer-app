package com.zc.phonoplayer.feature.library.songs

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.playback.QueueSource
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SongsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeLibraryRepository()
    private val playback = FakePlaybackController()

    private val older = testSong(id = 1, title = "Northbound", dateAdded = Instant.ofEpochSecond(100))
    private val newer = testSong(id = 2, title = "Coastline", dateAdded = Instant.ofEpochSecond(200))

    @Test
    fun `is loading until the library emits`() = runTest {
        val viewModel = SongsViewModel(repository, playback, SavedStateHandle())

        viewModel.uiState.test {
            assertEquals(SongsUiState.Loading, awaitItem())

            repository.sendSongs(listOf(older, newer))

            assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.RecentlyAdded), awaitItem())
        }
    }

    @Test
    fun `lists songs newest first by default`() = runTest {
        val viewModel = SongsViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)

        repository.sendSongs(listOf(older, newer))

        assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.RecentlyAdded), viewModel.uiState.value)
    }

    @Test
    fun `changing the sort order sorts the songs again`() = runTest {
        val viewModel = SongsViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        repository.sendSongs(listOf(older, newer))

        viewModel.onSortOrderChange(SortOrder.Title)

        assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.Title), viewModel.uiState.value)
    }

    @Test
    fun `keeps the sort order in saved state`() = runTest {
        val savedState = SavedStateHandle()
        SongsViewModel(repository, playback, savedState).onSortOrderChange(SortOrder.Title)

        val restoredState = SavedStateHandle(savedState.keys().associateWith { savedState[it] })
        val restored = SongsViewModel(repository, playback, restoredState)
        collect(restored)
        repository.sendSongs(listOf(older, newer))

        assertEquals(SongsUiState.Success(listOf(newer, older), SortOrder.Title), restored.uiState.value)
    }

    @Test
    fun `an empty library is a success with no songs`() = runTest {
        val viewModel = SongsViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)

        repository.sendSongs(emptyList())

        assertEquals(SongsUiState.Success(emptyList(), SortOrder.RecentlyAdded), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when the library can't be read`() = runTest {
        val viewModel = SongsViewModel(FailingLibraryRepository(), playback, SavedStateHandle())
        collect(viewModel)

        assertEquals(SongsUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `Play plays the songs as shown, from the top, with shuffle off`() = runTest {
        val viewModel = loadedViewModel()
        viewModel.onShuffleClick()

        viewModel.onPlayClick()

        assertEquals(listOf(newer, older), playback.queuedSongs)
        assertEquals(0, playback.currentIndex)
        assertFalse(playback.shuffleEnabled)
        assertEquals(QueueSource.AllSongs, playback.queue.value.source)
    }

    @Test
    fun `Shuffle plays the songs as shown with shuffle on`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onShuffleClick()

        assertEquals(listOf(newer, older), playback.queuedSongs)
        assertTrue(playback.shuffleEnabled)
    }

    @Test
    fun `tapping a song plays the list from that song and keeps shuffle on`() = runTest {
        val viewModel = loadedViewModel()
        viewModel.onShuffleClick()

        viewModel.onSongClick(older)

        assertEquals(listOf(newer, older), playback.queuedSongs)
        assertEquals(1, playback.currentIndex)
        assertTrue(playback.shuffleEnabled)
    }

    @Test
    fun `tapping a song keeps shuffle off`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.onSongClick(older)

        assertEquals(older, playback.nowPlaying.value?.song)
        assertFalse(playback.shuffleEnabled)
    }

    @Test
    fun `plays nothing before the songs load`() = runTest {
        val viewModel = SongsViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)

        viewModel.onPlayClick()
        viewModel.onShuffleClick()

        assertEquals(emptyList<Any>(), playback.queuedSongs)
    }

    @Test
    fun `marks the song in the player`() = runTest {
        val viewModel = loadedViewModel()

        playback.play(listOf(older), startIndex = 0, QueueSource.AllSongs)

        assertEquals(
            SongsUiState.Success(
                listOf(newer, older),
                SortOrder.RecentlyAdded,
                nowPlayingSongId = older.id,
                isPlaying = true,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `a paused song stays marked but not playing`() = runTest {
        val viewModel = loadedViewModel()
        playback.play(listOf(older), startIndex = 0, QueueSource.AllSongs)

        playback.togglePlayPause()

        val state = viewModel.uiState.value as SongsUiState.Success
        assertEquals(older.id, state.nowPlayingSongId)
        assertFalse(state.isPlaying)
    }

    private fun TestScope.loadedViewModel(): SongsViewModel {
        val viewModel = SongsViewModel(repository, playback, SavedStateHandle())
        collect(viewModel)
        repository.sendSongs(listOf(older, newer))
        return viewModel
    }

    private fun TestScope.collect(viewModel: SongsViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }
}
