package com.zc.phonoplayer.feature.player.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.model.UserPreferences
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.NowPlaying
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.QueueState
import com.zc.phonoplayer.feature.player.components.next
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class NowPlayingViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    private val userPreferences: UserPreferencesRepository,
) : ViewModel() {

    private val showRemainingTime = userPreferences.userPreferences
        .map { it.showRemainingTime }
        .distinctUntilChanged()

    val uiState: StateFlow<NowPlayingUiState> = combine(
        playbackController.nowPlaying,
        playbackController.queue,
        playbackController.audioFormat,
        showRemainingTime,
        ::uiStateOf,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = uiStateOf(
            playbackController.nowPlaying.value,
            playbackController.queue.value,
            playbackController.audioFormat.value,
            showRemainingTime = UserPreferences().showRemainingTime,
        ),
    )

    /** The position, on its own so its ticks only redraw the seek bar. */
    val progress: StateFlow<PlaybackProgress> = playbackController.progress

    fun onPlayPauseClick() {
        playbackController.togglePlayPause()
    }

    fun onNextClick() {
        playbackController.skipToNext()
    }

    fun onPreviousClick() {
        playbackController.skipToPrevious()
    }

    /** Seeks to [fraction] of the song, once its length is known. */
    fun onSeek(fraction: Float) {
        val duration = progress.value.duration
        if (duration.isPositive()) playbackController.seekTo(duration * fraction.coerceIn(0f, 1f).toDouble())
    }

    fun onShuffleClick() {
        playbackController.setShuffleEnabled(!playbackController.queue.value.shuffleEnabled)
    }

    fun onRepeatClick() {
        playbackController.setRepeatMode(playbackController.queue.value.repeatMode.next())
    }

    /** The time under the seek bar: switches between the song's length and the time left, and keeps the choice. */
    fun onTimeClick() {
        val showing = (uiState.value as? NowPlayingUiState.Playing)?.showRemainingTime ?: return
        viewModelScope.launch { userPreferences.setShowRemainingTime(!showing) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun uiStateOf(
    nowPlaying: NowPlaying?,
    queue: QueueState,
    format: AudioFormat?,
    showRemainingTime: Boolean,
): NowPlayingUiState =
    if (nowPlaying == null) {
        NowPlayingUiState.Empty
    } else {
        NowPlayingUiState.Playing(
            song = nowPlaying.song,
            isPlaying = nowPlaying.isPlaying,
            source = queue.source,
            shuffleEnabled = queue.shuffleEnabled,
            repeatMode = queue.repeatMode,
            next = queue.next,
            format = format,
            showRemainingTime = showRemainingTime,
        )
    }
