---
name: media-playback
description: How Phonoplayer plays music with Media3 — MediaLibraryService, ExoPlayer, MediaSession, the PlaybackController the UI talks to, queue and resumption, notification and lock screen, audio focus, Android Auto browsing, and audio effects such as the gramophone AudioProcessor. Use whenever touching playback, the queue, the player service, media notifications, the manifest's service or media permissions, or audio effects and the :dsp module.
---

# Media playback

Playback is built on **Media3** (`media3-exoplayer`, `media3-session`). The
version is in `gradle/libs.versions.toml` (`media3`). Most Media3 audio APIs are
`@UnstableApi`, so annotate the classes that use them with
`@androidx.annotation.OptIn(UnstableApi::class)`.

## Architecture

```
UI (ViewModels) ──► PlaybackController (interface, :core:playback)
                        │  MediaController under the hood
                        ▼
                  PlaybackService : MediaLibraryService  (:core:playback)
                        │ owns
                        ├─ ExoPlayer  ── audio sink ── [GramophoneAudioProcessor, …]
                        └─ MediaLibrarySession ── notification, lock screen,
                                                  Bluetooth buttons, Android Auto
```

- **One player, owned by the service.** Only `PlaybackService` creates and
  releases the `ExoPlayer`. Nothing else holds a player.
- **The UI never sees Media3 types.** ViewModels depend on the
  `PlaybackController` interface, which exposes `nowPlaying: StateFlow<NowPlaying?>`
  (song + isPlaying), `progress: StateFlow<PlaybackProgress>` (position,
  duration; ticks only while playing and collected), `queue: StateFlow<QueueState>`
  (up next in play order, the next song, the `QueueSource`, shuffle and
  `RepeatMode`) and `audioFormat: StateFlow<AudioFormat?>` (codec and sample
  rate, from the selected track), and commands (`play(songs, startIndex, source)`
  keeps the shuffle mode, `playInOrder`, `shuffle`, `togglePlayPause`,
  `skipToNext`, `skipToPrevious`, `seekTo`, `setShuffleEnabled`,
  `setRepeatMode`, `skipToUpNext`, `moveUpNext`). The queue's source travels in
  the player's playlist metadata. `moveUpNext` is a custom session command
  (`QueueCommands`), because moving within the shuffled order means replacing
  ExoPlayer's shuffle order, which only the service can do. Its
  implementation, `MediaControllerPlaybackController`, connects a
  `MediaController` while the state is collected, sends song IDs only, and the
  session callback resolves them to `MediaItem`s through
  `LibraryRepository.getSongs`.
- **Shuffle is a mode.** `StartFirstShuffleOrder` makes ExoPlayer's shuffle
  start with the chosen song, so the whole queue plays.
- The Sound lab screen in `:app` (`SoundLabViewModel`) holds an `ExoPlayer`
  directly. That's a prototype shortcut. Don't copy it into real features.

## The service

```kotlin
@OptIn(UnstableApi::class)
@AndroidEntryPoint
class PlaybackService : MediaLibraryService() {
    @Inject lateinit var audioEffects: AudioEffects     // ordered List<AudioProcessor>
    @Inject lateinit var libraryCallback: LibraryCallback
    private var session: MediaLibrarySession? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this, EffectsRenderersFactory(this, audioEffects.processors))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)   // pause when headphones unplug
            .build()
        session = MediaLibrarySession.Builder(this, player, libraryCallback).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onDestroy() {
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }
}
```

Manifest (in the module that declares the service):

```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />

<service
    android:name=".PlaybackService"
    android:exported="true"
    android:foregroundServiceType="mediaPlayback">
    <intent-filter>
        <action android:name="androidx.media3.session.MediaLibraryService" />
        <action android:name="android.media.browse.MediaBrowserService" />
    </intent-filter>
</service>
```

- Media3 posts the media notification and handles foreground-service rules.
  Don't build a custom notification unless there's a real need.
- Media notifications are **exempt** from `POST_NOTIFICATIONS` (Android 13+).
  Don't ask for that permission just for playback.
