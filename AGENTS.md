# AGENTS.md

Binding instructions for every AI agent (and human) working in this repository.
Read this file completely before changing code. If a rule here conflicts with a
casual request, say so and ask before breaking the rule.

---

## 1. Mission

Build the **Fitness Tracking Android app** required by the NCC Education
Level 5 Diploma in Computing assignment **Mobile App Development (Paper 2182-1,
Quartz ID 1158)**.

- Platform: **native Android, Kotlin, Jetpack Compose, Material 3**
- Backend: separate **Laravel 13 + MySQL** API (`D:\Projects\fitness-app-laravel`),
  JSON over HTTP with Sanctum bearer tokens
- Deliverables: working app + source code + a **2,500-word** written report
  (Tasks 1–5, max 2,750 words with the 10% leeway)
- The app must be demonstrably *yours*: every feature has to be explainable in the
  report, and the report must match what the code actually does.

Primary reference: `docs/L5DC_Mobile_App_Development_Assignment_2158_1_QP_55783.pdf`.
Never edit, move, or delete that PDF.

---

## 2. Non-negotiables

1. **Kotlin only.** No Java source files. No Flutter, React Native, or KMP.
2. **Compose is the UI toolkit.** No new XML layouts. XML is allowed only for
   `themes.xml`, `strings.xml`, `colors.xml`, backup rules, and the manifest.
3. **Do not break the build.** A change is not done until it compiles.
4. **The Laravel API + MySQL database is the source of truth.** Room is an offline
   cache, never a replacement for the required backend.
