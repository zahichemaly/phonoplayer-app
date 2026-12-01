package com.zc.phonoplayer.core.model

import java.time.Instant
import kotlin.time.Duration

/**
 * A music file on the device.
 *
 * Names read from tags are `null` when the tag is missing; the UI shows its
 * own "Unknown artist" / "Unknown album" text.
 *
 * @property uri content URI to play the file from.
 * @property artworkUri content URI of the album's cover. It may not resolve to
 *   an image (no embedded cover), so the UI falls back when loading fails.
 * @property albumArtist the album artist tag, or `null` when the file has none.
 * @property trackNumber the track number within its disc, from 1.
 * @property discNumber the disc number, from 1, or `null` when the file has none.
 * @property dateAdded when the file was added to the device's media library.
 * @property folder the folder the file is in, from the top of its storage
 *   volume, ending in "/": "Music/Night Ferry/". Empty when it isn't known.
 */
public data class Song(
    val id: SongId,
    val title: String,
    val artistId: ArtistId,
    val artist: String?,
    val albumId: AlbumId,
    val album: String?,
    val albumArtist: String?,
    val duration: Duration,
    val trackNumber: Int?,
    val discNumber: Int?,
    val year: Int?,
    val dateAdded: Instant,
    val uri: String,
    val artworkUri: String,
    val folder: String,
)
