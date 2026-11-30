package com.zc.phonoplayer.core.model

/** How the Albums tab is ordered. Names compare by the device locale, ignoring case. */
public enum class AlbumSortOrder {
    /** A–Z by title, untitled albums last. */
    Title,

    /** A–Z by artist, then each artist's albums oldest first. */
    Artist,

    /** Newest year first, undated albums last. */
    Year,

    /** Newest first, by each album's most recently added song. */
    RecentlyAdded,
}
