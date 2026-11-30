package com.zc.phonoplayer.feature.library.preview

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import java.time.Instant
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

// Invented sample data for previews, from the design canvas.

private fun artworkUri(albumId: Long) = "content://media/external/audio/albumart/$albumId"

private fun previewSong(id: Long, title: String, artist: String?, album: String?, albumId: Long, seconds: Int) = Song(
    id = SongId(id),
    title = title,
    artistId = ArtistId(albumId),
    artist = artist,
    albumId = AlbumId(albumId),
    album = album,
    albumArtist = null,
    duration = seconds.seconds,
    trackNumber = 1,
    discNumber = null,
    year = 2024,
    dateAdded = Instant.EPOCH,
    uri = "content://media/external/audio/media/$id",
    artworkUri = artworkUri(albumId),
)

internal val previewSongs: List<Song> = listOf(
    previewSong(1, "Coastline", "Mira Okafor", "Glass Harbor", albumId = 11, seconds = 238),
    previewSong(2, "Paper Comets", "Velvet Static", "Paper Comets", albumId = 12, seconds = 245),
    previewSong(3, "Midnight Arcade", "Nova Reyes", "Lunar Bloom", albumId = 13, seconds = 222),
    previewSong(4, "Slow Copper", "The Arcadians", "Copper Hours", albumId = 14, seconds = 311),
    previewSong(5, "Halo Static", null, null, albumId = 15, seconds = 267),
    previewSong(6, "Northbound", "Juniper Lane", "Northbound", albumId = 16, seconds = 236),
)

private fun previewAlbum(id: Long, title: String?, artist: String?, year: Int?) = Album(
    id = AlbumId(id),
    title = title,
    artistId = ArtistId(id),
    artist = artist,
    year = year,
    songCount = 10,
    duration = 42.minutes,
    dateAdded = Instant.EPOCH,
    artworkUri = artworkUri(id),
)

internal val previewAlbums: List<Album> = listOf(
    previewAlbum(11, "Glass Harbor", "Mira Okafor", 2023),
    previewAlbum(12, "Paper Comets", "Velvet Static", 2024),
    previewAlbum(13, "Lunar Bloom", "Nova Reyes", 2022),
    previewAlbum(14, "Copper Hours", "The Arcadians", null),
    previewAlbum(15, null, null, null),
    previewAlbum(16, "Northbound", "Juniper Lane", 2021),
)

private fun previewArtist(id: Long, name: String?, albums: Int, songs: Int) = Artist(
    id = ArtistId(id),
    name = name,
    albumCount = albums,
    songCount = songs,
    artworkUri = artworkUri(id),
    dateAdded = Instant.EPOCH,
)

internal val previewArtists: List<Artist> = listOf(
    previewArtist(11, "Mira Okafor", albums = 3, songs = 31),
    previewArtist(12, "Velvet Static", albums = 1, songs = 9),
    previewArtist(13, "Nova Reyes", albums = 2, songs = 21),
    previewArtist(14, "The Arcadians", albums = 1, songs = 12),
    previewArtist(15, null, albums = 1, songs = 4),
)
