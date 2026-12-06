# KINETIC — Fitness Tracking Android App

Native Android fitness tracking app built with **Kotlin** and **Jetpack Compose**, backed by a separate **Laravel 13 + MySQL** REST API. The app is being developed for the NCC Education Level 5 Diploma in Computing assignment **Mobile App Development (Paper 2182-1)**.

The visual identity is **KINETIC**, a bold, high-contrast fitness design system created in Google Stitch: condensed uppercase display type, crimson surfaces, generous touch targets, and a mobile-first layout.

---

## Current functionality

### Authentication
- Email + password **registration** and **login** against the Laravel API.
- **Google Sign-In** using Android Credential Manager, with a legacy Google Sign-In intent fallback for devices/emulators where Credential Manager is unavailable.
- **Persistent sessions**: the Sanctum bearer token is stored in DataStore, and the app verifies it against `GET /api/auth/user` on every launch.
- **Poster header artwork**: Login and Register use the Stitch header slot — a 104dp tilted, bordered square — with `sneaker.jpg` on Login and `running.jpg` on Register.
- **Profile onboarding**: after the user check the app calls `GET /api/profile`; users with no date of birth, height, or weight are sent to a KINETIC profile form that saves through `PUT /api/profile`. The same check runs after email and Google sign-in.
- **Splash bootstrap**: valid session and complete profile → Home, missing profile → profile setup, missing/invalid token → Login, network failure → retry screen.
- **Log out** from the profile page: revokes the token with `POST /api/auth/logout` (best-effort, 5-second cap) and always clears the local session, then returns to Login with the back stack cleared.
- 401 responses clear the stored token automatically.
- Client-side validation with field-level errors and server error mapping.

### Home
- KINETIC **split-poster header** matching the redesigned Stitch Home screen.
- Account pill showing the real signed-in user's **avatar, name, and email** (Coil, with initials fallback). Tapping it opens the profile page.
- Personalized `WELCOME, <FIRST NAME>.` headline and a notification bell in the header.
- **Calorie ring** showing today's burned calories against the lowest resolved goal, with a `TODAY • %` badge.
- **Goal cards** for every resolved tier (specific date, weekday, daily), each with a progress bar, `burned / target` ratio and remaining calories.
- Data comes from `GET /api/analytics/daily?start_date=<today>&end_date=<today>` and reloads whenever the screen resumes.
- Three-tab bottom bar: **Home**, **Calorie goal**, **Profile**.

### Calorie Goals
- New page built from the Stitch `Calorie Goals` screen: crimson header, brand row, and a full-width **Create calorie goal** action.
- Lists every rule returned by `GET /api/goals` with its type badge, scope (`Every Thu`, `Every day`, or a date), target, and effective window.
- **Create** opens a bottom sheet with type chips, weekday chips, date pickers, a calorie target field, and validation that mirrors the Laravel request rules.
- **Edit** reopens the same sheet prefilled. Because the API has no update endpoint, saving a replacement creates the new rule and deletes the old one.
- **Delete** lives inside the sheet and asks for confirmation first.
- An empty state and a retry action cover the no-goals and network-failure cases.

### Profile
- Read-only page built from the Stitch `Profile` screen: crimson header band, back button, **Edit** pill, avatar/name/email identity block, and the body and personal-detail cards.
- Values come from `GET /api/profile` (date of birth, age, height with its unit, weight) plus the signed-in user's name and email; the page reloads on every visit.
- **Unit conversion on display**: height in centimetres, inches and feet-inches, and weight in kilograms and pounds, using exact international definitions (2.54 cm per inch, 0.45359237 kg per pound). The backend still stores one height unit and kilograms.
- A missing or incomplete profile shows an empty-state card that leads to the same setup form the **Edit** pill opens.
- A **Log out** pill in the Stitch destructive style ends the session, shows a spinner while it runs, and lands on Login.

