# Phonoplayer UI design

Approved on 2026-11-30. This is the written spec to build from.

- **Canvas** (the visual source of truth, with clickable prototypes):
  https://claude.ai/artifact/4s4MH1f8oer5djdb6UiyY2. It's private to its
  owner; share it from the page's Share menu if someone else needs it.
- **`canvas/`**: the source of every artboard (`*.dc.html`) and the layout
  (`canvas.json`). They render only inside the canvas page, but they hold the
  exact values: tokens are the CSS custom properties in `.pp` / `.pp.light` at
  the top of each file, and the disc anatomy is in the `.disc` rules.

All artist, album and song names are invented sample data. The album covers
are CSS art standing in for real embedded artwork.

Sizes below are in dp (the canvas uses px at 1:1 on a 390 × 844 phone).

## Principles

- **Records are the artwork.** Every album, song and playlist image is a
  circle that reads as vinyl (see PhonoDisc). Nothing uses square thumbnails
  except the album sleeve on the album screen.
- **Calm and premium.** Warm neutral surfaces, one brass accent, plenty of
  space, big type for titles and quiet body text.
- **Dark is the default look; light is first class.** Both are fully specified.
- **Motion follows the music.** Records turn only while something plays and
  freeze when paused. Everything stops with reduced motion.

## Color tokens

| Token | Dark | Light | Material role | Used for |
|---|---|---|---|---|
| Background | `#0F0E0D` | `#F4F0EA` | `background`, `surface` | Screen ground |
| Surface | `#181614` | `#FFFFFF` | `surfaceContainerLow` | Settings groups in light |
| Card | `#201D1A` | `#ECE6DE` | `surfaceContainer` | Hero cards, settings groups, tonal buttons, icon button fills |
| Card raised | `#2B2723` | `#E1D9CE` | `surfaceContainerHighest` | Segmented control track, switch off track, slider track |
| Outline | `#F4ECE0` at 10% | `#281E14` at 12% | `outlineVariant` | Chip borders, dividers, progress track |
| Text | `#F4EEE6` | `#1B1714` | `onSurface` | Titles, primary text |
| Text secondary | `#ABA195` | `#5E554B` | `onSurfaceVariant` | Artist lines, counts, inactive nav icons |
| Text tertiary | `#8A8177` | `#72695E` | custom | Durations, track numbers |
| Brass (accent) | `#E3AE64` | `#8E5F17` | `primary` | Primary buttons, selection, progress, playing state |
| On brass | `#221707` | `#FFF8EE` | `onPrimary` | Content on brass |
| Brass soft | `#E3AE64` at 15% | `#B07A28` at 14% | `secondaryContainer` | Selected nav item, playing row, selected chip |
| Glass | `#221F1C` at 72% | `#FFFCF7` at 80% | custom | Floating bars (plus a 1 dp border: `#FFF0DC` at 10% / `#281E14` at 10%) |

Every text token meets 4.5:1 on Background in its theme. Album colors
(palette extraction) are used only for background tints: the glow behind the
Home and Liked cards, and the blurred ambient light behind Now Playing and the
album hero. Never for text.

Dynamic color ("Wallpaper colors" in Settings) is off by default.

## Type

Two Google Fonts, bundled with the app: **Space Grotesk** for headings and
**Inter** for everything else. Numbers in lists and timers use tabular
figures.

| Role | Font | Size / line | Weight | Examples |
|---|---|---|---|---|
| Display | Space Grotesk | 32 / 38, −0.02 em | 600 | Screen titles: Songs, Albums, Settings. Home greeting is 30 / 36 |
| Headline | Space Grotesk | 26 / 32, −0.02 em | 600 | Now Playing title, Home card title. Album title is 30 / 36 |
| Title | Space Grotesk | 20 | 600 | Section headers ("Recently played"). 17–18 in Queue |
| Body strong | Inter | 15 | 600 | List titles. 14 in the mini player and grid captions |
| Body | Inter | 13 | 400–500 | Secondary lines, counts. 12 for small captions |
| Label | Inter | 11, +0.1 em, uppercase | 700 | Overlines: CONTINUE LISTENING, PLAYING FROM ALBUM, settings section names |

## Spacing and shape

- 16 dp screen gutters on a 4 / 8 dp grid.
- Content starts about 12 dp below the status bar inset.
- Cards: 28 dp corners. List row highlights: 18–20 dp. Buttons, chips and
  floating bars: fully rounded. Album sleeve: 18 dp.
