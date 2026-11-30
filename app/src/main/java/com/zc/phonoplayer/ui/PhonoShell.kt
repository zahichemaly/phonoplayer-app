package com.zc.phonoplayer.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBars
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBar
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBarItem
import com.zc.phonoplayer.feature.library.navigation.libraryEntries
import com.zc.phonoplayer.home.HomePlaceholder
import com.zc.phonoplayer.lab.SoundLabScreen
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
 * floating navigation bar shows over a tab's root. The mini player stays
 * hidden until playback exists.
 */
@Composable
internal fun PhonoShell(modifier: Modifier = Modifier) {
    val navigationState = rememberNavigationState(startKey = HomeKey, topLevelKeys = TopLevelDestination.keys)
    val navigator = remember(navigationState) { Navigator(navigationState) }
    val entryProvider = remember(navigator) {
        entryProvider<NavKey> {
            entry<HomeKey> { HomePlaceholder(onOpenSoundLabClick = { navigator.navigate(SoundLabKey) }) }
            libraryEntries()
            entry<PlaylistsKey> { PlaylistsPlaceholder() }
            entry<SoundLabKey> { SoundLabScreen() }
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box {
            NavDisplay(
                entries = navigationState.toEntries(entryProvider),
                onBack = navigator::goBack,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                popTransitionSpec = { fadeIn() togetherWith fadeOut() },
            )
            if (navigationState.isAtTopLevel) {
                PhonoFloatingBars(modifier = Modifier.align(Alignment.BottomCenter)) {
                    PhonoNavigationBar {
                        TopLevelDestination.entries.forEach { destination ->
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
