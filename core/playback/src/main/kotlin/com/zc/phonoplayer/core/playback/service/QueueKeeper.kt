package com.zc.phonoplayer.core.playback.service

import androidx.annotation.OptIn
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.data.repository.PlaybackStateRepository
import com.zc.phonoplayer.core.model.SavedQueue
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.mapper.songId
import com.zc.phonoplayer.core.playback.mapper.toMediaItem
import com.zc.phonoplayer.core.playback.mapper.toPlaylistMetadata
import com.zc.phonoplayer.core.playback.mapper.toQueueSource
import com.zc.phonoplayer.core.playback.queue.RestoredQueue
import com.zc.phonoplayer.core.playback.queue.StartFirstShuffleOrder
import com.zc.phonoplayer.core.playback.queue.playOrderFrom
import com.zc.phonoplayer.core.playback.queue.restoreQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Keeps the queue, its current song and the position from one launch to the
 * next, so playback picks up where it left off.
 *
 * It saves the whole queue when it changes (new songs, a move, shuffle, its
 * source), and the song and position when playback moves on, pauses, seeks,
 * every few seconds while playing, and once more when the service stops. It
 * never clears the saved queue: an empty player leaves it as it was.
 * [restore] puts the saved queue back on an empty player, paused, and
 * [resumption] hands it to Media3 when a headset or Bluetooth play button
 * restarts the service.
 *
 * Use it on the player's thread: [scope] runs there. Saves run in [saveScope],
 * which outlives the service, so the last one isn't cut short.
 */
@OptIn(UnstableApi::class)
internal class QueueKeeper(
    private val player: ExoPlayer,
    private val playbackState: PlaybackStateRepository,
    private val libraryRepository: LibraryRepository,
    private val scope: CoroutineScope,
    private val saveScope: CoroutineScope,
) : Player.Listener {

    private var queueChanged = false
    private var ticker: Job? = null

    fun start() {
        player.addListener(this)
    }

    /** Saves the position one last time and stops saving, as the service stops. */
    fun stop() {
        ticker?.cancel()
        player.removeListener(this)
        savePosition()
    }

    /** Puts the saved queue on the player, paused, unless something was queued first. */
    suspend fun restore() {
        if (player.mediaItemCount > 0) return
        val queue = load()
        // Something may have been queued while the library loaded.
        if (queue != null && player.mediaItemCount == 0) {
            prepareFor(queue)
            player.setMediaItems(queue.mediaItems(), queue.startIndex, queue.position.inWholeMilliseconds)
        }
    }

    /** The saved queue, for Media3 to set and play, or `null` when there's none. */
    suspend fun resumption(): MediaItemsWithStartPosition? {
        val queue = load() ?: return null
        prepareFor(queue)
        return MediaItemsWithStartPosition(queue.mediaItems(), queue.startIndex, queue.position.inWholeMilliseconds)
    }

    override fun onTimelineChanged(timeline: Timeline, reason: Int) {
        // Songs added, removed or moved, or a new shuffled order; not a song's duration becoming known.
        if (reason == Player.TIMELINE_CHANGE_REASON_PLAYLIST_CHANGED) queueChanged = true
    }

    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
        queueChanged = true
    }

    override fun onPlaylistMetadataChanged(mediaMetadata: MediaMetadata) {
        queueChanged = true
    }

    /** Called after the callbacks above for the same changes, so a queue set in one go is saved once. */
    override fun onEvents(player: Player, events: Player.Events) {
        if (queueChanged) {
            queueChanged = false
            saveQueue()
        } else if (events.containsAny(*POSITION_EVENTS)) {
            savePosition()
        }
        if (events.contains(Player.EVENT_IS_PLAYING_CHANGED)) {
            if (player.isPlaying) startTicking() else ticker?.cancel()
        }
    }

    private suspend fun load(): RestoredQueue? {
        val saved = playbackState.savedQueue() ?: return null
        val library = libraryRepository.getSongs(saved.songIds.distinct()).associateBy(Song::id)
        return restoreQueue(saved, library)
    }

    /** What has to be on the player before the queue: its source, and its saved shuffled order. */
    private fun prepareFor(queue: RestoredQueue) {
        player.playlistMetadata = queue.source?.toPlaylistMetadata() ?: MediaMetadata.EMPTY
        queue.shuffledOrder?.let { order ->
            player.shuffleOrder = StartFirstShuffleOrder.withNextQueueOrder(player.shuffleOrder, order)
        }
    }

    private fun startTicking() {
        ticker?.cancel()
        ticker = scope.launch {
            while (isActive) {
                delay(TICK)
                savePosition()
            }
        }
    }

    /**
     * Saves the queue on the player. An empty player keeps the last saved
     * queue: the player is briefly empty while a queue is put back, and the
     * saved one is what a later play button should resume.
     */
    private fun saveQueue() {
        val queue = player.savedQueue() ?: return
        save { playbackState.saveQueue(queue) }
    }

    private fun savePosition() {
        if (player.mediaItemCount == 0) return
        val index = player.currentMediaItemIndex
        val position = player.currentPosition.coerceAtLeast(0).milliseconds
        save { playbackState.savePosition(index, position) }
    }

    /** Starts [write] at once on this thread, so writes reach the store in the order they're made. */
    private fun save(write: suspend () -> Unit) {
        saveScope.launch(start = CoroutineStart.UNDISPATCHED) { write() }
    }

    private fun RestoredQueue.mediaItems() = songs.map(Song::toMediaItem)

    private companion object {
        /** How often the position is saved while playing: at most this much is lost if the app is killed. */
        val TICK = 10.seconds

        @Player.Event
        val POSITION_EVENTS = intArrayOf(
            Player.EVENT_MEDIA_ITEM_TRANSITION,
            Player.EVENT_POSITION_DISCONTINUITY,
            Player.EVENT_IS_PLAYING_CHANGED,
        )
    }
}

/** The player's queue as it stands, to save, or `null` when nothing is queued. */
private fun Player.savedQueue(): SavedQueue? {
    val count = mediaItemCount
    val songIds = List(count) { index -> getMediaItemAt(index).songId }
    if (count == 0 || songIds.any { it == null }) return null
    val shuffledOrder = if (shuffleModeEnabled) {
        val timeline = currentTimeline
        playOrderFrom(timeline.getFirstWindowIndex(true), limit = count) { index ->
            timeline.getNextWindowIndex(index, Player.REPEAT_MODE_OFF, true)
        }.takeIf { it.size == count }
    } else {
        null
    }
    return SavedQueue(
        songIds = songIds.filterNotNull(),
        currentIndex = currentMediaItemIndex.coerceIn(0, count - 1),
        position = currentPosition.coerceAtLeast(0).milliseconds,
        shuffledOrder = shuffledOrder,
        source = playlistMetadata.toQueueSource(),
    )
}
