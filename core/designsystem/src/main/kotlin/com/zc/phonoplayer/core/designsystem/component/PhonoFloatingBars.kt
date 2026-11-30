package com.zc.phonoplayer.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zc.phonoplayer.core.designsystem.preview.PreviewArt
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme

/**
 * Places the [miniPlayer] 10 dp above the [navigationBar], 16 dp from the
 * screen edges and above the system navigation bar. Put it at the bottom of a
 * `Box` over the screen's content, which scrolls under it.
 *
 * @param scrim draw the bottom scrim (Background, fading in over about 200 dp,
 *   solid behind the system navigation bar) that keeps the bars readable over
 *   content.
 */
@Composable
public fun PhonoFloatingBars(
    modifier: Modifier = Modifier,
    miniPlayer: (@Composable () -> Unit)? = null,
    scrim: Boolean = true,
    navigationBar: @Composable () -> Unit,
) {
    val background = MaterialTheme.colorScheme.background
    val bottomInset = WindowInsets.navigationBars.getBottom(LocalDensity.current)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (scrim) {
                    Modifier.drawBehind {
                        val height = PhonoFloatingBarsDefaults.ScrimHeight.toPx() + bottomInset
                        val top = size.height - height
                        // Solid behind the system navigation bar, so it reads as the screen's background.
                        val systemBar = 1f - bottomInset / height
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to background.copy(alpha = 0f),
                                SCRIM_SOLID_FROM to background.copy(alpha = SCRIM_ALPHA),
                                systemBar.coerceAtLeast(SCRIM_SOLID_FROM) to background,
                                1f to background,
                                startY = top,
                                endY = size.height,
                            ),
                            topLeft = Offset(0f, top),
                            size = Size(size.width, height),
                        )
                    }
                } else {
                    Modifier
                },
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                start = PhonoFloatingBarsDefaults.EdgeMargin,
                end = PhonoFloatingBarsDefaults.EdgeMargin,
                bottom = PhonoFloatingBarsDefaults.EdgeMargin,
            ),
        verticalArrangement = Arrangement.spacedBy(PhonoFloatingBarsDefaults.Gap),
    ) {
        miniPlayer?.invoke()
        navigationBar()
    }
}

/** Sizes for the floating bars, for screens that scroll under them. */
public object PhonoFloatingBarsDefaults {
    /** Height of the nav bar and the mini player. */
    public val BarHeight: Dp = 64.dp

    /**
     * Bottom padding for lists under both bars, on top of the navigation bar
     * inset, so the last row can scroll clear of them.
     */
    public val ContentBottomPadding: Dp = 174.dp

    internal val EdgeMargin: Dp = 16.dp
    internal val Gap: Dp = 10.dp
    internal val ScrimHeight: Dp = 200.dp
}

/** Where the scrim reaches its full 90 %, as a fraction of its height. */
private const val SCRIM_SOLID_FROM = 0.6f
private const val SCRIM_ALPHA = 0.9f

@PreviewLightDark
@Composable
private fun PhonoFloatingBarsPreview() {
    PhonoplayerTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(MaterialTheme.colorScheme.background),
        ) {
            // Stand-in content scrolling under the bars.
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(4) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.large),
                    )
                }
            }
            PhonoFloatingBars(
                modifier = Modifier.align(Alignment.BottomCenter),
                miniPlayer = {
                    PhonoMiniPlayer(
                        title = "Midnight Arcade",
                        artist = "Nova Reyes",
                        art = PreviewArt.LunarBloom.painter,
                        isPlaying = true,
                        progress = { 0.38f },
                        onClick = {},
                        onPreviousClick = {},
                        onPlayPauseClick = {},
                        onNextClick = {},
                    )
                },
            ) {
                PhonoNavigationBar {
                    PreviewDestinations.forEachIndexed { index, (icon, label) ->
                        PhonoNavigationBarItem(
                            selected = index == 0,
                            onClick = {},
                            icon = painterResource(icon),
                            label = label,
                        )
                    }
                }
            }
        }
    }
}
