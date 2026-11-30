package com.zc.phonoplayer.feature.library.songs

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.SortOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class SongsViewModel @Inject constructor(
    libraryRepository: LibraryRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SongsUiState> = savedStateHandle.getStateFlow(SORT_ORDER_KEY, DefaultSortOrder)
        .flatMapLatest { sortOrder ->
            libraryRepository.observeSongs(sortOrder)
                .map<_, SongsUiState> { songs -> SongsUiState.Success(songs, sortOrder) }
        }
        .catch { emit(SongsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SongsUiState.Loading)

    fun onSortOrderChange(sortOrder: SortOrder) {
        savedStateHandle[SORT_ORDER_KEY] = sortOrder
    }

    private companion object {
        const val SORT_ORDER_KEY = "sortOrder"
        const val STOP_TIMEOUT_MILLIS = 5_000L

        /** The spec shows Songs newest first. */
        val DefaultSortOrder = SortOrder.RecentlyAdded
    }
}