5. **Never commit secrets** (DB passwords, API keys, keystores, `local.properties`).
6. **Do not rewrite build configuration casually.** Any change to
   `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, or the
   Gradle wrapper needs a stated reason in the reply and must keep the project
   building on the pinned versions in §4.
7. **Do not touch generated or vendored output:** `build/`, `app/build/`,
   `.gradle/`, `.kotlin/`, `.idea/`, `local.properties`.
8. **Never invent assignment requirements or citations.** If the brief is
   ambiguous, quote it and ask.
9. **No dead code, no commented-out blocks, no placeholder TODO features** left
   in a "finished" feature. Small TODOs are allowed only with an issue-style note
   and the user's agreement.
10. **Report the truth.** If something is mocked, stubbed, or not persisted to
    MySQL, say so explicitly in the summary and in the report.

---

## 3. Assignment requirements (traceability)

Every implementation task must map to a requirement below. Update the **Status**
column when a requirement becomes real (not when it is scaffolded).

| # | Requirement (from the brief) | Status |
|---|------------------------------|--------|
| R1 | User registration and login inside the app | Partial — backend auth and profile endpoints live; Compose login/register/Google screens call them; token stored in DataStore (plain, Keystore encryption pending §9); splash verifies the stored token via `/api/auth/user`, fetches `/api/profile`, clears the token on 401, and sends users with no complete profile to a date-of-birth/height/weight setup form; the Home account pill opens a Stitch-designed read-only profile page that fetches `/api/profile`, links to the same form for edits, and can log out (revokes the token and clears the session); still missing in-app email verification/resend, password reset, and fully verified Google Console/device setup |
| R2 | Log workouts for **running, cycling, weightlifting** | Not started |
| R3 | Extend with additional activity types (higher grades) | Not started |
| R4 | Detailed statistics/analytics per activity and over time | Not started |
| R5 | Set fitness goals and monitor progress | Partial — calorie goal rules (daily, weekday, specific date) via `/api/goals`, a redesigned Home with today's burned calories, a progress ring and per-tier goal cards, and a Calorie Goals page that creates, replaces and deletes rules; still missing achievement notifications and historical goal analytics |
| R6 | Offline logging, then sync when connectivity returns | Partial — Room stores every GET response (replayed when the network is unreachable, so an offline launch restores the saved user/profile instead of re-authenticating), an ordered Room queue holds activity create/delete requests made offline, and WorkManager drains it on reconnect and invalidates the cache; password reset/change, profile update and goal create/update are refused offline with an offline message; queued activities are not yet shown optimistically in History/analytics |
| R7 | Notifications: reminders to log activity, progress/achievements | Partial — FCM wired on the app side (`POST_NOTIFICATIONS` prompt, `kinetic_default` channel, `FitnessMessagingService`), push token registered with `/api/devices/push-token` at startup/login/rotation and unregistered on logout, plus an in-app toaster (slide-in from the top right, stacked, auto fade-out, manual close) and a Notifications screen (bell on Home with unread badge; only unread rows are fetched, merged with the local cache and removed locally once the server marks them read). Scheduled reminders are still missing |
| R8 | Touch-first, visually appealing, seamless navigation | Partial — KINETIC theme (colour, type, shape, spacing) applied; auth screens, Home, Calorie Goals, Profile and Navigation Compose wired, including a three-tab bottom bar; broader touch polish and the rest of the app shell still pending |
| R9 | **MySQL** database via a **PHP** web service (all user data) | Partial — Laravel 13 API + MySQL live for auth, profile, calorie goals and daily analytics; workout/stats endpoints missing |
| R10 | Use **RecyclerView**, **FloatingActionButton**, **Geolocation** | Not started |
| R11 | OOP: **three (3)** documented uses of inheritance | Not started |
| R12 | Report Task 1: scope/position of mobile apps, multi-platform | Not started |
| R13 | Report Task 2: native vs cross-platform, tools, trends | Not started |
| R14 | Report Task 3: SDLC, specification, wireframes, interaction flows | Not started |
| R15 | Report Task 4: Android Studio, UI elements, database | Not started |
| R16 | Report Task 5: OOP in Kotlin/Android + three inheritance examples | Not started |

### Hard rules derived from the brief

- **R10 is literal.** The brief names `RecyclerView`. The app must contain at
  least one real `androidx.recyclerview.widget.RecyclerView` list (e.g. workout
  history) hosted in Compose via `AndroidView`, or a screen built with
  RecyclerView. Do **not** argue that `LazyColumn` satisfies it.
- **R10 geolocation** must use runtime permission handling and
  `FusedLocationProviderClient` (or `LocationManager` only if justified). Capture
  start/end coordinates for running/cycling sessions.
- **R11** must be visible in code: e.g. `abstract class ActivitySession`,
  `sealed interface` hierarchies, a `BaseRepository`/`BaseViewModel`, a
  `BaseAdapter` for RecyclerView. Keep a short list in `docs/inheritance.md`
  naming the three examples with file/line references, because the report needs
  it verbatim.
- **R6 offline-first** means: write to Room first, enqueue a sync job, update the
  UI from Room, and reconcile with the server. Never block the UI on the network.
- **R7 notifications** must use `NotificationChannel` (API 26+) and
  `POST_NOTIFICATIONS` runtime permission on API 33+. Prefer `WorkManager` for
  scheduled reminders.

---

## 4. Current project state (verified)

| Item | Value |
|------|-------|
| Root | `D:\mad\FitnessApp` |
| Package / namespace / applicationId | `com.example.fitnessapp` |
| App label | `KINETIC` (`app/src/main/res/values/strings.xml`) |
| Language | Kotlin `2.2.10` |
| UI | Jetpack Compose, Compose BOM `2026.02.01`, Material 3 |
| Design system | **KINETIC** via Stitch project `1908550669535110852`; tokens live in `ui/theme/` and are documented in `docs/design.md` |
| Fonts | Sofia Sans Condensed, Afacad Flux, Source Code Pro — variable TTFs in `res/font/`, OFL licences in `docs/fonts/` |
| AGP | `9.2.1` |
| Gradle wrapper | `9.4.1` |
| Gradle daemon JVM | Java `21` (auto-provisioned; see `gradle/gradle-daemon-jvm.properties`) |
| `compileSdk` / `targetSdk` | `37` (minor 1) / `37` |
| `minSdk` | `24` |
| Java source/target | `11` |
| Android SDK | `sdk.dir=D:\sdk` (in `local.properties`, git-ignored) |
| Tests present | JVM unit tests for auth/profile validation, login/register/profile use cases, unit conversions, profile formatting, `ProfileViewModel` logout, goal date helpers, create-goal validation, the Home summary ViewModel and the Calorie Goals ViewModel (create, replace, delete, failures); instrumented tests are template-only |
| Backend | Laravel 13.45 at `D:\Projects\fitness-app-laravel`, MySQL `laravel_fitness_db` |
| Backend endpoints | auth: `register`, `login`, `google`, `user`, `logout`, `email/verify/{token}`, `email/resend`; profile: `GET /api/profile`, `PUT/PATCH /api/profile`; goals: `GET/POST /api/goals`, `DELETE /api/goals/{id}`; analytics: `GET /api/analytics/daily` |
| Agent tooling | `opencode.jsonc` registers the backend's MCP server (`routes`, `db_schema`, `migrations`, `log_tail`, `http_request`, `run_tests`) |
| Git | repository on `main`, remote `origin` = `https://github.com/HtutAungWai110/Kinetic-Fitness-Tracker-Kotlin-Android-App.git` |

