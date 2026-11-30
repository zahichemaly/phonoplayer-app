package com.zc.phonoplayer.feature.library.artists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class ArtistsViewModel @Inject constructor(
    libraryRepository: LibraryRepository,
) : ViewModel() {

    val uiState: StateFlow<ArtistsUiState> = libraryRepository.observeArtists()
        .map<_, ArtistsUiState>(ArtistsUiState::Success)
        .catch { emit(ArtistsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), ArtistsUiState.Loading)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
