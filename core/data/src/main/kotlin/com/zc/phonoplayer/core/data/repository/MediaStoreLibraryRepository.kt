package com.zc.phonoplayer.core.data.repository

import com.zc.phonoplayer.core.common.coroutines.ApplicationScope
import com.zc.phonoplayer.core.common.coroutines.Dispatcher
import com.zc.phonoplayer.core.common.coroutines.PhonoDispatchers
import com.zc.phonoplayer.core.data.library.LibraryIndex
import com.zc.phonoplayer.core.data.library.albumOrder
import com.zc.phonoplayer.core.data.library.artistOrder
import com.zc.phonoplayer.core.data.library.isAppFolder
import com.zc.phonoplayer.core.data.library.songOrder
import com.zc.phonoplayer.core.data.permission.AudioPermission
import com.zc.phonoplayer.core.media.source.LocalMusicSource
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
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Keep MediaStore observed briefly after the last collector leaves, so rotation doesn't re-query. */
private const val STOP_TIMEOUT_MS = 5_000L

/**
 * The library straight from MediaStore, which is its source of truth. One
 * MediaStore observation is shared by every collector; grouping and sorting run
 * on the default dispatcher.
 *
 * While "Only show music" is on, songs in apps' own folders (WhatsApp's voice
 * notes and audio) are left out of everything, counts included. Turning it on
 * or off filters the songs already read, without querying MediaStore again.
 */
@Singleton
internal class MediaStoreLibraryRepository @Inject constructor(
    musicSource: LocalMusicSource,
    audioPermission: AudioPermission,
    userPreferencesRepository: UserPreferencesRepository,
    @param:Dispatcher(PhonoDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
    @ApplicationScope appScope: CoroutineScope,
) : LibraryRepository {

    private val onlyMusic: Flow<Boolean> = userPreferencesRepository.userPreferences
        .map { it.onlyMusic }
        .distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val index: Flow<LibraryIndex> = audioPermission.isGranted
        .flatMapLatest { granted -> if (granted) musicSource.observeSongs() else flowOf(emptyList()) }
        .distinctUntilChanged()
        .combine(onlyMusic) { songs, onlyMusic -> if (onlyMusic) songs.filterNot { isAppFolder(it.folder) } else songs }
        .distinctUntilChanged()
        .map { songs -> LibraryIndex(songs) }
        .flowOn(defaultDispatcher)
        .shareIn(appScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), replay = 1)

    override fun observeSongs(sortOrder: SortOrder): Flow<List<Song>> =
        select { it.songs.sortedWith(songOrder(sortOrder)) }

    override fun observeAlbums(sortOrder: AlbumSortOrder): Flow<List<Album>> =
        select { it.albums.sortedWith(albumOrder(sortOrder)) }

    override fun observeArtists(sortOrder: ArtistSortOrder): Flow<List<Artist>> =
        select { it.artists.sortedWith(artistOrder(sortOrder)) }

    override fun observeAlbum(id: AlbumId): Flow<Album?> = select { it.album(id) }

    override fun observeAlbumSongs(id: AlbumId): Flow<List<Song>> = select { it.albumSongs(id) }

    override fun observeArtist(id: ArtistId): Flow<Artist?> = select { it.artist(id) }

    override fun observeArtistAlbums(id: ArtistId): Flow<List<Album>> = select { it.artistAlbums(id) }

    override fun observeArtistSongs(id: ArtistId): Flow<List<Song>> = select { it.artistSongs(id) }

    override fun search(query: String): Flow<SearchResults> = select { it.search.search(query) }

    override suspend fun getSongs(ids: List<SongId>): List<Song> {
        val library = index.first()
        return withContext(defaultDispatcher) { ids.mapNotNull(library::song) }
    }

    private fun <T> select(transform: (LibraryIndex) -> T): Flow<T> =
        index.map(transform).distinctUntilChanged().flowOn(defaultDispatcher)
}