**What exists today:** KINETIC theme (`ui/theme/`, `docs/design.md`), a small manual
DI container (`FitnessApplication` + `di/AppContainer`), Retrofit/DataStore auth
data layer, Compose Login/Register/Google auth screens, and a splash bootstrap that
verifies the stored Sanctum token via `/api/auth/user` on launch (401 clears token;
network error offers retry). After the user check, the app fetches `/api/profile`
and routes users whose date of birth, height, or weight is missing to a KINETIC
profile setup form that saves through `PUT /api/profile`; successful login/Google
sign-in uses the same check. Successful login/restore lands on Home; registration
shows the backend "verify your email" message. The Home account pill opens a
read-only Profile page (`ui/profile/ProfileScreen.kt`, Stitch `Profile` screen
`node_12806038488067365266`) that shows the name, email, date of birth, age,
height and weight from `/api/profile` — height in cm, inches and feet-inches,
weight in kg and pounds — with an empty state and an **Edit** pill
that reuses the setup form. The same page ends the session: **Log out** calls
`POST /api/auth/logout` (best effort, 5-second cap), clears the stored token and
current user, and replaces the back stack with Login. Home was redesigned from
Stitch `node_2965616225388890324`: it shows the account pill, a calorie ring for
today's burn against the lowest resolved goal, and a card per resolved tier,
reading `GET /api/analytics/daily` and reloading on resume. The three-tab bottom
bar opens the new Calorie Goals page (`ui/goals/`, Stitch
`node_6797417628644698620`), which lists every rule from `GET /api/goals` and
creates or replaces rules through a bottom sheet (`POST /api/goals`); **Edit** is a
create-then-delete because the API has no update endpoint, and **Delete** asks for
confirmation. Also implemented since then: password change/forgot/reset screens, FCM notifications with the in-app toaster and Notifications page, and offline support (Room cache of GET responses plus an ordered activity queue replayed by WorkManager). Still missing: in-app email verification/resend,
Keystore-backed token storage, fully verified Google Console/device setup, goal
notifications and goal history. Treat R2–R4 and R10–R16 as unimplemented;
R1, R5, R6 and R7 are partial.

---

## 5. Required architecture

Introduce features in this structure and keep the dependency direction
`ui → domain ← data`:

```
app/src/main/java/com/example/fitnessapp/
├── FitnessApplication.kt          # Application class, DI entry point
├── MainActivity.kt                # single activity, hosts Compose nav graph
├── di/                            # Hilt modules / manual container
├── data/
│   ├── local/                     # Room entities, DAOs, database, converters
│   ├── remote/                    # Retrofit ApiService, DTOs, interceptors
│   ├── repository/                # repository implementations
│   └── preferences/               # DataStore: session token, onboarding flags
├── domain/
│   ├── model/                     # pure Kotlin models (no Android imports)
│   ├── repository/                # repository interfaces
│   └── usecase/                   # one action per class
└── ui/
    ├── theme/                     # Color.kt, Type.kt, Theme.kt, Spacing.kt (KINETIC)
    ├── navigation/                # routes + NavHost
    ├── components/                # shared composables
    └── screens/<feature>/         # <Feature>Screen.kt, <Feature>ViewModel.kt,
                                   # <Feature>UiState.kt
```

Rules:

