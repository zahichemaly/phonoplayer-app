---
name: modularization
description: How Phonoplayer is split into Gradle modules and how to add one — module map, dependency rules, convention plugins in build-logic, version catalog, visibility (internal by default). Use when creating a module, moving code between modules, adding a dependency between modules, adding a library to the version catalog, editing build.gradle.kts or settings.gradle.kts, or deciding whether a declaration should be public or internal.
---

# Modularization

Phonoplayer is a multi-module app in the Now in Android style. Modules keep
build times low, enforce the architecture (see `app-architecture`), and make
features reusable. Grow the module graph as features need it; don't create empty
modules ahead of time.

## Module map

```
:app                    Application, MainActivity, navigation host, app-wide DI
:dsp                    Gramophone effect DSP (pure Kotlin/JVM, offline WAV renderer)
:core:model             Domain models, pure Kotlin
:core:common            Dispatchers, @ApplicationScope, small shared utilities
:core:data              Repository interfaces + internal implementations
:core:database          Room database, entities, DAOs
:core:datastore         DataStore user preferences
:core:media             Local library source: MediaStore queries, tag reading
:core:domain            Use cases (only when needed)
:core:playback          Media3 MediaLibraryService, PlaybackController, audio effects
:core:designsystem      Theme, tokens, reusable components (no domain types)
:core:ui                Composables shared by features that know domain models
:core:testing           Fakes, test rules, test dispatchers
:feature:library        Songs, albums, artists, genres
:feature:album          Album details
:feature:player         Now playing
:feature:playlists      Playlists
:feature:settings       Settings, including the gramophone effect
```

## Dependency rules

| Module | May depend on |
|---|---|
| `:app` | anything |
| `:feature:*` | `:core:*` except `database`, `datastore`, `media` (go through `:core:data`) |
| `:core:domain` | `:core:data`, `:core:model`, `:core:common` |
| `:core:data` | `:core:database`, `:core:datastore`, `:core:media`, `:core:model`, `:core:common` |
| `:core:playback` | `:core:data`, `:core:model`, `:core:common`, `:dsp` |
| `:core:ui` | `:core:designsystem`, `:core:model` |
| `:core:designsystem` | nothing project-internal |
| `:core:model`, `:dsp` | nothing project-internal |

- Never depend on a `:feature:*` module from anything but `:app`.
- Features never depend on each other. Cross-feature navigation goes through
  the navigation keys each feature exposes, wired up in `:app`.
- Prefer `implementation` over `api`. Use `api` only when a module's public
  signatures expose another module's types (for example `:core:data` exposes
  `:core:model`).

## Visibility: internal by default

Kotlin defaults to `public`, which is usually wrong in a multi-module project.
Start `private`, widen to `internal` when another file in the same module needs
it, and widen to `public` only when another module really consumes it.

- A module's API is its public interfaces, models and entry points.
  Implementations, mappers, DAOs, Hilt modules, UiState classes, ViewModels and
  screen composables stay `internal`.
- `:core:*` modules turn on Kotlin explicit API mode (`kotlin { explicitApi() }`)
  so every public symbol is a deliberate choice.
- A feature module exposes only its navigation entry (key + entry builder).

## Convention plugins

Shared build configuration lives in convention plugins in an included build,
`build-logic/convention`, so module build files stay a few lines long.

| Plugin id | For |
|---|---|
| `phonoplayer.android.application` | `:app` |
| `phonoplayer.android.library` | Android `:core:*` modules |
| `phonoplayer.android.library.compose` | Library modules with composables |
| `phonoplayer.android.feature` | `:feature:*` (library + Compose + Hilt + standard feature deps) |
| `phonoplayer.hilt` | Hilt + KSP |
| `phonoplayer.android.room` | Room + KSP + exported schema directory |
| `phonoplayer.jvm.library` | Pure Kotlin modules (`:core:model`, `:dsp`) |
| `phonoplayer.detekt` | Detekt + Compose rules, `config/detekt/detekt.yml`, per-module `detekt-baseline.xml`. Applied by the Android plugins; apply it directly to JVM modules |

