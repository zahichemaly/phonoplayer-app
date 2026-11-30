package com.zc.phonoplayer.core.data.library

import com.zc.phonoplayer.core.model.SearchResults
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

/**
 * Searches the library's songs (by title, artist and album), albums (by
 * title and artist) and artists (by name).
 *
 * Matching ignores case and accents ("beyonce" finds "Beyoncé"). Every word
 * of the query has to appear somewhere in the item's text, so "nova bloom"
 * finds Nova Reyes's songs on Lunar Bloom. In each list, items whose name
 * starts with the query come first, then those with a word starting with it,
 * then the rest; ties go A–Z. A blank query matches nothing.
 */
internal class LibrarySearch(
    private val index: LibraryIndex,
    private val collator: Collator = Collator.getInstance(),
) {
    private val songKeys by lazy { index.songs.map { SearchKey(it.title, it.artist, it.album) } }
    private val albumKeys by lazy { index.albums.map { SearchKey(it.title, it.artist) } }
    private val artistKeys by lazy { index.artists.map { SearchKey(it.name) } }

    fun search(query: String): SearchResults {
        val words = query.searchable().split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return SearchResults.Empty
        val phrase = words.joinToString(" ")
        return SearchResults(
            songs = matches(index.songs, songKeys, words, phrase) { it.title },
            albums = matches(index.albums, albumKeys, words, phrase) { it.title },
            artists = matches(index.artists, artistKeys, words, phrase) { it.name },
        )
    }

    private fun <T> matches(
        items: List<T>,
        keys: List<SearchKey>,
        words: List<String>,
        phrase: String,
        name: (T) -> String?,
    ): List<T> {
        val names = nullsLast<String>(collator)
        return items.indices
            .filter { i -> words.all { it in keys[i].text } }
            .sortedWith(compareBy<Int> { keys[it].rank(phrase) }.thenBy(names) { name(items[it]) })
            .map(items::get)
    }
}

/**
 * An item's searchable text: its name first, then the other fields, all
 * lowercased and without accents.
 */
private class SearchKey(name: String?, vararg others: String?) {
    private val name: String = name.orEmpty().searchable()
    val text: String = (listOf(name) + others).filterNotNull().joinToString(" ") { it.searchable() }

    /** 0 when the name starts with [phrase], 1 when one of its words does, 2 otherwise. */
    fun rank(phrase: String): Int = when {
        name.startsWith(phrase) -> 0
        name.contains(" $phrase") -> 1
        else -> 2
    }
}

private val Accents = Regex("\\p{Mn}+")
private val Spaces = Regex("\\s+")

/** Lowercase, without accents, with runs of spaces as one: "  Beyoncé  Live" → "beyonce live". */
private fun String.searchable(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Accents, "")
        .lowercase(Locale.ROOT)
        .replace(Spaces, " ")
        .trim()
