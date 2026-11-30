package com.zc.phonoplayer.feature.player.nowplaying

import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.playback.RepeatMode

internal sealed interface NowPlayingUiState {
    /** Nothing is queued; the screen closes. */
    data object Empty : NowPlayingUiState

    /**
     * A song is in the player.
     *
     * @property next what plays after [song], for the Up next pill.
     * @property format the codec and sample rate, once the player knows them.
     */
    data class Playing(
        val song: Song,
        val isPlaying: Boolean,
        val source: QueueSource?,
        val shuffleEnabled: Boolean,
        val repeatMode: RepeatMode,
        val next: Song?,
        val format: AudioFormat?,
    ) : NowPlayingUiState
}
