package com.zc.phonoplayer.feature.library.albumdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.AlbumId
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
 * The Album screen for one album. Every way of playing from it queues the
 * whole album in track order, so the queue reads "Next from <album>".
 */
@HiltViewModel(assistedFactory = AlbumDetailViewModel.Factory::class)
internal class AlbumDetailViewModel @AssistedInject constructor(
    @Assisted albumId: Long,
    libraryRepository: LibraryRepository,
    private val playbackController: PlaybackController,
) : ViewModel() {

    private val id = AlbumId(albumId)

    /** Only the song and play state, so position updates don't re-emit the list. */
    private val playing = playbackController.nowPlaying
        .map { nowPlaying -> PlayingSong(nowPlaying?.song?.id, nowPlaying?.isPlaying == true) }
        .distinctUntilChanged()

    val uiState: StateFlow<AlbumDetailUiState> = combine(
        libraryRepository.observeAlbum(id),
        libraryRepository.observeAlbumSongs(id),
        playing,
    ) { album, songs, playing ->
        if (album == null) {
            AlbumDetailUiState.NotFound
        } else {
            AlbumDetailUiState.Success(album, songs, playing.id, playing.isPlaying)
        }
    }
        .catch { emit(AlbumDetailUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AlbumDetailUiState.Loading)

    /** Play: the album in track order from the first song, shuffle off. */
    fun onPlayClick() {
        loaded()?.let { playbackController.playInOrder(it.songs, it.queueSource()) }
    }

    /** Shuffle: the album in random order, shuffle on. */
    fun onShuffleClick() {
        loaded()?.let { playbackController.shuffle(it.songs, it.queueSource()) }
    }

    /** A track: the album from that song, keeping shuffle as it is. */
    fun onSongClick(song: Song) {
        val loaded = loaded() ?: return
        val index = loaded.songs.indexOfFirst { it.id == song.id }
        if (index >= 0) playbackController.play(loaded.songs, index, loaded.queueSource())
    }

    private fun loaded(): AlbumDetailUiState.Success? =
        (uiState.value as? AlbumDetailUiState.Success)?.takeIf { it.songs.isNotEmpty() }

    private fun AlbumDetailUiState.Success.queueSource() = QueueSource.Album(album.title)

    private data class PlayingSong(val id: SongId?, val isPlaying: Boolean)

    @AssistedFactory
    interface Factory {
        fun create(albumId: Long): AlbumDetailViewModel
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
