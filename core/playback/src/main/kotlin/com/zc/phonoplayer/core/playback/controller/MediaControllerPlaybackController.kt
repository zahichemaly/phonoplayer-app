package com.zc.phonoplayer.core.playback.controller

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.QueueSource
import com.zc.phonoplayer.core.model.RepeatMode
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.playback.AudioFormat
import com.zc.phonoplayer.core.playback.NowPlaying
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.QueueState
import com.zc.phonoplayer.core.playback.mapper.codecLabel
import com.zc.phonoplayer.core.playback.mapper.repeatModeOf
import com.zc.phonoplayer.core.playback.mapper.songId
import com.zc.phonoplayer.core.playback.mapper.toPlayerRepeatMode
import com.zc.phonoplayer.core.playback.mapper.toPlaylistMetadata
import com.zc.phonoplayer.core.playback.mapper.toQueueSource
import com.zc.phonoplayer.core.playback.mapper.toRequestedMediaItem
import com.zc.phonoplayer.core.playback.queue.NO_INDEX
import com.zc.phonoplayer.core.playback.queue.QueueCommands
import com.zc.phonoplayer.core.playback.queue.playOrderAfter
import com.zc.phonoplayer.core.playback.service.PlaybackService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * A [PlaybackController] backed by a Media3 [MediaController] connected to
 * [PlaybackService].
 *
 * The controller connects when the state is first collected or a command is
 * sent, and is released [STOP_TIMEOUT_MILLIS] after the last collector
 * leaves; the service keeps playing without it. Everything runs on the main
 * thread, as `MediaController` requires.
 */
