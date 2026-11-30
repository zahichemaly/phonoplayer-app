package com.zc.phonoplayer.core.data.library

import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.testing.data.testSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator
import java.time.Instant
import java.util.Locale
import kotlin.time.Duration.Companion.minutes

class LibraryIndexTest {

    private val collator = Collator.getInstance(Locale.ENGLISH)

    @Test
    fun `groups songs into albums with count, total duration, latest year and newest date`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, albumId = 1, duration = 3.minutes, year = 1998, dateAdded = Instant.ofEpochSecond(1_000)),
                testSong(2, albumId = 1, duration = 4.minutes, year = 1999, dateAdded = Instant.ofEpochSecond(2_000)),
                testSong(3, albumId = 2, duration = 5.minutes),
            ),
            collator,
        )

        val album = index.album(AlbumId(1))!!

        assertEquals(2, index.albums.size)
        assertEquals("Album 1", album.title)
        assertEquals(2, album.songCount)
        assertEquals(7.minutes, album.duration)
        assertEquals(1999, album.year)
        assertEquals(Instant.ofEpochSecond(2_000), album.dateAdded)
        assertEquals("content://media/external/audio/albumart/1", album.artworkUri)
    }

    @Test
    fun `uses the album artist tag and links it to the song artist with that name`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 5, artist = "Guest", albumArtist = "The Band"),
                testSong(2, artistId = 6, artist = "the band", albumArtist = "The Band"),
            ),
            collator,
        )

        val album = index.album(AlbumId(1))!!

        assertEquals("The Band", album.artist)
        assertEquals(ArtistId(6), album.artistId)
    }

    @Test
    fun `leaves the album artist unlinked when no song is by that artist`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 1, artist = "A", albumArtist = "Various Artists"),
                testSong(2, artistId = 2, artist = "B", albumArtist = "Various Artists"),
            ),
            collator,
        )

        val album = index.album(AlbumId(1))!!

        assertEquals("Various Artists", album.artist)
        assertNull(album.artistId)
    }

    @Test
    fun `falls back to the most common song artist without an album artist tag`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 1, artist = "A"),
                testSong(2, artistId = 2, artist = "B"),
                testSong(3, artistId = 2, artist = "B"),
            ),
            collator,
        )

        val album = index.album(AlbumId(1))!!

        assertEquals("B", album.artist)
        assertEquals(ArtistId(2), album.artistId)
    }

    @Test
    fun `lists an album's songs in disc and track order`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, discNumber = 2, trackNumber = 1),
                testSong(2, discNumber = 1, trackNumber = 2),
                testSong(3, discNumber = 1, trackNumber = 1),
                testSong(4, albumId = 2),
            ),
            collator,
        )

        val songs = index.albumSongs(AlbumId(1))

        assertEquals(listOf(3L, 2L, 1L), songs.map { it.id.value })
    }

    @Test
    fun `groups songs into artists with album and song counts, A to Z`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 1, artist = "Zed", albumId = 1),
                testSong(2, artistId = 1, artist = "Zed", albumId = 1),
                testSong(3, artistId = 1, artist = "Zed", albumId = 2),
                testSong(4, artistId = 2, artist = "Abba", albumId = 2),
            ),
            collator,
        )

        val artists = index.artists

        assertEquals(listOf("Abba", "Zed"), artists.map { it.name })
        assertEquals(listOf(1, 2), artists.map { it.albumCount })
        assertEquals(listOf(1, 3), artists.map { it.songCount })
    }

    @Test
    fun `dates an artist by their most recently added song`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 1, dateAdded = Instant.ofEpochSecond(1_000)),
                testSong(2, artistId = 1, dateAdded = Instant.ofEpochSecond(3_000)),
                testSong(3, artistId = 1, dateAdded = Instant.ofEpochSecond(2_000)),
            ),
            collator,
        )

        assertEquals(Instant.ofEpochSecond(3_000), index.artists.single().dateAdded)
    }

    @Test
    fun `lists an artist's albums newest first and uses the newest cover`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 1, albumId = 10, year = 1990),
                testSong(2, artistId = 1, albumId = 20, year = 2010),
                testSong(3, artistId = 1, albumId = 30, year = null),
                testSong(4, artistId = 2, albumId = 40),
            ),
            collator,
        )

        val albums = index.artistAlbums(ArtistId(1))
        val artist = index.artists.first { it.id == ArtistId(1) }

        assertEquals(listOf(20L, 10L, 30L), albums.map { it.id.value })
        assertEquals("content://media/external/audio/albumart/20", artist.artworkUri)
    }

    @Test
    fun `finds an artist by ID`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 1, artist = "Nova Reyes", albumId = 1),
                testSong(2, artistId = 1, artist = "Nova Reyes", albumId = 2),
                testSong(3, artistId = 2, artist = "Mira Okafor", albumId = 3),
            ),
            collator,
        )

        val artist = index.artist(ArtistId(1))!!

        assertEquals("Nova Reyes", artist.name)
        assertEquals(2, artist.albumCount)
        assertEquals(2, artist.songCount)
    }

    @Test
    fun `lists an artist's songs album by album, newest album first, in track order`() {
        val index = LibraryIndex(
            listOf(
                testSong(1, artistId = 1, albumId = 10, year = 1990, trackNumber = 2),
                testSong(2, artistId = 1, albumId = 10, year = 1990, trackNumber = 1),
                testSong(3, artistId = 1, albumId = 20, year = 2010, trackNumber = 5),
                testSong(4, artistId = 2, albumId = 20, year = 2010, trackNumber = 1),
                testSong(5, artistId = 1, albumId = 20, year = 2010, trackNumber = 3),
            ),
            collator,
        )

        val songs = index.artistSongs(ArtistId(1))

        assertEquals(listOf(5L, 3L, 2L, 1L), songs.map { it.id.value })
    }

    @Test
    fun `finds nothing for an unknown album or artist`() {
        val index = LibraryIndex(listOf(testSong(1)), collator)

        assertNull(index.album(AlbumId(99)))
        assertTrue(index.albumSongs(AlbumId(99)).isEmpty())
        assertNull(index.artist(ArtistId(99)))
        assertTrue(index.artistAlbums(ArtistId(99)).isEmpty())
        assertTrue(index.artistSongs(ArtistId(99)).isEmpty())
    }

    @Test
    fun `an empty library has no albums or artists`() {
        val index = LibraryIndex(emptyList(), collator)

        assertTrue(index.albums.isEmpty())
        assertTrue(index.artists.isEmpty())
    }
}
