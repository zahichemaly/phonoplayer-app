package com.zc.phonoplayer.feature.library.artists

import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistSortOrder

internal sealed interface ArtistsUiState {
    data object Loading : ArtistsUiState

    /** The library's artists in [sortOrder]; empty when there's no music on the phone. */
    data class Success(
        val artists: List<Artist>,
        val sortOrder: ArtistSortOrder,
    ) : ArtistsUiState

    data object Error : ArtistsUiState
}
