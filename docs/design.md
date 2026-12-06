# Design system — KINETIC

The visual identity for this app comes from a **Stitch** project. Stitch is a
design tool by Google; its MCP server (registered in `opencode.jsonc`) is how an
agent reads the design system and screens. Nothing here was invented: every
value below is copied from the design-system manifest, and the mapping into
Compose is recorded so the report can explain it.

| Item | Value |
|---|---|
| Stitch project | `projects/1908550669535110852` — "Android Fitness Tracker App" |
| Project type | `DESIGN_V2`, owner access, created 2026-12-02 |
| Design system | **KINETIC — Design System** (manifest version 1) |
| Design-system canvas | `node_5745657939341193238` (960×1440) |
| Login screen | `projects/1908550669535110852/screens/node_17536615744754889215` (390×884) |
| Register screen | `projects/1908550669535110852/screens/node_15287824797871005998` (390×884) |
| Home screen | `projects/1908550669535110852/screens/node_2965616225388890324` (390×884) |
| Calorie Goals screen | `projects/1908550669535110852/screens/node_6797417628644698620` (390×884) |
| Profile screen | `projects/1908550669535110852/screens/node_12806038488067365266` (390×884) |
| Fonts | Sofia Sans Condensed, Afacad Flux, Source Code Pro (SIL OFL 1.1) |
| Implemented in | `app/src/main/java/com/example/fitnessapp/ui/theme/` |

Positioning, in the design system's own words:

> KINETIC is an Android native fitness tracker built around high-impact,
> poster-scale typography and unapologetic athletic clarity. […] oversized
> condensed display type, crisp high-contrast bands, and tactile Material
> Expressive surfaces […] The tone is that of a direct, focused coach.