- Reading the library needs `READ_MEDIA_AUDIO` (API 33+) and
  `READ_EXTERNAL_STORAGE` with `android:maxSdkVersion="32"`. Request it with a
  clear rationale and handle denial gracefully (see
  `android-permissions-security`).

## Library browsing and Android Auto

`LibraryCallback : MediaLibrarySession.Callback` serves a browse tree from the
repositories: root → Albums / Artists / Playlists / Songs → items. Implement
`onGetLibraryRoot`, `onGetChildren`, `onGetItem`, and `onAddMediaItems` (turn
browsed item IDs back into playable `MediaItem`s with URIs). Android Auto uses
the same tree. It also needs `<meta-data android:name="com.google.android.gms.car.application"
android:resource="@xml/automotive_app_desc"/>` declaring `<uses name="media"/>`.

## Queue, state and resumption

- `MediaItem.mediaId` is the track's stable ID. Put display info in
  `MediaMetadata` (title, artist, album, artwork URI).
- Persist the queue, current index and position (Room or DataStore) when they
  change, and restore them on start.
- Implement `onPlaybackResumption` in the callback so a Bluetooth or headset
  play button can restart the last queue after the app was killed.
- Stop the service in `onTaskRemoved` when nothing is playing.
- Gapless playback works automatically for a playlist of items with the same
  format. Don't insert artificial gaps.

## Audio effects (gramophone and future presets)

- Effects are `AudioProcessor`s inserted into the sink by
  `EffectsRenderersFactory` (a `DefaultRenderersFactory` overriding
  `buildAudioSink` with `DefaultAudioSink.Builder(context).setAudioProcessors(…)`).
  The player code doesn't know which effects exist. It gets an ordered list.
- The gramophone DSP lives in `:dsp` (pure Kotlin, JVM-tested). Its Media3
  adapter is `GramophoneAudioProcessor`.
- **Processors stay in the chain for the life of the player.** Turning an effect
  "off" is an internal bypass (`GramophoneParams.enabled = false`, a ~30 ms
  crossfade). Adding or removing processors at runtime causes dropouts.
- Settings flow one way: DataStore → `UserPreferencesRepository` → the service
  collects it and sets `processor.params`. The UI never touches a processor.
  Params are a `@Volatile` immutable data class, read once per buffer on the
  audio thread.
- Rules for code on the audio thread (`queueInput`, the DSP):
  - No allocation per buffer (reuse arrays), no locks, no I/O, no logging.
  - Input is 16-bit PCM. Keep float output off (`setEnableFloatOutput` false)
    and audio offload off, or processors are skipped.
  - Handle any channel count and sample rate; rebuild state when the format
    changes in `onFlush(StreamMetadata)`.
  - Keep output in range (soft-limit) and bit-exact in bypass.
- Tune effects offline first: `./gradlew :dsp:run --args="in.wav out.wav intensity=0.8"`.
- Casting (Chromecast) would play the original file and skip the effect. It's
  out of scope unless decided otherwise.

## Pitfalls

- Never call player methods off the main/application looper thread.
- `MediaController.Builder(...).buildAsync()` returns a future. Release the
  controller when its owner goes away.
- Some OEMs (Samsung, Xiaomi) kill background apps aggressively. Rely on the
  media foreground service and resumption rather than workarounds.
- Release the player in `onDestroy`; leaking it keeps audio hardware busy.

## Testing

- DSP: plain JVM unit tests in `:dsp` (signal in, assertions on output).
- Processors: unit-test the adapter with hand-built `ByteBuffer`s.
- Player logic: `media3-test-utils` and `media3-test-utils-robolectric`
  (`TestExoPlayerBuilder`, `FakeClock`, `TestPlayerRunHelper`).
- `PlaybackController` consumers: use a `FakePlaybackController` from
  `:core:testing`.
- Real playback: run on an emulator (see `run-and-verify`). An agent can't hear
  audio, so say so when reporting.
