package com.zc.phonoplayer.miniplayer

import com.zc.phonoplayer.core.playback.NowPlaying

/** The floating mini player above the navigation bar. */
internal sealed interface MiniPlayerUiState {
    /** Nothing is queued. */
    data object Hidden : MiniPlayerUiState

    /** A song is in the player, playing or paused. [artist] is `null` when the song has no artist tag. */
    data class Showing(
        val title: String,
        val artist: String?,
        val artworkUri: String,
        val isPlaying: Boolean,
    ) : MiniPlayerUiState

    companion object {
        fun from(nowPlaying: NowPlaying?): MiniPlayerUiState =
            if (nowPlaying == null) {
                Hidden
            } else {
                Showing(
                    title = nowPlaying.song.title,
                    artist = nowPlaying.song.artist,
                    artworkUri = nowPlaying.song.artworkUri,
                    isPlaying = nowPlaying.isPlaying,
                )
            }
    }
}
