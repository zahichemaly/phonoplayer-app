---
name: app-architecture
description: Phonoplayer's clean architecture rules — layers (UI, domain, data), unidirectional data flow, ViewModel + UiState, repositories, use cases, Hilt, coroutines and Flow, error handling. Use whenever adding or changing a screen, ViewModel, repository, use case, data source, or DI binding, or when deciding where a piece of code belongs.
---

# App architecture

Phonoplayer follows Google's recommended app architecture (the Now in Android
style of clean architecture): **UI → domain (optional) → data**, unidirectional
data flow, offline-first local data, Hilt for dependency injection, coroutines
and Flow everywhere. Modules and Gradle setup are covered by the
`modularization` skill; UI conventions by `compose-ui`; playback by
`media-playback`.

## Layers and where code goes

| Layer | Contains | Lives in | May depend on |
|---|---|---|---|
| Model | Plain Kotlin domain models (`Track`, `Album`, `Artist`, `Playlist`, value-class IDs) | `:core:model` | nothing |
| Data | Repository interfaces **and** their implementations, mappers, data sources | `:core:data` (+ `:core:database`, `:core:datastore`, `:core:media`) | model, data sources |
| Domain | Use cases that combine repositories or hold reusable business rules | `:core:domain` | data, model |
| UI | Composables, ViewModels, UiState | `:feature:*`, shared pieces in `:core:ui` | domain, data, model, designsystem |
| Playback | Media3 service, player, session, audio effects | `:core:playback` | data, model, `:dsp` |

Rules:
- Dependencies point **down** only. Nothing depends on a `:feature:*` module
  except `:app`. Features never depend on each other.
- Domain models never carry framework types (`Uri` is fine as a String or a
  value class; no Room entities, no `MediaItem`).
- Map at the boundary: `TrackEntity.asExternalModel()` in data,
  `Track.toMediaItem()` in playback. Mappers are `internal`.
- The domain layer is optional per feature. Add a use case only when logic
  combines several repositories, is reused by more than one ViewModel, or is
  complex enough to test alone. Otherwise a ViewModel may call a repository
  directly. Never write pass-through use cases.

Check `settings.gradle.kts` for the modules that exist today. The project starts
small (`:app`, `:dsp`) and grows into this layout. Create modules as features
need them (see `modularization`); don't pre-create empty ones.

## UI layer: unidirectional data flow

State flows down, events flow up. A screen is a stateful **Route** that talks to
the ViewModel, and a stateless **Screen** that only renders state.

```kotlin
sealed interface AlbumsUiState {
    data object Loading : AlbumsUiState
    data class Success(val albums: List<Album>) : AlbumsUiState
    data object Error : AlbumsUiState
}

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    albumRepository: AlbumRepository,
) : ViewModel() {
    val uiState: StateFlow<AlbumsUiState> = albumRepository.observeAlbums()
        .map<List<Album>, AlbumsUiState>(AlbumsUiState::Success)
        .catch { emit(AlbumsUiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlbumsUiState.Loading)

    fun onShuffleAll() { /* call repository / playback, update state */ }
}

@Composable
internal fun AlbumsRoute(
    onAlbumClick: (AlbumId) -> Unit,
    viewModel: AlbumsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AlbumsScreen(uiState = uiState, onAlbumClick = onAlbumClick, onShuffleAll = viewModel::onShuffleAll)
}

@Composable
internal fun AlbumsScreen(
    uiState: AlbumsUiState,
    onAlbumClick: (AlbumId) -> Unit,
    onShuffleAll: () -> Unit,
    modifier: Modifier = Modifier,
) { /* render only; previewable with fake state */ }
```

Rules:
- One `uiState: StateFlow<…>` per screen, built with `stateIn(viewModelScope,
  SharingStarted.WhileSubscribed(5_000), initial)`. Collect it with
  `collectAsStateWithLifecycle()`, never `collectAsState()`.
- Model UI state with a sealed interface for mutually exclusive states, or a
  single immutable data class when fields vary independently. UI state must be
  immutable: `val` only, read-only `List`.
- User actions are plain ViewModel functions (`onShuffleAll()`), passed down as
  lambdas. Don't pass the ViewModel into child composables.
- One-off results (a snackbar after deleting a playlist) are **state** the UI
  consumes and then reports back (`onMessageShown()`), not a `Channel` or
  `SharedFlow` of events.
