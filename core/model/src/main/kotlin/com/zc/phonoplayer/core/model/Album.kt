package com.zc.phonoplayer.core.model

import java.time.Instant
import kotlin.time.Duration

/**
 * An album, made of the songs that share an [AlbumId].
 *
 * @property artist the album artist, or the artist of most of its songs when
 *   no song has an album artist tag.
 * @property artistId the library artist matching [artist], or `null` when
 *   [artist] is an album artist that isn't the artist of any of its songs (for
 *   example "Various Artists").
 * @property year the latest year among its songs.
 * @property dateAdded when its most recently added song was added.
 * @property artworkUri content URI of the cover; see [Song.artworkUri].
 */
public data class Album(
    val id: AlbumId,
    val title: String?,
    val artistId: ArtistId?,
    val artist: String?,
    val year: Int?,
    val songCount: Int,
    val duration: Duration,
    val dateAdded: Instant,
    val artworkUri: String,
)