@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
internal class MediaControllerPlaybackController @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val libraryRepository: LibraryRepository,
) : PlaybackController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** The songs last queued from here, so queued songs are found without a library lookup. */
    private var queuedSongs: Map<SongId, Song> = emptyMap()

    private val controller: SharedFlow<MediaController> = flow {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        try {
            emit(future.await())
            awaitCancellation()
        } finally {
            MediaController.releaseFuture(future)
        }
    }.shareIn(
        scope = scope,
        // Forget a released controller straight away, so the next collector connects again.
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS, replayExpirationMillis = 0),
        replay = 1,
    )

    override val nowPlaying: StateFlow<NowPlaying?> = controller
        .flatMapLatest { mediaController: MediaController ->
            val state: Flow<PlayerState> = mediaController.changes().map { mediaController.playerState() }
            val currentSong: Flow<Song?> = state
                .map { it.songId }
                .distinctUntilChanged()
                .mapLatest { id -> id?.let { song(it) } }
            val isPlaying: Flow<Boolean> = state.map { it.isPlaying }.distinctUntilChanged()
            combine(currentSong, isPlaying) { song, playing -> song?.let { NowPlaying(it, playing) } }
        }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), initialValue = null)

    override val progress: StateFlow<PlaybackProgress> = controller
        .flatMapLatest { mediaController: MediaController ->
            mediaController.changes().flatMapLatest {
                if (mediaController.isPlaying) mediaController.tickingProgress() else flowOf(mediaController.progress())
            }
        }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), initialValue = PlaybackProgress.Zero)

    override val queue: StateFlow<QueueState> = controller
        .flatMapLatest { mediaController: MediaController ->
            mediaController.changes { events -> events.containsAny(*QUEUE_EVENTS) }
                .map { mediaController.queueSnapshot() }
                .distinctUntilChanged()
                .mapLatest { snapshot: QueueSnapshot -> queueState(snapshot) }
        }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), initialValue = QueueState.Empty)

    override val audioFormat: StateFlow<AudioFormat?> = controller
        .flatMapLatest { mediaController: MediaController ->
            mediaController
                .changes { events ->
                    events.containsAny(Player.EVENT_TRACKS_CHANGED, Player.EVENT_MEDIA_ITEM_TRANSITION)
                }
                .map { mediaController.audioFormat() }
        }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), initialValue = null)

    override fun play(songs: List<Song>, startIndex: Int, source: QueueSource) {
        if (songs.isEmpty()) return
        queue(songs, startIndex.coerceIn(songs.indices), shuffle = null, source)
    }

    override fun playInOrder(songs: List<Song>, source: QueueSource) {
        if (songs.isEmpty()) return
        queue(songs, startIndex = 0, shuffle = false, source)
    }

    override fun shuffle(songs: List<Song>, source: QueueSource) {
        if (songs.isEmpty()) return
        queue(songs, startIndex = Random.nextInt(songs.size), shuffle = true, source)
    }

    override fun togglePlayPause() = command { Util.handlePlayPauseButtonAction(this) }

    override fun skipToNext() = command { seekToNext() }

    override fun skipToPrevious() = command { seekToPrevious() }

    override fun seekTo(position: Duration) = command { seekTo(position.inWholeMilliseconds) }

    override fun setShuffleEnabled(enabled: Boolean) = command { shuffleModeEnabled = enabled }

    override fun setRepeatMode(mode: RepeatMode) = command { repeatMode = mode.toPlayerRepeatMode() }

    override fun skipToUpNext(position: Int) = command {
        val index = upNextIndices().getOrNull(position) ?: return@command
        seekToDefaultPosition(index)
        play()
    }

    override fun moveUpNext(from: Int, to: Int) {
        if (from == to) return
        command {
            val args = Bundle().apply {
                putInt(QueueCommands.ARG_FROM, from)
                putInt(QueueCommands.ARG_TO, to)
            }
            sendCustomCommand(QueueCommands.MoveUpNext, args)
        }
    }

    /**
     * Replaces the queue and plays. [shuffle] is set before the queue so the
     * player's shuffle order starts with [startIndex]; `null` keeps it.
     */
    private fun queue(songs: List<Song>, startIndex: Int, shuffle: Boolean?, source: QueueSource) {
        queuedSongs = songs.associateBy(Song::id)
        command {
            if (shuffle != null) shuffleModeEnabled = shuffle
            playlistMetadata = source.toPlaylistMetadata()
            setMediaItems(songs.map(Song::toRequestedMediaItem), startIndex, /* startPositionMs = */ 0)
            prepare()
            play()
        }
    }

    /** Runs [action] once connected. Commands run in the order they're sent. */
    private fun command(action: MediaController.() -> Unit) {
        scope.launch { controller.first().action() }
    }

    private suspend fun song(id: SongId): Song? =
        queuedSongs[id] ?: libraryRepository.getSongs(listOf(id)).firstOrNull()

    private suspend fun queueState(snapshot: QueueSnapshot): QueueState {
        val songs = songs(snapshot.upNext + listOfNotNull(snapshot.next))
        return QueueState(
            upNext = snapshot.upNext.mapNotNull(songs::get),
            next = snapshot.next?.let(songs::get),
            source = snapshot.source,
            shuffleEnabled = snapshot.shuffleEnabled,
            repeatMode = snapshot.repeatMode,
        )
    }

    /** Songs for [ids]: from the last queue where possible, the rest in one library lookup. */
    private suspend fun songs(ids: List<SongId>): Map<SongId, Song> {
        val known = queuedSongs
        val missing = ids.filterNot(known::containsKey).distinct()
        if (missing.isEmpty()) return known
        return known + libraryRepository.getSongs(missing).associateBy(Song::id)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L

        /** Events that change what plays next, its source, or shuffle and repeat. */
        @Player.Event
        val QUEUE_EVENTS = intArrayOf(
            Player.EVENT_TIMELINE_CHANGED,
            Player.EVENT_MEDIA_ITEM_TRANSITION,
            Player.EVENT_SHUFFLE_MODE_ENABLED_CHANGED,
            Player.EVENT_REPEAT_MODE_CHANGED,
            Player.EVENT_PLAYLIST_METADATA_CHANGED,
        )
    }
}

