package com.zc.phonoplayer.feature.player.nowplaying

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zc.phonoplayer.core.designsystem.component.PhonoAmbientArtwork
import com.zc.phonoplayer.core.designsystem.component.PhonoDiscDefaults
import com.zc.phonoplayer.core.designsystem.component.PhonoTurntable
import com.zc.phonoplayer.core.designsystem.component.rememberArtworkPainter
import com.zc.phonoplayer.core.designsystem.theme.PhonoTheme
import com.zc.phonoplayer.core.designsystem.theme.PhonoplayerTheme
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.feature.player.R
import com.zc.phonoplayer.feature.player.components.PlayPauseButton
import com.zc.phonoplayer.feature.player.components.PlayerTopBar
import com.zc.phonoplayer.feature.player.components.RepeatButton
import com.zc.phonoplayer.feature.player.components.ShuffleButton
import com.zc.phonoplayer.feature.player.components.SkipButton
import com.zc.phonoplayer.feature.player.components.albumTitle
import com.zc.phonoplayer.feature.player.components.artistName
import com.zc.phonoplayer.feature.player.components.sourceName
import com.zc.phonoplayer.feature.player.preview.previewCurrentSong
import com.zc.phonoplayer.feature.player.preview.previewUpNext
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun NowPlayingRoute(
    onClose: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenAlbum: (AlbumId) -> Unit,
    onOpenArtist: (ArtistId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NowPlayingViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Read only by the seek bar, so position ticks don't recompose the screen.
    val progress = viewModel.progress.collectAsStateWithLifecycle()
    val close by rememberUpdatedState(onClose)
    val empty = uiState is NowPlayingUiState.Empty
    LaunchedEffect(empty) {
        if (empty) close()
    }
    NowPlayingScreen(
        uiState = uiState,
        progress = { progress.value },
        onClose = onClose,
        onOpenQueue = onOpenQueue,
        onOpenAlbum = onOpenAlbum,
        onOpenArtist = onOpenArtist,
        onPlayPauseClick = viewModel::onPlayPauseClick,
        onPreviousClick = viewModel::onPreviousClick,
        onNextClick = viewModel::onNextClick,
        onSeek = viewModel::onSeek,
        onShuffleClick = viewModel::onShuffleClick,
        onRepeatClick = viewModel::onRepeatClick,
        onTimeClick = viewModel::onTimeClick,
        modifier = modifier,
    )
}

@Composable
internal fun NowPlayingScreen(
    uiState: NowPlayingUiState,
    progress: () -> PlaybackProgress,
    onClose: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenAlbum: (AlbumId) -> Unit,
    onOpenArtist: (ArtistId) -> Unit,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onTimeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val playing = uiState as? NowPlayingUiState.Playing ?: return@Surface
        Box(modifier = Modifier.fillMaxSize()) {
            PhonoAmbientArtwork(
                artworkUri = playing.song.artworkUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(AMBIENT_HEIGHT),
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                SourceTopBar(
                    source = playing.source,
                    song = playing.song,
                    onClose = onClose,
                    onOpenAlbum = onOpenAlbum,
                    onOpenArtist = onOpenArtist,
                )
                TurntableArea(
                    song = playing.song,
                    isPlaying = playing.isPlaying,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(bottom = TurntableGap),
                )
                PlayerControls(
                    playing = playing,
                    progress = progress,
                    onSeek = onSeek,
                    onTimeClick = onTimeClick,
                    onShuffleClick = onShuffleClick,
                    onPreviousClick = onPreviousClick,
                    onPlayPauseClick = onPlayPauseClick,
                    onNextClick = onNextClick,
                    onRepeatClick = onRepeatClick,
                    modifier = Modifier.padding(horizontal = PhonoTheme.spacing.extraLarge),
                )
                UpNextPill(
                    next = playing.next,
                    onClick = onOpenQueue,
                    modifier = Modifier.padding(
                        horizontal = PhonoTheme.spacing.gutter,
                        vertical = PhonoTheme.spacing.large,
                    ),
                )
            }
        }
    }
}

/** Under the turntable: the title, the seek bar with its times, and the transport. */
@Composable
private fun PlayerControls(
    playing: NowPlayingUiState.Playing,
    progress: () -> PlaybackProgress,
    onSeek: (Float) -> Unit,
    onTimeClick: () -> Unit,
    onShuffleClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onRepeatClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PhonoTheme.spacing.large),
    ) {
        SongTitle(song = playing.song)
        SeekSection(
            progress = progress,
            format = playing.format,
            showRemainingTime = playing.showRemainingTime,
            onSeek = onSeek,
            onTimeClick = onTimeClick,
        )
        TransportRow(
            playing = playing,
            onShuffleClick = onShuffleClick,
            onPreviousClick = onPreviousClick,
            onPlayPauseClick = onPlayPauseClick,
            onNextClick = onNextClick,
            onRepeatClick = onRepeatClick,
        )
    }
}

/** The turntable, taking the room that's left, up to its full size. */
@Composable
private fun TurntableArea(
    song: Song,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(horizontal = TurntableMargin),
        contentAlignment = Alignment.Center,
    ) {
        PhonoTurntable(
            art = rememberArtworkPainter(song.artworkUri),
            contentDescription = null,
            playing = isPlaying,
            modifier = Modifier.widthIn(max = TurntableMaxWidth),
        ) {
            PhonoDiscDefaults.RingLabel(ringLabel(song))
        }
    }
}

