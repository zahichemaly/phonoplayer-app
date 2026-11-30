package com.zc.phonoplayer.feature.library.albumdetail

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId

internal sealed interface AlbumDetailUiState {
    data object Loading : AlbumDetailUiState

    /**
     * The album and its songs in disc and track order.
     *
     * @property nowPlayingSongId the song in the player, playing or paused, or `null`.
     * @property isPlaying whether that song is playing rather than paused.
     */
    data class Success(
        val album: Album,
        val songs: List<Song>,
        val nowPlayingSongId: SongId? = null,
        val isPlaying: Boolean = false,
    ) : AlbumDetailUiState {
        /** Whether one of the album's songs is playing, which turns its record. */
        val isAlbumPlaying: Boolean
            get() = isPlaying && songs.any { it.id == nowPlayingSongId }
    }

    /** The album isn't in the library (any more): its files were deleted or retagged. */
    data object NotFound : AlbumDetailUiState

    data object Error : AlbumDetailUiState
}