- Composables **never** call Retrofit, Room, or `SharedPreferences` directly.
- ViewModels expose **one** `StateFlow<XxxUiState>` plus one-shot events via
  `Channel`/`SharedFlow`. Never expose mutable state.
- Repositories return domain models or a typed `Result`/sealed outcome; map
  DTO/entity errors at the data layer.
- Domain models have **no** Android or serialization imports.
- One `UiState` per screen as an immutable `data class`; use `sealed interface`
  when the screen has genuinely exclusive states (Loading/Empty/Error/Content).
- UI text comes from `strings.xml` (use `stringResource`), not hardcoded strings
  in composables.
- Add dependencies **through `gradle/libs.versions.toml`** using version
  catalog aliases; never hardcode versions in module build files.

**Approved stack** (add only when the feature needs it, one PR-sized step at a
time): Navigation Compose, Hilt, Room + KSP, Retrofit + OkHttp, kotlinx
serialization or Moshi, DataStore, WorkManager, Coil, `kotlinx-coroutines-test`,
MockK, Turbine.

---

## 6. Kotlin rules

- `kotlin.code.style=official` is set — follow it. 4-space indent, trailing
  commas, expression bodies where they read better.
- Prefer `val`; make data classes immutable. No setters.
- **No `!!`.** Handle nullability with `?:`, `requireNotNull`, or early return.
- **No `lateinit`** outside test/framework-free code; in composables it is banned.
- Use `sealed interface` for closed hierarchies (results, events, activity types).
- Use `enum class` only for a fixed set that needs ordinal/name; otherwise sealed.
- Public functions get KDoc when the intent is not obvious.
- No wildcard imports. No unused imports (remove them in the same change).
- No `println`; use `android.util.Log` with a stable tag, and never log tokens,
  passwords, emails, or coordinates.
- Avoid `GlobalScope`. Use `viewModelScope`, `lifecycleScope`, or an injected
  `CoroutineScope`.
- Suspend functions for one-shot work; `Flow` for streams. Inject dispatchers
  (`@IoDispatcher`) instead of hardcoding `Dispatchers.IO`.
- No `runBlocking` in app code (tests may use `runTest`).

---

## 7. Compose rules

- Composable functions are **stateless** by default: state in, events out.
  Hoist state to the screen/ViewModel.
- Use `rememberSaveable` for UI state that must survive process death (filters,
  selected tab, form drafts).
- Collect state with `collectAsStateWithLifecycle()`.
- Side effects belong in `LaunchedEffect` / `DisposableEffect` / `rememberCoroutineScope`,
  never in the composable body.
- Give list items stable `key`s and stable parameter types (no lambdas created in
  composable bodies unless unavoidable; no unstable collections in hot paths).
- Never read state in a way that causes backwards writes; use `derivedStateOf`
  only for derived values that actually change often.
- Every screen has a `@Preview` (light and, where useful, dark).
- Touch targets ≥ 48dp; icons need `contentDescription` (or `null` if decorative).
- Respect edge-to-edge: consume `innerPadding` from `Scaffold`; never draw under
  system bars without padding. Use `WindowInsets` for IME.
- Support dark theme and dynamic color (already wired in `Theme.kt`).
- Follow Material 3: `Scaffold`, `TopAppBar`, `NavigationBar`, `FloatingActionButton`,
  `Card`, `ListItem`. No custom one-off design systems.

Load the `mobile-android-design`, `android-jetpack-compose`, and
`compose-state-and-effects` skills before building screens.

---

## 8. Data and backend rules

### Backend (Laravel, separate repository)

The backend is **not** in this repository. It is a Laravel 13 API at
`D:\Projects\fitness-app-laravel` (MySQL `laravel_fitness_db`, Sanctum bearer tokens,
JSON only). Do not create a `server/` folder or hand-write PHP here.

- Endpoints live under `/api`. Read `D:\Projects\fitness-app-laravel\docs\api.md`
  before wiring a screen; it is the contract.
- If an endpoint the app needs does not exist, say so and ask — do not invent a
  response shape or mock it silently in the app.
- The agent can inspect the backend through the `laravel` MCP server configured in
  `opencode.jsonc` (`routes`, `db_schema`, `migrations`, `log_tail`, `http_request`,
  `run_tests`). Prefer those tools over guessing.
