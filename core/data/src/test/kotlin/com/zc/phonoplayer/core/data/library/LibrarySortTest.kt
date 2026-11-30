package com.zc.phonoplayer.core.data.library

import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.SortOrder
import com.zc.phonoplayer.core.testing.data.testAlbum
import com.zc.phonoplayer.core.testing.data.testArtist
import com.zc.phonoplayer.core.testing.data.testSong
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.Collator
import java.time.Instant
import java.util.Locale

class LibrarySortTest {

    private val collator = Collator.getInstance(Locale.ENGLISH)

    @Test
    fun `sorts songs by title ignoring case and accents`() {
        val songs = listOf(
            testSong(1, title = "zebra"),
            testSong(2, title = "Emma"),
            testSong(3, title = "apple"),
            testSong(4, title = "Émile"),
            testSong(5, title = "Banana"),
        )

        val sorted = songs.sortedWith(songOrder(SortOrder.Title, collator))

        assertEquals(listOf("apple", "Banana", "Émile", "Emma", "zebra"), sorted.map { it.title })
    }

    @Test
    fun `sorts songs with the same title by artist`() {
        val songs = listOf(
            testSong(1, title = "Intro", artist = "Zed"),
            testSong(2, title = "Intro", artist = "Abba"),
        )

        val sorted = songs.sortedWith(songOrder(SortOrder.Title, collator))

        assertEquals(listOf(2L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts songs by artist, then album, then track, with the unknown artist last`() {
        val songs = listOf(
            testSong(1, artistId = 9, artist = null, albumId = 9, album = "Anything"),
            testSong(2, artistId = 2, artist = "beta", albumId = 3, album = "B side", trackNumber = 2),
            testSong(3, artistId = 2, artist = "beta", albumId = 3, album = "B side", trackNumber = 1),
            testSong(4, artistId = 2, artist = "beta", albumId = 4, album = "A side", trackNumber = 5),
            testSong(5, artistId = 1, artist = "Alpha", albumId = 1, album = "Only"),
        )

        val sorted = songs.sortedWith(songOrder(SortOrder.Artist, collator))

        assertEquals(listOf(5L, 4L, 3L, 2L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts recently added songs newest first, keeping an album in track order`() {
        val songs = listOf(
            testSong(1, albumId = 1, album = "Old", trackNumber = 1, dateAdded = Instant.ofEpochSecond(1_000)),
            testSong(2, albumId = 2, album = "New", trackNumber = 2, dateAdded = Instant.ofEpochSecond(2_000)),
            testSong(3, albumId = 2, album = "New", trackNumber = 1, dateAdded = Instant.ofEpochSecond(2_000)),
        )

        val sorted = songs.sortedWith(songOrder(SortOrder.RecentlyAdded, collator))

        assertEquals(listOf(3L, 2L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `orders tracks by disc, then track number, with unnumbered tracks last`() {
        val songs = listOf(
            testSong(1, discNumber = 2, trackNumber = 1),
            testSong(2, discNumber = 1, trackNumber = 2),
            testSong(3, discNumber = null, trackNumber = 1),
            testSong(4, discNumber = 1, trackNumber = null),
        )

        val sorted = songs.sortedWith(trackOrder(collator))

        assertEquals(listOf(3L, 2L, 4L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts albums by title with untitled albums last`() {
        val albums = listOf(testAlbum(1, title = null), testAlbum(2, title = "beta"), testAlbum(3, title = "Alpha"))

        val sorted = albums.sortedWith(albumOrder(AlbumSortOrder.Title, collator))

        assertEquals(listOf(3L, 2L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts albums by artist, then oldest first, undated last`() {
        val albums = listOf(
            testAlbum(1, artist = "Beta", year = 1990),
            testAlbum(2, artist = "Alpha", year = 2005),
            testAlbum(3, artist = "alpha", year = 1999),
            testAlbum(4, artist = "Alpha", year = null),
        )

        val sorted = albums.sortedWith(albumOrder(AlbumSortOrder.Artist, collator))

        assertEquals(listOf(3L, 2L, 4L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts albums by year, newest first, undated last`() {
        val albums = listOf(
            testAlbum(1, year = 1998),
            testAlbum(2, year = null),
            testAlbum(3, year = 2024),
            testAlbum(4, year = 2011),
        )

        val sorted = albums.sortedWith(albumOrder(AlbumSortOrder.Year, collator))

        assertEquals(listOf(3L, 4L, 1L, 2L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts recently added albums newest first`() {
        val albums = listOf(
            testAlbum(1, dateAdded = Instant.ofEpochSecond(1_000)),
            testAlbum(2, dateAdded = Instant.ofEpochSecond(3_000)),
            testAlbum(3, dateAdded = Instant.ofEpochSecond(2_000)),
        )

        val sorted = albums.sortedWith(albumOrder(AlbumSortOrder.RecentlyAdded, collator))

        assertEquals(listOf(2L, 3L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts artists A to Z with the unknown artist last`() {
        val artists = listOf(testArtist(1, name = null), testArtist(2, name = "zed"), testArtist(3, name = "Abba"))

        val sorted = artists.sortedWith(artistOrder(ArtistSortOrder.Name, collator))

        assertEquals(listOf(3L, 2L, 1L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts recently added artists by their newest song, then A to Z`() {
        val artists = listOf(
            testArtist(1, name = "Zed", dateAdded = Instant.ofEpochSecond(2_000)),
            testArtist(2, name = "Mira", dateAdded = Instant.ofEpochSecond(1_000)),
            testArtist(3, name = "Abba", dateAdded = Instant.ofEpochSecond(2_000)),
        )

        val sorted = artists.sortedWith(artistOrder(ArtistSortOrder.RecentlyAdded, collator))

        assertEquals(listOf(3L, 1L, 2L), sorted.map { it.id.value })
    }

    @Test
    fun `sorts artists with the most songs first, then A to Z`() {
        val artists = listOf(
            testArtist(1, name = "Zed", songCount = 12),
            testArtist(2, name = "Mira", songCount = 3),
            testArtist(3, name = "Abba", songCount = 12),
        )

        val sorted = artists.sortedWith(artistOrder(ArtistSortOrder.MostSongs, collator))

        assertEquals(listOf(3L, 1L, 2L), sorted.map { it.id.value })
    }
}
