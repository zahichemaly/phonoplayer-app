package com.zc.phonoplayer.feature.library.songs

import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SortOrder

internal sealed interface SongsUiState {
    data object Loading : SongsUiState

    /** The library's songs in [sortOrder]; empty when there's no music on the phone. */
    data class Success(val songs: List<Song>, val sortOrder: SortOrder) : SongsUiState

    data object Error : SongsUiState
}
