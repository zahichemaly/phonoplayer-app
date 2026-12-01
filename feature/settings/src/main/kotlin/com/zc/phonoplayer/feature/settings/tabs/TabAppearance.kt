package com.zc.phonoplayer.feature.settings.tabs

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.core.designsystem.R as DesignR

/** The tab's icon, as in the navigation bar. */
@DrawableRes
internal fun NavigationTab.icon(): Int = when (this) {
    NavigationTab.Home -> PhonoIcons.Home
    NavigationTab.Songs -> PhonoIcons.Songs
    NavigationTab.Albums -> PhonoIcons.Albums
    NavigationTab.Artists -> PhonoIcons.Artists
    NavigationTab.Playlists -> PhonoIcons.Playlists
}

/** The tab's name, as in the navigation bar. */
@StringRes
internal fun NavigationTab.label(): Int = when (this) {
    NavigationTab.Home -> DesignR.string.phono_tab_home
    NavigationTab.Songs -> DesignR.string.phono_tab_songs
    NavigationTab.Albums -> DesignR.string.phono_tab_albums
    NavigationTab.Artists -> DesignR.string.phono_tab_artists
    NavigationTab.Playlists -> DesignR.string.phono_tab_playlists
}
