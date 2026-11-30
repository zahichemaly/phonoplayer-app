---
name: compose-ui
description: Phonoplayer's Jetpack Compose and visual design conventions — the design system module, theme tokens, component API rules (modifier, slots, state hoisting), screen structure, previews, accessibility, artwork, motion, and the clean modern look. Use whenever writing or reviewing composables, screens, theme or design-system code, or anything visual.
---

# Compose UI

Phonoplayer should look **modern, calm and premium**: content first (big album
art, clear type), plenty of space, one warm accent, smooth but restrained
motion. It's 100% Jetpack Compose with Material 3.

Related skills: `edge-to-edge` (insets), `adaptive` (tablets, foldables,
landscape), `jetpack-compose-performance` (recomposition, jank),
`navigation-3`, and `app-architecture` (Route/Screen and UiState).

## Approved design

The screens were designed and approved on 2026-11-30. Build to
**`docs/design/README.md`**: color and type tokens, the `PhonoDisc` artwork
component, the floating nav bar and mini player, every screen, motion, and
what isn't designed yet. Exact values are in `docs/design/canvas/`, and the
spec links the live canvas.

- All artwork is circular and reads as vinyl (`PhonoDisc`). The disc for the
  current track spins at 33⅓ rpm (1.8 s per turn) and freezes on pause.
- Brass accent `#E3AE64` (dark) / `#8E5F17` (light) on warm neutrals:
  background `#0F0E0D` / `#F4F0EA`, cards `#201D1A` / `#ECE6DE`.
- Space Grotesk for headings, Inter for UI text.
- Navigation is a floating glass pill with a floating mini player above it.

## Design system (`:core:designsystem`)

All visual decisions live in one place. Feature code never hard-codes colors,
font sizes, shapes or ad-hoc dp values for spacing.

- **Theme:** `PhonoplayerTheme` wraps `MaterialTheme` with a branded light and
  dark color scheme. Dynamic color (Android 12+) is a user setting, off by
  default, so the brand palette is what people see first.
- **Color:** neutral surfaces with one warm accent (brass/amber, a quiet nod to
  the gramophone). Use `MaterialTheme.colorScheme` roles (`primary`,
  `surfaceContainer`, `onSurfaceVariant` …), never raw `Color(0xFF…)` outside
  the theme files. Dark theme is first-class, not an afterthought.
- **Type:** a single typography scale in `Type.kt`; use
  `MaterialTheme.typography.*` roles. Titles can be expressive; body text stays
  quiet.
- **Spacing:** a 4/8 dp grid exposed as tokens (for example
  `PhonoTheme.spacing.medium`). Screen gutters 16 dp on phones.
- **Shape:** generous rounding for cards from `MaterialTheme.shapes`. Artwork
  is always a circle (`PhonoDisc`).
- **Components:** prefix design-system components with `Phono`
  (`PhonoTopAppBar`, `PhonoSlider`, `PhonoArtwork`) so they're easy to tell
  apart from raw Material ones. Features use these first and raw Material only
  when nothing fits.
- **Icons:** vector drawables in the design system (Material Symbols, rounded),
  exposed through a `PhonoIcons` object. Don't depend on
  `material-icons-extended`.

`:core:designsystem` knows nothing about domain models. Composables that render
a `Track` or `Album` (`TrackRow`, `AlbumCard`) go in `:core:ui`.

## Component API rules

```kotlin
@Composable
fun PhonoArtwork(
    artworkUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    placeholder: @Composable () -> Unit = { PhonoArtworkPlaceholder() },
) { /* … */ }
```

- Required parameters first, then `modifier: Modifier = Modifier` as the first
  optional parameter, then the other optional ones, then a trailing content
  lambda if any.
- Apply the caller's `modifier` once, to the root layout, first in the chain.
- **Stateless by default.** Take state as parameters and report changes through
  `on…` lambdas (state hoisting). If a stateful convenience version is useful,
  build it on top of the stateless one.
- Use **slots** (`@Composable () -> Unit`) for regions the caller varies, such as
  titles, trailing actions and artwork, instead of piles of `String`/`Boolean`
  parameters. Keep design-system constraints as typed parameters.
- Parameters must be stable: immutable data classes, read-only `List`s from
  immutable sources, lambdas. Don't pass ViewModels, `Flow`s or `MutableState`
  down the tree.
- Keep composables small and named for what they show (`NowPlayingBar`, not
  `BottomView`).

## Screens

- Route (stateful, gets the ViewModel) + Screen (stateless, gets `uiState` and
  lambdas), as in `app-architecture`.
- Use `Scaffold` per screen and respect insets (see `edge-to-edge`). Lists use
  `LazyColumn`/`LazyVerticalGrid` with stable `key`s (track or album ID) and
  `contentType`.
- Loading, empty, error and content states are all designed, not just content.
  An empty library gets a friendly call to action (grant access, rescan).
- Previews: every screen and design-system component has `@Preview`s for light
  and dark (and a large font scale for text-heavy UI), fed with fake state.
  Use `@PreviewLightDark` and `PreviewParameterProvider` for state variations.

## Artwork and images

- Load album art from content URIs with Coil 3 (`AsyncImage`), always sized and
  with a placeholder, so lists don't jump.
- Big art is the hero on album and Now Playing screens. Use Palette-style
  extracted colors sparingly, for background tints, not text colors.

## Motion

- Use Compose animation APIs (`animate*AsState`, `AnimatedContent`,
  `AnimatedVisibility`, shared element transitions between album grid and album
  details) with Material motion durations and easing from the theme.
- Motion supports the content: player expand/collapse, play/pause morph, a
  turning record. No gratuitous bouncing. Respect the system's reduced-motion
  setting (animator duration scale 0).

## Accessibility

- Touch targets at least 48 dp. Icon-only buttons have a `contentDescription`;
  purely decorative images use `null`.
- Sliders and toggles expose state through semantics (Material components do
  this; custom ones need `Modifier.semantics`).
- Text scales with the system font size; no fixed-height text containers.
- Check contrast in both themes, especially accent-on-surface text.

## Strings and resources

- All user-visible text in `strings.xml` (`stringResource(R.string.…)`), with
  plurals for counts ("12 songs").
- Format durations and counts with locale-aware helpers in `:core:ui`.

## Checklist before finishing

- [ ] No raw colors, font sizes or one-off spacing values outside the design system.
- [ ] Components follow the parameter order, modifier and slot rules.
- [ ] Screens are Route + stateless Screen, with light/dark previews.
- [ ] Insets handled; lists keyed; images sized with placeholders.
- [ ] Accessibility: labels, 48 dp targets, font scaling.
- [ ] Ran the app and looked at it in light and dark (see `run-and-verify`).
