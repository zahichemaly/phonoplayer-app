# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Phonoplayer is an Android music player for the music files stored on the phone
(songs, albums, artists, playlists), in the spirit of Samsung Music. Its extra is
an optional "gramophone" sound effect that makes playback sound like an acoustic
78 rpm record. After listening tests, the effect is a nice-to-have that will
live in Settings, not the app's main hook.

The app is being rewritten from scratch on the `develop` branch. `master` holds
the old, unrelated codebase. Don't copy from it.

**Today the repo contains:**
- `:app`: the "Sound lab" prototype screen, which plays files picked with the
  system file picker through the gramophone effect, with live A/B and per-stage
  controls.
- `:dsp`: the gramophone DSP as a pure Kotlin/JVM module, plus an offline WAV
  renderer.

The target architecture, a modular clean-architecture app, is described in the
project skills below. Build toward it as features land. Don't create empty
modules ahead of time.

**Roadmap:** `PLAN.md` lists the remaining features for a production release,
by priority (P0, P1, P2). Check it before starting new work, and update it when
a feature lands or priorities change.

## Stack and decisions

- Kotlin, Jetpack Compose with Material 3, Media3 (ExoPlayer, session), Gradle
  version catalog (`gradle/libs.versions.toml`).
- AGP 9 with **built-in Kotlin**: don't apply `org.jetbrains.kotlin.android`.
  `compileSdk`/`targetSdk` 37, `minSdk` 27, Java 11 bytecode. `:dsp` sets
  `jvmTarget` explicitly because the Gradle daemon runs a newer JDK.
- The Gradle configuration cache is on (`gradle.properties`), so build logic
  must be configuration-cache safe.
