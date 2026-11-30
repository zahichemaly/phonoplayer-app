package com.zc.phonoplayer.core.model

/**
 * The choices a person makes that the app keeps from one launch to the next.
 * Settings join these as they're built.
 *
 * @property songsSortOrder how the Songs tab is ordered. Newest first, as in the design.
 * @property albumsSortOrder how the Albums tab is ordered. Newest first, as in the design.
 * @property artistsSortOrder how the Artists tab is ordered.
 * @property shuffleEnabled whether the player shuffles. Play buttons that set
 *   shuffle themselves (Play, Shuffle) change it; tapping a song keeps it.
 * @property repeatMode what the player does when a song ends.
 * @property showRemainingTime Now Playing shows the time left in the song
 *   rather than its length, under the seek bar.
 */
public data class UserPreferences(
    val songsSortOrder: SortOrder = SortOrder.RecentlyAdded,
    val albumsSortOrder: AlbumSortOrder = AlbumSortOrder.RecentlyAdded,
    val artistsSortOrder: ArtistSortOrder = ArtistSortOrder.Name,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val showRemainingTime: Boolean = false,
)
