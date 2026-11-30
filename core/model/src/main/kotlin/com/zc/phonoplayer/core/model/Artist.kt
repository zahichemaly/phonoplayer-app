package com.zc.phonoplayer.core.model

import java.time.Instant

/**
 * An artist, made of the songs whose artist tag shares an [ArtistId].
 *
 * @property albumCount how many albums have at least one song by this artist.
 * @property artworkUri the cover of the artist's newest album; see [Song.artworkUri].
 * @property dateAdded when the artist's most recently added song was added.
 */
public data class Artist(
    val id: ArtistId,
    val name: String?,
    val albumCount: Int,
    val songCount: Int,
    val artworkUri: String,
    val dateAdded: Instant,
)
