package com.zc.phonoplayer.feature.player.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoAmbientArtwork
import com.zc.phonoplayer.core.designsystem.component.PhonoGlass
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.QueueSource
import com.zc.phonoplayer.core.playback.RepeatMode
import com.zc.phonoplayer.feature.player.R
import com.zc.phonoplayer.feature.player.components.PlayPauseButton
import com.zc.phonoplayer.feature.player.components.PlayerTopBar
import com.zc.phonoplayer.feature.player.components.RepeatButton
import com.zc.phonoplayer.feature.player.components.ShuffleButton
import com.zc.phonoplayer.feature.player.components.SkipButton
import com.zc.phonoplayer.feature.player.preview.previewCurrentSong
import com.zc.phonoplayer.feature.player.preview.previewUpNext
import kotlin.time.Duration.Companion.seconds
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
internal fun QueueRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QueueViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Read only by the card's progress line.
    val progress = viewModel.progress.collectAsStateWithLifecycle()
    val close by rememberUpdatedState(onClose)
    val empty = uiState is QueueUiState.Empty
    LaunchedEffect(empty) {
        if (empty) close()
    }
    QueueScreen(
        uiState = uiState,
        progress = { progress.value },
        onClose = onClose,
        onSongClick = viewModel::onSongClick,
        onMove = viewModel::onMove,
        onPlayPauseClick = viewModel::onPlayPauseClick,
        onPreviousClick = viewModel::onPreviousClick,
        onNextClick = viewModel::onNextClick,
        onShuffleClick = viewModel::onShuffleClick,
        onRepeatClick = viewModel::onRepeatClick,
        modifier = modifier,
    )
}

@Composable
internal fun QueueScreen(
    uiState: QueueUiState,
    progress: () -> PlaybackProgress,
    onClose: () -> Unit,
    onSongClick: (position: Int) -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val ready = uiState as? QueueUiState.Ready ?: return@Surface
        Box(modifier = Modifier.fillMaxSize()) {
            PhonoAmbientArtwork(
                artworkUri = ready.current.artworkUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(AMBIENT_HEIGHT),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    ),
            ) {
                PlayerTopBar(closeDescription = stringResource(R.string.player_back_to_player), onClose = onClose) {
                    Text(
                        text = stringResource(R.string.player_queue_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                UpNextList(
                    ready = ready,
                    progress = progress,
                    onSongClick = onSongClick,
                    onMove = onMove,
                    modifier = Modifier.weight(1f),
                )
            }
            BottomScrim(modifier = Modifier.align(Alignment.BottomCenter))
            ControlsPill(
                ready = ready,
                onPlayPauseClick = onPlayPauseClick,
                onPreviousClick = onPreviousClick,
                onNextClick = onNextClick,
                onShuffleClick = onShuffleClick,
                onRepeatClick = onRepeatClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = PhonoTheme.spacing.gutter, vertical = PhonoTheme.spacing.extraLarge),
            )
        }
    }
}

/**
 * The now-playing card, then what plays next. The list follows a drag
 * locally and reports one move when the row is dropped.
 */
@Composable
private fun UpNextList(
    ready: QueueUiState.Ready,
    progress: () -> PlaybackProgress,
    onSongClick: (Int) -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val session = remember(ready.upNext) { ReorderSession(ready.upNext) }
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(listState) { from, to ->
        if (session.move(from.key, to.key)) haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = PhonoTheme.spacing.gutter,
            end = PhonoTheme.spacing.gutter,
            top = CardShadowRoom,
            bottom = navigationBar + ListBottomPadding,
        ),
    ) {
        item(key = "current", contentType = "current") {
            NowPlayingCard(song = ready.current, isPlaying = ready.isPlaying, progress = progress)
        }
        item(key = "header", contentType = "header") {
            SectionHeader(source = ready.source, count = session.items.size)
        }
        if (session.items.isEmpty()) {
            item(key = "empty", contentType = "empty") {
                Text(
                    text = stringResource(R.string.player_queue_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = PhonoTheme.spacing.large),
                )
            }
        }
        itemsIndexed(
            items = session.items,
            key = { _, item -> item.key },
            contentType = { _, _ -> "song" },
        ) { position, item ->
            ReorderableQueueRow(
                state = reorderState,
                item = item,
                accessibilityActions = moveActions(position, session.items.lastIndex, onMove),
                onClick = { onSongClick(position) },
                onDragStart = {
                    session.start(item.key)
                    haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                },
                onDragStop = { session.finish(item.key)?.let { (from, to) -> onMove(from, to) } },
            )
        }
    }
}

/** Fades the list out under the floating controls, solid behind the system navigation bar. */
@Composable
private fun BottomScrim(modifier: Modifier = Modifier) {
    val background = MaterialTheme.colorScheme.background
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val height = ScrimHeight + navigationBar
    val systemBar = 1f - navigationBar / height
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    SCRIM_SOLID_FROM to background.copy(alpha = SCRIM_ALPHA),
                    systemBar.coerceAtLeast(SCRIM_SOLID_FROM) to background,
                    1f to background,
                ),
            ),
    )
}

/** The floating glass pill with shuffle, previous, play/pause, next and repeat. */
@Composable
private fun ControlsPill(
    ready: QueueUiState.Ready,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PhonoGlass(
        modifier = modifier
            .fillMaxWidth()
            .height(PillHeight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = PhonoTheme.spacing.small),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShuffleButton(enabled = ready.shuffleEnabled, onClick = onShuffleClick)
            SkipButton(forward = false, onClick = onPreviousClick, size = PillButtonSize, iconSize = PillIconSize)
            PlayPauseButton(
                isPlaying = ready.isPlaying,
                onClick = onPlayPauseClick,
                size = PillPlaySize,
                iconSize = PillIconSize,
            )
            SkipButton(forward = true, onClick = onNextClick, size = PillButtonSize, iconSize = PillIconSize)
            RepeatButton(mode = ready.repeatMode, onClick = onRepeatClick)
        }
    }
}

private const val AMBIENT_HEIGHT = 0.6f
private const val SCRIM_SOLID_FROM = 0.6f
private const val SCRIM_ALPHA = 0.92f
private val PillHeight = 72.dp
private val PillButtonSize = 48.dp
private val PillPlaySize = 56.dp
private val PillIconSize = 26.dp
private val ScrimHeight = 170.dp

/**
 * Room above the now-playing card for its glass shadow, which reaches about
 * 24 dp above it. The list clips at its top edge, so with less room the shadow
 * ends in a straight line across the screen.
 */
private val CardShadowRoom = 24.dp

/** Room under the last row for the floating controls. */
private val ListBottomPadding = 120.dp

@PreviewLightDark
@Composable
private fun QueueScreenPreview() {
    PhonoplayerTheme {
        QueueScreen(
            uiState = QueueUiState.Ready(
                current = previewCurrentSong,
                isPlaying = true,
                upNext = previewUpNext.toQueueItems(),
                source = QueueSource.Album("Lunar Bloom"),
                shuffleEnabled = false,
                repeatMode = RepeatMode.All,
            ),
            progress = { PlaybackProgress(84.seconds, 222.seconds) },
            onClose = {},
            onSongClick = {},
            onMove = { _, _ -> },
            onPlayPauseClick = {},
            onPreviousClick = {},
            onNextClick = {},
            onShuffleClick = {},
            onRepeatClick = {},
        )
    }
}
