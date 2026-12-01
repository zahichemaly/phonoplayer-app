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
 * @property onlyMusic the library leaves out audio that apps keep in their own
 *   folders, such as WhatsApp's voice notes and audio messages. On by default.
 * @property themeMode dark, light, or the system's setting.
 * @property tabOrder the navigation bar's tabs, every one once. The first is
 *   where the app opens.
 */
public data class UserPreferences(
    val songsSortOrder: SortOrder = SortOrder.RecentlyAdded,
    val albumsSortOrder: AlbumSortOrder = AlbumSortOrder.RecentlyAdded,
    val artistsSortOrder: ArtistSortOrder = ArtistSortOrder.Name,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.Off,
    val showRemainingTime: Boolean = false,
    val onlyMusic: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.System,
    val tabOrder: List<NavigationTab> = NavigationTab.entries,
)
