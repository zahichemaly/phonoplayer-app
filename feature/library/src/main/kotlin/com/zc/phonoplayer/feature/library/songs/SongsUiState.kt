package com.zc.phonoplayer.feature.library.songs

import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.model.SortOrder

internal sealed interface SongsUiState {
    data object Loading : SongsUiState

    /**
     * The library's songs in [sortOrder]; empty when there's no music on the phone.
     *
     * @property nowPlayingSongId the song in the player, playing or paused, or `null`.
     * @property isPlaying whether that song is playing rather than paused.
     */
    data class Success(
        val songs: List<Song>,
        val sortOrder: SortOrder,
        val nowPlayingSongId: SongId? = null,
        val isPlaying: Boolean = false,
    ) : SongsUiState

    data object Error : SongsUiState
}
