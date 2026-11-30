package com.zc.phonoplayer.miniplayer

import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.testing.data.testSong
import com.zc.phonoplayer.core.testing.playback.FakePlaybackController
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MiniPlayerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val playback = FakePlaybackController()
    private val coastline = testSong(id = 1, title = "Coastline", artist = "Mira Okafor", albumId = 11)
    private val northbound = testSong(id = 2, title = "Northbound", artist = null)

    @Test
    fun `is hidden while nothing is queued`() {
        val viewModel = MiniPlayerViewModel(playback)

        assertEquals(MiniPlayerUiState.Hidden, viewModel.uiState.value)
    }

    @Test
    fun `shows the song in the player`() = runTest {
        val viewModel = MiniPlayerViewModel(playback)
        collect(viewModel)

        playback.play(listOf(coastline, northbound), startIndex = 0, QueueSource.AllSongs)

        assertEquals(
            MiniPlayerUiState.Showing(
                title = "Coastline",
                artist = "Mira Okafor",
                artworkUri = "content://media/external/audio/albumart/11",
                isPlaying = true,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `leaves a missing artist for the UI to fill in`() = runTest {
        val viewModel = MiniPlayerViewModel(playback)
        collect(viewModel)

        playback.play(listOf(northbound), startIndex = 0, QueueSource.AllSongs)

        assertNull((viewModel.uiState.value as MiniPlayerUiState.Showing).artist)
    }

    @Test
    fun `progress is the position as a fraction of the song`() = runTest {
        val viewModel = MiniPlayerViewModel(playback)
        collect(viewModel)
        playback.play(listOf(coastline), startIndex = 0, QueueSource.AllSongs)

        playback.setProgress(PlaybackProgress(position = 45.seconds, duration = 180.seconds))

        assertEquals(0.25f, viewModel.progress.value, TOLERANCE)
    }

    @Test
    fun `play-pause pauses the song`() = runTest {
        val viewModel = MiniPlayerViewModel(playback)
        collect(viewModel)
        playback.play(listOf(coastline), startIndex = 0, QueueSource.AllSongs)

        viewModel.onPlayPauseClick()

        assertFalse((viewModel.uiState.value as MiniPlayerUiState.Showing).isPlaying)
    }

    @Test
    fun `next moves to the next song`() = runTest {
        val viewModel = MiniPlayerViewModel(playback)
        collect(viewModel)
        playback.play(listOf(coastline, northbound), startIndex = 0, QueueSource.AllSongs)

        viewModel.onNextClick()

        assertEquals("Northbound", (viewModel.uiState.value as MiniPlayerUiState.Showing).title)
    }

    @Test
    fun `previous moves back to the previous song`() = runTest {
        val viewModel = MiniPlayerViewModel(playback)
        collect(viewModel)
        playback.play(listOf(coastline, northbound), startIndex = 1, QueueSource.AllSongs)

        viewModel.onPreviousClick()

        assertEquals("Coastline", (viewModel.uiState.value as MiniPlayerUiState.Showing).title)
    }

    private fun TestScope.collect(viewModel: MiniPlayerViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.progress.collect {} }
    }

    private companion object {
        const val TOLERANCE = 1e-6f
    }
}
