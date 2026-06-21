# GAMETERACT — Mobile Application Documentation

## App Overview

**GAMETERACT** is a Tinder-style Android mobile application for gamers. It allows players to create a gaming profile, discover other gamers through a swipeable card deck ("The Stack"), match with players who share similar interests, and chat in real-time. The app is built with **Kotlin**, **Jetpack Compose**, and **Supabase** as the backend (authentication, database, real-time subscriptions, and file storage). It features a dark "Midnight Violet" aesthetic with electric purple accents and a cyber-grid background.

### Core User Flow

1. **Auth Landing** → Sign In or Create Account  
2. **Authentication** → Email/password sign-up or sign-in via Supabase GoTrue  
3. **Onboarding** (new users) → 5-step profile setup: Gamer Tag → Platform → Top Games → Playstyle → Bio & Avatar  
4. **The Stack** → Swipe through gamer profiles (right = "Squad Up", left = "Nope")  
5. **The Lobby** → View all mutual matches in a list  
6. **Chat** → Real-time messaging with matched players  
7. **Profile** → View your own profile and log out  

### Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI Framework | Jetpack Compose (Material 3) |
| Architecture | MVVM (ViewModel + Compose state) |
| Backend | Supabase (Auth, Postgrest, Realtime, Storage) |
| DI | Manual singleton container (`AppContainer`) |
| Image Loading | Coil (AsyncImage) |
| Push Notifications | Firebase Cloud Messaging (FCM) |
| Serialization | Kotlinx Serialization |

---

## Kotlin File Descriptions

### Application & Entry Point

| File | Purpose |
|---|---|
| `GameteractApp.kt` | Custom `Application` class. Initializes the `AppContainer` DI container with the app context on startup (required by `SupabaseStorageRepository` for `ContentResolver` access). |
| `MainActivity.kt` | Single-activity entry point. Enables edge-to-edge rendering, applies the `GameteractTheme`, and hosts the `NavGraph` composable. |

---

### Dependency Injection (`di/`)

| File | Purpose |
|---|---|
| `AppContainer.kt` | Manual DI container (singleton object). Provides lazily-initialized instances of all five repositories (`AuthRepository`, `ProfileRepository`, `StorageRepository`, `MatchRepository`, `ChatRepository`). Must be initialized with `Application` context before use. Designed for easy migration to Hilt/Dagger. |

---

### Domain Layer — Models (`domain/model/`)

| File | Purpose |
|---|---|
| `UserProfile.kt` | Core user data model. Contains gamer tag, platform, top games (up to 5), playstyle sliders (aggression, teamwork, strategy as 0–1 floats), bio, avatar URL, and timestamps. Serializable for Supabase Postgrest. Includes a computed `playstyle` property and `toMap()`/`fromMap()` converters for mock compatibility. |
| `Platform.kt` | Enum of supported gaming platforms: PC, PlayStation, Xbox, Nintendo, Mobile. Each entry includes a display name and emoji icon. |
| `PlaystyleProfile.kt` | Data class for the three playstyle dimensions (aggression, teamwork, strategy). Values are normalized floats `[0f, 1f]`. Used for UI rendering; in Supabase these are stored as top-level columns on the `users` table. |
| `Match.kt` | Represents a mutual match between two gamers. Contains `matchId`, a list of the two user IDs, timestamp, and the last message text (for lobby preview). Serializable for Supabase. |
| `Message.kt` | A single chat message within a match conversation. Contains `id`, `matchId` (FK), `senderId`, `text`, and `timestamp`. Stored in the Supabase `messages` table. |
| `SwipeAction.kt` | Simple enum (`LEFT`, `RIGHT`) representing the swipe direction. Stored as a string in the Supabase `swipes` table. |

---

### Domain Layer — Repository Interfaces (`domain/repository/`)

