package com.zc.phonoplayer.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBars
import com.zc.phonoplayer.core.designsystem.component.PhonoHeaderActions
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBar
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBarItem
import com.zc.phonoplayer.core.model.NavigationTab
import com.zc.phonoplayer.feature.library.navigation.AlbumDetailKey
import com.zc.phonoplayer.feature.library.navigation.ArtistDetailKey
import com.zc.phonoplayer.feature.library.navigation.SearchKey
import com.zc.phonoplayer.feature.library.navigation.SlidingPage
import com.zc.phonoplayer.feature.library.navigation.libraryEntries
import com.zc.phonoplayer.feature.player.navigation.NowPlayingKey
import com.zc.phonoplayer.feature.player.navigation.QueueKey
import com.zc.phonoplayer.feature.player.navigation.playerEntries
import com.zc.phonoplayer.feature.settings.navigation.SettingsKey
import com.zc.phonoplayer.feature.settings.navigation.settingsEntries
import com.zc.phonoplayer.home.HomePlaceholder
import com.zc.phonoplayer.lab.SoundLabScreen
import com.zc.phonoplayer.miniplayer.MiniPlayer
import com.zc.phonoplayer.miniplayer.MiniPlayerUiState
import com.zc.phonoplayer.miniplayer.MiniPlayerViewModel
import com.zc.phonoplayer.navigation.HomeKey
import com.zc.phonoplayer.navigation.Navigator
import com.zc.phonoplayer.navigation.PlaylistsKey
import com.zc.phonoplayer.navigation.SoundLabKey
import com.zc.phonoplayer.navigation.TopLevelDestination
import com.zc.phonoplayer.navigation.rememberNavigationState
import com.zc.phonoplayer.navigation.toEntries
import com.zc.phonoplayer.playlists.PlaylistsPlaceholder

/**
 * The tabs: each top-level destination keeps its own back stack, and the
 * floating navigation bar shows over the tabs and the pages opened from them
 * (an album, an artist), with the mini player above it while something is
 * queued. The mini player opens Now Playing on top of the current tab, and
 * Now Playing opens Queue, or the album or artist it's playing from in its
 * place.
 *
 * @param tabs the tabs in the navigation bar, in the order saved in Settings
 *   (hidden ones left out). The app opens on the first.
 */
@Composable
internal fun PhonoShell(
    tabs: List<NavigationTab>,
    modifier: Modifier = Modifier,
    miniPlayerViewModel: MiniPlayerViewModel = hiltViewModel(),
) {
    val miniPlayer by miniPlayerViewModel.uiState.collectAsStateWithLifecycle()
    // Read only inside the ring's draw lambda, so ticks don't recompose the shell.
    val miniPlayerProgress = miniPlayerViewModel.progress.collectAsStateWithLifecycle()
    val destinations = remember(tabs) { tabs.map(TopLevelDestination::of) }
    val navigationState = rememberNavigationState(
        shownKeys = destinations.map(TopLevelDestination::key),
        topLevelKeys = TopLevelDestination.keys,
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }
    LaunchedEffect(destinations) { navigator.leaveHiddenTab() }
    val entryProvider = remember(navigator) { appEntryProvider(navigator) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box {
            NavDisplay(
                entries = navigationState.toEntries(entryProvider),
                onBack = navigator::goBack,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                popTransitionSpec = { fadeIn() togetherWith fadeOut() },
            )
            if (navigationState.showsFloatingBars) {
                PhonoFloatingBars(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    miniPlayer = (miniPlayer as? MiniPlayerUiState.Showing)?.let { state ->
                        {
                            MiniPlayer(
                                state = state,
                                progress = { miniPlayerProgress.value },
                                onClick = { navigator.navigate(NowPlayingKey) },
                                onPreviousClick = miniPlayerViewModel::onPreviousClick,
                                onPlayPauseClick = miniPlayerViewModel::onPlayPauseClick,
                                onNextClick = miniPlayerViewModel::onNextClick,
                            )
                        }
                    },
                ) {
                    PhonoNavigationBar {
                        destinations.forEach { destination ->
                            PhonoNavigationBarItem(
                                selected = destination.key == navigationState.topLevelKey,
                                onClick = { navigator.navigate(destination.key) },
                                icon = painterResource(destination.icon),
                                label = stringResource(destination.label),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Every destination in the app, each wired to [navigator]. */
private fun appEntryProvider(navigator: Navigator): (NavKey) -> NavEntry<NavKey> = entryProvider {
    // The buttons at the top right of every tab.
    val headerActions: @Composable () -> Unit = {
        PhonoHeaderActions(
            onSearchClick = { navigator.navigate(SearchKey) },
            onSettingsClick = { navigator.navigate(SettingsKey) },
        )
    }
    entry<HomeKey> { HomePlaceholder(headerActions = headerActions) }
    libraryEntries(
        onOpenAlbum = { id -> navigator.navigate(AlbumDetailKey(id.value)) },
        onOpenArtist = { id -> navigator.navigate(ArtistDetailKey(id.value)) },
        onBack = navigator::goBack,
        headerActions = headerActions,
    )
    playerEntries(
        onClose = navigator::goBack,
        onOpenQueue = { navigator.navigate(QueueKey) },
        onOpenAlbum = { id -> navigator.replaceCurrent(AlbumDetailKey(id.value)) },
        onOpenArtist = { id -> navigator.replaceCurrent(ArtistDetailKey(id.value)) },
    )
    entry<PlaylistsKey> { PlaylistsPlaceholder(headerActions = headerActions) }
    settingsEntries(
        metadata = SlidingPage,
        onBack = navigator::goBack,
        onOpenSoundLab = { navigator.navigate(SoundLabKey) },
    )
    entry<SoundLabKey>(metadata = SlidingPage) { SoundLabScreen(onBackClick = navigator::goBack) }
}
