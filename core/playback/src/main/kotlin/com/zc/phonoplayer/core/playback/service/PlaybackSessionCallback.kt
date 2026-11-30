package com.zc.phonoplayer.core.playback.service

import androidx.annotation.OptIn
import androidx.media3.common.C
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.mapper.songId
import com.zc.phonoplayer.core.playback.mapper.toMediaItem
import com.zc.phonoplayer.core.playback.queue.QueueCommands
import com.zc.phonoplayer.core.playback.queue.StartFirstShuffleOrder
import com.zc.phonoplayer.core.playback.queue.movedAfterCurrent
import com.zc.phonoplayer.core.playback.queue.playOrderFrom
import com.zc.phonoplayer.core.playback.queue.resolveQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.guava.future

/**
 * Turns the song IDs controllers send into playable items: the file's URI
 * and the metadata the notification and lock screen show. Controllers never
 * send URIs, so only songs in the library can be queued.
 *
 * It also serves [QueueCommands], which edit the queue in ways Media3's
 * player commands can't, and hands Media3 the saved queue ([resume]) when a
 * headset or Bluetooth play button restarts playback after the app was closed.
 *
 * Browsing (Android Auto) isn't served yet, so the browse callbacks keep
 * Media3's "not supported" defaults.
 */
@OptIn(UnstableApi::class)
internal class PlaybackSessionCallback(
    private val player: ExoPlayer,
    private val libraryRepository: LibraryRepository,
    private val scope: CoroutineScope,
    private val resume: suspend () -> MediaItemsWithStartPosition?,
) : MediaLibrarySession.Callback {

    /** Media3's defaults, plus the queue commands for trusted controllers (this app, the system). */
    override fun onConnect(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
    ): MediaSession.ConnectionResult {
        val defaults = super.onConnect(session, controller)
        if (!defaults.isAccepted || !controller.isTrusted) return defaults
        return MediaSession.ConnectionResult.AcceptedResultBuilder(session, controller)
            .setAvailableSessionCommands(
                defaults.availableSessionCommands.buildUpon().add(QueueCommands.MoveUpNext).build(),
            )
            .build()
    }

    override fun onCustomCommand(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        customCommand: SessionCommand,
        args: Bundle,
    ): ListenableFuture<SessionResult> {
        if (customCommand.customAction != QueueCommands.MoveUpNext.customAction) {
            return super.onCustomCommand(session, controller, customCommand, args)
        }
        moveUpNext(from = args.getInt(QueueCommands.ARG_FROM, -1), to = args.getInt(QueueCommands.ARG_TO, -1))
        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
    }

    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: List<MediaItem>,
    ): ListenableFuture<List<MediaItem>> = scope.future {
        resolve(mediaItems, C.INDEX_UNSET).songs.map(Song::toMediaItem)
    }

    override fun onSetMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: List<MediaItem>,
        startIndex: Int,
        startPositionMs: Long,
    ): ListenableFuture<MediaItemsWithStartPosition> = scope.future {
        val queue = resolve(mediaItems, startIndex)
        val items = queue.songs.map(Song::toMediaItem)
        val start = queue.startIndex
        if (start == null) {
            // From the first song, at its start.
            MediaItemsWithStartPosition(items, C.INDEX_UNSET, C.TIME_UNSET)
        } else {
            MediaItemsWithStartPosition(items, start, startPositionMs)
        }
    }

    /**
     * The saved queue to play, when a play button asks for playback and
     * nothing is queued. With nothing saved, the request fails and nothing plays.
     */
    override fun onPlaybackResumption(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        isForPlayback: Boolean,
    ): ListenableFuture<MediaItemsWithStartPosition> = scope.future {
        resume() ?: throw NoSavedQueueException()
    }

    /**
     * Moves the song [from] songs after the current one to [to] songs after
     * it, in play order. With shuffle on, the shuffled order itself changes;
     * otherwise the song moves in the queue.
     */
    private fun moveUpNext(from: Int, to: Int) {
        val timeline = player.currentTimeline
        if (timeline.isEmpty) return
        val shuffle = player.shuffleModeEnabled
        val order = playOrderFrom(timeline.getFirstWindowIndex(shuffle), limit = timeline.windowCount) { index ->
            timeline.getNextWindowIndex(index, Player.REPEAT_MODE_OFF, shuffle)
        }
        val current = player.currentMediaItemIndex
        val moved = movedAfterCurrent(order, current, from, to) ?: return
        if (shuffle) {
            player.shuffleOrder = StartFirstShuffleOrder.inPlayOrder(moved)
        } else {
            player.moveMediaItem(current + 1 + from, current + 1 + to)
        }
    }

    private suspend fun resolve(mediaItems: List<MediaItem>, startIndex: Int) = run {
        val ids = mediaItems.map { it.songId }
        val library = libraryRepository.getSongs(ids.filterNotNull()).associateBy(Song::id)
        resolveQueue(ids, startIndex, library)
    }
}

/** Nothing was saved to resume. */
private class NoSavedQueueException : IllegalStateException("No saved queue to resume")