/** Shuffle, previous, the big play/pause, next and repeat. */
@Composable
private fun TransportRow(
    playing: NowPlayingUiState.Playing,
    onShuffleClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onRepeatClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShuffleButton(enabled = playing.shuffleEnabled, onClick = onShuffleClick)
        SkipButton(forward = false, onClick = onPreviousClick, size = SkipSize, iconSize = SkipIconSize)
        PlayPauseButton(
            isPlaying = playing.isPlaying,
            onClick = onPlayPauseClick,
            size = PlaySize,
            iconSize = PlayIconSize,
            glow = true,
        )
        SkipButton(forward = true, onClick = onNextClick, size = SkipSize, iconSize = SkipIconSize)
        RepeatButton(mode = playing.repeatMode, onClick = onRepeatClick)
    }
}

/**
 * The top bar, titled with where the queue came from. Tapping the title
 * opens the album, or the artist for an artist's queue; "Songs" opens nothing.
 */
@Composable
private fun SourceTopBar(
    source: QueueSource?,
    song: Song,
    onClose: () -> Unit,
    onOpenAlbum: (AlbumId) -> Unit,
    onOpenArtist: (ArtistId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onTitleClick: (() -> Unit)? = when (source) {
        is QueueSource.Album, null -> { -> onOpenAlbum(song.albumId) }
        is QueueSource.Artist -> { -> onOpenArtist(song.artistId) }
        QueueSource.AllSongs -> null
    }
    val titleClickLabel = when (source) {
        is QueueSource.Album, null -> stringResource(R.string.player_open_album)
        is QueueSource.Artist -> stringResource(R.string.player_open_artist)
        QueueSource.AllSongs -> null
    }
    PlayerTopBar(
        closeDescription = stringResource(R.string.player_close),
        onClose = onClose,
        modifier = modifier,
        onTitleClick = onTitleClick,
        titleClickLabel = titleClickLabel,
    ) {
        SourceTitle(source = source, song = song)
    }
}

/**
 * "PLAYING FROM ALBUM" over the album, "PLAYING FROM ARTIST" over the artist,
 * "PLAYING FROM" over "Songs", or "NOW PLAYING" over the song's album.
 */
@Composable
private fun ColumnScope.SourceTitle(
    source: QueueSource?,
    song: Song,
) {
    val overline = stringResource(
        when (source) {
            is QueueSource.Album -> R.string.player_playing_from_album
            is QueueSource.Artist -> R.string.player_playing_from_artist
            QueueSource.AllSongs -> R.string.player_playing_from
            null -> R.string.player_now_playing
        },
    )
    Text(
        text = overline.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = if (source != null) sourceName(source) else albumTitle(song.album),
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * The title, up to two lines, and the artist. The title always gets two lines
 * of room, with a one-line title sitting on the artist line, so the turntable
 * above keeps its size from song to song.
 */
@Composable
private fun SongTitle(
    song: Song,
    modifier: Modifier = Modifier,
) {
    val titleStyle = MaterialTheme.typography.headlineLarge
    val titleHeight = with(LocalDensity.current) { (titleStyle.lineHeight * TITLE_MAX_LINES).toDp() }
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = titleHeight),
            contentAlignment = Alignment.BottomStart,
        ) {
            Text(
                text = song.title,
                style = titleStyle,
                maxLines = TITLE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = artistName(song.artist),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ringLabel(song: Song): String =
    stringResource(R.string.player_ring_label, artistName(song.artist), albumTitle(song.album)).uppercase()

/** How much of the height the album's light covers. */
private const val AMBIENT_HEIGHT = 0.75f
private const val TITLE_MAX_LINES = 2
private val TurntableMaxWidth = 364.dp
private val TurntableMargin = 13.dp

/** Room between the record (its faint outer ring and shadow reach past it) and the title. */
private val TurntableGap = 20.dp
private val SkipSize = 56.dp
private val SkipIconSize = 30.dp
private val PlaySize = 80.dp
private val PlayIconSize = 34.dp

private val previewPlaying = NowPlayingUiState.Playing(
    song = previewCurrentSong,
    isPlaying = true,
    source = QueueSource.Album("Lunar Bloom"),
    shuffleEnabled = false,
    repeatMode = RepeatMode.All,
    next = previewUpNext.first(),
    format = AudioFormat(codec = "FLAC", sampleRateHz = 44_100),
)

@PreviewLightDark
@Composable
private fun NowPlayingScreenPreview() {
    PhonoplayerTheme {
        NowPlayingScreen(
            uiState = previewPlaying,
            progress = { PlaybackProgress(84.seconds, 222.seconds) },
            onClose = {},
            onOpenQueue = {},
            onOpenAlbum = {},
            onOpenArtist = {},
            onPlayPauseClick = {},
            onPreviousClick = {},
            onNextClick = {},
            onSeek = {},
            onShuffleClick = {},
            onRepeatClick = {},
            onTimeClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun NowPlayingScreenPausedPreview() {
    PhonoplayerTheme {
        NowPlayingScreen(
            uiState = previewPlaying.copy(
                isPlaying = false,
                shuffleEnabled = true,
                repeatMode = RepeatMode.Off,
                next = null,
            ),
            progress = { PlaybackProgress(84.seconds, 222.seconds) },
            onClose = {},
            onOpenQueue = {},
            onOpenAlbum = {},
            onOpenArtist = {},
            onPlayPauseClick = {},
            onPreviousClick = {},
            onNextClick = {},
            onSeek = {},
            onShuffleClick = {},
            onRepeatClick = {},
            onTimeClick = {},
        )
    }
}
