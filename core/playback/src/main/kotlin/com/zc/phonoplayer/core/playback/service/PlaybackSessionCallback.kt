package com.zc.phonoplayer.core.playback.service

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSession.MediaItemsWithStartPosition
import com.google.common.util.concurrent.ListenableFuture
import com.zc.phonoplayer.core.data.repository.LibraryRepository
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.playback.mapper.songId
import com.zc.phonoplayer.core.playback.mapper.toMediaItem
import com.zc.phonoplayer.core.playback.queue.resolveQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.guava.future

/**
 * Turns the song IDs controllers send into playable items: the file's URI
 * and the metadata the notification and lock screen show. Controllers never
 * send URIs, so only songs in the library can be queued.
 *
 * Browsing (Android Auto) isn't served yet, so the browse callbacks keep
 * Media3's "not supported" defaults.
 */
@OptIn(UnstableApi::class)
internal class PlaybackSessionCallback(
    private val libraryRepository: LibraryRepository,
    private val scope: CoroutineScope,
) : MediaLibrarySession.Callback {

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

    private suspend fun resolve(mediaItems: List<MediaItem>, startIndex: Int) = run {
        val ids = mediaItems.map { it.songId }
        val library = libraryRepository.getSongs(ids.filterNotNull()).associateBy(Song::id)
        resolveQueue(ids, startIndex, library)
    }
}
