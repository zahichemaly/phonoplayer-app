package com.zc.phonoplayer.feature.library.albums

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.AlbumSortOrder

internal sealed interface AlbumsUiState {
    data object Loading : AlbumsUiState

    /**
     * The library's albums in [sortOrder]; empty when there's no music on the phone.
     *
     * @property nowPlayingAlbumId the album of the song in the player, playing or paused, or `null`.
     * @property isPlaying whether that song is playing rather than paused.
     */
    data class Success(
        val albums: List<Album>,
        val sortOrder: AlbumSortOrder,
        val nowPlayingAlbumId: AlbumId? = null,
        val isPlaying: Boolean = false,
    ) : AlbumsUiState

    data object Error : AlbumsUiState
}
