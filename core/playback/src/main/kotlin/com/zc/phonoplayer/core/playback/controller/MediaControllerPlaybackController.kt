package com.zc.phonoplayer.core.playback.controller

import android.content.ComponentName
import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.playback.NowPlaying
import com.zc.phonoplayer.core.playback.PlaybackController
import com.zc.phonoplayer.core.playback.PlaybackProgress
import com.zc.phonoplayer.core.playback.mapper.songId
import com.zc.phonoplayer.core.playback.mapper.toRequestedMediaItem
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
@OptIn(UnstableApi::class, ExperimentalCoroutinesApi::class)
@Singleton
internal class MediaControllerPlaybackController @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val libraryRepository: LibraryRepository,
) : PlaybackController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** The songs last queued from here, so the current song is found without a library lookup. */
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

    override fun play(songs: List<Song>, startIndex: Int) {
        if (songs.isEmpty()) return
        queue(songs, startIndex.coerceIn(songs.indices), shuffle = null)
    }

    override fun playInOrder(songs: List<Song>) {
        if (songs.isEmpty()) return
        queue(songs, startIndex = 0, shuffle = false)
    }

    override fun shuffle(songs: List<Song>) {
        if (songs.isEmpty()) return
        queue(songs, startIndex = Random.nextInt(songs.size), shuffle = true)
    }

    override fun togglePlayPause() = command { Util.handlePlayPauseButtonAction(this) }

    override fun skipToNext() = command { seekToNext() }

    override fun skipToPrevious() = command { seekToPrevious() }

    override fun seekTo(position: Duration) = command { seekTo(position.inWholeMilliseconds) }

    /**
     * Replaces the queue and plays. [shuffle] is set before the queue so the
     * player's shuffle order starts with [startIndex]; `null` keeps it.
     */
    private fun queue(songs: List<Song>, startIndex: Int, shuffle: Boolean?) {
        queuedSongs = songs.associateBy(Song::id)
        command {
            if (shuffle != null) shuffleModeEnabled = shuffle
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

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

/** What [PlaybackController.nowPlaying] is made of. */
private data class PlayerState(val songId: SongId?, val isPlaying: Boolean)

@OptIn(UnstableApi::class)
private fun Player.playerState(): PlayerState =
    PlayerState(songId = currentMediaItem?.songId, isPlaying = !Util.shouldShowPlayButton(this))

/** Emits now and after every batch of player events. */
private fun Player.changes(): Flow<Unit> = callbackFlow {
    val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            trySend(Unit)
        }
    }
    trySend(Unit)
    addListener(listener)
    awaitClose { removeListener(listener) }
}.conflate()

private fun Player.progress(): PlaybackProgress = PlaybackProgress(
    position = currentPosition.milliseconds,
    duration = duration.takeIf { it != C.TIME_UNSET }?.milliseconds ?: Duration.ZERO,
)

private fun Player.tickingProgress(): Flow<PlaybackProgress> = flow {
    while (true) {
        emit(progress())
        delay(PROGRESS_INTERVAL)
    }
}

/** How often the position updates while playing: smooth enough for a progress ring or a seek bar. */
private val PROGRESS_INTERVAL = 250.milliseconds
