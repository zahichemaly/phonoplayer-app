package com.zc.phonoplayer.core.media.model

import android.provider.MediaStore
import com.zc.phonoplayer.core.media.mediastore.MediaStoreUris
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds

/** MediaStore packs the disc into `TRACK`: disc 2, track 5 is 2005. */
private const val DISC_FACTOR = 1000

/**
 * One `MediaStore.Audio.Media` row, as read from the cursor.
 *
 * @property folder the file's folder from the top of its storage volume ("Music/").
 */
internal data class MediaStoreAudioRow(
    val id: Long,
    val title: String?,
    val displayName: String?,
    val artistId: Long,
    val artist: String?,
    val albumId: Long,
    val album: String?,
    val albumArtist: String?,
    val durationMs: Long,
    val track: Int,
    val year: Int,
    val dateAddedSeconds: Long,
    val folder: String,
)

internal fun MediaStoreAudioRow.toSong(): Song = Song(
    id = SongId(id),
    title = title.asTag() ?: displayName.withoutExtension() ?: "",
    artistId = ArtistId(artistId),
    artist = artist.asTag(),
    albumId = AlbumId(albumId),
    album = album.asTag(),
    albumArtist = albumArtist.asTag(),
    duration = durationMs.coerceAtLeast(0).milliseconds,
    trackNumber = (track % DISC_FACTOR).takeIf { it > 0 },
    discNumber = (track / DISC_FACTOR).takeIf { it > 0 },
    year = year.takeIf { it > 0 },
    dateAdded = Instant.ofEpochSecond(dateAddedSeconds),
    uri = "${MediaStoreUris.AUDIO}/$id",
    artworkUri = "${MediaStoreUris.ALBUM_ART}/$albumId",
    folder = folder,
)

/** A tag value, or `null` when it's missing, blank, or MediaStore's `<unknown>` placeholder. */
private fun String?.asTag(): String? =
    this?.trim()?.takeUnless { it.isEmpty() || it == MediaStore.UNKNOWN_STRING }

private fun String?.withoutExtension(): String? =
    this?.substringBeforeLast('.')?.trim()?.takeUnless { it.isEmpty() }
