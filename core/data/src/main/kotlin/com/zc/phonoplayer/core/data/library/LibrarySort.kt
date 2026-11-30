package com.zc.phonoplayer.core.data.library

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SortOrder
import java.text.Collator

// Orderings for the library. Names compare with a Collator, so case and accents
// sort the way the device's language expects ("émile" between "Emil" and "Emma").
// Missing names go last. Every ordering ends on the ID, so it's total and stable.

internal fun songOrder(sortOrder: SortOrder, collator: Collator = Collator.getInstance()): Comparator<Song> {
    val names = names(collator)
    return when (sortOrder) {
        SortOrder.Title -> compareBy<Song, String>(collator) { it.title }
            .thenBy(names) { it.artist }
            .thenBy(names) { it.album }
            .thenBy { it.id.value }

        SortOrder.Artist -> compareBy<Song, String?>(names) { it.artist }
            .thenBy(names) { it.album }
            .thenBy { it.albumId.value }
            .then(trackOrder(collator))

        SortOrder.RecentlyAdded -> compareByDescending<Song> { it.dateAdded }
            .thenBy(names) { it.album }
            .thenBy { it.albumId.value }
            .then(trackOrder(collator))
    }
}

/** Disc, then track number (unnumbered tracks last), then title. */
internal fun trackOrder(collator: Collator = Collator.getInstance()): Comparator<Song> =
    compareBy<Song>({ it.discNumber ?: 1 }, { it.trackNumber ?: Int.MAX_VALUE })
        .thenBy(collator) { it.title }
        .thenBy { it.id.value }

internal fun albumOrder(sortOrder: AlbumSortOrder, collator: Collator = Collator.getInstance()): Comparator<Album> {
    val names = names(collator)
    return when (sortOrder) {
        AlbumSortOrder.Title -> compareBy<Album, String?>(names) { it.title }
            .thenBy(names) { it.artist }

        AlbumSortOrder.Artist -> compareBy<Album, String?>(names) { it.artist }
            .thenBy(nullsLast()) { it.year }
            .thenBy(names) { it.title }

        AlbumSortOrder.Year -> newestAlbumFirst(collator)

        AlbumSortOrder.RecentlyAdded -> compareByDescending<Album> { it.dateAdded }
            .thenBy(names) { it.title }
    }.thenBy { it.id.value }
}

/** Newest year first (undated last), then most recently added. */
internal fun newestAlbumFirst(collator: Collator = Collator.getInstance()): Comparator<Album> =
    compareBy<Album, Int?>(nullsLast(reverseOrder())) { it.year }
        .thenByDescending { it.dateAdded }
        .thenBy(names(collator)) { it.title }
        .thenBy { it.id.value }

internal fun artistOrder(
    sortOrder: ArtistSortOrder,
    collator: Collator = Collator.getInstance(),
): Comparator<Artist> {
    val names = names(collator)
    return when (sortOrder) {
        ArtistSortOrder.Name -> compareBy<Artist, String?>(names) { it.name }
        ArtistSortOrder.RecentlyAdded -> compareByDescending<Artist> { it.dateAdded }.thenBy(names) { it.name }
        ArtistSortOrder.MostSongs -> compareByDescending<Artist> { it.songCount }.thenBy(names) { it.name }
    }.thenBy { it.id.value }
}

private fun names(collator: Collator): Comparator<String?> = nullsLast<String>(collator)