### Not implemented yet
Workout logging, statistics, offline sync, reminders, and the required `RecyclerView` / `FloatingActionButton` / geolocation work are still to be built. Fitness goals are partially implemented (rules and Home progress); goal notifications and historical goal analytics are not. See [Requirement status](#requirement-status).

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin `2.2.10` |
| UI | Jetpack Compose, Material 3, Compose BOM `2026.02.01` |
| Architecture | MVVM + clean layering (`ui → domain ← data`), manual DI container |
| Navigation | Navigation Compose |
| Networking | Retrofit `3.0.0`, OkHttp `4.12.0`, kotlinx.serialization |
| Local storage | DataStore Preferences (bearer token) |
| Images | Coil |
| Auth | Laravel Sanctum bearer tokens, Android Credential Manager |
| Build | AGP `9.2.1`, Gradle `9.4.1`, Java 21 daemon, `minSdk 24`, `compileSdk/targetSdk 37` |
| Tests | JUnit4, kotlinx-coroutines-test, MockK, Turbine |

---

## Architecture

```
app/src/main/java/com/example/fitnessapp/
├── FitnessApplication.kt     # DI entry point (AppContainer)
├── MainActivity.kt           # single activity, hosts Compose navigation
├── di/                       # manual dependency container
├── data/
│   ├── local/                # DataStore session storage
│   ├── remote/               # Retrofit API, DTOs, mappers, error mapping
│   └── repository/           # repository implementations
├── domain/
│   ├── model/                # pure Kotlin models
│   ├── repository/           # repository contracts
│   ├── usecase/              # one action per class
│   └── validation/           # form validation
└── ui/
    ├── theme/                # KINETIC colour, type, shape, spacing
    ├── navigation/           # routes + NavHost
    ├── components/           # shared composables
    ├── auth/                 # login, register, Google, splash
    ├── home/                 # KINETIC home screen with calorie ring
    ├── goals/                # calorie goal list + create/edit sheet
    └── profile/              # profile setup form + read-only profile page
```

**Rules followed:** composables never touch Retrofit/DataStore directly; ViewModels expose one `StateFlow<UiState>` plus one-shot effects; domain models have no Android or serialization imports; user-facing text lives in `strings.xml`.

---

## Backend

The API is a separate repository:

- **Backend repo:** https://github.com/HtutAungWai110/Kinetic-Fitness-Tracker-Laravel-Backend
- **Local path (development):** `D:\Projects\fitness-app-laravel`
- **Database:** MySQL (`laravel_fitness_db`)
- **Auth:** Laravel Sanctum bearer tokens, JSON only

Endpoints used by the app:

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/register` | Create an account |
| `POST` | `/api/auth/login` | Email + password login |
| `POST` | `/api/auth/google` | Exchange Google ID token for a session |
| `GET` | `/api/auth/user` | Verify the stored token and return the current user |
| `GET` | `/api/profile` | Read date of birth, height, and weight |
| `PUT` | `/api/profile` | Create or update the profile |
| `GET` | `/api/goals` | List calorie goal rules |
| `POST` | `/api/goals` | Create a calorie goal rule |
| `DELETE` | `/api/goals/{id}` | Delete a calorie goal rule |
| `GET` | `/api/analytics/daily?start_date&end_date` | Daily burn total and resolved goals |

The backend also exposes email verification/resend endpoints that the app does not call yet.

---

## Getting started

### Prerequisites
- Android Studio with **JDK 21** (the Gradle daemon is pinned to Java 21)
- Android SDK with `compileSdk 37`
- PHP 8.3+ and Composer for the backend
- MySQL 8+

### 1. Clone

```bash
git clone https://github.com/HtutAungWai110/Kinetic-Fitness-Tracker-Kotlin-Android-App.git
cd Kinetic-Fitness-Tracker-Kotlin-Android-App
```

### 2. Configure `local.properties`

This file is **git-ignored** and must not be committed.

```properties
sdk.dir=D:\\sdk

# Emulator -> host machine. For a physical device use your host LAN IP
# (for example http://192.168.1.10:8000/) or `adb reverse tcp:8000 tcp:8000`.
fitness.apiBaseUrl=http://10.0.2.2:8000/

# Web client ID for Google Sign-In.
fitness.googleWebClientId=YOUR_WEB_CLIENT_ID.apps.googleusercontent.com
```

Google Sign-In also requires an Android OAuth client in Google Cloud Console registered with your debug keystore SHA-1. The client secret must never be placed in the Android app.

### 3. Run the backend

```bash
# in the Laravel repository
composer install
cp .env.example .env
php artisan key:generate
php artisan migrate
php artisan serve --host=0.0.0.0 --port=8000
```

Use `--host=0.0.0.0` when the app runs on a physical device. For the Android emulator, `10.0.2.2` maps to the host machine.

### 4. Build and install

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat :app:installDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Cleartext HTTP is enabled **only in the debug build**. Release builds require HTTPS.

---

## Testing

```powershell
.\gradlew.bat test                 # JVM unit tests
.\gradlew.bat lintDebug            # Android lint
.\gradlew.bat connectedDebugAndroidTest   # requires an emulator/device
```

Unit tests cover authentication and profile validation, the login/register/profile use cases, goal date helpers and the create-goal validation, the Home summary mapping, the Calorie Goals ViewModel (create, replace, delete, failures), and profile value formatting plus unit conversions. Instrumented tests are still template-only.

---

## Design system

KINETIC is documented in [`docs/design.md`](docs/design.md) and implemented in `ui/theme/`:

- **Stitch project:** `1908550669535110852`
- **Fonts:** Sofia Sans Condensed (display/headline), Afacad Flux (body/label), Source Code Pro (mono) — bundled variable fonts with OFL licences in `docs/fonts/`
- **Colour:** crimson primary (`#93000B` light / `#FFB4AB` dark), warm neutral surfaces
- **Shape:** rounded 8/12/16/20/24 dp scale
- **Spacing:** 4/8/16/24/32/40 dp tokens

The app supports light and dark themes. Dynamic colour is disabled so the KINETIC palette stays consistent.

---

## Requirement status

Based on the assignment brief and the project's `AGENTS.md` traceability table.

| # | Requirement | Status |
|---|---|---|
| R1 | User registration and login | Partial - auth, Google sign-in, session restore, profile onboarding, a read-only profile page and log out work; email verification UI and password reset missing |
| R2 | Log running, cycling, weightlifting workouts | Not started |
| R3 | Additional activity types | Not started |
| R4 | Statistics and analytics | Not started |
| R5 | Fitness goals and progress | Partial — calorie goal rules (daily, weekday, specific date), Home progress ring and goal cards, create/edit/delete; no achievement notifications or historical goal analytics |
| R6 | Offline logging and sync | Not started |
| R7 | Notifications and reminders | Not started |
| R8 | Touch-first, visually appealing, seamless navigation | Partial — KINETIC theme, auth flow, Home, Calorie Goals and Profile built |
| R9 | MySQL via a PHP web service | Partial — Laravel + MySQL live for auth, profile, calorie goals and daily analytics; workout/stats endpoints missing |
| R10 | RecyclerView, FloatingActionButton, geolocation | Not started |
| R11 | Three documented uses of inheritance | Not started |
| R12–R16 | Written report tasks | Not started |

---

## Known limitations

- Session token is stored in **plain DataStore**; Keystore-backed encryption is still to be added before release.
- The Home notification bell is a placeholder; it has no screen behind it yet.
- Calorie goal **editing is a replace** (create the new rule, then delete the old one) because the API has no update endpoint. A failed delete after a successful create leaves both rules visible until the stale one is removed.
- Calorie goals have **no offline cache** yet: the page reads the API on every visit and shows a retry action on network failure.
- The profile page is read-only apart from the setup form; the Stitch design's username and join date are not implemented because the API exposes no such data.
- Google Sign-In configuration is environment-specific (OAuth client, SHA-1, test account).
- No Room database or offline sync yet — the Laravel API is the source of truth.
- No password reset or in-app email verification flow yet.

---

## Security notes

- No secrets, keystores, or `local.properties` are committed.
- The bearer token is sent as `Authorization: Bearer <token>` on protected calls; cookies are not used.
- Release builds must use HTTPS.
- Logs never include tokens, passwords, emails, or coordinates.

---

## Academic context

This project is part of the NCC Education Level 5 Diploma in Computing, **Mobile App Development (Paper 2182-1, Quartz ID 1158)**. The accompanying report (Tasks 1–5) lives in `docs/` and is word-limited to 2,750 words.

The app is a learning/academic project. No production users or real personal data should be used in demonstrations or screenshots.
