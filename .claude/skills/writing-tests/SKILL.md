---
name: writing-tests
description: Phonoplayer's testing conventions — what to test at which level, fakes over mocks, coroutine and Flow testing, ViewModel, repository, Room, Compose UI and DSP tests, naming, and the Gradle commands to run them. Use when writing or fixing tests, adding a feature that needs tests, or setting up test dependencies in a module. For first-time test infrastructure (Robolectric, screenshot testing, Hilt test runner), also use the testing-setup skill.
---

# Writing tests

Every change ships with tests at the lowest level that can catch the bug. Most
tests are fast local JVM tests; device tests are few and focused.

## What to test where

| Subject | Test type | Location |
|---|---|---|
| DSP (`:dsp`), mappers, use cases, pure logic | JVM unit test | `src/test` |
| ViewModels | JVM unit test with fakes + `MainDispatcherRule` | `src/test` |
| Repositories | JVM unit test with fake data sources | `src/test` |
| Room DAOs and migrations | Robolectric or instrumented, in-memory DB | `src/test` or `src/androidTest` |
| Composable behavior | Compose UI test (Robolectric locally, or on a device) | `src/test` or `src/androidTest` |
| Design-system visuals | Screenshot tests (Roborazzi), once set up | `src/test` |
| Playback end to end | Emulator run (see `run-and-verify`) plus a few instrumented tests | `src/androidTest` |

## Fakes over mocks

- Test against our own interfaces with **fakes** in `:core:testing`
  (`FakeTrackRepository`, `FakePlaybackController`, `FakeUserPreferencesRepository`).
  A fake is a small, real implementation backed by a `MutableStateFlow` or a
  list, plus helpers to push test data (`sendTracks(…)`).
- Don't mock classes we own. Reach for a mocking library only at framework
  edges that can't be faked (rare). If you need one, discuss it first.
- Build test data with small factory functions (`testTrack(id = "1")`), not
  copy-pasted constructors.

## Coroutines and Flow

- Use `runTest` for anything suspending. Inject dispatchers (see
  `app-architecture`) so tests can pass a `StandardTestDispatcher` or
  `UnconfinedTestDispatcher`.
- ViewModel tests install `MainDispatcherRule` (from `:core:testing`), which
  sets `Dispatchers.Main` to a test dispatcher.
- Assert on Flows with Turbine (`flow.test { assertEquals(x, awaitItem()) }`),
  or collect `StateFlow` in `backgroundScope` and read `.value`.

```kotlin
class AlbumsViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val albumRepository = FakeAlbumRepository()
    private lateinit var viewModel: AlbumsViewModel

    @Before fun setUp() {
        viewModel = AlbumsViewModel(albumRepository)
    }

    @Test fun `shows albums once the repository emits`() = runTest {
        viewModel.uiState.test {
            assertEquals(AlbumsUiState.Loading, awaitItem())
            albumRepository.sendAlbums(listOf(testAlbum(id = "1")))
            assertEquals(AlbumsUiState.Success(listOf(testAlbum(id = "1"))), awaitItem())
        }
    }
}
```

## Room

- Use `Room.inMemoryDatabaseBuilder(...)` and close the database in `@After`.
- Test DAO queries for ordering and grouping (album artist, track number, disc
  number). Those are where music-library bugs hide.
- Every schema change gets a migration and a `MigrationTestHelper` test. Export
  schemas (`room { schemaDirectory(...) }`).

## Compose UI

- Test the stateless Screen with fake state: `composeTestRule.setContent {
  PhonoplayerTheme { AlbumsScreen(uiState = …, onAlbumClick = {}) } }`.
- Find nodes by semantics a user would perceive (`onNodeWithText`,
  `onNodeWithContentDescription`), not by test tags unless nothing else works.
- Assert behavior (clicks call the lambda, empty state shows the call to
  action), not layout pixels. Leave pixels to screenshot tests.

## DSP and audio

- Feed generated signals (sines, white noise with a fixed seed) and assert on
  measurable properties: RMS in a band, max sample, bit-exact bypass, latency.
  See `dsp/src/test/.../GramophoneDspTest.kt` for the pattern.
- Cover several sample rates (8 kHz to 192 kHz) and channel counts.

## Naming and style

- JVM tests (`src/test`): backtick sentences describing behavior,
  ``fun `pauses when headphones are unplugged`()``.
- Instrumented tests (`src/androidTest`): camelCase names. Method names with
  spaces aren't allowed on Android below API 30, and minSdk is 27.
- One behavior per test; arrange / act / assert with blank lines between.
- No `Thread.sleep`. Use test dispatchers, `advanceUntilIdle()`, or
  `composeTestRule.waitUntil`.

## Commands

```bash
./gradlew test                                  # all JVM unit tests
./gradlew :dsp:test                             # one module
./gradlew :app:testDevelopmentDebugUnitTest --tests "*SoundLab*"
./gradlew connectedDevelopmentDebugAndroidTest  # instrumented, needs a device/emulator
```

Report the counts that ran (`build/test-results/**.xml`), not just
"BUILD SUCCESSFUL". Zero tests running is a failure.

## Checklist before finishing

- [ ] New logic has a test at the lowest useful level.
- [ ] Tests use fakes and injected test dispatchers, not sleeps or real I/O.
- [ ] Flaky or ignored tests are fixed, not skipped.
- [ ] `./gradlew test` passes and the test count went up.
