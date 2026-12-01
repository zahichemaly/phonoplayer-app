package com.zc.phonoplayer.feature.player.preview

import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import java.time.Instant
import kotlin.time.Duration.Companion.seconds

// Invented sample data for previews, from the design canvas.

private fun previewSong(id: Long, title: String, seconds: Int) = Song(
    id = SongId(id),
    title = title,
    artistId = ArtistId(1),
    artist = "Nova Reyes",
    albumId = AlbumId(13),
    album = "Lunar Bloom",
    albumArtist = null,
    duration = seconds.seconds,
    trackNumber = id.toInt(),
    discNumber = null,
    year = 2024,
    dateAdded = Instant.EPOCH,
    uri = "content://media/external/audio/media/$id",
    artworkUri = "content://media/external/audio/albumart/13",
    folder = "Music/",
)

internal val previewCurrentSong: Song = previewSong(3, "Midnight Arcade", 222)

internal val previewUpNext: List<Song> = listOf(
    previewSong(4, "Neon Tides", 250),
    previewSong(5, "Paper Moon Motel", 235),
    previewSong(6, "Bloom", 271),
    previewSong(7, "Starlit Laundromat", 219),
)
