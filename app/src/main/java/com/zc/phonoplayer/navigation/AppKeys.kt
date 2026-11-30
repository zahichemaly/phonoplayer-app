package com.zc.phonoplayer.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Destinations that live in :app until their features are built.

/** The Home tab (a placeholder for now). */
@Serializable
data object HomeKey : NavKey

/** The Playlists tab (a placeholder for now). */
@Serializable
data object PlaylistsKey : NavKey

/** Settings, from the More menu on every tab (empty for now). */
@Serializable
data object SettingsKey : NavKey

/** The gramophone Sound lab prototype, reachable from Home until Settings exists. */
@Serializable
data object SoundLabKey : NavKey
