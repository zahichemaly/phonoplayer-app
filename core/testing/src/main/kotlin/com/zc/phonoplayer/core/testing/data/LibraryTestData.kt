package com.zc.phonoplayer.core.testing.data

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

// Test data builders. Every parameter has a default, so a test names only what it checks.

@Suppress("LongParameterList")
public fun testSong(
    id: Long,
    title: String = "Song $id",
    artistId: Long = 1,
    artist: String? = "Artist $artistId",
    albumId: Long = 1,
    album: String? = "Album $albumId",
    albumArtist: String? = null,
    duration: Duration = 3.minutes,
    trackNumber: Int? = id.toInt(),
    discNumber: Int? = null,
    year: Int? = 2000,
    dateAdded: Instant = Instant.EPOCH,
    folder: String = "Music/",
): Song = Song(
    id = SongId(id),
    title = title,
    artistId = ArtistId(artistId),
    artist = artist,
    albumId = AlbumId(albumId),
    album = album,
    albumArtist = albumArtist,
    duration = duration,
    trackNumber = trackNumber,
    discNumber = discNumber,
    year = year,
    dateAdded = dateAdded,
    uri = "content://media/external/audio/media/$id",
    artworkUri = "content://media/external/audio/albumart/$albumId",
    folder = folder,
)

@Suppress("LongParameterList")
public fun testAlbum(
    id: Long,
    title: String? = "Album $id",
    artistId: Long? = 1,
    artist: String? = "Artist $artistId",
    year: Int? = 2000,
    songCount: Int = 10,
    duration: Duration = 40.minutes,
    dateAdded: Instant = Instant.EPOCH,
): Album = Album(
    id = AlbumId(id),
    title = title,
    artistId = artistId?.let(::ArtistId),
    artist = artist,
    year = year,
    songCount = songCount,
    duration = duration,
    dateAdded = dateAdded,
    artworkUri = "content://media/external/audio/albumart/$id",
)

public fun testArtist(
    id: Long,
    name: String? = "Artist $id",
    albumCount: Int = 1,
    songCount: Int = 10,
    artworkAlbumId: Long = 1,
    dateAdded: Instant = Instant.EPOCH,
): Artist = Artist(
    id = ArtistId(id),
    name = name,
    albumCount = albumCount,
    songCount = songCount,
    artworkUri = "content://media/external/audio/albumart/$artworkAlbumId",
    dateAdded = dateAdded,
)
