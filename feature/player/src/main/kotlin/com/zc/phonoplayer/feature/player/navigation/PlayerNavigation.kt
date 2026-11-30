package com.zc.phonoplayer.feature.player.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.feature.player.nowplaying.NowPlayingRoute
import com.zc.phonoplayer.feature.player.queue.QueueRoute
import kotlinx.serialization.Serializable

/** Now Playing, opened from the mini player. */
@Serializable
public data object NowPlayingKey : NavKey

/** The queue, opened from Now Playing. */
@Serializable
public data object QueueKey : NavKey

/**
 * Adds Now Playing and Queue. Both slide up over what's behind them and
 * slide down when closed.
 *
 * @param onClose closes the screen on top (the collapse chevron, or when
 *   nothing is queued any more).
 * @param onOpenQueue opens Queue from Now Playing.
 * @param onOpenAlbum opens the album from Now Playing's "Playing from album".
 * @param onOpenArtist opens the artist from Now Playing's "Playing from artist".
 */
public fun EntryProviderScope<NavKey>.playerEntries(
    onClose: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenAlbum: (AlbumId) -> Unit,
    onOpenArtist: (ArtistId) -> Unit,
) {
    entry<NowPlayingKey>(metadata = SlideUpSheet) {
        NowPlayingRoute(
            onClose = onClose,
            onOpenQueue = onOpenQueue,
            onOpenAlbum = onOpenAlbum,
            onOpenArtist = onOpenArtist,
        )
    }
    entry<QueueKey>(metadata = SlideUpSheet) {
        QueueRoute(onClose = onClose)
    }
}

/** Slides in from the bottom over the screen behind, and back down on Back. */
private val SlideUpSheet: Map<String, Any> =
    NavDisplay.transitionSpec {
        slideInVertically(initialOffsetY = { it }) togetherWith ExitTransition.KeepUntilTransitionsFinished
    } + NavDisplay.popTransitionSpec {
        EnterTransition.None togetherWith slideOutVertically(targetOffsetY = { it })
    } + NavDisplay.predictivePopTransitionSpec {
        EnterTransition.None togetherWith slideOutVertically(targetOffsetY = { it })
    }
