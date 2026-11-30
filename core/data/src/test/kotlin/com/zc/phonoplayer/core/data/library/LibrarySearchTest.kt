package com.zc.phonoplayer.core.data.library

import com.zc.phonoplayer.core.model.SearchResults
import com.zc.phonoplayer.core.testing.data.testSong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator
import java.util.Locale

class LibrarySearchTest {

    private val collator = Collator.getInstance(Locale.ENGLISH)

    private fun nova(id: Long, title: String) =
        testSong(id, title = title, artistId = 1, artist = "Nova Reyes", albumId = 1, album = "Lunar Bloom")

    private fun mira(id: Long, title: String) =
        testSong(id, title = title, artistId = 3, artist = "Mira Okafor", albumId = 3, album = "Glass Harbor")

    private val library = LibraryIndex(
        listOf(
            nova(1, "Midnight Arcade"),
            nova(2, "Bloom"),
            testSong(3, title = "Halo", artistId = 2, artist = "Beyoncé", albumId = 2, album = "Dangerously"),
            mira(4, "Night Bloom"),
            mira(5, "Bloomfield"),
        ),
        collator,
    )

    private fun search(query: String): SearchResults = library.search.search(query)

    @Test
    fun `finds songs, albums and artists`() {
        val results = search("nova")

        assertEquals(listOf(1L, 2L), results.songs.map { it.id.value }.sorted())
        assertEquals(listOf("Lunar Bloom"), results.albums.map { it.title })
        assertEquals(listOf("Nova Reyes"), results.artists.map { it.name })
    }

    @Test
    fun `ignores case and accents`() {
        assertEquals(listOf("Beyoncé"), search("BEYONCE").artists.map { it.name })
        assertEquals(listOf("Halo"), search("beyoncé").songs.map { it.title })
    }

    @Test
    fun `every word has to match, in any of the song's fields`() {
        val results = search("mira  bloom")

        assertEquals(listOf("Night Bloom", "Bloomfield").sorted(), results.songs.map { it.title }.sorted())
        assertTrue(results.artists.isEmpty())
    }

    @Test
    fun `names starting with the query come first, then a word starting with it, then the rest`() {
        val titles = search("bloom").songs.map { it.title }

        // "Bloom" and "Bloomfield" start with it (A–Z), then "Night Bloom" has a
        // word starting with it, then "Midnight Arcade" matches only by its album.
        assertEquals(listOf("Bloom", "Bloomfield", "Night Bloom", "Midnight Arcade"), titles)
    }

    @Test
    fun `a blank query matches nothing`() {
        assertTrue(search("").isEmpty)
        assertTrue(search("   ").isEmpty)
    }

    @Test
    fun `nothing matches a query that isn't in the library`() {
        assertTrue(search("zzz").isEmpty)
    }
}
