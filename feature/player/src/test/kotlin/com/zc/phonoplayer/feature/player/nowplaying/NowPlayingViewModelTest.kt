package com.zc.phonoplayer.feature.player.nowplaying

import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.UserPreferences
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.testing.data.testSong
import com.zc.phonoplayer.core.testing.playback.FakePlaybackController
import com.zc.phonoplayer.core.testing.repository.FakeUserPreferencesRepository
import com.zc.phonoplayer.core.testing.rule.MainDispatcherRule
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
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class NowPlayingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val playback = FakePlaybackController()
    private val preferences = FakeUserPreferencesRepository()
    private val first = testSong(id = 1, title = "Harbour Lights", duration = 3.minutes)
    private val second = testSong(id = 2, title = "Fog Signal")

    @Test
    fun `is empty while nothing is queued`() {
        assertEquals(NowPlayingUiState.Empty, NowPlayingViewModel(playback, preferences).uiState.value)
    }

    @Test
    fun `shows the song, the queue's source, what's next and the format`() = runTest {
        val viewModel = NowPlayingViewModel(playback, preferences)
        collect(viewModel)
        val format = AudioFormat(codec = "FLAC", sampleRateHz = 44_100)

        playback.play(listOf(first, second), startIndex = 0, QueueSource.Album("Night Ferry"))
        playback.setAudioFormat(format)

        assertEquals(
            NowPlayingUiState.Playing(
                song = first,
                isPlaying = true,
                source = QueueSource.Album("Night Ferry"),
                shuffleEnabled = false,
                repeatMode = RepeatMode.Off,
                next = second,
                format = format,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `play and pause toggle playback`() = runTest {
        val viewModel = playing()

        viewModel.onPlayPauseClick()

        assertFalse((viewModel.uiState.value as NowPlayingUiState.Playing).isPlaying)
    }

    @Test
    fun `next and previous move through the queue`() = runTest {
        val viewModel = playing()

        viewModel.onNextClick()
        assertEquals(second, (viewModel.uiState.value as NowPlayingUiState.Playing).song)

        viewModel.onPreviousClick()
        assertEquals(first, (viewModel.uiState.value as NowPlayingUiState.Playing).song)
    }

    @Test
    fun `seeking goes to that fraction of the song`() = runTest {
        val viewModel = playing()

        viewModel.onSeek(0.5f)

        assertEquals(90.seconds, playback.progress.value.position)
    }

    @Test
    fun `seeking does nothing while the length is unknown`() = runTest {
        val viewModel = playing()
        playback.setProgress(PlaybackProgress.Zero)

        viewModel.onSeek(0.5f)

        assertEquals(PlaybackProgress.Zero, playback.progress.value)
    }

    @Test
    fun `shuffle toggles`() = runTest {
        val viewModel = playing()

        viewModel.onShuffleClick()
        assertTrue((viewModel.uiState.value as NowPlayingUiState.Playing).shuffleEnabled)

        viewModel.onShuffleClick()
        assertFalse((viewModel.uiState.value as NowPlayingUiState.Playing).shuffleEnabled)
    }

    @Test
    fun `repeat cycles from off to all to one and back`() = runTest {
        val viewModel = playing()
        val modes = List(3) {
            viewModel.onRepeatClick()
            (viewModel.uiState.value as NowPlayingUiState.Playing).repeatMode
        }

        assertEquals(listOf(RepeatMode.All, RepeatMode.One, RepeatMode.Off), modes)
    }

    @Test
    fun `with repeat all the last song's next is the first`() = runTest {
        val viewModel = playing()
        viewModel.onNextClick()

        viewModel.onRepeatClick()

        assertEquals(first, (viewModel.uiState.value as NowPlayingUiState.Playing).next)
    }

    @Test
    fun `shows the song's length by default`() = runTest {
        val viewModel = playing()

        assertFalse((viewModel.uiState.value as NowPlayingUiState.Playing).showRemainingTime)
    }

    @Test
    fun `tapping the time switches to the time left and back, and keeps the choice`() = runTest {
        val viewModel = playing()

        viewModel.onTimeClick()

        assertTrue((viewModel.uiState.value as NowPlayingUiState.Playing).showRemainingTime)
        assertTrue(preferences.userPreferences.value.showRemainingTime)

        viewModel.onTimeClick()

        assertFalse((viewModel.uiState.value as NowPlayingUiState.Playing).showRemainingTime)
        assertFalse(preferences.userPreferences.value.showRemainingTime)
    }

    @Test
    fun `starts from the saved choice`() = runTest {
        val saved = FakeUserPreferencesRepository(UserPreferences(showRemainingTime = true))
        val viewModel = NowPlayingViewModel(playback, saved)
        collect(viewModel)

        playback.play(listOf(first, second), startIndex = 0, QueueSource.AllSongs)

        assertTrue((viewModel.uiState.value as NowPlayingUiState.Playing).showRemainingTime)
    }

    private fun TestScope.playing(): NowPlayingViewModel {
        val viewModel = NowPlayingViewModel(playback, preferences)
        collect(viewModel)
        playback.play(listOf(first, second), startIndex = 0, QueueSource.AllSongs)
        return viewModel
    }

    private fun TestScope.collect(viewModel: NowPlayingViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
    }
}
