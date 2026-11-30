package com.zc.phonoplayer.miniplayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.PlaybackProgress
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class MiniPlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController,
) : ViewModel() {

    val uiState: StateFlow<MiniPlayerUiState> = playbackController.nowPlaying
        .map(MiniPlayerUiState::from)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MiniPlayerUiState.from(playbackController.nowPlaying.value),
        )

    /** Progress through the current song, from 0 to 1, for the ring around the disc. */
    val progress: StateFlow<Float> = playbackController.progress
        .map { progress: PlaybackProgress -> progress.fraction }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = playbackController.progress.value.fraction,
        )

    fun onPreviousClick() {
        playbackController.skipToPrevious()
    }

    fun onPlayPauseClick() {
        playbackController.togglePlayPause()
    }

    fun onNextClick() {
        playbackController.skipToNext()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
