package com.zc.phonoplayer.feature.library.search

import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.SearchResults
import com.zc.phonoplayer.core.model.SongId

internal sealed interface SearchUiState {
    /** Nothing typed yet. */
    data object Idle : SearchUiState

    /**
     * What matches [query]; [results] is empty when nothing does.
     *
     * @property nowPlayingSongId the song in the player, playing or paused, or `null`.
     * @property nowPlayingAlbumId that song's album, or `null`.
     * @property isPlaying whether that song is playing rather than paused.
     */
    data class Results(
        val query: String,
        val results: SearchResults,
        val nowPlayingSongId: SongId? = null,
        val nowPlayingAlbumId: AlbumId? = null,
        val isPlaying: Boolean = false,
    ) : SearchUiState

    data object Error : SearchUiState
}
