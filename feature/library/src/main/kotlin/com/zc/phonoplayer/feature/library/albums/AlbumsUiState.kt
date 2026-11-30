package com.zc.phonoplayer.feature.library.albums

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.SortOrder

internal sealed interface AlbumsUiState {
    data object Loading : AlbumsUiState

    /** The library's albums in [sortOrder]; empty when there's no music on the phone. */
    data class Success(val albums: List<Album>, val sortOrder: SortOrder) : AlbumsUiState

    data object Error : AlbumsUiState
}
