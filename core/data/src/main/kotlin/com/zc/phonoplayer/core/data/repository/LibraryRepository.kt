package com.zc.phonoplayer.core.data.repository

import com.zc.phonoplayer.core.data.permission.AudioPermission
import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.AlbumSortOrder
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.SearchResults
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import com.zc.phonoplayer.core.model.SortOrder
import kotlinx.coroutines.flow.Flow

/**
 * The music on the device: songs, and the albums and artists they make up.
 *
 * Every flow emits the current state once collected and again when the
 * library changes (files added, removed or retagged). While the app can't
 * read audio files (see [AudioPermission]) the library is empty.
 */
public interface LibraryRepository {
    public fun observeSongs(sortOrder: SortOrder): Flow<List<Song>>

    public fun observeAlbums(sortOrder: AlbumSortOrder): Flow<List<Album>>

    public fun observeArtists(sortOrder: ArtistSortOrder): Flow<List<Artist>>

    /** The album, or `null` when it's not (or no longer) in the library. */
    public fun observeAlbum(id: AlbumId): Flow<Album?>

    /** The album's songs in disc and track order. */
    public fun observeAlbumSongs(id: AlbumId): Flow<List<Song>>

    /** The artist, or `null` when they're not (or no longer) in the library. */
    public fun observeArtist(id: ArtistId): Flow<Artist?>

    /** The albums with at least one song by the artist, newest first. */
    public fun observeArtistAlbums(id: ArtistId): Flow<List<Album>>

    /**
     * The artist's songs, album by album in the order of [observeArtistAlbums],
     * each album's songs in disc and track order.
     */
    public fun observeArtistSongs(id: ArtistId): Flow<List<Song>>

    /**
     * What matches [query] among the songs, albums and artists, ignoring case
     * and accents; nothing for a blank query. See `LibrarySearch` for the order.
     */
    public fun search(query: String): Flow<SearchResults>

    /**
     * The library's songs with these IDs, in the order given (duplicates
     * included). IDs of songs that aren't, or are no longer, in the library are
     * skipped. Waits for the library to load if it hasn't yet.
     */
    public suspend fun getSongs(ids: List<SongId>): List<Song>
}
