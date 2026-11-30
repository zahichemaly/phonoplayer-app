package com.zc.phonoplayer.core.model

/** How the Songs and Albums lists are ordered. Names compare by the device locale, ignoring case. */
public enum class SortOrder {
    /** A–Z by title. */
    Title,

    /** A–Z by artist, then by album and track order. */
    Artist,

    /** Newest first, keeping an album added at once in track order. */
    RecentlyAdded,
}
