package com.zc.phonoplayer.feature.library.artistdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.QueueSource
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * The Artist screen for one artist. Every way of playing from it queues all
 * of the artist's songs as listed, so the queue reads "Next from <artist>".
 */
@HiltViewModel(assistedFactory = ArtistDetailViewModel.Factory::class)
internal class ArtistDetailViewModel @AssistedInject constructor(
    @Assisted artistId: Long,
    libraryRepository: LibraryRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val id = ArtistId(artistId)

    /** Only the song and play state, so position updates don't re-emit the lists. */
    private val playing = playbackController.nowPlaying
        .map { nowPlaying ->
            PlayingSong(nowPlaying?.song?.id, nowPlaying?.song?.albumId, nowPlaying?.isPlaying == true)
        }
        .distinctUntilChanged()

    val uiState: StateFlow<ArtistDetailUiState> = combine(
        libraryRepository.observeArtist(id),
        libraryRepository.observeArtistAlbums(id),
        libraryRepository.observeArtistSongs(id),
        playing,
    ) { artist, albums, songs, playing ->
        if (artist == null) {
            ArtistDetailUiState.NotFound
        } else {
            ArtistDetailUiState.Success(artist, albums, songs, playing.id, playing.albumId, playing.isPlaying)
        }
    }
        .catch { emit(ArtistDetailUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ArtistDetailUiState.Loading)

    /** Play: the artist's songs as listed, from the first, shuffle off. */
    fun onPlayClick() {
        loaded()?.let { playbackController.playInOrder(it.songs, it.queueSource()) }
    }

    /** Shuffle: the artist's songs in random order, shuffle on. */
    fun onShuffleClick() {
        loaded()?.let { playbackController.shuffle(it.songs, it.queueSource()) }
    }

    /** A song: the artist's songs from that one, keeping shuffle as it is. */
    fun onSongClick(song: Song) {
        val loaded = loaded() ?: return
        val index = loaded.songs.indexOfFirst { it.id == song.id }
        if (index >= 0) playbackController.play(loaded.songs, index, loaded.queueSource())
    }

    private fun loaded(): ArtistDetailUiState.Success? =
        (uiState.value as? ArtistDetailUiState.Success)?.takeIf { it.songs.isNotEmpty() }

    private fun ArtistDetailUiState.Success.queueSource() = QueueSource.Artist(artist.name)

    private data class PlayingSong(val id: SongId?, val albumId: AlbumId?, val isPlaying: Boolean)

    @AssistedFactory
    interface Factory {
        fun create(artistId: Long): ArtistDetailViewModel
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
