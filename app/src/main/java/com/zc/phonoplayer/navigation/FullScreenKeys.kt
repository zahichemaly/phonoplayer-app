package com.zc.phonoplayer.navigation

import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.feature.library.navigation.SearchKey
import com.zc.phonoplayer.feature.player.navigation.NowPlayingKey
import com.zc.phonoplayer.feature.player.navigation.QueueKey
import com.zc.phonoplayer.feature.settings.navigation.SettingsKey

/**
 * Destinations that take the whole screen, with no floating nav bar or mini
 * player over them. The bars show everywhere else: over the tabs and the
 * pages opened from them, such as an album or an artist. Search keeps them
 * out of the keyboard's way.
 */
internal val FullScreenKeys: Set<NavKey> = setOf(NowPlayingKey, QueueKey, SearchKey, SettingsKey, SoundLabKey)