- Buttons are 36–56 dp tall (36 for Shuffle and sort over a tab's list). The
  canvas draws some icon buttons at 44; build every touch target at 48 dp or
  more with the same icon size.
- All artwork is circular (PhonoDisc).

## PhonoDisc

The signature component. One composable with four styles, all built from the
same layers, bottom to top:

1. **Base:** a circle in vinyl black `#0D0C0B` with a soft drop shadow
   (dark: 0 / 12 / 28 at 38% black; light: warm brown at 22%) and a 1 dp inner
   highlight at 7% white.
2. **Rotating layer:** the art, label and grooves. Only this layer turns.
3. **Sheen:** a static conic highlight with two soft wedges (around 20–60°
   at 16% white and 200–250° at 11% white). It never rotates, like light on
   a real record.
4. **Center hole:** 11% of the diameter, filled with whatever color is behind
   the disc. Now Playing and Welcome use a silver spindle instead.

| Style | Look | Where |
|---|---|---|
| **Picture disc** | Cover art fills the circle; fine groove rings over it (13% black, every ~2.6 dp); a thin label ring at about 34% of the diameter | Songs rows (48), Albums grid (156), Home carousel (116), Queue (44), mini player (44) |
| **Record** | Black vinyl with fine grooves and 3–4 faint "track gap" rings (at about 58%, 74% and 88% of the radius); the cover is the round center label (40–48% of the diameter; 46% on Now Playing) with a dark rim | Now Playing (324), Album hero (208), Home Continue card (208), Queue now-playing card (64), behind the front disc in Artists |
| **Colored vinyl** | Radial color fill with grooves; cream paper label `#F3EBDD` (38%) with the playlist initials (Space Grotesk 700) above the hole and "N SONGS" below | Playlists. Liked songs is gold with a red heart; others are blue, sage, red and violet |
| **Stack** | Picture disc of the newest album in front; a Record with the same cover peeks out behind (about 88% size, offset right and down) | Artists with more than one album. One album: picture disc only |

- **Art:** the album's embedded cover, cropped to a circle. A track's image is
  always its album's cover. Corners are lost and the center is covered by the
  hole; for the Record label, consider fitting the cover slightly zoomed out.
- **Spin:** 33⅓ rpm, so one turn every 1.8 s, linear and endless. Pausing
  freezes the current angle; it doesn't reset. The disc for the current track
  spins wherever it appears: mini player, its row in Songs, its album in the
  Albums grid, Home Continue card, Queue card and Now Playing.
- **No spin** when the system's animator duration scale is 0 or the
  "Spinning records" setting is off.

## Floating navigation

- **Nav bar:** a 64 dp glass pill, 16 dp from the left, right and bottom
  edges (plus the navigation bar inset). Five destinations: Home, Songs,
  Albums, Artists, Playlists. The selected one is a 48 dp capsule in Brass
  soft with its icon and label in Brass; the others are icon only (52 × 48,
  Text secondary) with a content description.
- **Mini player:** a 64 dp glass pill 10 dp above the nav bar. Left: a 44 dp
  spinning picture disc inside a 50 dp ring that shows track progress (brass
  arc over Outline). Then title (14 / 600) and artist (12), and Previous,
  Play / pause and Next buttons. Tapping the left part opens Now Playing.
- **Glass:** the Glass color with a 22 dp background blur. Real blur of
  content behind a view needs Android 12 (`RenderEffect`); with `minSdk` 27,
  use a library such as Haze or fall back to the Glass color alone on
  Android 8.1–11.
- Content scrolls under both bars. A bottom scrim (Background, 0 → 90% over
  about 200 dp) keeps them readable. Lists need about 174 dp of bottom
  padding plus the navigation bar inset.
- Both bars are hidden on Now Playing, Queue, Settings and Welcome.

## Screens

Artboard file names are in brackets.

### Every tab: Search and More
- Each tab (Home, Songs, Albums, Artists, Playlists) has two 44 dp Card-fill
  buttons at the top right of its header, level with the title: Search and
  More (⋮). More opens a menu with Settings. (This replaces the Settings
  gear the Home artboard shows.)

### A–Z index (built ahead of a design; review it in the canvas)
- On Songs, Albums and Artists, while the list is sorted by name (Title or
  Artist; Title on Artists). Hidden for Recently added, Year and Most songs.
- A 24 dp strip of letters down the right edge, from below the tab's header
  to above the floating bars; rows and grid cards narrow to make room, the
  header keeps its full width. Letters share the height (11 sp at most),
  Text secondary, bold; letters nothing starts with are faint and skipped.
- "#" first (digits and symbols), A–Z, then "…" last (other scripts and
  untitled), following the list's order. Accents count as their letter.
- Touch or drag to jump to the first item of a letter: the letter turns
  brass and a 56 dp brass bubble with the letter follows the finger, with a
  light tick on each change. Screen readers get one adjustable control.

### Search (built ahead of a design; review it in the canvas)
- Back and a pill search field (Card fill, search icon, clear button) at the
  top; the keyboard opens with the screen and hides when results scroll.
- As you type: Artists and Albums, each a row that scrolls sideways (Stacks
  and 116 dp picture discs), then Songs as Songs-tab rows. Matching ignores
  case and accents, every word must match, and names starting with the
  query come first. "No results" when nothing matches.
- A song plays the matching songs from it; an album or artist opens its page.
- No floating bars, to keep clear of the keyboard.

### Home (`Main`)
- Overline "1,284 songs on this phone", greeting "Good evening", and the
  Search and More buttons.
- **Continue listening card:** 168 dp, 28 dp corners, a glow tinted by the
  album color, and a 208 dp Record bleeding off the right edge and spinning.
  Overline, album title, "artist · Track 4 of 11", and a brass Resume button.
- **Recently played:** a carousel of 116 dp picture discs with title and
  artist centered below. "See all" goes to Albums.
- **Your playlists:** a carousel of 92 dp colored vinyl.

### Songs
- Title and count, Shuffle (brass pill), and a sort chip ("Recently added")
  on the right. The sort chip is as tall as the button (36 dp, smaller than
  the canvas's 44 to save room) and sits on the right on every tab.
- 64 dp rows: picture disc 48, title, the artist (not the album, which the
  canvas shows), duration, and a more button.
- The current song's row gets a Brass soft background (20 dp corners), a brass
  title, a spinning disc, and three animated equalizer bars instead of the
  duration.

### Albums
- Title and count, sort chip (right): Title, Artist, Year (newest first),
  Recently added. And a Grid / List toggle (the list layout isn't designed
  yet).
- Two-column grid of 156 dp picture discs with title and "artist · year"
  centered below.
- The current album spins and has a 2 dp brass ring 6 dp outside the disc.

### Artists
- Filter chips (All artists / Album artists) and a sort chip (right): Title
  (A–Z by name), Recently added (by the artist's newest song), Most songs.
- Two-column grid of Stacks with name and "N albums · N songs".

### Playlists
- Title and count, and a brass New playlist button.
- **Liked songs card:** a gold vinyl bleeding off the right edge, count and
  duration, Play and Shuffle.
- **Made by you:** a grid of 140 dp colored vinyl with name and song count.

### Album (`AlbumDetail`)
- Back, Search and More buttons over an album-tinted glow.
- **Hero:** the 224 dp square sleeve with a Record sliding out to the right
  behind it. On entry the record slides out and rolls into place once
  (1.3 s, ease-out, 0.35 s delay).
- Title (30), artist (brass, opens the artist), "year · N songs · N min".
- Play (brass) and Shuffle (Card) pills, both 52 dp tall, and a Like button.
- Numbered track list; the current track gets the same highlight as in Songs.

### Now Playing
- **Background:** the album cover blurred heavily (about 90 dp) at 42%
  opacity (26% in light).
- **Top bar:** collapse (chevron down), "PLAYING FROM ALBUM" over the album
  name (opens the album), and More.
- **Turntable:** a 324 dp Record centered under the top bar with a deep shadow
  and a faint outer ring. The label carries curved text: "ARTIST · ALBUM ·
  SIDE A · 33⅓ RPM". A tonearm (brass pivot top right, silver arm and
  headshell) rests on the outer grooves while playing and swings 16° off the
  record when paused (0.9 s ease-out).
- Title (26, up to two lines) and artist, and a Like toggle (brass and filled
  when liked). The title always gets two lines of room, a one-line title
  sitting on the artist line, so the turntable keeps its size from song to
  song; the same goes for the format chip while a song's format loads.
- **Seek bar:** 4 dp track, brass fill, 14 dp thumb. Below it: elapsed time,
  a format chip ("FLAC · 44.1 kHz") and the song's length. Tapping the length
  switches it to the time left ("-2:18") and back; the choice is remembered.
- **Controls:** Shuffle, Previous, Play / pause (80 dp brass circle), Next,
  Repeat. An active toggle is brass with a dot under it.
- **Bottom row:** output switcher, an "Up next · title" glass pill that opens
  Queue, and a sleep timer.

### Queue
- Collapse, "Queue" and Save (as a playlist).
- A glass now-playing card: spinning 64 dp Record, title and artist, equalizer
  bars, and a progress line along its bottom edge.
- "Queued by you" (with Clear), then "Next from <album>". Rows are a 44 dp
  picture disc, title, artist and a drag handle. A dragged row lifts as glass
  with a shadow and a slight tilt.
- A floating glass control pill at the bottom: Shuffle, Previous, Play /
  pause (56 dp brass), Next, Repeat.

### Welcome
- Shown before the app has access to audio files.
- A 324 dp Record centered under the status bar, spinning, with a brass
  label: "PHONOPLAYER" arched across the top, "SIDE A · 33⅓ RPM" below the
  center. A soft brass glow behind it.
- Headline "Your music, back on the record.", one line of body text, and a
  privacy note "Your library stays on this device."
- "Allow access to music" (brass, 56 dp) requests `READ_MEDIA_AUDIO`
  (`READ_EXTERNAL_STORAGE` before Android 13). "Choose folders instead" is a
  text button.

### Settings
- Back and the title. Groups are 28 dp cards under small uppercase headers.
- **Sound, Gramophone card:** a small 78 rpm record (red and cream label)
  spinning at 78 rpm while the effect is on, the title and one-line
  description, and a switch. Sliders: Intensity (80%), Surface noise (30%),
  Wow and flutter (20%), dimmed and disabled when off. "Hold to compare"
  plays the dry signal while held. "More controls" opens tone, horn, drive and
  speed.
- **Appearance:** Theme (System / Light / Dark segmented control), Spinning
  records (switch, on), Wallpaper colors (dynamic color, off).
- **Playback:** Gapless playback (switch, on), Crossfade (Off).

Built so far, in this order: Library, Appearance (Theme, then Manage tabs),
Sound (a Sound lab link row standing in for the Gramophone card), and the
app's name and version centered under the last group (Text tertiary, 12 sp).
Unlike the canvas, the title sits beside Back in a header that stays put
while the groups scroll (`PhonoPageHeader`: a bare Back arrow, no circle
until pressed, 6 dp into the gutter as on the canvas, then the title at
24 / 30 Space Grotesk). The Sound lab uses the same header, and Search's
Back is bare too.
Rows that open something end in an 18 dp Text tertiary chevron, as the
canvas's Crossfade row does.

### Settings: Library and Manage tabs (built ahead of a design; review them in the canvas)
- **Library:** one switch row, "Only show music" (on), described as hiding
  voice notes and other audio that apps keep in their own folders.
- **Manage tabs** (an Appearance row with a chevron, "Choose which tabs
  show, and their order") opens a dialog: the Group color, 28 dp corners, a
  22 / 28 title and a two-line hint. Each tab is a 56 dp row: a brass
  checkbox, its nav icon (22 dp, Text secondary), its name (15 / 500) and a
  drag handle at the end, as in Queue. Tapping the checkbox, icon or name
  shows or hides the tab; a hidden tab's icon and name fade to 38 %. At
  least two tabs stay shown: their checkboxes then lock, at half strength.
  A dragged row lifts as glass with the same tilt, its handle turns brass,
  and each step gives a light tick. Cancel and Save are brass text buttons.
  Screen readers hear each row as a checkbox, with Move up and Move down.
- With fewer tabs, the floating nav bar spreads them across its width; the
  app opens on the first shown tab.

Suggested mapping to `GramophoneParams`: the switch sets `enabled`, Intensity
sets `intensity`, Surface noise drives `hiss` and `crackle` together, Wow and
flutter sets `wow`. "Hold to compare" sets `enabled = false` while held,
which uses the existing ~30 ms crossfade.

## Motion

| Motion | Timing |
|---|---|
| Record spin | 1.8 s per turn, linear. Freezes on pause |
| Settings 78 rpm icon | 0.77 s per turn |
| Tonearm lift / drop | 0.9 s, cubic-bezier(0.3, 0.7, 0.2, 1) |
| Album hero record slide-out | 1.3 s, cubic-bezier(0.2, 0.8, 0.2, 1), 0.35 s delay, once |
| Equalizer bars | 0.9 s each way, three bars staggered by 0.3 s |
| Switches | 0.2 s |

All of these stop when the system's animator duration scale is 0. A shared
element transition from an Albums grid disc to the Album hero would fit
(see the `compose-ui` skill).

## Not designed yet

- Search (a first version is built; see above)
- Artist page and playlist page (Artists and Playlists items link to the
  Album screen in the prototype)
- Empty, loading and error states, beyond the Welcome screen
- A disc for songs with no cover art (suggestion: a Record with a blank brass
  label)
- The Albums list layout
- The rest of the Settings Library section (hidden folders, rescan, ignore
  short clips)
- Tablet, foldable and landscape layouts
- Media notification and lock screen (system media controls)
