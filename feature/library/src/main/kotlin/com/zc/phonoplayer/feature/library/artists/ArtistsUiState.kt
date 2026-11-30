package com.zc.phonoplayer.feature.library.artists

import com.zc.phonoplayer.core.model.Artist

internal sealed interface ArtistsUiState {
    data object Loading : ArtistsUiState

    /** The library's artists A–Z; empty when there's no music on the phone. */
    data class Success(val artists: List<Artist>) : ArtistsUiState

    data object Error : ArtistsUiState
}