- `:app` has two product flavors (dimension `environment`): **development**
  (application ID `com.zc.phonoplayer.dev`, launcher name "Phonoplayer Dev";
  its release build is signed with the repo's `debug.keystore`) and
  **production** (`com.zc.phonoplayer`; its release build is unsigned until
  the release key exists). Library modules have no flavors. Use the
  development flavor for day-to-day work.
- Decided: **Hilt** for dependency injection. **Use cases only when they add
  value** (they combine repositories, are reused, or hold real logic); otherwise
  ViewModels call repositories directly. Planned: Room for the library and
  playlists, DataStore for settings, Navigation 3.
- Media3 audio APIs are `@UnstableApi`. Opt in with
  `@androidx.annotation.OptIn(UnstableApi::class)`.
- Icons are vector drawables in `res/drawable`. Don't add
  `material-icons-extended`.

## Commands

```bash
./gradlew assembleDebug                      # build (both flavors' debug APKs)
./gradlew assembleDevelopmentRelease         # optimized release build, signed with debug.keystore
./gradlew test                               # all JVM unit tests (every module, both flavors of :app)
./gradlew :dsp:test --tests "com.zc.phonoplayer.dsp.GramophoneDspTest.bandLimitRemovesLowFrequencies"
./gradlew :app:testDevelopmentDebugUnitTest --tests "com.zc.phonoplayer.ExampleUnitTest"
./gradlew lintDevelopmentDebug lintDebug     # :app and the libraries; app report: app/build/reports/lint-results-developmentDebug.{html,sarif}
./gradlew detekt                             # static analysis, every module; also part of `check`
./gradlew installDevelopmentDebug            # then: adb shell am start -n com.zc.phonoplayer.dev/com.zc.phonoplayer.MainActivity
```

`:app` has no `lintDebug` or `installDebug` task: with flavors they're per
flavor (`lintDevelopmentDebug`, `installDevelopmentDebug`), and a root
`./gradlew lintDebug` alone would skip the app without saying so.

Detekt (2.0 alpha, with the Compose rules) is applied by the convention
plugins. Project overrides are in `config/detekt/detekt.yml`; reports land in
`<module>/build/reports/detekt/`. `:app` and `:dsp` have a
`detekt-baseline.xml` that accepts findings in existing code (the Sound lab
prototype, the DSP); new code gets none. Fix findings rather than growing a
baseline.

Render audio through the effect on a computer, for listening tests. Paths are
relative to the repo root; output is 16-bit WAV, time-aligned with the input:

```bash
./gradlew :dsp:run --args="<in.wav|in-dir> <out.wav|out-dir> intensity=0.8 hiss=0.3"
```

Keys: `intensity mono tone horn drive wow hiss crackle` (0..1), `rpm`, and
`loudness=true|false`. Convert other formats first with
`afconvert -f WAVE -d LEI16 song.m4a song.wav`.

## How the audio path works

```
PlaybackService (:core:playback) ── ExoPlayer(EffectsRenderersFactory)
                         └─ DefaultAudioSink.setAudioProcessors([GramophoneAudioProcessor])
                                └─ GramophoneDsp (:dsp), on decoded 16-bit PCM
```

- `GramophoneAudioProcessor` (`core/playback/.../effect/`) adapts Media3's
  `BaseAudioProcessor` to `GramophoneDsp`: it converts shorts to floats,
  processes, converts back, and recreates or resets the DSP in
  `onFlush(StreamMetadata)` when the format changes or on a seek.
- The processor **stays in the chain permanently**. "Off" is
  `GramophoneParams.enabled = false`, a ~30 ms crossfade to the dry signal that
  is bit-exact once complete. Adding or removing processors at runtime causes
  dropouts.
- `GramophoneParams` is an immutable data class set through a `@Volatile`
  property from the UI and read once per buffer on the audio thread. Each
  stage's strength is `stage amount × intensity`, smoothed over ~150 ms.
- DSP chain in `GramophoneDsp`: modulated delay (wow and flutter, tied to disc
  rotation) → collapse to mono → asymmetric tanh saturation → `HornFilter`
  (4th-order band-limit plus three resonant peaks) → loudness match (K-weighted
  RMS, matching processed music to the original). Surface noise (hiss, crackle,
  pops, a once-per-turn tick) runs through its own `HornFilter` copy and is added
  **after** loudness matching, then a soft limiter. Fixed latency is 3 ms.
- Audio-thread code must not allocate per buffer, lock, log or do I/O.
- In the real player the effect is off (`enabled = false`) until Settings can
  turn it on.
- The Sound lab's `SoundLabViewModel` builds its own `ExoPlayer` from the same
  classes, a prototype shortcut. Everything else plays through the
  `PlaybackService` and the `PlaybackController` (see the `media-playback` skill).

## Project skills (`.claude/skills/`)

Load the matching skill before working in its area:

| Skill | Use for |
|---|---|
| `app-architecture` | Layers, ViewModel + UiState, repositories, use cases, Hilt, coroutines |
| `modularization` | Module map and dependency rules, convention plugins, adding modules, version catalog, visibility |
| `compose-ui` | Design system, component API rules, screens, previews, accessibility, visual style |
| `media-playback` | Media3 service, `PlaybackController`, queue, notification, Android Auto, audio effects |
| `writing-tests` | Test levels, fakes, coroutine/Flow tests, Room, Compose UI and DSP tests |
| `run-and-verify` | Build, test, lint, emulator smoke test, test audio, driving the file picker |

Official Google skills are also installed: `edge-to-edge`, `adaptive`,
`jetpack-compose-performance`, `navigation-3`, `testing-setup` and
`android-permissions-security`. Add more with
`android skills add --project=. --agent=claude-code <name>`, and list them with
`android skills list`.

## Working agreements

- Don't commit or push until the user approves. Present the change and wait.
- Before calling a change done, follow `run-and-verify`: build, tests (report
  the count), lint, and an emulator check for anything user-visible. An agent
  can't hear audio, so say that sound quality is unverified.
- Look up current library versions with
  `android studio version-lookup <group:artifact>` rather than guessing.
