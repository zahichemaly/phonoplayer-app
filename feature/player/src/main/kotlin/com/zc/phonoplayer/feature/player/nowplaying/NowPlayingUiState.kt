package com.zc.phonoplayer.feature.player.nowplaying

import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.AudioFormat

internal sealed interface NowPlayingUiState {
    /** Nothing is queued; the screen closes. */
    data object Empty : NowPlayingUiState

    /**
     * A song is in the player.
     *
     * @property next what plays after [song], for the Up next pill.
     * @property format the codec and sample rate, once the player knows them.
     * @property showRemainingTime show the time left under the seek bar,
     *   rather than the song's length (the person's saved choice).
     */
    data class Playing(
        val song: Song,
        val isPlaying: Boolean,
        val source: QueueSource?,
        val shuffleEnabled: Boolean,
        val repeatMode: RepeatMode,
        val next: Song?,
        val format: AudioFormat?,
        val showRemainingTime: Boolean = false,
    ) : NowPlayingUiState
}
