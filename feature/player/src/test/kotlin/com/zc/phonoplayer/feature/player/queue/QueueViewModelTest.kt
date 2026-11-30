package com.zc.phonoplayer.feature.player.queue

import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.testing.data.testSong
import com.zc.phonoplayer.core.testing.playback.FakePlaybackController
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QueueViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val playback = FakePlaybackController()
    private val songs = (1L..4L).map { testSong(id = it, title = "Song $it") }

    @Test
    fun `is empty while nothing is queued`() {
        assertEquals(QueueUiState.Empty, QueueViewModel(playback).uiState.value)
    }

    @Test
    fun `lists the songs after the current one, with the source`() = runTest {
        val viewModel = ready()

        val state = viewModel.uiState.value as QueueUiState.Ready

        assertEquals(songs[0], state.current)
        assertEquals(songs.drop(1), state.upNext.map(QueueItem::song))
        assertEquals(QueueSource.Album("Night Ferry"), state.source)
    }

    @Test
    fun `tapping a song plays it`() = runTest {
        val viewModel = ready()

        viewModel.onSongClick(position = 1)

        assertEquals(songs[2], (viewModel.uiState.value as QueueUiState.Ready).current)
    }

    @Test
    fun `moving a song changes what plays next`() = runTest {
        val viewModel = ready()

        viewModel.onMove(from = 2, to = 0)

        assertEquals(
            listOf(songs[3], songs[1], songs[2]),
            (viewModel.uiState.value as QueueUiState.Ready).upNext.map(QueueItem::song),
        )
    }

    @Test
    fun `a song queued twice gets two keys`() {
        val song = testSong(id = 7)

        val keys = listOf(song, testSong(id = 8), song).toQueueItems().map(QueueItem::key)

        assertEquals(listOf("7:1", "8:1", "7:2"), keys)
    }

    private fun TestScope.ready(): QueueViewModel {
        val viewModel = QueueViewModel(playback)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        playback.play(songs, startIndex = 0, QueueSource.Album("Night Ferry"))
        return viewModel
    }
}
