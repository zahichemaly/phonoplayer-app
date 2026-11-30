package com.zc.phonoplayer.feature.library.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.feature.library.albums.AlbumsRoute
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

/** Adds the Songs, Albums and Artists destinations. */
public fun EntryProviderScope<NavKey>.libraryEntries() {
    entry<SongsKey> { SongsRoute() }
    entry<AlbumsKey> { AlbumsRoute() }
    entry<ArtistsKey> { ArtistsRoute() }
}
