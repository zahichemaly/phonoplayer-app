package com.zc.phonoplayer.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.R
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.feature.library.navigation.AlbumsKey
import com.zc.phonoplayer.feature.library.navigation.ArtistsKey
import com.zc.phonoplayer.feature.library.navigation.SongsKey

/** The five destinations in the floating navigation bar, in order. */
internal enum class TopLevelDestination(
    val key: NavKey,
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int,
) {
    Home(HomeKey, PhonoIcons.Home, R.string.nav_home),
    Songs(SongsKey, PhonoIcons.Songs, R.string.nav_songs),
    Albums(AlbumsKey, PhonoIcons.Albums, R.string.nav_albums),
    Artists(ArtistsKey, PhonoIcons.Artists, R.string.nav_artists),
    Playlists(PlaylistsKey, PhonoIcons.Playlists, R.string.nav_playlists),
    ;

    companion object {
        val keys: Set<NavKey> = entries.mapTo(LinkedHashSet(), TopLevelDestination::key)
    }
}
