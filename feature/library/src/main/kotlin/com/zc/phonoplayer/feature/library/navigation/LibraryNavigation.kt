package com.zc.phonoplayer.feature.library.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.feature.library.albumdetail.AlbumDetailRoute
import com.zc.phonoplayer.feature.library.albums.AlbumsRoute
import com.zc.phonoplayer.feature.library.artistdetail.ArtistDetailRoute
import com.zc.phonoplayer.feature.library.artists.ArtistsRoute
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

/**
 * Adds the Songs, Albums and Artists tabs and the album and artist pages,
 * which slide in over the tab and slide away on Back ([SlidingPage]).
 *
 * @param onOpenAlbum opens an album's page, from the Albums tab or an artist.
 * @param onOpenArtist opens an artist's page, from the Artists tab or an album.
 * @param onBack leaves an album or artist page.
 */
public fun EntryProviderScope<NavKey>.libraryEntries(
    onOpenAlbum: (AlbumId) -> Unit,
    onOpenArtist: (ArtistId) -> Unit,
    onBack: () -> Unit,
) {
    entry<SongsKey> { SongsRoute() }
    entry<AlbumsKey> { AlbumsRoute(onAlbumClick = onOpenAlbum) }
    entry<ArtistsKey> { ArtistsRoute(onArtistClick = onOpenArtist) }
    entry<AlbumDetailKey>(metadata = SlidingPage) { key ->
        AlbumDetailRoute(albumId = AlbumId(key.albumId), onBackClick = onBack, onArtistClick = onOpenArtist)
    }
    entry<ArtistDetailKey>(metadata = SlidingPage) { key ->
        ArtistDetailRoute(artistId = ArtistId(key.artistId), onBackClick = onBack, onAlbumClick = onOpenAlbum)
    }
}
