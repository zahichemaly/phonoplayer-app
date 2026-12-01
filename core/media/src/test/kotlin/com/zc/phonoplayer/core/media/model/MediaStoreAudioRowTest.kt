package com.zc.phonoplayer.core.media.model

import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class MediaStoreAudioRowTest {

    @Test
    fun `maps a fully tagged row`() {
        val row = audioRow(
            id = 42,
            title = "Harbour Lights",
            displayName = "04 Harbour Lights.flac",
            artistId = 7,
            artist = "The Brass Room",
            albumId = 3,
            album = "Night Ferry",
            albumArtist = "The Brass Room",
            durationMs = 215_000,
            track = 1004,
            year = 1998,
            dateAddedSeconds = 1_700_000_000,
            folder = "Music/Night Ferry/",
        )

        val song = row.toSong()

        assertEquals(
            Song(
                id = SongId(42),
                title = "Harbour Lights",
                artistId = ArtistId(7),
                artist = "The Brass Room",
                albumId = AlbumId(3),
                album = "Night Ferry",
                albumArtist = "The Brass Room",
                duration = 215_000.milliseconds,
                trackNumber = 4,
                discNumber = 1,
                year = 1998,
                dateAdded = Instant.ofEpochSecond(1_700_000_000),
                uri = "content://media/external/audio/media/42",
                artworkUri = "content://media/external/audio/albumart/3",
                folder = "Music/Night Ferry/",
            ),
            song,
        )
    }

    @Test
    fun `turns MediaStore's unknown placeholder and blank tags into null`() {
        val row = audioRow(artist = "<unknown>", album = "  ", albumArtist = "")

        val song = row.toSong()

        assertNull(song.artist)
        assertNull(song.album)
        assertNull(song.albumArtist)
    }

    @Test
    fun `trims tag values`() {
        val song = audioRow(title = "  Harbour Lights ", artist = " The Brass Room").toSong()

        assertEquals("Harbour Lights", song.title)
        assertEquals("The Brass Room", song.artist)
    }

    @Test
    fun `falls back to the file name without extension when the title is missing`() {
        val song = audioRow(title = null, displayName = "harbour.lights.mp3").toSong()

        assertEquals("harbour.lights", song.title)
    }

    @Test
    fun `reads a track number without a disc`() {
        val song = audioRow(track = 7).toSong()

        assertEquals(7, song.trackNumber)
        assertNull(song.discNumber)
    }

    @Test
    fun `splits the disc out of the track number`() {
        val song = audioRow(track = 2011).toSong()

        assertEquals(11, song.trackNumber)
        assertEquals(2, song.discNumber)
    }

    @Test
    fun `treats zero track and year as missing`() {
        val song = audioRow(track = 0, year = 0).toSong()

        assertNull(song.trackNumber)
        assertNull(song.discNumber)
        assertNull(song.year)
    }

    @Test
    fun `clamps a negative duration to zero`() {
        val song = audioRow(durationMs = -1).toSong()

        assertEquals(Duration.ZERO, song.duration)
    }

    @Suppress("LongParameterList")
    private fun audioRow(
        id: Long = 1,
        title: String? = "Title",
        displayName: String? = "file.mp3",
        artistId: Long = 1,
        artist: String? = "Artist",
        albumId: Long = 1,
        album: String? = "Album",
        albumArtist: String? = null,
        durationMs: Long = 180_000,
        track: Int = 1,
        year: Int = 2000,
        dateAddedSeconds: Long = 0,
        folder: String = "Music/",
    ) = MediaStoreAudioRow(
        id = id,
        title = title,
        displayName = displayName,
        artistId = artistId,
        artist = artist,
        albumId = albumId,
        album = album,
        albumArtist = albumArtist,
        durationMs = durationMs,
        track = track,
        year = year,
        dateAddedSeconds = dateAddedSeconds,
        folder = folder,
    )
}
