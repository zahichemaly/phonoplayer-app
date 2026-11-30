package com.zc.phonoplayer.core.model

/** How the Artists list is ordered. Names compare by the device locale, ignoring case. */
public enum class ArtistSortOrder {
    /** A–Z by name, the unknown artist last. */
    Name,

    /** Newest first, by each artist's most recently added song. */
    RecentlyAdded,

    /** The artists with the most songs first. */
    MostSongs,
}
