package com.zc.phonoplayer.core.designsystem.preview

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.component.PhonoDisc
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscCenter
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscDefaults
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscStyle
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBars
import com.zc.phonoplayer.core.designsystem.component.PhonoFloatingBarsDefaults
import com.zc.phonoplayer.core.designsystem.component.PhonoMiniPlayer
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBar
import com.zc.phonoplayer.core.designsystem.component.PhonoNavigationBarItem
import com.zc.phonoplayer.core.designsystem.component.PhonoVinyl
import com.zc.phonoplayer.core.designsystem.component.PreviewDestinations
import com.zc.phonoplayer.core.designsystem.icon.PhonoIcons
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.designsystem.theme.withTabularNumbers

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

    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.gutter)
                    .padding(
                        top = statusBar.calculateTopPadding() + spacing.medium,
                        bottom = navigationBar.calculateBottomPadding() + PhonoFloatingBarsDefaults.ContentBottomPadding,
                    ),
                verticalArrangement = Arrangement.spacedBy(spacing.huge),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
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
                ColorSection()
                TypeSection()
                DiscSection(spinning = playing)
                IconSection()
            }

            PhonoFloatingBars(
                modifier = Modifier.align(Alignment.BottomCenter),
                miniPlayer = {
                    PhonoMiniPlayer(
                        title = "Midnight Arcade",
                        artist = "Nova Reyes",
                        art = PreviewArt.LunarBloom.painter,
                        isPlaying = playing,
                        progress = { 0.38f },
                        onClick = {},
                        onPlayPauseClick = { playing = !playing },
                        onNextClick = {},
                    )
                },
            ) {
                PhonoNavigationBar {
                    PreviewDestinations.forEachIndexed { index, (icon, label) ->
                        PhonoNavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = painterResource(icon),
                            label = label,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

@Composable
private fun ColorSection() {
    val scheme = MaterialTheme.colorScheme
    val phono = PhonoTheme.colors
    val swatches = listOf(
        "Ground" to scheme.background,
        "Surface" to scheme.surfaceContainerLow,
        "Card" to scheme.surfaceContainer,
        "Raised" to scheme.surfaceContainerHighest,
        "Text" to scheme.onSurface,
        "Muted" to scheme.onSurfaceVariant,
        "Quiet" to phono.textTertiary,
        "Brass" to scheme.primary,
        "On brass" to scheme.onPrimary,
        "Brass soft" to scheme.secondaryContainer,
        "Glass" to phono.glass,
        "Line" to scheme.outlineVariant,
    )
    Section("Color") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
        ) {
            swatches.forEach { (name, color) -> Swatch(name, color) }
        }
    }
}

@Composable
private fun Swatch(name: String, color: Color) {
    Column(
        modifier = Modifier.width(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
    ) {
        Box(
            Modifier
                .size(44.dp)
                .background(color, CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        )
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
private fun TypeSection() {
    val type = MaterialTheme.typography
    Section("Type · Space Grotesk + Inter") {
        Column(verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium)) {
            Text("Good evening", style = type.displayLarge)
            Text("Lunar Bloom", style = type.headlineLarge)
            Text("Recently played", style = type.titleLarge)
            Text("Midnight Arcade", style = type.titleSmall)
            Text(
                "Nova Reyes · Lunar Bloom",
                style = type.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "3:42 · 11:08 · 1,284 songs",
                style = type.bodyMedium.withTabularNumbers(),
                color = PhonoTheme.colors.textTertiary,
            )
            Text("CONTINUE LISTENING", style = type.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun DiscSection(spinning: Boolean) {
    val spacing = PhonoTheme.spacing
    Section("PhonoDisc") {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.extraLarge)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DiscCaption("Picture disc") {
                    PhonoDisc(
                        art = PreviewArt.Coastline.painter,
                        contentDescription = "Coastline by Mira Okafor",
                        modifier = Modifier.size(104.dp),
                        spinning = spinning,
                    )
                }
                DiscCaption("Record") {
                    PhonoDisc(
                        art = PreviewArt.LunarBloom.painter,
                        contentDescription = "Lunar Bloom by Nova Reyes",
                        modifier = Modifier.size(104.dp),
                        style = PhonoDiscStyle.Record(),
                        spinning = spinning,
                    )
                }
                DiscCaption("Colored vinyl") {
                    PhonoDisc(
                        vinyl = PhonoVinyl.Blue,
                        contentDescription = "Late Night, 12 songs",
                        modifier = Modifier.size(104.dp),
                    ) {
                        PhonoDiscDefaults.PlaylistLabel(initials = "LN", caption = "12 SONGS")
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DiscCaption("Stack") {
                    PhonoDisc(
                        art = PreviewArt.CopperLines.painter,
                        contentDescription = "Copper Lines",
                        modifier = Modifier.height(104.dp),
                        style = PhonoDiscStyle.Stack,
                    )
                }
                DiscCaption("Liked") {
                    PhonoDisc(
                        vinyl = PhonoVinyl.Gold,
                        contentDescription = "Liked songs",
                        modifier = Modifier.size(104.dp),
                        center = PhonoDiscCenter.None,
                    ) {
                        PhonoDiscDefaults.LikedLabel()
                    }
                }
                DiscCaption("No cover") {
                    PhonoDisc(art = null, contentDescription = null, modifier = Modifier.size(80.dp))
                }
            }
            DiscCaption("Now Playing · spindle") {
                PhonoDisc(
                    art = PreviewArt.LunarBloom.painter,
                    contentDescription = "Lunar Bloom by Nova Reyes",
                    modifier = Modifier.size(240.dp),
                    style = PhonoDiscStyle.Record(PhonoDiscDefaults.NowPlayingLabelFraction),
                    spinning = spinning,
                    center = PhonoDiscCenter.Spindle,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.large)) {
                PhonoVinyl.entries.forEachIndexed { index, vinyl ->
                    PhonoDisc(vinyl = vinyl, contentDescription = null, modifier = Modifier.size(48.dp))
                    if (index == 0) {
                        PhonoDisc(art = PreviewArt.CopperLines.painter, contentDescription = null, modifier = Modifier.size(48.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscCaption(caption: String, disc: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.medium),
    ) {
        disc()
        Text(caption, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun IconSection() {
    val icons = listOf(
        PhonoIcons.Home, PhonoIcons.Songs, PhonoIcons.Albums, PhonoIcons.Artists, PhonoIcons.Playlists,
        PhonoIcons.Search, PhonoIcons.Settings, PhonoIcons.Back, PhonoIcons.ChevronDown, PhonoIcons.More,
        PhonoIcons.Sort, PhonoIcons.Plus, PhonoIcons.DragHandle, PhonoIcons.Play, PhonoIcons.Pause,
        PhonoIcons.Previous, PhonoIcons.Next, PhonoIcons.Shuffle, PhonoIcons.Repeat, PhonoIcons.Queue,
        PhonoIcons.Sleep, PhonoIcons.Output, PhonoIcons.Heart, PhonoIcons.HeartFilled,
    )
    Section("Icons") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.small),
        ) {
            icons.forEach { icon ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
                }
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

@PreviewLightDark
@Composable
private fun FoundationsPreview() {
    PhonoPreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
            ColorSection()
            TypeSection()
        }
    }
}

@PreviewLightDark
@Composable
private fun PhonoIconsPreview() {
    PhonoPreviewSurface { IconSection() }
}
