package com.zc.phonoplayer.feature.library.songs

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class SongsViewModel @Inject constructor(
    libraryRepository: LibraryRepository,
    private val playbackController: PlaybackController,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val library = savedStateHandle.getStateFlow(SORT_ORDER_KEY, DefaultSortOrder)
        .flatMapLatest { sortOrder -> libraryRepository.observeSongs(sortOrder).map { songs -> songs to sortOrder } }

    /** Only the song and play state, so position updates don't re-emit the list. */
    private val playing = playbackController.nowPlaying
        .map { nowPlaying -> PlayingSong(nowPlaying?.song?.id, nowPlaying?.isPlaying == true) }
        .distinctUntilChanged()

    val uiState: StateFlow<SongsUiState> = combine(library, playing) { (songs, sortOrder), playing ->
        SongsUiState.Success(songs, sortOrder, playing.id, playing.isPlaying)
    }
        .catch<SongsUiState> { emit(SongsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SongsUiState.Loading)

    fun onSortOrderChange(sortOrder: SortOrder) {
        savedStateHandle[SORT_ORDER_KEY] = sortOrder
    }

    /** Play: the list as shown, from the top, shuffle off. */
    fun onPlayClick() {
        shownSongs()?.let { playbackController.playInOrder(it, QueueSource.AllSongs) }
    }

    /** Shuffle: the list as shown, shuffle on. */
    fun onShuffleClick() {
        shownSongs()?.let { playbackController.shuffle(it, QueueSource.AllSongs) }
    }

    /** A row: the list as shown, from that song, keeping shuffle as it is. */
    fun onSongClick(song: Song) {
        val songs = shownSongs() ?: return
        val index = songs.indexOfFirst { it.id == song.id }
        if (index >= 0) playbackController.play(songs, index, QueueSource.AllSongs)
    }

    private fun shownSongs(): List<Song>? =
        (uiState.value as? SongsUiState.Success)?.songs?.takeIf { it.isNotEmpty() }

    private data class PlayingSong(val id: SongId?, val isPlaying: Boolean)

    private companion object {
        const val SORT_ORDER_KEY = "sortOrder"
        const val STOP_TIMEOUT_MILLIS = 5_000L

        /** The spec shows Songs newest first. */
        val DefaultSortOrder = SortOrder.RecentlyAdded
    }
}
