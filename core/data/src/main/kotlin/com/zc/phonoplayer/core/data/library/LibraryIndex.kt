package com.zc.phonoplayer.core.data.library

import com.zc.phonoplayer.core.model.Album
import com.zc.phonoplayer.core.model.AlbumId
import com.zc.phonoplayer.core.model.Artist
import com.zc.phonoplayer.core.model.ArtistId
import com.zc.phonoplayer.core.model.ArtistSortOrder
import com.zc.phonoplayer.core.model.Song
import com.zc.phonoplayer.core.model.SongId
import java.text.Collator
import kotlin.time.Duration

/**
 * One snapshot of the library: the songs, grouped into albums (by album ID)
 * and artists (by the songs' artist ID), with lookups by ID. Built off the
 * main thread whenever the songs change.
 */
internal class LibraryIndex(
    val songs: List<Song>,
    private val collator: Collator = Collator.getInstance(),
) {
    private val songsById: Map<SongId, Song> = songs.associateBy(Song::id)

    private val songsByAlbum: Map<AlbumId, List<Song>> = songs
        .groupBy(Song::albumId)
        .mapValues { (_, albumSongs) -> albumSongs.sortedWith(trackOrder(collator)) }

    private val albumsById: Map<AlbumId, Album> = songsByAlbum
        .mapValues { (id, albumSongs) -> albumOf(id, albumSongs) }

    private val songsByArtist: Map<ArtistId, List<Song>> = songs.groupBy(Song::artistId)

    private val albumsByArtist: Map<ArtistId, List<Album>> = songsByArtist
        .mapValues { (_, artistSongs) ->
            artistSongs.mapTo(LinkedHashSet(), Song::albumId)
                .map(albumsById::getValue)
                .sortedWith(newestAlbumFirst(collator))
        }

    private val artistsById: Map<ArtistId, Artist> = songsByArtist
        .mapValues { (id, artistSongs) ->
            val artistAlbums = albumsByArtist.getValue(id)
            Artist(
                id = id,
                name = artistSongs.firstNotNullOfOrNull(Song::artist),
                albumCount = artistAlbums.size,
                songCount = artistSongs.size,
                artworkUri = artistAlbums.first().artworkUri,
                dateAdded = artistSongs.maxOf(Song::dateAdded),
            )
        }

    val albums: List<Album> = albumsById.values.toList()

    val artists: List<Artist> = artistsById.values.sortedWith(artistOrder(ArtistSortOrder.Name, collator))

    /** Searching this snapshot; what it searches by is worked out on the first search. */
    val search: LibrarySearch by lazy { LibrarySearch(this, collator) }

    fun song(id: SongId): Song? = songsById[id]

    fun album(id: AlbumId): Album? = albumsById[id]

    fun albumSongs(id: AlbumId): List<Song> = songsByAlbum[id].orEmpty()

    fun artist(id: ArtistId): Artist? = artistsById[id]

    fun artistAlbums(id: ArtistId): List<Album> = albumsByArtist[id].orEmpty()

    /** The artist's songs album by album, as in [artistAlbums], each album in track order. */
    fun artistSongs(id: ArtistId): List<Song> =
        artistAlbums(id).flatMap { album -> albumSongs(album.id).filter { it.artistId == id } }
}

/** Builds an album from its songs, given in track order. */
private fun albumOf(id: AlbumId, songs: List<Song>): Album {
    val albumArtist = songs.firstNotNullOfOrNull(Song::albumArtist)
    val artistId: ArtistId?
    val artist: String?
    if (albumArtist != null) {
        // Link the album artist to a library artist when one of its songs carries that name.
        artistId = songs.firstOrNull { it.artist.equals(albumArtist, ignoreCase = true) }?.artistId
        artist = albumArtist
    } else {
        val mainArtistId = songs.groupingBy(Song::artistId).eachCount().maxBy { it.value }.key
        artistId = mainArtistId
        artist = songs.first { it.artistId == mainArtistId }.artist
    }
    return Album(
        id = id,
        title = songs.firstNotNullOfOrNull(Song::album),
        artistId = artistId,
        artist = artist,
        year = songs.mapNotNull(Song::year).maxOrNull(),
        songCount = songs.size,
        duration = songs.fold(Duration.ZERO) { total, song -> total + song.duration },
        dateAdded = songs.maxOf(Song::dateAdded),
        artworkUri = songs.first().artworkUri,
    )
}
