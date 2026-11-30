package com.zc.phonoplayer.core.playback.mapper

import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId

/** The song's ID as a media ID. */
internal val SongId.mediaId: String get() = value.toString()

/** The song a media item plays, or `null` when its media ID isn't a song ID. */
internal val MediaItem.songId: SongId? get() = mediaId.toLongOrNull()?.let(::SongId)

/** An item naming only the song, for a controller to send; the service fills in the rest. */
internal fun Song.toRequestedMediaItem(): MediaItem = MediaItem.Builder().setMediaId(id.mediaId).build()

/** A playable item: the song's file and what the notification and lock screen show. */
@OptIn(UnstableApi::class)
internal fun Song.toMediaItem(): MediaItem =
    MediaItem.Builder()
        .setMediaId(id.mediaId)
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setAlbumTitle(album)
                .setAlbumArtist(albumArtist)
                .setArtworkUri(artworkUri.toUri())
                .setTrackNumber(trackNumber)
                .setDiscNumber(discNumber)
                .setReleaseYear(year)
                .setDurationMs(duration.inWholeMilliseconds)
                .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                .setIsPlayable(true)
                .setIsBrowsable(false)
                .build(),
        )
        .build()
