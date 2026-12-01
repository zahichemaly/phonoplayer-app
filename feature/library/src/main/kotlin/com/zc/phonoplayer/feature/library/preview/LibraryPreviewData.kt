package com.zc.phonoplayer.feature.library.preview

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.feature.library.albumdetail.AlbumDetailUiState
import com.zc.phonoplayer.feature.library.artistdetail.ArtistDetailUiState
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
    folder = "Music/",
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

private fun previewTrack(id: Long, title: String, track: Int, seconds: Int, albumId: Long = 13) = Song(
    id = SongId(id),
    title = title,
    artistId = ArtistId(13),
    artist = "Nova Reyes",
    albumId = AlbumId(albumId),
    album = if (albumId == 13L) "Lunar Bloom" else "Afterglow",
    albumArtist = null,
    duration = seconds.seconds,
    trackNumber = track,
    discNumber = null,
    year = if (albumId == 13L) 2024 else 2021,
    dateAdded = Instant.EPOCH,
    uri = "content://media/external/audio/media/$id",
    artworkUri = artworkUri(albumId),
    folder = "Music/",
)

/** "Lunar Bloom" by Nova Reyes, as on the Album artboard. */
private val previewLunarBloomTracks: List<Song> = listOf(
    previewTrack(101, "Moonrise (Intro)", track = 1, seconds = 72),
    previewTrack(102, "Afterglow Avenue", track = 2, seconds = 201),
    previewTrack(103, "Velvet Satellite", track = 3, seconds = 228),
    previewTrack(104, "Midnight Arcade", track = 4, seconds = 222),
    previewTrack(105, "Neon Tides", track = 5, seconds = 250),
    previewTrack(106, "Paper Moon Motel", track = 6, seconds = 235),
    previewTrack(107, "Bloom", track = 7, seconds = 271),
)

private val previewLunarBloom = Album(
    id = AlbumId(13),
    title = "Lunar Bloom",
    artistId = ArtistId(13),
    artist = "Nova Reyes",
    year = 2024,
    songCount = previewLunarBloomTracks.size,
    duration = 41.minutes,
    dateAdded = Instant.EPOCH,
    artworkUri = artworkUri(13),
)

private val previewAfterglow = Album(
    id = AlbumId(17),
    title = "Afterglow",
    artistId = ArtistId(13),
    artist = "Nova Reyes",
    year = 2021,
    songCount = 2,
    duration = 8.minutes,
    dateAdded = Instant.EPOCH,
    artworkUri = artworkUri(17),
)

internal val previewAlbumDetail = AlbumDetailUiState.Success(
    album = previewLunarBloom,
    songs = previewLunarBloomTracks,
    nowPlayingSongId = SongId(104),
    isPlaying = true,
)

internal val previewArtistDetail = ArtistDetailUiState.Success(
    artist = previewArtists[2],
    albums = listOf(previewLunarBloom, previewAfterglow),
    songs = previewLunarBloomTracks + listOf(
        previewTrack(171, "Harbor Lights", track = 1, seconds = 244, albumId = 17),
        previewTrack(172, "Slow Return", track = 2, seconds = 236, albumId = 17),
    ),
    nowPlayingSongId = SongId(104),
    nowPlayingAlbumId = AlbumId(13),
    isPlaying = true,
)
