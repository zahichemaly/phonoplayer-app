# Plan to production

The remaining work to make Phonoplayer a production-ready music player,
grouped by priority. Update this file when a feature lands or priorities
change.

Last updated 2026-12-01 (`develop` at e9840c8, plus the first Settings).

## Where it stands

Built on `develop`:
- App shell: Navigation 3 tabs (Home, Songs, Albums, Artists, Playlists) in
  the floating glass nav bar.
- Welcome screen that asks for access to audio files, with denial and
  Settings handling.
- Songs, Albums and Artists, with sorting, cover art and current-song states.
- Album page (sleeve and sliding record hero, numbered tracks, Play and
  Shuffle) and Artist page (Stack hero, albums carousel, songs, Play and
  Shuffle). Albums and Artists open them; an album's artist and Now
  Playing's "Playing from …" header link to them. The floating bars stay
  over both, and tapping the selected tab returns to its root.
- Playback: Media3 service, `PlaybackController`, media notification and lock
  screen, mini player.
- Saved choices: each tab's sort order, and shuffle and repeat, last from
  one launch to the next (Preferences DataStore in `:core:datastore`, behind
  `UserPreferencesRepository`).
- Queue persistence: the queue (in its shuffled order), song, position and
  source come back paused at launch, and a headset or Bluetooth play button
  resumes them after the app was killed (`QueueKeeper`,
  `PlaybackStateRepository`, Media3's `MediaButtonReceiver`).
- Now Playing (turntable, tonearm, seek, shuffle, repeat, format chip) and
  Queue (tap to play, drag to reorder).
- Settings (`:feature:settings`): Only show music (on by default; hides
  audio in apps' own folders, such as WhatsApp's), Theme (System / Light /
  Dark, also passed to Android 12+ for the launch screen), Manage tabs (a
  dialog to show, hide and reorder the nav bar's tabs; at least two stay
  shown, and the app opens on the first shown tab), the Sound lab link, and
  the app's name and version.
- The gramophone effect in the audio path, switched off; the Sound lab
  prototype still in `:app`, opened from Settings.
- Home and Playlists are placeholders.

## How to read this

- **P0**: needed before the first public release.
- **P1**: expected by music-player users; soon after launch.
- **P2**: later, or nice to have.
- **Needs design**: not in `docs/design/README.md` yet. Design it before
  building it.

## P0: before the first release

1. **Settings**, the rest of the spec. Only show music, Theme, Manage tabs,
   the Sound lab link and the version footer are built (`:feature:settings`);
   still to add:
   - Spinning records and Wallpaper colors, under Appearance.
   - The gramophone card: switch, Intensity, Surface noise, Wow and flutter,
     Hold to compare, and More controls (tone, horn, drive, speed).
   - Playback: Gapless (on), Crossfade (off).
   - Then remove the Sound lab prototype from `:app` and its detekt
     baseline entries.
2. **Gramophone effect ready for daily use**: a cheap bypass while it's off
   (today the DSP runs in full while disabled), the settings above mapped to
   `GramophoneParams`, and a CPU and battery check plus listening tests on
   real devices.
3. **System UI playback resumption**: Android's own media controls offering
   the last queue after a reboot need the browse tree (`onGetLibraryRoot`
   for the recent root); do it with Android Auto (item 17). Headset and
   Bluetooth resumption already work.
4. **Album screen leftovers**: the Search and More buttons in its top bar
   (Search follows item 6; More needs design), and the Like button with
   Liked songs (item 11). The screen itself is done.
5. **Song actions**: the more menu on song rows (Play next, Add to queue,
   Go to album, Go to artist), on Songs, the Album page and the Artist page,
   and Queue's "Queued by you" section with Clear. Get the interplay with
   shuffle right.
6. **Design review of what's built ahead of the canvas**: Search, the A–Z
   index, and Settings' Library section and Manage tabs dialog, all built
   from the existing design language. Search: every tab's Search button;
   songs, albums and artists, ignoring case and accents. A–Z index: Songs,
   Albums and Artists, when sorted by name. Manage tabs: a dialog with a
   checkbox to show or hide each tab and a drag handle to reorder it, as in
   Queue. Review them in the canvas;
   consider recent searches.
7. **Library robustness**:
   - Designed empty, loading and error states. *Needs design.*
   - Large libraries: list performance and MediaStore query cost with
     thousands of songs.
   - Audio in apps' own folders (WhatsApp) is hidden by Only show music.
     Still open: hiding short clips, a Hidden folders list for what the
     rule misses, and rescan. *Needs design.*
   - A decision on "Choose folders instead" from the Welcome screen.
8. **Release engineering**:
   - A notification small icon (a one-color record). The launcher icon, the
     512 px Play Store icon (`app/src/main/ic_launcher-playstore.png`) and a
     launch screen that follows light and dark mode are done.
   - Release signing for the `production` flavor (a real upload key, kept
     out of the repo) and versioning. The `development` release build is
     optimized, signed with the repo's `debug.keystore`, and smoke-tested on
     a Galaxy S21 FE: tabs, album and artist pages, playback, back stack
     saved in the background, and saved queue and sort after a kill.
   - Play Console listing, privacy policy and data-safety form (the library
     never leaves the device), and the permission and foreground-service
     declarations.
9. **Quality gates**:
   - CI on every pull request: build, unit tests, lint, detekt.
   - Compose UI tests for the main screens, an instrumented playback smoke
     test, and screenshot tests for the design system.
   - Smoke tests on a few real devices (Samsung, Pixel, an Android 8.1 device
     for minSdk 27), and StrictMode in debug builds.
10. **Accessibility pass**: TalkBack through every screen, 200 % font scale,
    contrast in both themes, and reduced motion (no spinning or tonearm
    animation).

## P1: soon after launch

11. **Playlists** (Room, `:core:database`):
    - Create, rename, delete; add, remove and reorder songs.
    - Liked songs, with the Like button on Now Playing and the Album screen.
    - Save the queue as a playlist (Queue's Save button).
    - The Playlists tab as specced, and a playlist page. *The playlist page
      needs design.*
12. **Home** as specced (`Main`): greeting and song count, the Continue
    listening card, Recently played, Your playlists. Needs play-history
    storage.
13. **Artist page review and Artists filters**: the Artist page is built
    from the existing design language but was never designed; review it in
    the canvas and add it to `docs/design/README.md`. Then the Artists
    filter chips (All artists / Album artists).
14. **Albums grid / list toggle** (*the list needs design*), remembered
    across launches like the sort orders.
15. **Sleep timer and output switcher** on Now Playing.
16. **Notification and lock screen polish**: shuffle, repeat and like as
    custom actions; a proper image for songs without a cover.
17. **Android Auto**: a browse tree (Songs, Albums, Artists, Playlists) and
    `automotive_app_desc`.
18. **`:core:ui`** for UI shared by features: duration and count formatting
    (duplicated today in `:feature:library` and `:feature:player`) and the
    song row.
19. **Localization**: a string review, translations, and a right-to-left
    layout check.
20. **Real backdrop blur on glass** (Haze). The project is now on Kotlin
    2.4.10 with the latest stable libraries, so nothing blocks it.

## P2: later

21. Tablet, foldable and landscape layouts: navigation rail, list-detail.
    *Needs design.*
22. A shared element transition from an Albums grid disc to the Album hero.
23. Crossfade, loudness normalization (ReplayGain), playback speed.
24. Equalizer and more sound presets beyond the gramophone.
25. Lyrics (embedded and `.lrc`).
26. Folder browsing.
27. Home-screen widget and a quick settings tile.
28. Desktop and Chromebook polish: keyboard shortcuts, mouse and hover
    states.
29. Zero-warnings enforcement: Kotlin `-Wextra` with warnings as errors,
    lint warnings as errors, and detekt rules that match Android Studio's
    inspections.