/** What [PlaybackController.nowPlaying] is made of. */
private data class PlayerState(val songId: SongId?, val isPlaying: Boolean)

@androidx.annotation.OptIn(UnstableApi::class)
private fun Player.playerState(): PlayerState =
    PlayerState(songId = currentMediaItem?.songId, isPlaying = !Util.shouldShowPlayButton(this))

/** What [PlaybackController.queue] is made of, before songs are looked up. */
private data class QueueSnapshot(
    val upNext: List<SongId>,
    val next: SongId?,
    val source: QueueSource?,
    val shuffleEnabled: Boolean,
    val repeatMode: RepeatMode,
)

private fun Player.queueSnapshot(): QueueSnapshot {
    val timeline = currentTimeline
    val window = Timeline.Window()
    val songAt = { index: Int -> timeline.getWindow(index, window).mediaItem.songId }
    // Repeat One still moves on when a song is skipped, so "next" ignores it.
    val nextRepeatMode = if (repeatMode == Player.REPEAT_MODE_ALL) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
    val next = if (timeline.isEmpty) {
        NO_INDEX
    } else {
        timeline.getNextWindowIndex(currentMediaItemIndex, nextRepeatMode, shuffleModeEnabled)
    }
    return QueueSnapshot(
        upNext = upNextIndices().mapNotNull(songAt),
        next = next.takeIf { it != NO_INDEX }?.let(songAt),
        source = playlistMetadata.toQueueSource(),
        shuffleEnabled = shuffleModeEnabled,
        repeatMode = repeatModeOf(repeatMode),
    )
}

/** The queue indices after the current song, in play order, until the end of the queue. */
private fun Player.upNextIndices(): List<Int> {
    val timeline = currentTimeline
    if (timeline.isEmpty) return emptyList()
    return playOrderAfter(currentMediaItemIndex, limit = timeline.windowCount) { index ->
        timeline.getNextWindowIndex(index, Player.REPEAT_MODE_OFF, shuffleModeEnabled)
    }
}

/** The selected audio track's codec and sample rate. */
private fun Player.audioFormat(): AudioFormat? {
    val format = if (isCommandAvailable(Player.COMMAND_GET_TRACKS)) currentTracks.selectedAudioFormat() else null
    return format?.let {
        AudioFormat(
            codec = codecLabel(it.sampleMimeType),
            sampleRateHz = it.sampleRate.takeIf { rate -> rate != Format.NO_VALUE && rate > 0 },
        )
    }
}

private fun Tracks.selectedAudioFormat(): Format? =
    groups.firstOrNull { it.type == C.TRACK_TYPE_AUDIO && it.isSelected }
        ?.let { group -> (0 until group.length).firstOrNull(group::isTrackSelected)?.let(group::getTrackFormat) }

/** Emits now and after every batch of player events that [matches] (every batch by default). */
private fun Player.changes(matches: (Player.Events) -> Boolean = { true }): Flow<Unit> = callbackFlow {
    val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            if (matches(events)) trySend(Unit)
        }
    }
    trySend(Unit)
    addListener(listener)
    awaitClose { removeListener(listener) }
}.conflate()

/**
 * The position and length. Before the player has opened the file (a queue
 * brought back paused at launch) the length is the one in the song's metadata.
 */
private fun Player.progress(): PlaybackProgress = PlaybackProgress(
    position = currentPosition.milliseconds,
    duration = (duration.takeIf { it != C.TIME_UNSET } ?: currentMediaItem?.mediaMetadata?.durationMs)
        ?.milliseconds ?: Duration.ZERO,
)

private fun Player.tickingProgress(): Flow<PlaybackProgress> = flow {
    while (true) {
        emit(progress())
        delay(PROGRESS_INTERVAL)
    }
}

/** How often the position updates while playing: smooth enough for a progress ring or a seek bar. */
private val PROGRESS_INTERVAL = 250.milliseconds