**If `build-logic/` doesn't exist yet**, create it before the second Android
library module:

1. `build-logic/settings.gradle.kts` points `versionCatalogs` at
   `../gradle/libs.versions.toml`, and `build-logic/convention/build.gradle.kts`
   applies `kotlin-dsl`, takes `compileOnly` dependencies on the Android Gradle
   plugin, the Kotlin Gradle plugin, the Compose compiler plugin and KSP (add
   them to the catalog), and registers each plugin under `gradlePlugin { plugins { … } }`.
2. In the root `settings.gradle.kts`, add `includeBuild("build-logic")` inside
   `pluginManagement { }` and
   `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")`.
3. Add each convention plugin to `[plugins]` in the catalog without a version:
   `phonoplayer-android-library = { id = "phonoplayer.android.library" }`.
4. Move the shared `android { }` settings out of `app/build.gradle.kts`
   (`compileSdk`, `minSdk`, Java version, Compose) into the plugins. The project
   uses AGP 9 with its built-in Kotlin support, so don't apply
   `org.jetbrains.kotlin.android`. Configure Kotlin through the `kotlin { }`
   extension.
5. Build (`./gradlew help`, then `./gradlew assembleDebug`) after each step.
   Look up AGP 9 APIs with `android docs search "convention plugins"` rather
   than guessing.

## Adding a module

1. Pick the module and its dependencies from the map and rules above.
2. Create `<path>/build.gradle.kts`:
   ```kotlin
   plugins {
       alias(libs.plugins.phonoplayer.android.feature)
   }

   android {
       namespace = "com.zc.phonoplayer.feature.album"
   }

   dependencies {
       implementation(projects.core.data)
   }
   ```
3. Put sources in `src/main/kotlin/com/zc/phonoplayer/<feature|core>/<name>/`
   and tests in `src/test/kotlin/…`. Library modules need no
   `AndroidManifest.xml` unless they declare components or permissions.
4. Add `include(":feature:album")` to `settings.gradle.kts`.
5. Bind the module's implementations in a Hilt module inside the module.
6. Add tests (see `writing-tests`).
7. Verify: `./gradlew :feature:album:assembleDebug :feature:album:testDebugUnitTest`,
   then `./gradlew assembleDebug test`.

A feature module looks like this:

```
feature/album/
├── build.gradle.kts
└── src/
    ├── main/kotlin/com/zc/phonoplayer/feature/album/
    │   ├── navigation/AlbumNavigation.kt   public: NavKey + entry builder
    │   ├── AlbumRoute.kt                   internal: Route + stateless Screen
    │   ├── AlbumViewModel.kt               internal
    │   └── AlbumUiState.kt                 internal
    └── test/kotlin/com/zc/phonoplayer/feature/album/
        └── AlbumViewModelTest.kt
```

## Version catalog

- Every dependency and plugin goes through `gradle/libs.versions.toml`. No
  versions in build files, no `buildscript` blocks.
- Use stable releases. Find the latest with
  `android studio version-lookup <group:artifact>`, or read
  `https://dl.google.com/android/maven2/<group path>/<artifact>/maven-metadata.xml`
  for AndroidX libraries.
- Name entries `group-artifact` in kebab case (`androidx-media3-exoplayer`) and
  share a `version.ref` across artifacts of one family (`media3`, `room`).
- KSP versions must match the Kotlin version. Check compatibility before
  bumping either.

## Checklist before finishing

- [ ] The module is in the map, and its dependencies follow the rules.
- [ ] Its build file is a convention plugin + namespace + dependencies.
- [ ] Public API is minimal; everything else is `internal`.
- [ ] New libraries are in the version catalog at a stable version.
- [ ] `./gradlew assembleDebug test` passes.