- Backend rules (PHP style, migrations, tests, docs) are in that repository's
  `AGENTS.md`; they do not apply to Kotlin code here.

### App ↔ API

- Base URL comes from `BuildConfig` / `local.properties`, never hardcoded in
  source. Emulator-to-host default is `http://10.0.2.2:8000/`; a physical device
  needs `adb reverse tcp:8000 tcp:8000` (or the host LAN IP).
- Cleartext HTTP is allowed **only** in the debug build via a debug network
  security config; release must be HTTPS.
- Auth is a Sanctum bearer token: `POST /api/auth/login` returns it, send it as
  `Authorization: Bearer <token>` on protected calls. No cookies.
- Room is the offline cache and the UI's source of truth. Sync via WorkManager
  with a pending-operations queue; define conflict resolution (default: server
  wins by `updated_at`, client edits queued and replayed).
- The API contract is documented in `docs/api.md` and kept in sync with the code.

Load the `mysql` and `php-pro` skills before schema or endpoint work.

---

## 9. Security and privacy rules

- No secrets in VCS or `BuildConfig` defaults. `local.properties` stays ignored.
- Session tokens: store in `DataStore` backed by Android Keystore-encrypted
  storage (or `EncryptedSharedPreferences`); never in plain prefs or logs.
- Request runtime permissions at the point of use, explain why, and handle
  "denied" and "denied permanently" (link to app settings).
- Location: foreground-only, `ACCESS_FINE_LOCATION`/`ACCESS_COARSE_LOCATION` at
  most; no background location. Stop updates when the session ends.
- Validate everything from the network before it reaches the database.
- Use only synthetic data in screenshots and the report. No real personal data.
- Do not add analytics, ads, or third-party trackers.

---

## 10. Testing rules

- Unit tests for ViewModels, use cases, mappers, and repository logic
  (`app/src/test`), using JUnit4 + `kotlinx-coroutines-test` + MockK/Turbine.
- UI tests for the critical flows: register → login → log workout → view history
  (`app/src/androidTest`, Compose testing APIs).
- A bug fix gets a regression test when the logic is testable.
- Tests must be deterministic: no real network, no real clock, no sleeps.
- Run `.\gradlew.bat test` before declaring work complete. Device tests need an
  emulator and are verified separately.
- Do not "fix" a failing test by deleting or weakening it unless the test itself
  is wrong — explain why in the reply.

Load `testing-setup` and `kotlin-testing` before writing tests.

---

## 11. Build and verification (Windows / PowerShell)

```powershell
.\gradlew.bat assembleDebug     # build the debug APK
.\gradlew.bat test              # JVM unit tests
.\gradlew.bat lintDebug         # Android lint (fix real issues, not all warnings)
.\gradlew.bat connectedDebugAndroidTest   # needs a running emulator/device
```

- APK output: `app/build/outputs/apk/debug/app-debug.apk`.
- Gradle 9.4.1, configuration cache enabled. The **launcher** JVM may be Java 8
  while the **daemon** runs Java 21; if a Gradle command fails on JVM version,
  use Android Studio's bundled JBR (set `JAVA_HOME` for that shell) instead of
  editing project files.
- First build after a dependency change may download artifacts; allow time.
- Never run `gradlew clean` as a reflex — it deletes the build cache and slows
  everything down. Only clean when a stale-output problem is proven.

---

## 12. Installed skills and when to load them

Skills live in `.agents/skills/` (project scope, tracked by `skills-lock.json`).
Load the matching skill **before** doing the work, not after.

