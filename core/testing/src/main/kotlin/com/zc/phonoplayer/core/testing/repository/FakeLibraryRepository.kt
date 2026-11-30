package com.zc.phonoplayer.core.testing.repository

import com.zc.phonoplayer.core.data.repository.LibraryRepository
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
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * A [LibraryRepository] that tests fill with [sendSongs], [sendAlbums] and
 * [sendArtists]. Nothing is emitted until data is sent, so tests can check a
 * loading state first.
 *
 * Unlike the real repository it doesn't derive albums and artists from songs,
 * and it sorts simply: titles and names A–Z ignoring case, newest first, or
 * most songs first.
 * [search] needs songs, albums and artists all sent.
 * [observeArtistAlbums] needs both songs and albums sent, and keeps the
 * albums' order; [observeArtistSongs] keeps the songs' order. [getSongs] waits
 * until songs are sent, like the real repository waits for the library.
 */
public class FakeLibraryRepository : LibraryRepository {

    private val songs = MutableSharedFlow<List<Song>>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val albums = MutableSharedFlow<List<Album>>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val artists = MutableSharedFlow<List<Artist>>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    public fun sendSongs(songs: List<Song>) {
        this.songs.tryEmit(songs)
    }

    public fun sendAlbums(albums: List<Album>) {
        this.albums.tryEmit(albums)
    }

    public fun sendArtists(artists: List<Artist>) {
        this.artists.tryEmit(artists)
    }

    override fun observeSongs(sortOrder: SortOrder): Flow<List<Song>> = songs.map { songs ->
        when (sortOrder) {
            SortOrder.Title -> songs.sortedBy { it.title.lowercase() }
            SortOrder.Artist -> songs.sortedBy { it.artist?.lowercase() }
            SortOrder.RecentlyAdded -> songs.sortedByDescending { it.dateAdded }
        }
    }

    override fun observeAlbums(sortOrder: AlbumSortOrder): Flow<List<Album>> = albums.map { albums ->
        when (sortOrder) {
            AlbumSortOrder.Title -> albums.sortedBy { it.title?.lowercase() }
            AlbumSortOrder.Artist -> albums.sortedBy { it.artist?.lowercase() }
            AlbumSortOrder.Year -> albums.sortedByDescending { it.year }
            AlbumSortOrder.RecentlyAdded -> albums.sortedByDescending { it.dateAdded }
        }
    }

    override fun observeArtists(sortOrder: ArtistSortOrder): Flow<List<Artist>> = artists.map { artists ->
        when (sortOrder) {
            ArtistSortOrder.Name -> artists.sortedBy { it.name?.lowercase() }
            ArtistSortOrder.RecentlyAdded -> artists.sortedByDescending { it.dateAdded }
            ArtistSortOrder.MostSongs -> artists.sortedByDescending { it.songCount }
        }
    }

    override fun observeAlbum(id: AlbumId): Flow<Album?> = albums.map { albums -> albums.find { it.id == id } }

    override fun observeAlbumSongs(id: AlbumId): Flow<List<Song>> = songs.map { songs ->
        songs.filter { it.albumId == id }.sortedWith(compareBy({ it.discNumber }, { it.trackNumber }))
    }

    override fun observeArtist(id: ArtistId): Flow<Artist?> = artists.map { artists -> artists.find { it.id == id } }

    override fun observeArtistAlbums(id: ArtistId): Flow<List<Album>> = combine(songs, albums) { songs, albums ->
        val albumIds = songs.filter { it.artistId == id }.mapTo(HashSet(), Song::albumId)
        albums.filter { it.id in albumIds }
    }

    override fun observeArtistSongs(id: ArtistId): Flow<List<Song>> = songs.map { songs ->
        songs.filter { it.artistId == id }
    }

    /** Simpler than the real search: names containing the query, ignoring case, in the order sent. */
    override fun search(query: String): Flow<SearchResults> = combine(
        songs,
        albums,
        artists,
    ) { songs, albums, artists ->
        val q = query.trim()
        if (q.isEmpty()) {
            SearchResults.Empty
        } else {
            SearchResults(
                songs = songs.filter { it.title.contains(q, ignoreCase = true) },
                albums = albums.filter { it.title.orEmpty().contains(q, ignoreCase = true) },
                artists = artists.filter { it.name.orEmpty().contains(q, ignoreCase = true) },
            )
        }
    }

    override suspend fun getSongs(ids: List<SongId>): List<Song> {
        val songsById = songs.first().associateBy(Song::id)
        return ids.mapNotNull(songsById::get)
    }
}