**Status:** the tokens are implemented as the app theme, and Login, Register, Home,
Calorie Goals and Profile all have Compose implementations built from their Stitch
screens. See [Home and Calorie Goals](#71-home-and-calorie-goals-screen-records),
[Profile](#7-profile-screen-record) and [Not done yet](#9-not-done-yet).

---

## 1. Colour

Stitch stores each colour token as `value` (the dark-mode colour), `foreground`
(the on-colour for dark mode) and `tones[0]` / `tones[1]` (light / dark). Compose
needs a colour per role per theme, so every token became two `Color` constants in
`ui/theme/Color.kt`:

```kotlin
// light                          dark
val KineticLightBackground = Color(0xFFFFF8F7)
val KineticDarkBackground  = Color(0xFF1E100E)
```

`(derived)` means Stitch defines no value for that side of the pair, so the
Material 3 equivalent was derived from the token's own tone ramp (not invented
from scratch). See [§5](#5-where-the-tokens-do-not-cover-material).

### Surface and neutral roles

| Stitch token | Light | Dark | Compose role |
|---|---|---|---|
| `background` | `#FFF8F7` | `#1E100E` | `background` |
| onBackground | `#271816` (derived) | `#F9DCD8` | `onBackground` |
| `surface` | `#FFE9E6` | `#2C1C1A` | `surface` |
| `surface` on-colour | `#5B403D` | `#E4BEB9` | `onSurface` |
| `surface-variant` | `#FFDAD6` | `#5B403D` | `surfaceVariant` |
| `surface-variant` on-colour | `#5B403D` (derived) | `#E4BEB9` | `onSurfaceVariant` |
| `surface-container-lowest` | `#FFFFFF` | `#180A09` | `surfaceContainerLowest` |
| `surface-container-low` | `#FFF0EE` | `#271816` | `surfaceContainerLow` |
| `surface-container` | `#FFE9E6` | `#2C1C1A` | `surfaceContainer` |
| `surface-container-high` | `#FFE2DE` | `#372624` | `surfaceContainerHigh` |
| `surface-container-highest` | `#F9DCD8` | `#43302E` | `surfaceContainerHighest` |
| `surface-bright` | `#FFF8F7` | `#473532` | `surfaceBright` |
| `surface-dim` | `#F1D3D0` | `#1E100E` | `surfaceDim` |
| `outline` | `#8F6F6C` | `#AB8985` | `outline` |
| `outline-variant` | `#E4BEB9` | `#5B403D` | `outlineVariant` |
| `inverse-surface` | `#3E2C2A` | `#F9DCD8` | `inverseSurface` |
| inverse-surface on-colour | `#F9DCD8` (derived) | `#3E2C2A` | `inverseOnSurface` |
| `scrim` | `#000000` | `#000000` | `scrim` |

### Brand and state roles

| Stitch token | Light | Dark | Compose role |
|---|---|---|---|
| `primary` | `#93000B` | `#FFB4AB` | `primary` |
| primary on-colour | `#FFFFFF` (derived) | `#690005` | `onPrimary` |
| `primary-container` | `#FFDAD6` (derived) | `#B91C1C` | `primaryContainer` |
| primary-container on-colour | `#690005` (derived) | `#FFCDC7` | `onPrimaryContainer` |
| `inverse-primary` | `#FFB4AB` | `#B91C1C` | `inversePrimary` |
| `secondary` | `#9F3F37` | `#FFB4AB` | `secondary` |
| secondary on-colour | `#FFFFFF` (derived) | `#61110F` | `onSecondary` |
| `secondary-container` | `#FF897D` | `#802822` | `secondaryContainer` |
| secondary-container on-colour | `#61110F` (derived) | `#FF9A8E` | `onSecondaryContainer` |
| `tertiary` | `#93000B` | `#FFB4AB` | `tertiary` |
| tertiary on-colour | `#FFFFFF` (derived) | `#690005` | `onTertiary` |
| `tertiary-container` | `#FFDAD6` (derived) | `#BF0715` | `tertiaryContainer` |
| tertiary-container on-colour | `#690005` (derived) | `#FFCDC7` | `onTertiaryContainer` |
| `error` | `#BA1A1A` | `#FFB4AB` | `error` |
| error on-colour | `#FFFFFF` (derived) | `#690005` | `onError` |
| `error-container` | `#FFDAD6` | `#93000A` | `errorContainer` |
| error-container on-colour | `#93000A` (derived) | `#FFDAD6` | `onErrorContainer` |

### Accent

`accent` = `#DC2626` is a single non-adaptive token (no tones). It is exposed as
`KineticAccent` and used deliberately *outside* the Material roles — streak
badges, PR markers, the "live" dot. Callers should not paint large surfaces with
it, because it has no guaranteed on-colour.

### Home header controls

The Stitch **Home** screen paints the account pill and the header action with its
page-level `light-primary-container` (`#B91C1C`), white content, and a
`light-on-primary-container` (`#FFCDC7`) border at 50% opacity. That is *not* the
design-system `primaryContainer` role (light `#FFDAD6`), so the values live in
their own tokens and are identical in both themes:

| Token | Value | Compose |
|---|---|---|
| Header control container | `#B91C1C` | `KineticHeaderControl` |
| Header control content | `#FFFFFF` | `KineticHeaderControlContent` |
| Header control border | `#FFCDC7` @ 50% | `KineticHeaderControlBorder` |

The KINETIC bolt mark is `res/drawable/ic_kinetic_bolt.xml`, converted from
`docs/brand/kinetic-bolt.svg` (Android resources cannot hold `.svg`). It is a
2-path vector: a white plate and the `#93000B` bolt, drawn on the Home brand row.

### Launcher icon

The app is labelled **KINETIC** and ships the bolt as its icon. Source of truth is
the polygon in `docs/brand/kinetic-bolt.svg`.

| Resource | Content |
|---|---|
| `drawable/ic_launcher_background.xml` | solid `#93000B` plate (108×108) |
| `drawable/ic_launcher_foreground.xml` | white bolt, scaled 0.375 and offset 16.5 so the mark sits inside the 66dp adaptive-icon safe zone |
| `mipmap-anydpi-v26/ic_launcher*.xml` | adaptive icon, same foreground reused as `monochrome` for themed icons |
| `mipmap-*/ic_launcher.png`, `ic_launcher_round.png` | legacy icons for API 24–25: `#93000B` field with the bolt at 60% height (55% on the circular variant), 4× supersampled |

### Deliberate choices

- **Dynamic colour is off by default** (`FitnessAppTheme(dynamicColour = false)`).
  On Android 12+ wallpaper colours would replace the KINETIC palette, which is
  product identity, not a user preference. The parameter is kept so previews can
  exercise the dynamic path.
- **`surface` and `background` differ in light mode** (`#FFE9E6` vs `#FFF8F7`).
  The manifest is internally inconsistent here: `tokens.surface.light` gives
  `background #FFF8F7`, `surface #FFE9E6`, while `tokens.colors[surface].tones[0]`
  is `#FFF8F7`. The standalone `tokens.surface` group is the more specific
  statement of intent (a tinted card surface on a near-white page), so it wins.
  Result: cards and app bars read as `#FFE9E6` on a `#FFF8F7` page.
- **`scrim` and `shadow` are `#000000`** in both themes; `surfaceTint` is set to
  each theme's `primary`, matching Material 3 behaviour.

---

## 2. Typography

Three Google Fonts variable fonts, bundled as resources (not fetched at runtime)
in `app/src/main/res/font/`:

| Family | File | Axes | Used for |
|---|---|---|---|
| Sofia Sans Condensed | `sofia_sans_condensed.ttf` | `wght` | Display, headline |
| Afacad Flux | `afacad_flux.ttf` | `slnt`, `wght` | Title, body, label |
| Source Code Pro | `source_code_pro.ttf` | `wght` | Mono numerals (metrics, timers, streaks) |

Licences are in `docs/fonts/` (`OFL-SofiaSansCondensed.txt`,
`OFL-AfacadFlux.txt`, `OFL-SourceCodePro.txt`). Resource names must stay
lowercase with underscores.

`Type.kt` builds each family with one `Font` entry per weight needed:

```kotlin
@OptIn(ExperimentalTextApi::class)
private fun kineticFont(resource: Int, weight: Int) = Font(
    resId = resource,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)
```

`FontVariation.Settings` is still an experimental text API, hence the opt-in —
the opt-in is scoped to this one helper, not the file. Variation settings take
effect on API 26+; on API 24–25 the font renders its default instance with
synthetic weight, which is acceptable for the assignment demo device.

### Type scale

Twelve tokens, mapped onto Material 3 slots:

| Token | Size / line | Weight | Tracking | Family | Material slot |
|---|---|---|---|---|---|
| Display LG | 52 / 54 | 800 | −1.0 | Sofia Sans Condensed | `displayLarge` |
| Display MD | 40 / 42 | 800 | −0.5 | Sofia Sans Condensed | `displayMedium` |
| Headline LG | 32 / 34 | 700 | −0.25 | Sofia Sans Condensed | `headlineLarge` |
| Headline MD | 24 / 28 | 700 | 0 | Sofia Sans Condensed | `headlineMedium` |
| Title LG | 20 / 26 | 600 | 0 | Afacad Flux | `titleLarge` |
| Title MD | 16 / 22 | 600 | +0.15 | Afacad Flux | `titleMedium` |
| Body LG | 16 / 24 | 400 | 0 | Afacad Flux | `bodyLarge` |
| Body MD | 14 / 20 | 400 | +0.15 | Afacad Flux | `bodyMedium` |
| Label LG | 14 / 20 | 600 | +0.25 | Afacad Flux | `labelLarge` |
| Label MD | 12 / 16 | 600 | +0.4 | Afacad Flux | `labelMedium` |
| Label SM | 11 / 14 | 500 | +0.5 | Afacad Flux | `labelSmall` |
| Mono MD | 13 / 18 | 500 | 0 | Source Code Pro | `KineticTypography.monoMedium` |

Sizes in `sp`, tracking in `sp`.

Three Material slots have no KINETIC token and were derived so no caller falls
back to Roboto:

| Slot | Derived value | Reason |
|---|---|---|
| `displaySmall` | 32 / 34, 700, −0.25 | Same as Headline LG — Material needs a third display step |
| `headlineSmall` | 20 / 26, 700, 0 | Sits between Headline MD and Title LG |
| `titleSmall` | 14 / 20, 600, +0.25 | Same as Label LG |
| `bodySmall` | 12 / 16, 400, +0.4 | Body MD at label scale |

`monoMedium` is not part of `Typography`; apply it explicitly:

```kotlin
Text(text = "5.42 km", style = KineticTypography.monoMedium)
```

---

## 3. Shape

`tokens.radius` mapped into `KineticShapes` (`ui/theme/Theme.kt`):

| Token | Value | Shape slot |
|---|---|---|
| `sm` | 8dp | `extraSmall` |
| `DEFAULT` | 12dp | `small` |
| `md` | 16dp | `medium` |
| `lg` | 20dp | `large` |
| `xl` | 24dp | `extraLarge` |
| `full` | 9999dp | no slot — use `CircleShape` |

```kotlin
private val KineticShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)
```

---

## 4. Spacing

`tokens.spacing` is a 4dp rhythm, exposed as `KineticSpacing`
(`ui/theme/Spacing.kt`) so screens do not scatter magic numbers:

| Token | Value | `KineticSpacing` |
|---|---|---|
| `gutter-xs` | 4dp | `xs` |
| `gutter-sm` | 8dp | `sm` |
| `gutter-md` | 16dp | `md` |
| `gutter-lg`, `page-margin` | 24dp | `lg` |
| `gutter-xl` | 32dp | `xl` |
| `section` | 40dp | `section` |

`page-margin` and `gutter-lg` are both 24dp, so one constant serves both.

---

## 5. Where the tokens do not cover Material

Material 3 requires ~30 colour roles; KINETIC names 25. Three kinds of gap were
closed, and each is marked `// derived` in `Color.kt`:

1. **On-colours with no light tone.** Tokens like `primary`, `secondary`,
   `tertiary` and `error` give only a dark `foreground`. Their light on-colour is
   `#FFFFFF` where the light tone is dark enough for white text
   (`#93000B`, `#9F3F37`, `#BA1A1A`).
2. **Containers with no tones.** `primary-container` and `tertiary-container`
   supply a dark value (`#B91C1C`, `#BF0715`) and a dark on-colour only. The
   light container reuses `#FFDAD6` — the same tint Stitch uses for
   `error-container` and `surface-variant`, which keeps the light palette
   coherent — with `#690005` as its on-colour, matching `onPrimaryContainer`.
3. **Missing neutral pairs.** `onBackground` (light) comes from
   `tokens.surface.light.foreground` = `#271816`; `onSurfaceVariant` (light)
   reuses `onSurface` `#5B403D`, since Stitch gives that role only a dark
   `foreground` (`#E4BEB9`); `inverseOnSurface` is the inverse of
   `inverseSurface`.

Contrast: body text pairs (`#271816` / `#5B403D` on `#FFF8F7` / `#FFE9E6`, and
`#F9DCD8` / `#E4BEB9` on `#1E100E` / `#2C1C1A`) exceed 4.5:1. Primary-on-surface
pairs were not independently audited for every combination — check with a
contrast tool before shipping a new pairing, especially `KineticAccent` on
`primaryContainer`.

---

## 6. Window theme

`res/values/themes.xml` and `res/values-night/themes.xml` only style the window
Compose draws into, so the first frame is not a white flash in dark mode:

```xml
<item name="android:windowBackground">@color/kinetic_window_background</item>
```

That colour is `#FFF8F7` in `values/colors.xml` and `#1E100E` in
`values-night/colors.xml` — the two `background` tokens. All other styling comes
from `FitnessAppTheme`; there are no XML layouts.

---

## 7. Profile screen record

The **Profile** screen (`node_12806038488067365266`) is the read-only view opened
by the account pill in the Home header. Its layout, in top-to-bottom order:

| Element | Stitch | Compose |
|---|---|---|
| Crimson header band | `bg-light-primary`, `rounded-b-xl`, page margin | `colorScheme.primary`, 24dp bottom corners, `KineticSpacing.lg` padding |
| Back button | 44dp circle, `bg-light-primary-container`, `light-on-primary-container/50` border | `Surface` 44dp + `KineticHeaderControl` / `KineticHeaderControlContent` / `KineticHeaderControlBorder` |
| Edit pill | same control colours, `edit` icon + label | same tokens, `Icons.Filled.Edit` + `profile_edit` |
| Avatar | 80dp circle, 2dp white ring | 80dp `CircleShape`, 2dp `onPrimary` border, Coil `AsyncImage` or initials |
| Name | poster-scale uppercase, `light-on-primary` | `displaySmall`, `FontWeight.ExtraBold`, `.uppercase()` |
| Email | muted body small under the name | `bodyMedium` at 85% `onPrimary` |
| Metric cards | two bordered cards, `rounded-xl`, `border-2 light-on-surface` | 24dp `RoundedCornerShape`, `surfaceContainerLowest`, 2dp `onSurface` border, `labelMedium` + `displaySmall` values, mono conversion lines underneath |
| Personal details card | bordered card, icon rows split by `divide-light-outline-variant` | same card treatment, `HorizontalDivider(outlineVariant)` between rows |
| Log out action | full-width `rounded-full`, `border-2 light-error`, `light-error` label, `logout` icon, uppercase headline | `Surface` pill, `surfaceContainerLowest` + 2dp `error` border, `Icons.AutoMirrored.Filled.Logout`, `headlineMedium`, spinner while signing out |

Deliberate departures from the Stitch HTML, because the API has no such data:

- Stitch shows **Username** and **Date joined**. `/api/profile` returns only
  `date_of_birth`, `age`, `height`, `height_unit` and `weight`, and the user
  payload has no `created_at`, so those two rows are not rendered.
- The **Log Out** pill is implemented as designed: it calls
  `POST /api/auth/logout` (revoking the bearer token) and clears the stored
  session, then the route replaces the whole back stack with Login. The revoke is
  best-effort with a 5-second cap, so an offline device still signs out; the
  button shows a spinner and ignores repeat taps while it runs.
- Email appears once in the header identity block and once in the details card, so
  every row in the card has a real value. Age and a formatted date of birth fill
  the other rows; absent values show the `profile_value_missing` placeholder.
- An incomplete or missing profile replaces the cards with a single empty-state
  card that links to the setup form; the same form backs the **Edit** pill.
- The metric cards show every supported unit, which the Stitch screen does not:
  height in the stored unit plus the other two of centimetres, inches and
  feet-inches, and weight in kilograms plus pounds. The conversion lives in
  `domain/model/UnitConversion.kt` and is **display-only**, because the API
  stores `height_unit` as `cm`/`in` and weight in kilograms; the setup form still
  submits those units.

The screen reads `ProfileUiState.user`, which the repository keeps in sync with
`GET /api/profile`, so there is no second profile copy. It reloads on every visit
(`LaunchedEffect`), which is how the page refreshes after the edit form saves.

---

## 7.1 Home and Calorie Goals screen records

### Home (`node_2965616225388890324`)

The Home screen was redesigned by Stitch to put the calorie target at the centre of
the page. Its layout, in top-to-bottom order:

| Element | Stitch | Compose |
|---|---|---|
| Crimson header band | `bg-light-primary`, `rounded-b-xl`, page margin | `colorScheme.primary`, 24dp bottom corners, `KineticSpacing.lg` padding |
| Account pill + bell | `bg-light-primary-container`, pill radius, 44dp bell circle | `KineticAccountPill` / `KineticNotificationButton` in `ui/components/KineticChrome.kt` |
| Brand row | 28dp white bolt circle + `KINETIC` wordmark | `KineticBrandRow` with `painterResource(R.drawable.ic_kinetic_bolt)` |
| Welcome block | `WELCOME,` + first name, poster scale, muted subtitle | `displaySmall` + `bodyMedium`, first name from the signed-in user |
| Calorie ring | 112dp ring, 8dp stroke, white progress, `TODAY • 82%` pill | `Canvas` arc in `CalorieRing`; burned count + `/ target kcal` inside |
| Section heading | `CALORIE GOALS` + `2,450 KCAL BURNED` mono | `headlineMedium` + `KineticTypography.monoMedium` |
| Goal cards | bordered `rounded-xl` card per tier, percent pill, progress bar, `left` value | 24dp card, 2dp `onSurface` border, `LinearProgress`-style bar, `home_goal_left` / `home_goal_met` |
| Empty state | no card in the Stitch mock | bordered card with `home_goals_empty_*` copy and a **Set a goal** action |

The ring and cards read `GET /api/analytics/daily?start_date=<today>&end_date=<today>`.
`total_calories_burned` is the burned value; `days[0].goals[]` supplies every
resolved tier (`source_type`, `target_calories`, `achieved`). The lowest target is
the primary goal the ring measures against, and the cards are sorted by target.
The summary reloads on every `LifecycleResumeEffect`, so a goal created on the
Calorie Goals page is visible as soon as the user returns.

One contract detail matters for decoding: `goals[].id` is the stored evaluation
row, and the server sends **`null`** for a date it has not summarised yet (it
resolves those goals on the fly). The DTO and `ResolvedGoal` therefore treat the
id as nullable; making it non-null made decoding throw and Home showed a generic
error on any day without activity. `DailyAnalyticsDecodingTest` pins both shapes.

### Calorie Goals (`node_6797417628644698620`)

| Element | Stitch | Compose |
|---|---|---|
| Crimson header band | account pill, bell, brand, `CALORIE GOALS.`, subtitle | same header composition as Home (`GoalsHeader`) |
| Create action | full-width pill, `add` icon, `Create Calorie Goal` | full-width `Button`, 56dp, `CircleShape`, 2dp `onSurface` border, `Icons.Filled.Add` |
| Section heading | `Active Goals` + `3 SET` mono | `goals_active_title` + `goals_count` |
| Goal card | badge + scope line, target in display type, effective date, 40dp edit circle | 24dp card, `GoalTypeBadge`, `GoalFormatting.date`, `Icons.Filled.Edit` circle |
| Editor | not in the Stitch mock | `ModalBottomSheet`: type chips, weekday chips, date pickers, target field, save, delete |

Deviations from the Stitch mock, and why:

- Stitch titles the list **Active Goals** and only shows rules in force. The app
  shows **Your goals** and every rule returned by `GET /api/goals`, because a rule
  scheduled with a future `effective_from` would otherwise disappear and could not
  be edited or deleted. Each card prints its own effective window.
- The editor is a `ModalBottomSheet` inside this screen rather than a separate
  route, so the page keeps its list and the sheet can be dismissed without losing
  context.
- The API has no `PUT /api/goals/{id}`. **Edit** therefore saves a replacement and
  then deletes the old rule (`CalorieGoalsViewModel.save`); **Delete** inside the
  sheet asks for confirmation first. Daily snapshots already recorded are kept by
  the backend.
- Stitch's third bottom-bar destination is **Settings**. The app has no settings
  screen, so the bar exposes **Profile** instead (see `KineticBottomBar`).

The page reads `GET /api/goals` and writes `POST /api/goals` and
`DELETE /api/goals/{id}`. Validation mirrors the Laravel rules
(`calorie_target` 1–50,000, `specific_date` required for a date goal,
`day_of_week` required for a weekday goal) so obvious mistakes are caught before a
round trip; server `422` responses still surface as field errors.

### 7.2 Auth header artwork (Login and Register)

Both Stitch auth screens place a poster square beside the headline, inside the
crimson header. That slot was missing from `KineticAuthHeader`; it now takes an
optional `artwork` drawable.

| Element | Stitch | Compose |
|---|---|---|
| Header headline block | `grid-cols-[1fr_104px]`, headline + subtitle in column 1 | `Row` with `Modifier.weight(1f)` column, `KineticSpacing.md` gap |
| Poster square | `w-[104px] h-[104px]`, `rounded-lg`, `border-2 light-on-primary-container`, `object-cover`, `bg-light-primary-container` | 104dp, `MaterialTheme.shapes.large` (20dp), 2dp `onPrimaryContainer` border, `ContentScale.Crop`, `primaryContainer` behind |
| Tilt | Login `-rotate-3`, Register `rotate-3` | `artworkRotationDegrees` = `-3f` / `3f` |
| Login image | `<img>` placeholder | `R.drawable.sneaker` |
| Register image | `<img>` placeholder | `R.drawable.running` |

The illustrations are 512×512 prints with a white matte around the crimson panel,
so the image is zoomed 1.5× inside the clipped square: that crops the matte and
leaves the artwork edge to edge. They live in `res/drawable-nodpi/` because a
512px file in `res/drawable/` is treated as mdpi and would be decoded at 1536px
on a 3× device for a 104dp thumbnail.

Verified on the `emulator-5554` device in light and dark theme: the poster keeps
its crimson panel against both the light-pink dark header and the crimson light
header, and the border stays visible in both.

---

## 8. Re-fetching the design

The Stitch MCP server is registered in `opencode.jsonc` as the `stitch` server.
If the design changes, pull it again rather than guessing:

| Goal | MCP tool |
|---|---|
| Project summary, screen instances | `get_project` with `name = "projects/1908550669535110852"` |
| Screen list | `list_screens` with `projectId = "1908550669535110852"` |
| One screen's metadata | `get_screen` with the screen resource name |
| Design tokens | `list_design_systems` — parse `manifestJson` |
| Screen HTML | `download_file` with the screen's `htmlCode.name` |
| Screen screenshot | `download_file` with the screen's `screenshot.name` |

`list_design_systems` returns the tokens as a JSON string: ready-to-use values
live in `tokens.colors`, `tokens.surface`, `tokens.type`, `tokens.radius` and
`tokens.spacing`, and `tokens.colors[*].tones[0]` / `[1]` are the light / dark
hex values. Token group members have no stable array order — look them up by
`id`, not by index.

---

## 9. Not done yet

- **No tablet screenshots** were taken. Login and Register were checked on an
  emulator in light and dark theme; Home, Calorie Goals and Profile were verified
  by compile, the JVM tests and `lintDebug` only.
- **Workout logging, history, statistics, reminders and the
  `RecyclerView` / `FloatingActionButton` / geolocation work** do not exist yet;
  requirements R2–R4, R6, R7 and R10–R16 remain open. R5 is partial: goal rules
  and Home progress exist, but there are no achievement notifications or
  historical goal analytics.
- **Goal editing is a replace**, not an update, because the API has no update
  endpoint; a failed delete after a successful create leaves both rules visible
  until the user removes the stale one.
- **No offline cache for goals** yet: the Calorie Goals page reads the API on
  every visit and reports a network failure with a retry action.
- **Imagery** from the designs (illustrations, photography) was not exported. The
  bolt mark is the only drawn asset, and it is a hand-converted vector.
- `KineticAccent` has no dedicated on-colour, as noted in §1.
