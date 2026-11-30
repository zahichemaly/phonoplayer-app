package com.zc.phonoplayer.feature.library.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class AlbumsViewModel @Inject constructor(
    libraryRepository: LibraryRepository,
    playbackController: PlaybackController,
    private val userPreferences: UserPreferencesRepository,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val library = userPreferences.userPreferences
        .map { it.albumsSortOrder }
        .distinctUntilChanged()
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

    fun onSortOrderChange(sortOrder: AlbumSortOrder) {
        viewModelScope.launch { userPreferences.setAlbumsSortOrder(sortOrder) }
    }

    private data class PlayingAlbum(val id: AlbumId?, val isPlaying: Boolean)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
