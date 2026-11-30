package com.zc.phonoplayer.feature.player.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.playback.NowPlaying
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.QueueState
import com.zc.phonoplayer.feature.player.components.next
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class QueueViewModel @Inject constructor(
    private val playbackController: PlaybackController,
) : ViewModel() {

    val uiState: StateFlow<QueueUiState> = combine(
        playbackController.nowPlaying,
        playbackController.queue,
        ::uiStateOf,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = uiStateOf(playbackController.nowPlaying.value, playbackController.queue.value),
    )

    /** The position, for the progress line along the now-playing card. */
    val progress: StateFlow<PlaybackProgress> = playbackController.progress

    /** Plays the song at [position] in the up-next list. */
    fun onSongClick(position: Int) {
        playbackController.skipToUpNext(position)
    }

    /** Moves the song at [from] in the up-next list to [to]. */
    fun onMove(from: Int, to: Int) {
        if (from != to) playbackController.moveUpNext(from, to)
    }

    fun onPlayPauseClick() {
        playbackController.togglePlayPause()
    }

    fun onNextClick() {
        playbackController.skipToNext()
    }

    fun onPreviousClick() {
        playbackController.skipToPrevious()
    }

    fun onShuffleClick() {
        playbackController.setShuffleEnabled(!playbackController.queue.value.shuffleEnabled)
    }

    fun onRepeatClick() {
        playbackController.setRepeatMode(playbackController.queue.value.repeatMode.next())
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun uiStateOf(nowPlaying: NowPlaying?, queue: QueueState): QueueUiState =
    if (nowPlaying == null) {
        QueueUiState.Empty
    } else {
        QueueUiState.Ready(
            current = nowPlaying.song,
            isPlaying = nowPlaying.isPlaying,
            upNext = queue.upNext.toQueueItems(),
            source = queue.source,
            shuffleEnabled = queue.shuffleEnabled,
            repeatMode = queue.repeatMode,
        )
    }