- ViewModels never touch `Context`, `ExoPlayer`, `MediaController` or Android
  views. Playback goes through the `PlaybackController` abstraction in
  `:core:playback` (see `media-playback`).
- Navigation is decided by the UI: ViewModels expose state, Routes receive
  navigation lambdas. Navigation 3 details are in the `navigation-3` skill.

## Data layer

- Repositories are the single source of truth for their data and expose
  `Flow` for anything that changes (`observeAlbums()`), plus `suspend` functions
  for one-shot work (`refreshLibrary()`, `createPlaylist()`).
- Offline-first: the local library (Room) is the truth. Scanning MediaStore or
  reading tags writes into Room; UI observes Room.
- The interface is `public`; the implementation is `internal` and bound in a
  Hilt module in the same Gradle module.

```kotlin
interface AlbumRepository {
    fun observeAlbums(): Flow<List<Album>>
    suspend fun refresh()
}

internal class OfflineFirstAlbumRepository @Inject constructor(
    private val albumDao: AlbumDao,
    private val libraryScanner: LibraryScanner,
    @Dispatcher(PhonoDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : AlbumRepository {
    override fun observeAlbums(): Flow<List<Album>> =
        albumDao.observeAll().map { entities -> entities.map(AlbumEntity::asExternalModel) }

    override suspend fun refresh() = withContext(ioDispatcher) {
        albumDao.upsertAll(libraryScanner.scanAlbums().map(ScannedAlbum::asEntity))
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds fun bindsAlbumRepository(impl: OfflineFirstAlbumRepository): AlbumRepository
}
```

- Settings (including the gramophone effect switch and intensity) live in
  DataStore behind a `UserPreferencesRepository`, not in SharedPreferences.

## Domain layer (when needed)

```kotlin
class GetAlbumDetailsUseCase @Inject constructor(
    private val albums: AlbumRepository,
    private val tracks: TrackRepository,
) {
    operator fun invoke(id: AlbumId): Flow<AlbumDetails> =
        combine(albums.observeAlbum(id), tracks.observeTracksForAlbum(id), ::AlbumDetails)
}
```

Use cases are named `VerbNounUseCase`, expose a single `operator fun invoke`,
and hold no state.

## Coroutines and Flow

- Inject dispatchers with a qualifier; never hard-code `Dispatchers.IO` in
  classes you want to test:
  `@Qualifier annotation class Dispatcher(val dispatcher: PhonoDispatchers)`,
  `enum class PhonoDispatchers { Default, IO }`.
- `suspend` functions are main-safe: the callee switches dispatcher
  (`withContext(ioDispatcher)`), not the caller.
- Scopes: `viewModelScope` in ViewModels; an injected `@ApplicationScope
  CoroutineScope` for work that must outlive a screen (library scans). Never
  `GlobalScope`, never `runBlocking` outside tests.
- Expose cold `Flow` from data; convert to `StateFlow` only in the ViewModel.
- Never swallow `CancellationException`: don't wrap suspend calls in
  `runCatching` or `catch (e: Exception)` without rethrowing it.

## Errors

- Data sources throw. Repositories either let exceptions propagate or translate
  expected failures into domain results (`sealed interface ScanResult`).
- ViewModels turn failures into UI state (`AlbumsUiState.Error`, a message in
  state). Nothing crashes on an expected failure (missing file, revoked
  permission, unreadable tag).

## Dependency injection

- Hilt everywhere: `@HiltAndroidApp` Application, `@AndroidEntryPoint`
  Activity and `PlaybackService`, `@HiltViewModel` ViewModels.
- Prefer constructor injection; use `@Binds` for interface → impl and
  `@Provides` only for third-party types (Room database, DataStore, ExoPlayer).
- Each Gradle module owns its Hilt modules; `:app` doesn't bind other modules'
  internals.

## Checklist before finishing

- [ ] New code sits in the right layer and module, and dependencies point down.
- [ ] Repository impls, mappers, DAOs and Hilt modules are `internal`.
- [ ] Screen = Route (ViewModel) + stateless Screen with previews.
- [ ] UiState is immutable and collected with `collectAsStateWithLifecycle()`.
- [ ] Dispatchers are injected; cancellation isn't swallowed.
- [ ] Tests cover the new ViewModel or repository (see `writing-tests`).
