package com.zc.phonoplayer.core.playback.mapper

import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.zc.phonoplayer.core.playback.QueueSource

/*
 * The queue's source travels in the player's playlist metadata, so it lives
 * with the queue in the service and reaches every controller.
 */

@androidx.annotation.OptIn(UnstableApi::class)
internal fun QueueSource.toPlaylistMetadata(): MediaMetadata = when (this) {
    is QueueSource.Album -> MediaMetadata.Builder()
        .setTitle(title)
        .setMediaType(MediaMetadata.MEDIA_TYPE_ALBUM)
        .build()

    is QueueSource.Artist -> MediaMetadata.Builder()
        .setTitle(name)
        .setMediaType(MediaMetadata.MEDIA_TYPE_ARTIST)
        .build()

    QueueSource.AllSongs -> MediaMetadata.Builder()
        .setMediaType(MediaMetadata.MEDIA_TYPE_MIXED)
        .build()
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun MediaMetadata.toQueueSource(): QueueSource? = when (mediaType) {
    MediaMetadata.MEDIA_TYPE_ALBUM -> QueueSource.Album(title?.toString())
    MediaMetadata.MEDIA_TYPE_ARTIST -> QueueSource.Artist(title?.toString())
    MediaMetadata.MEDIA_TYPE_MIXED -> QueueSource.AllSongs
    else -> null
}