| File | Purpose |
|---|---|
| `AuthRepository.kt` | Contract for authentication operations: `signUp`, `signIn`, `signOut`, and properties for `currentUserId` and `isAuthenticated`. |
| `ProfileRepository.kt` | Contract for user profile CRUD: `saveProfile`, `getProfile`, and `getDiscoverableProfiles` (returns a `Flow` of swipe-deck candidates, excluding the current user). |
| `MatchRepository.kt` | Contract for swipe and match operations: `recordSwipe` (detects mutual matches), `observeMatches` (real-time `Flow`), `blockUser`, `reportUser`, and `getBlockedUserIds`. |
| `ChatRepository.kt` | Contract for real-time chat: `observeMessages` (live `Flow` of messages for a match) and `sendMessage` (also updates the match's `lastMessage`). |
| `StorageRepository.kt` | Contract for file uploads: `uploadProfilePicture` takes a user ID and local `Uri`, returns the public URL. |

---

### Data Layer — Supabase Implementations (`data/supabase/`)

| File | Purpose |
|---|---|
| `GameteractSupabase.kt` | Singleton Supabase client. Initialized with URL and anon key from `BuildConfig` (injected via `local.properties`). Installs Auth, Postgrest, Storage, and Realtime plugins. |
| `SupabaseConstants.kt` | Single source of truth for table names (`users`, `swipes`, `matches`, `messages`), the `avatars` storage bucket name, and helper functions for generating deterministic swipe IDs. |
| `SupabaseAuthRepository.kt` | Implements `AuthRepository` using Supabase GoTrue. Handles email/password sign-up (with `signUpWith(Email)`), sign-in, and sign-out. Includes logging for debugging auth flow. |
| `SupabaseProfileRepository.kt` | Implements `ProfileRepository` using Postgrest for `upsert`/`select` and `selectAsFlow` for real-time discoverable profiles. Validates that a profile has `topGames` populated before considering it complete. |
| `SupabaseMatchRepository.kt` | Implements `MatchRepository`. Records swipes via `upsert`, checks for mutual matches by querying the reverse swipe ID, creates `Match` rows on mutual right-swipes, and observes matches in real-time with `selectAsFlow`. Also handles `blockUser`, `reportUser`, and `getBlockedUserIds` via `user_blocks` / `user_reports` tables. |
| `SupabaseChatRepository.kt` | Implements `ChatRepository`. Uses `callbackFlow` to combine an initial Postgrest fetch with a Realtime channel subscription (`postgresChangeFlow<PostgresAction.Insert>`) for live message streaming. `sendMessage` inserts a row into `messages` and updates the match's `last_message` field. |
| `SupabaseStorageRepository.kt` | Implements `StorageRepository`. Compresses the image via `ImageUtils`, reads the bytes from the content URI, uploads to the `avatars` Supabase Storage bucket, and returns the public URL. |

---

### Data Layer — Mock Implementations (`data/repository/mock/`)

| File | Purpose |
|---|---|
| `MockRepositories.kt` | In-memory mock implementations of all five repository interfaces for local development/testing without a Supabase backend. Contains `MockData` singleton with pre-seeded dummy gamer profiles (5 users with varied playstyles), pre-swiped to auto-match. Includes `MockAuthRepository`, `MockProfileRepository`, `MockStorageRepository`, `MockMatchRepository`, and `MockChatRepository`. |

---

### UI Layer — Navigation (`ui/navigation/`)

| File | Purpose |
|---|---|
| `Screen.kt` | Sealed class defining all navigation routes: `AuthLanding`, `Auth` (with `isSignUp` boolean arg), `Onboarding`, `Stack`, `Lobby`, `Profile`, and `Chat` (with `matchId` string arg). |
| `NavGraph.kt` | Main navigation graph composable. Handles auth-gating logic (landing → auth → onboarding or main app). Renders a `Scaffold` with a themed `BottomNavigationBar` (Stack, Lobby, Profile tabs) on main screens. Configures animated transitions (fade + slide) between destinations. |

---

### UI Layer — Auth Screens (`ui/auth/`)

| File | Purpose |
|---|---|
| `AuthLandingScreen.kt` | Welcome/splash screen with the GAMETERACT logo, gradient title, tagline ("Connect. Play. Dominate."), and two `GlowingButton` CTAs: "Yes, Sign In" and "No, Create Account". |
| `AuthScreen.kt` | Email/password authentication form. Toggles between sign-up (with username and confirm password fields) and sign-in modes. Features animated field visibility, error display, a gradient logo header, and Midnight Violet styled input fields. |
| `AuthViewModel.kt` | ViewModel managing auth form state (email, password, username, confirmPassword, loading, error, success). Validates inputs (non-empty, min 6 char password, matching confirmation) and delegates to `AuthRepository` with a 10-second timeout. |

---

### UI Layer — Onboarding (`ui/onboarding/`)

| File | Purpose |
|---|---|
| `OnboardingScreen.kt` | Multi-step gamified onboarding flow (5 steps). Includes a progress bar, animated step transitions (horizontal slide), and per-step composables: **Step 1** Gamer Tag (text field, 3–20 chars), **Step 2** Platform (selectable list of 5 platforms with emoji icons), **Step 3** Top Games (add/remove chips, max 5), **Step 4** Playstyle (three sliders for aggression/teamwork/strategy), **Step 5** Bio & Avatar (text area with 200-char limit, photo picker via `PickVisualMedia`, and a live profile preview card). |
| `OnboardingViewModel.kt` | ViewModel managing all onboarding state across 5 steps. Tracks gamer tag, platform, games list, playstyle slider values, bio, avatar URI, and progress. On final step, uploads the avatar via `StorageRepository`, constructs a `UserProfile`, and saves it via `ProfileRepository` with a 15-second timeout. |

---

### UI Layer — Stack / Swipe Deck (`ui/stack/`)

| File | Purpose |
|---|---|
| `StackScreen.kt` | The main "swipe deck" screen. Displays discoverable gamer profiles as stacked cards. The top card is draggable (pointer input with `detectDragGestures`) with rotation and directional "SQUAD UP" / "NOPE" overlays. Includes Pass (❌) and Squad Up (❤️) floating action buttons. Shows a "Match Popup" with celebration text and a "Go to Lobby" CTA when a mutual match occurs. Each `ProfileCard` displays avatar, gamer tag, platform, top games (as chips), playstyle bars, and bio. |
| `StackViewModel.kt` | ViewModel for the swipe deck. Loads discoverable profiles (excluding blocked users) via `ProfileRepository.getDiscoverableProfiles()`. Manages the current/next profile pointers and a local set of already-swiped IDs for instant UI feedback. Delegates swipe actions to `MatchRepository.recordSwipe()` and surfaces any returned `Match` as a popup. |

---

### UI Layer — Lobby & Chat (`ui/lobby/`)

| File | Purpose |
|---|---|
| `LobbyScreen.kt` | Displays all mutual matches as a scrollable list. Each `MatchRow` shows the other player's avatar (with online indicator dot), gamer tag, platform emoji, last message preview (or "New match! Say hi." prompt), and match date. Tapping a row navigates to the chat screen. Includes an empty state ("It's quiet here..."). |
| `LobbyViewModel.kt` | ViewModel for the lobby. Observes matches in real-time via `MatchRepository.observeMatches()`, enriches each match with the other user's `UserProfile` (fetched via `ProfileRepository.getProfile()`), filters out blocked users, and sorts by most recent. Defines the `MatchItem` data class (match + otherProfile). |
| `ChatScreen.kt` | Real-time 1:1 chat screen between matched users. Features a `TopAppBar` with the other user's avatar and online status, a scrollable message list (auto-scrolls on new messages), styled message bubbles (violet for sent, elevated surface for received), and a bottom input bar with a send button. Includes a dropdown menu for "Block User" and "Report User" actions with confirmation dialogs. |
| `ChatViewModel.kt` | ViewModel for a chat conversation. Observes messages in real-time via `ChatRepository.observeMessages()`, loads the other user's profile from the match, and handles sending messages with optimistic input clearing. Provides `blockUser` and `reportUser` functions. Uses a custom `ViewModelProvider.Factory` to accept the `matchId` parameter. |

---

### UI Layer — Profile (`ui/profile/`)

| File | Purpose |
|---|---|
| `ProfileScreen.kt` | Displays the current user's profile. Shows avatar (with gradient border), gamer tag, platform, bio card, top games chips, animated playstyle bars, and a "LOG OUT" button. Uses a scrollable layout with `ProfileCard` helper composable for section cards. |
| `ProfileViewModel.kt` | ViewModel for the profile screen. Loads the current user's profile from `ProfileRepository` on init. Provides a `logOut` function that calls `AuthRepository.signOut()` and triggers navigation back to auth. |

---

### UI Layer — Reusable Components (`ui/components/`)

| File | Purpose |
|---|---|
| `AvatarCircle.kt` | Circular avatar composable. Displays the user's profile picture (loaded via Coil `AsyncImage`) or falls back to gradient-colored initials (first two characters of the gamer tag). Generates unique gradient colors per user based on the hash of their gamer tag. |
| `GameChip.kt` | Small styled chip displaying a game name with a neon violet border, rounded pill shape, and dark surface background. Used on profile cards and the profile screen. |
| `GlowingButton.kt` | Premium CTA button with a pulsing violet glow effect behind it (animated with `infiniteRepeatable` transition). Supports enabled/disabled and loading states. Used for primary actions throughout the app (sign in, sign up, next step, squad up, log out). |
| `PlaystyleBars.kt` | Three animated horizontal bars representing aggression, teamwork, and strategy values. Bars animate from 0 to their target value on first composition using `animateFloatAsState`. Each bar has an emoji + label, a gradient fill, and left/right descriptors (e.g., "Passive" ↔ "Aggressive"). |
| `PlatformIcon.kt` | Simple composable that renders the emoji icon for a given `Platform` enum value at a configurable font size. |

---

### UI Layer — Theme (`ui/theme/`)

| File | Purpose |
|---|---|
| `Color.kt` | Defines the "Midnight Violet" color palette. Core colors: `DeepVoid` (near-black), `MidnightSlate` (dark purple-gray), `ElectricViolet` (primary accent), `NeonPurple` (secondary accent). Extended palette includes surface, muted text, error, success, swipe indicator, gradient, card border, and online indicator colors. |
| `Theme.kt` | Configures the Material 3 `darkColorScheme` using the custom palette, custom `Shapes` (rounded corners from 8dp to 32dp), and the custom typography. Dark-only — no light theme variant. Exported as the `GameteractTheme` composable. |
| `Type.kt` | Defines the full Material 3 `Typography` system with tight letter-spacing on display/headline styles for a premium feel. Uses `FontFamily.Default` (system sans-serif) with a note to replace with bundled Inter/Montserrat fonts for production. |
| `Background.kt` | Provides a `Modifier.cyberBackground()` extension function that draws a `DeepVoid` background with a subtle glowing violet cyber-grid overlay (horizontal + vertical lines at 90px spacing and 5% opacity). Applied to the main `NavGraph` scaffold. |

---

### Service (`service/`)

| File | Purpose |
|---|---|
| `GameteractMessagingService.kt` | Firebase Cloud Messaging service for push notifications. Handles incoming message payloads (shows a system notification with title, body, and optional deep-link to a specific chat match). On token refresh, the `onNewToken` method is stubbed out to upsert the token to a Supabase `fcm_tokens` table (currently commented out). |

---

### Utilities (`util/`)

| File | Purpose |
|---|---|
| `ImageUtils.kt` | Image compression utility. Takes a content `Uri`, decodes the image with `inSampleSize` downscaling (max 1080×1080), compresses to JPEG at 80% quality, saves to a temp file in the cache directory, and returns the compressed file `Uri`. Used by `SupabaseStorageRepository` before uploading avatars. |

---

## Project Structure (Packages)

```
com.gameteract.app
├── GameteractApp.kt              # Application class
├── MainActivity.kt               # Single activity
├── data
│   ├── repository/mock
│   │   └── MockRepositories.kt   # In-memory test implementations
│   └── supabase
│       ├── GameteractSupabase.kt  # Supabase client singleton
│       ├── SupabaseConstants.kt   # Table/bucket name constants
│       ├── SupabaseAuthRepository.kt
│       ├── SupabaseProfileRepository.kt
│       ├── SupabaseMatchRepository.kt
│       ├── SupabaseChatRepository.kt
│       └── SupabaseStorageRepository.kt
├── di
│   └── AppContainer.kt           # Manual DI container
├── domain
│   ├── model
│   │   ├── UserProfile.kt
│   │   ├── Platform.kt
│   │   ├── PlaystyleProfile.kt
│   │   ├── Match.kt
│   │   ├── Message.kt
│   │   └── SwipeAction.kt
│   └── repository
│       ├── AuthRepository.kt
│       ├── ProfileRepository.kt
│       ├── MatchRepository.kt
│       ├── ChatRepository.kt
│       └── StorageRepository.kt
├── service
│   └── GameteractMessagingService.kt
├── ui
│   ├── auth
│   │   ├── AuthLandingScreen.kt
│   │   ├── AuthScreen.kt
│   │   └── AuthViewModel.kt
│   ├── components
│   │   ├── AvatarCircle.kt
│   │   ├── GameChip.kt
│   │   ├── GlowingButton.kt
│   │   ├── PlaystyleBars.kt
│   │   └── PlatformIcon.kt
│   ├── lobby
│   │   ├── LobbyScreen.kt
│   │   ├── LobbyViewModel.kt
│   │   ├── ChatScreen.kt
│   │   └── ChatViewModel.kt
│   ├── navigation
│   │   ├── Screen.kt
│   │   └── NavGraph.kt
│   ├── onboarding
│   │   ├── OnboardingScreen.kt
│   │   └── OnboardingViewModel.kt
│   ├── profile
│   │   ├── ProfileScreen.kt
│   │   └── ProfileViewModel.kt
│   ├── stack
│   │   ├── StackScreen.kt
│   │   └── StackViewModel.kt
│   └── theme
│       ├── Background.kt
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── util
    └── ImageUtils.kt
```

---

## Midterm Learning Reflection

### Overview

Developing GAMETERACT has been one of the most technically dense and rewarding projects I have worked on so far. It pushed me beyond simple CRUD apps and forced me to think about architecture, real-time data, user experience, and how all of those layers interact in a production-grade Android application. Below is an honest reflection on what I learned — the breakthroughs, the frustrations, and the concepts that now feel genuinely solid.

---

### 1. Jetpack Compose — Thinking in State, Not in Views

The biggest mental shift this project demanded was fully committing to **Compose's declarative model**. Coming from an imperative mindset (where you manually update text fields, show/hide views, etc.), I had to learn to think differently: *"What does the UI look like for a given state?"* rather than *"What do I do when this button is clicked?"*

Specific things I got comfortable with:
- **`mutableStateOf` vs `mutableStateListOf`** — I learned the hard way that `mutableStateOf<List<T>>` does not trigger recomposition when you mutate the inner list. Switching the `topGames` field in `OnboardingViewModel` to `mutableStateListOf` fixed a subtle bug where added games weren't showing up.
- **`AnimatedContent` and `AnimatedVisibility`** — Used extensively in the onboarding screen for step transitions and in the auth screen for toggling password fields. Understanding the `transitionSpec` lambda and how `enter`/`exit` animations compose together was a learning curve.
- **`LaunchedEffect` and `rememberCoroutineScope`** — I learned when to use each. `LaunchedEffect` is tied to the composition lifecycle (auto-cancelled on leave), while `rememberCoroutineScope` gives you a scope you control manually. Getting this wrong caused navigation to fire multiple times.

---

### 2. MVVM Architecture — Why Separation of Concerns Actually Matters

Early versions of this project had logic scattered in the composables. Refactoring everything into **ViewModels with clean state exposure** taught me why MVVM exists:

- **Screens should only read state and emit events** — no business logic in composables.
- **ViewModels are the single source of truth** — `AuthViewModel`, `StackViewModel`, `ChatViewModel` each own their slice of state (`isLoading`, `error`, `authSuccess`, etc.).
- **Repository interfaces as contracts** — The most valuable decision was defining `AuthRepository`, `ProfileRepository`, etc. as **interfaces** rather than concrete classes. This made it trivial to swap `MockRepositories` in during development when the Supabase backend wasn't ready, and it will make future testing far easier.

I now understand why the pattern exists — not just as a theoretical concept, but because I felt the pain of not using it properly.

---

### 3. Supabase — A Full Backend Without Writing a Server

I had no prior experience with Supabase before this project. Integrating it taught me a lot about how modern BaaS (Backend-as-a-Service) platforms work:

- **GoTrue Auth** — Email/password sign-up and sign-in were straightforward, but I ran into an edge case where `signUpWith(Email)` returned `null` for the user ID on email-confirmation-required accounts. I learned to validate the returned UID before proceeding.
- **Postgrest** — Writing `filter`, `eq`, `upsert`, and `decodeList<T>()` calls felt like writing SQL but in a type-safe Kotlin DSL. Understanding when to use `upsert` (insert or update by PK) vs `insert` was important for the swipe and match tables.
- **Realtime** — This was the hardest part. I used two different approaches: `selectAsFlow()` (the experimental `SupabaseExperimental` API for watching entire tables) for profiles and matches, and `postgresChangeFlow<PostgresAction.Insert>` inside a `callbackFlow` for the chat (to filter by `match_id` and avoid receiving all messages app-wide). Understanding the difference between the two approaches and when each is appropriate was a genuine breakthrough.
- **Row-Level Security (RLS)** — I learned that Supabase tables are locked down by default. Debugging "permission denied" errors taught me to think about *who is allowed to read/write what* at the database level, not just the app level.
- **Storage** — Uploading profile pictures through the Supabase Storage bucket required understanding content URIs, reading bytes from the Android `ContentResolver`, and the difference between authenticated and public bucket URLs.

---

### 4. Kotlin Coroutines and Flows — Async Done Right

This project is coroutine-heavy. Key lessons:

- **`callbackFlow`** — Used in `SupabaseChatRepository` to bridge the Supabase Realtime callback API into a Kotlin `Flow`. Understanding `trySend`, `awaitClose`, and managing the subscription lifecycle inside `callbackFlow` was challenging but essential.
- **`withTimeoutOrNull`** — I added 10-second and 15-second timeouts to the auth and onboarding save operations. Without timeouts, a bad network connection would leave the loading state forever. This small addition significantly improved the user experience.
- **`viewModelScope.launch` vs `runBlocking`** — I learned that `runBlocking` is generally a code smell on Android but has a narrow legitimate use: the `signOut()` method in `SupabaseAuthRepository`, where the domain interface defines it as non-suspend but the Supabase SDK makes it suspending. Documenting *why* `runBlocking` was used there (not laziness, but a pragmatic bridge) was an important lesson in writing maintainable code.
- **`Flow.catch`** — Used in `StackViewModel` and `LobbyViewModel` to silently handle stream errors without crashing the app. I learned that uncaught exceptions in a `Flow` collector terminate the entire stream.

---

### 5. Gesture-Driven UI — Building the Swipe Card Deck

Building the Tinder-style swipe deck in `StackScreen.kt` was one of the most enjoyable and technically tricky parts of the project.

- **`detectDragGestures`** — I used `pointerInput` with `detectDragGestures` to accumulate `offsetX` as the user drags. The key insight was that the gesture callbacks run on the Main thread, so I needed to keep state updates cheap.
- **`animateFloatAsState` with spring physics** — Applying a spring animation (`DampingRatioMediumBouncy`, `StiffnessLow`) to the card offset gave it a natural, bouncy feel when the card snaps back if the swipe threshold isn't met.
- **Swipe threshold calculation** — I derived the threshold as 40% of the screen width (`screenWidth.value * 0.4f`) using `LocalConfiguration.current.screenWidthDp.dp`, making it responsive across different screen sizes.
- **`graphicsLayer`** — Using `graphicsLayer { translationX = ...; rotationZ = ... }` to apply rotation proportional to horizontal offset (capped at ±15°) gave the card a realistic feel without triggering recomposition on every frame.

---

### 6. Dependency Injection — Manual Before Magic

Rather than jumping straight to Hilt, the project uses a manual `AppContainer` singleton. This was intentional — and valuable. By wiring everything by hand, I understand *exactly* what DI frameworks automate:

- Singleton scoping (done via `lazy` delegates in `AppContainer`)
- Providing interfaces rather than concrete types (done via the repository pattern)
- Lifecycle-aware provisioning (done manually by initializing `AppContainer` in `Application.onCreate`)

When I eventually migrate to Hilt, I won't be mystified by `@Module`, `@Provides`, and `@Singleton` — I've built the equivalent manually.

---

### 7. UI Polish — The Gap Between "Working" and "Good"

Several Compose-specific UI patterns I learned to implement deliberately:

- **`GlowingButton`** — The pulsing glow effect uses `rememberInfiniteTransition` and `animateFloat` with `RepeatMode.Reverse`. The blur behind the button (`Modifier.blur`) was a discovery — it's an easy way to create ambient glow without custom drawing.
- **`PlaystyleBars`** — Animating the bars from 0 to their value on first composition using `LaunchedEffect(Unit) { isVisible = true }` with `animateFloatAsState` as the driver taught me how to trigger one-shot entrance animations in Compose.
- **`AvatarCircle`** — The gradient fallback based on the hash of the gamer tag ensures every user has a distinct, deterministic color even without an avatar. Using `hashCode()` to derive gradient colors was a simple but effective solution.
- **`cyberBackground()`** — Drawing the cyber-grid with `drawBehind` and `DrawScope.drawLine` showed me how to extend `Modifier` with custom drawing without leaving Compose.

---

### 8. What I Would Do Differently

Reflecting honestly, there are things I would approach differently with more experience:

| Decision | What I'd Change |
|---|---|
| Manual `AppContainer` DI | Migrate to Hilt for lifecycle safety and testability |
| `signOut()` using `runBlocking` | Redefine the `AuthRepository` interface with `suspend fun signOut()` |
| No unit tests | Add ViewModel unit tests using `MockRepositories` + `kotlinx-coroutines-test` |
| Real-time profiles via `selectAsFlow` | Use server-side filtering to avoid receiving all users' data |
| Single `AppContainer` with prod repos only | Add a build flavor or `BuildConfig` flag to switch to mock repos for debug builds |

---

### Summary

GAMETERACT taught me that building a real, feature-complete Android app requires a lot more than knowing how to write Kotlin. It requires understanding **how architecture decisions compound** — a good repository interface makes mocking easy, which makes development faster, which enables better iteration. It taught me that **real-time features are genuinely hard** and that Kotlin Flows are the right tool for the job once you understand their lifecycle. Most importantly, it gave me confidence that I can take an idea from concept to a functional, visually polished, backend-connected mobile application.