| Skill | Load when |
|-------|-----------|
| `android-jetpack-compose` | Building or reviewing any Compose UI |
| `compose-state-and-effects` | State ownership, hoisting, `LaunchedEffect`, Flow collection |
| `jetpack-compose-performance` | Diagnosing jank, recomposition, list performance |
| `adaptive` | Phone/tablet/foldable layouts, window size classes, state restoration |
| `edge-to-edge` | Insets, status/nav bar overlap, IME handling |
| `mobile-android-design` | Material 3 visual design, layout and component choices |
| `android-clean-architecture` | Module/package structure, repositories, use cases |
| `kotlin-patterns` | Idiomatic Kotlin, sealed types, null safety, DSLs |
| `kotlin-coroutines-flows` | Coroutines, `StateFlow`, error handling, cancellation |
| `kotlin-testing` | Kotest/MockK/coroutine tests |
| `testing-setup` | Test dependencies, harnesses, screenshot/E2E setup |
| `agp-9-upgrade` | Only if the Gradle/AGP version needs migration |
| `php-pro` | PHP endpoints, API structure, validation (backend repo only) |
| `mysql` | Schema, indexes, queries, migrations (backend repo only) |
| `laravel-specialist` / `laravel-security` | Installed in the backend repo's `.agents/skills/`, not here |

Rules:
- Do **not** invent skills or claim to have used one you did not load.
- Keep `skills-lock.json` committed; restore with `npx skills install`.
- Review a skill's instructions before applying them; the repository rules here
  win when they conflict.
- Backend work belongs in `D:\Projects\fitness-app-laravel`; that repo's
  `AGENTS.md` and skills apply there. Use the `laravel` MCP server to inspect it
  instead of duplicating backend rules in this file.

---

## 13. Report and documentation rules

- The report lives in `docs/` as its own document (not in code comments).
- **Word limit: 2,500 recommended, 2,750 maximum.** Word count includes headings,
  figure/table titles, in-text citations, and quotes; excludes the cover page and
  reference list. Put the word count in the page header and on the cover sheet.
- Header on **every page**: student name and NCC Education student number.
- Harvard referencing for every source; no fabricated sources or DOIs.
- Tasks 1–5 must each be answered explicitly, with diagrams (architecture, ERD,
  wireframes, interaction flows) referenced in the text.
- Code excerpts in the report must be copied from the real files and kept short.
- Keep `docs/inheritance.md` here current (R11 evidence), and keep
  `D:\Projects\fitness-app-laravel\docs\api.md` plus its migrations current —
  those are the evidence for R9.
- `docs/design.md` is the written record of the KINETIC design system (Stitch
  project/screen IDs, token tables, light/dark mapping, derived colours). Update
  it in the same change as any theme edit; it is the source for the Task 4 UI
  section and the wireframe descriptions.
- Do not let an agent "write the report" without the user's own analysis; draft,
  then have the user review. Never submit unread AI text as the user's own work.

---

## 14. Definition of done

A task is complete only when all of these are true:

- [ ] It maps to a requirement in §3 and the status table is updated.
- [ ] It compiles: `.\gradlew.bat assembleDebug` succeeds.
- [ ] `.\gradlew.bat test` passes (or the reason it cannot run is explained).
- [ ] No `!!`, no hardcoded UI strings, no logging of sensitive data.
- [ ] New user-facing text is in `strings.xml`; new colours/typography come from
      the theme.
- [ ] The screen works in light and dark theme, at phone and tablet widths, and
      with edge-to-edge insets.
- [ ] Permissions, empty states, loading states, and error states are handled.
- [ ] Offline behaviour is defined for anything that reads/writes data.
- [ ] The summary states what was done, what was verified, and what is still
      mocked or missing.

---

## 15. Forbidden actions

- Editing `docs/L5DC_Mobile_App_Development_Assignment_2158_1_QP_55783.pdf`
- Committing `local.properties`, keystores, `.env`, DB dumps with real users
- Deleting or rewriting the user's uncommitted work without asking
- Adding a dependency and silently changing unrelated build settings
- Disabling lint/tests, using `@Suppress` to hide real problems, or `//noinspection`
  as a fix
- Mocking the MySQL/PHP requirement behind local-only storage and calling it done
- Hardcoding API URLs, credentials, or test users in production code
- Copying GPL/incompatible code into the project
- Running destructive shell commands (`rm -rf`, `git reset --hard`, `format`)
  without explicit confirmation

---

## 16. Change protocol

- When you add a new architectural pattern, dependency, or module, update §5 and
  §4 of this file in the same change.
- When a requirement becomes implemented, update its row in §3.
- When you discover that a rule here is wrong or blocks progress, stop and ask —
  then amend this file rather than quietly ignoring it.
