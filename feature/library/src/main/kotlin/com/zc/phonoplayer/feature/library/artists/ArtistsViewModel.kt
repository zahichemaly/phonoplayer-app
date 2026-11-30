package com.zc.phonoplayer.feature.library.artists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.data.repository.UserPreferencesRepository
import com.zc.phonoplayer.core.model.ArtistSortOrder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class ArtistsViewModel @Inject constructor(
    libraryRepository: LibraryRepository,
    private val userPreferences: UserPreferencesRepository,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ArtistsUiState> = userPreferences.userPreferences
        .map { it.artistsSortOrder }
        .distinctUntilChanged()
        .flatMapLatest { sortOrder ->
            libraryRepository.observeArtists(sortOrder)
                .map<_, ArtistsUiState> { artists -> ArtistsUiState.Success(artists, sortOrder) }
        }
        .catch { emit(ArtistsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ArtistsUiState.Loading)

    fun onSortOrderChange(sortOrder: ArtistSortOrder) {
        viewModelScope.launch { userPreferences.setArtistsSortOrder(sortOrder) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
