package com.zc.phonoplayer.feature.library.artistdetail

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import kotlin.time.Duration

internal sealed interface ArtistDetailUiState {
    data object Loading : ArtistDetailUiState

    /**
     * The artist, their albums newest first, and their songs album by album.
     *
     * @property nowPlayingSongId the song in the player, playing or paused, or `null`.
     * @property nowPlayingAlbumId that song's album, or `null`.
     * @property isPlaying whether that song is playing rather than paused.
     */
    data class Success(
        val artist: Artist,
        val albums: List<Album>,
        val songs: List<Song>,
        val nowPlayingSongId: SongId? = null,
        val nowPlayingAlbumId: AlbumId? = null,
        val isPlaying: Boolean = false,
    ) : ArtistDetailUiState {
        /** How long the artist's songs play for in all. */
        val duration: Duration
            get() = songs.fold(Duration.ZERO) { total, song -> total + song.duration }
    }

    /** The artist isn't in the library (any more): their files were deleted or retagged. */
    data object NotFound : ArtistDetailUiState

    data object Error : ArtistDetailUiState
}
