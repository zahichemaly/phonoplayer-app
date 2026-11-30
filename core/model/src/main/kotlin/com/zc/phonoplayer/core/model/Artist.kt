package com.zc.phonoplayer.core.model

/**
 * An artist, made of the songs whose artist tag shares an [ArtistId].
 *
 * @property albumCount how many albums have at least one song by this artist.
 * @property artworkUri the cover of the artist's newest album; see [Song.artworkUri].
 */
public data class Artist(
    val id: ArtistId,
    val name: String?,
    val albumCount: Int,
    val songCount: Int,
    val artworkUri: String,
)
