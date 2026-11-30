package com.zc.phonoplayer.core.model

/** A song's MediaStore ID, stable for as long as the file stays in place. */
@JvmInline
public value class SongId(public val value: Long)

/** An album's MediaStore ID. MediaStore groups songs into albums by album name and album artist. */
@JvmInline
public value class AlbumId(public val value: Long)

/** An artist's MediaStore ID, for the artist tag of a song (not the album artist). */
@JvmInline
public value class ArtistId(public val value: Long)
