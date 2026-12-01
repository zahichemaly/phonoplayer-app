package com.zc.phonoplayer.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.feature.library.navigation.AlbumsKey
import com.zc.phonoplayer.feature.library.navigation.ArtistsKey
import com.zc.phonoplayer.feature.library.navigation.SongsKey
import com.zc.phonoplayer.core.designsystem.R as DesignR

/**
 * The five destinations in the floating navigation bar, one per
 * [NavigationTab], in their default order. The bar shows them in the order
 * saved in Settings.
 */
internal enum class TopLevelDestination(
    val tab: NavigationTab,
    val key: NavKey,
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int,
) {
    Home(NavigationTab.Home, HomeKey, PhonoIcons.Home, DesignR.string.phono_tab_home),
    Songs(NavigationTab.Songs, SongsKey, PhonoIcons.Songs, DesignR.string.phono_tab_songs),
    Albums(NavigationTab.Albums, AlbumsKey, PhonoIcons.Albums, DesignR.string.phono_tab_albums),
    Artists(NavigationTab.Artists, ArtistsKey, PhonoIcons.Artists, DesignR.string.phono_tab_artists),
    Playlists(NavigationTab.Playlists, PlaylistsKey, PhonoIcons.Playlists, DesignR.string.phono_tab_playlists),
    ;

    companion object {
        /** Every destination's key, always in the default order (each tab's back stack is remembered by it). */
        val keys: Set<NavKey> = entries.mapTo(LinkedHashSet(), TopLevelDestination::key)

        fun of(tab: NavigationTab): TopLevelDestination = entries.first { it.tab == tab }
    }
}
