package com.zc.phonoplayer.feature.library.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Search across the library's songs, albums and artists, as the person
 * types. The query is kept in saved state, so it's still there after the
 * app is closed in the background and comes back.
 */
@HiltViewModel
internal class SearchViewModel @Inject constructor(
    libraryRepository: LibraryRepository,
    private val playbackController: PlaybackController,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** The query as typed. */
    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    /** The query when this ViewModel was created, to fill the search field with. */
    val initialQuery: String = query.value

    /** Only the song and play state, so position updates don't re-emit the results. */
    private val playing = playbackController.nowPlaying
        .map { nowPlaying ->
            PlayingSong(nowPlaying?.song?.id, nowPlaying?.song?.albumId, nowPlaying?.isPlaying == true)
        }
        .distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val found = query
        .map(String::trim)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isEmpty()) flowOf(null) else libraryRepository.search(query).map { query to it }
        }

    val uiState: StateFlow<SearchUiState> = combine(found, playing) { found, playing ->
        if (found == null) {
            SearchUiState.Idle
        } else {
            SearchUiState.Results(found.first, found.second, playing.id, playing.albumId, playing.isPlaying)
        }
    }
        .catch { emit(SearchUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SearchUiState.Idle)

    fun onQueryChange(query: String) {
        savedStateHandle[QUERY_KEY] = query
    }

    /** A song: the matching songs, as listed, from that one, keeping shuffle as it is. */
    fun onSongClick(song: Song) {
        val songs = (uiState.value as? SearchUiState.Results)?.results?.songs ?: return
        val index = songs.indexOfFirst { it.id == song.id }
        if (index >= 0) playbackController.play(songs, index, QueueSource.AllSongs)
    }

    private data class PlayingSong(val id: SongId?, val albumId: AlbumId?, val isPlaying: Boolean)

    private companion object {
        const val QUERY_KEY = "query"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
