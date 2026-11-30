package com.zc.phonoplayer.feature.library.albums

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.QueueSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class AlbumsViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
    private val playbackController: PlaybackController,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val library = savedStateHandle.getStateFlow(SORT_ORDER_KEY, DefaultSortOrder)
        .flatMapLatest { sortOrder -> libraryRepository.observeAlbums(sortOrder).map { albums -> albums to sortOrder } }

    /** Only the album and play state, so position updates don't re-emit the grid. */
    private val playing = playbackController.nowPlaying
        .map { nowPlaying -> PlayingAlbum(nowPlaying?.song?.albumId, nowPlaying?.isPlaying == true) }
        .distinctUntilChanged()

    val uiState: StateFlow<AlbumsUiState> = combine(library, playing) { (albums, sortOrder), playing ->
        AlbumsUiState.Success(albums, sortOrder, playing.id, playing.isPlaying)
    }
        .catch<AlbumsUiState> { emit(AlbumsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AlbumsUiState.Loading)

    fun onSortOrderChange(sortOrder: SortOrder) {
        savedStateHandle[SORT_ORDER_KEY] = sortOrder
    }

    /**
     * Plays the album from its first track, in disc and track order, with
     * shuffle off. (It opens the Album screen once that exists.)
     */
    fun onAlbumClick(album: Album) {
        viewModelScope.launch {
            val songs = libraryRepository.observeAlbumSongs(album.id)
                .catch { emit(emptyList()) }
                .first()
            playbackController.playInOrder(songs, QueueSource.Album(album.title))
        }
    }

    private data class PlayingAlbum(val id: AlbumId?, val isPlaying: Boolean)

    private companion object {
        const val SORT_ORDER_KEY = "sortOrder"
        const val STOP_TIMEOUT_MILLIS = 5_000L

        /** The spec shows Albums newest first. */
        val DefaultSortOrder = SortOrder.RecentlyAdded
    }
}
