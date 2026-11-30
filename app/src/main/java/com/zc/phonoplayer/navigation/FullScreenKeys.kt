package com.zc.phonoplayer.navigation

import androidx.navigation3.runtime.NavKey
import com.zc.phonoplayer.feature.player.navigation.NowPlayingKey
import com.zc.phonoplayer.feature.player.navigation.QueueKey

/**
 * Destinations that take the whole screen, with no floating nav bar or mini
 * player over them. The bars show everywhere else: over the tabs and the
 * pages opened from them, such as an album or an artist.
 */
internal val FullScreenKeys: Set<NavKey> = setOf(NowPlayingKey, QueueKey, SoundLabKey)
