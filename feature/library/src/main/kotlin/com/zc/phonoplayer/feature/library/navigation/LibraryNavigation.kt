package com.zc.phonoplayer.feature.library.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.feature.library.albumdetail.AlbumDetailRoute
import com.zc.phonoplayer.feature.library.albums.AlbumsRoute
import com.zc.phonoplayer.feature.library.artistdetail.ArtistDetailRoute
import com.zc.phonoplayer.feature.library.artists.ArtistsRoute
import com.zc.phonoplayer.feature.library.search.SearchRoute
import com.zc.phonoplayer.feature.library.songs.SongsRoute
import kotlinx.serialization.Serializable

/** The Songs tab. */
@Serializable
public data object SongsKey : NavKey

/** The Albums tab. */
@Serializable
public data object AlbumsKey : NavKey

/** The Artists tab. */
@Serializable
public data object ArtistsKey : NavKey

/** An album's page, for the [AlbumId] with this value. */
@Serializable
public data class AlbumDetailKey(val albumId: Long) : NavKey

/** An artist's page, for the [ArtistId] with this value. */
@Serializable
public data class ArtistDetailKey(val artistId: Long) : NavKey

/** Search across the library, opened from any tab's Search button. */
@Serializable
public data object SearchKey : NavKey

/**
 * Adds the Songs, Albums and Artists tabs, and the album, artist and Search
 * pages, which slide in over the tab and slide away on Back ([SlidingPage]).
 *
 * @param onOpenAlbum opens an album's page, from the Albums tab, an artist or Search.
 * @param onOpenArtist opens an artist's page, from the Artists tab, an album or Search.
 * @param onBack leaves an album, artist or Search page.
 * @param headerActions the buttons at the top right of each tab (Search and More).
 */
public fun EntryProviderScope<NavKey>.libraryEntries(
    onOpenAlbum: (AlbumId) -> Unit,
    onOpenArtist: (ArtistId) -> Unit,
    onBack: () -> Unit,
    headerActions: @Composable () -> Unit,
) {
    entry<SongsKey> { SongsRoute(headerActions = headerActions) }
    entry<AlbumsKey> { AlbumsRoute(headerActions = headerActions, onAlbumClick = onOpenAlbum) }
    entry<ArtistsKey> { ArtistsRoute(headerActions = headerActions, onArtistClick = onOpenArtist) }
    entry<SearchKey>(metadata = SlidingPage) {
        SearchRoute(onBackClick = onBack, onAlbumClick = onOpenAlbum, onArtistClick = onOpenArtist)
    }
    entry<AlbumDetailKey>(metadata = SlidingPage) { key ->
        AlbumDetailRoute(albumId = AlbumId(key.albumId), onBackClick = onBack, onArtistClick = onOpenArtist)
    }
    entry<ArtistDetailKey>(metadata = SlidingPage) { key ->
        ArtistDetailRoute(artistId = ArtistId(key.artistId), onBackClick = onBack, onAlbumClick = onOpenAlbum)
    }
}
