package com.zc.phonoplayer.core.model

/** What in the library matches a search, best matches first in each list. */
public data class SearchResults(
    val songs: List<Song>,
    val albums: List<Album>,
    val artists: List<Artist>,
) {
    /** Whether nothing matched. */
    val isEmpty: Boolean
        get() = songs.isEmpty() && albums.isEmpty() && artists.isEmpty()

    public companion object {
        /** No matches. */
        public val Empty: SearchResults = SearchResults(emptyList(), emptyList(), emptyList())
    }
}
