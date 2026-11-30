package com.zc.phonoplayer.core.designsystem.preview

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBars
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBarsDefaults
import com.zc.phonoplayer.core.designsystem.component.PhonoMiniPlayer
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBar
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBarItem
import com.zc.phonoplayer.core.designsystem.component.PreviewDestinations
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme

/**
 * Every design-system piece on one page: colors, type, the four disc styles,
 * icons, and the floating bars over scrolling content. Play / pause in the
 * mini player starts and freezes every spinning disc. For previews and
 * debug screens; call it inside [PhonoplayerTheme].
 */
@Composable
public fun PhonoGallery(modifier: Modifier = Modifier) {
    var playing by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    val spacing = PhonoTheme.spacing
    val statusBar = WindowInsets.statusBars.asPaddingValues()
    val navigationBar = WindowInsets.navigationBars.asPaddingValues()
    val bottomPadding = navigationBar.calculateBottomPadding() + PhonoFloatingBarsDefaults.ContentBottomPadding

    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.gutter)
                    .padding(top = statusBar.calculateTopPadding() + spacing.medium, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(spacing.huge),
            ) {
                GalleryHeader()
                ColorSection()
                TypeSection()
                DiscSection(spinning = playing)
                IconSection()
            }
            GalleryBars(
                playing = playing,
                onPlayPauseClick = { playing = !playing },
                selected = selected,
                onSelect = { selected = it },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun GalleryHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small)) {
        Text(
            text = "DESIGN SYSTEM",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = "Phonoplayer", style = MaterialTheme.typography.displayLarge)
        Text(
            text = "Warm neutral surfaces, one brass accent, and records as the artwork.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GalleryBars(
    playing: Boolean,
    onPlayPauseClick: () -> Unit,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    PhonoFloatingBars(
        modifier = modifier,
        miniPlayer = {
            PhonoMiniPlayer(
                title = "Midnight Arcade",
                artist = "Nova Reyes",
                art = PreviewArt.LunarBloom.painter,
                isPlaying = playing,
                progress = { 0.38f },
                onClick = {},
                onPreviousClick = {},
                onPlayPauseClick = onPlayPauseClick,
                onNextClick = {},
            )
        },
    ) {
        PhonoNavigationBar {
            PreviewDestinations.forEachIndexed { index, (icon, label) ->
                PhonoNavigationBarItem(
                    selected = selected == index,
                    onClick = { onSelect(index) },
                    icon = painterResource(icon),
                    label = label,
                )
            }
        }
    }
}

// Previews ------------------------------------------------------------------

@Preview(name = "Gallery · dark", widthDp = 390, heightDp = 1900, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Gallery · light", widthDp = 390, heightDp = 1900, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun PhonoGalleryPreview() {
    PhonoplayerTheme { PhonoGallery() }
}
