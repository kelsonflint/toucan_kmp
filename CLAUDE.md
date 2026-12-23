# CLAUDE.md - Toucan project context

Kotlin Multiplatform + Compose Multiplatform party-game app (Android + iOS), package
`com.kelson.toucan`. Read [README.md](README.md) for the overview and
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for how things fit. This file lists the facts and
gotchas that are easy to get wrong.

## Build and test

- JDK 17. `./gradlew :composeApp:assembleDebug`, `./gradlew :composeApp:testDebugUnitTest`,
  `./gradlew :composeApp:iosSimulatorArm64Test` (macOS only).
- iOS needs Xcode 26+. Open `iosApp/` in Xcode.
- Release signing secrets come from Gradle properties / env vars, never the repo
  ([docs/release/RELEASING.md](docs/release/RELEASING.md)).
- Versions live in `gradle/libs.versions.toml`; `versionCode`/`versionName` in
  `composeApp/build.gradle.kts`; iOS versions in the Xcode project.

## Game modes (`domain/models/GameMode.kt`)

Visible: `ItTakesTou` ("It Takes Tou"), `ToucanCharades` ("Act Tou"), `ToucanParty`,
`ToucanDiscuss` ("Toucan Talk About It"), `FunnyBirds` (multiplayer only).
**Hidden prototypes, out of scope for releases:** `ToucanTrivia`, `ToucanMafia`
(`visibleInMenu = false`). Don't expose or extend them unless asked.

## Content rules

- App Store compliance: the product was originally a drinking game. Toucan Party content is now
  family-friendly and must not promote alcohol. Don't add drinking references to visible modes,
  names, store text or screenshots. Any future "adult" content belongs in a separate, clearly
  age-gated collection (there is an 18+ age-verification dialog), and needs a store-policy check.
- Party decks use the generic word **"penalty"** wherever the old drinking game said drink/sip
  ("take a penalty", "give out 2 penalties"); the group decides what it means (How to Play says
  so). Never reintroduce alcohol words, even in secondary text.
- Decks: `composeResources/files/decks/<gameMode.id>/<deckId>.json`, registered in
  `DeckRepository`. A JSON file that isn't registered there is never shown
  (`it_takes_tou_premium/` is currently unregistered).
- Schemas and guidelines: `docs/content/`.

## Things that are deliberately the way they are

- **Android premium is a Google Play one-time purchase** (`premium_unlock`), like iOS. The old
  "auto-grant premium to every Android user" line is gone. Installs that already saved
  `has_premium = true` keep it (grandfathered). `App.kt` syncs premium from Play at startup, so a
  reinstall restores it. Billing only works from a Play-installed build, not a plain debug install.
  Setup steps: [docs/iap/android-billing-setup.md](docs/iap/android-billing-setup.md).
- `LobbyViewModel`, `SettingsRepository`, `UnlockRepository` are manual singletons
  (`getInstance()`), by design, so lobbies survive rotation/backgrounding.
- Multiplayer is **same local network only** (mDNS discovery; manual IP join as fallback).
  Don't add internet multiplayer or a backend without being asked.
- Android release builds run **R8** (`isMinifyEnabled = true`) because Google Play requires DEX
  optimization from 2027-02-15. Rules live in `composeApp/proguard-rules.pro`. When adding a
  library that uses reflection or generated serializers, add keep rules and test a *release* build.
- Android `MainActivity` declares `configChanges`; don't remove them, or orientation locking in
  Act Tou will recreate the Activity and restart the game.

## Multiplayer rules of thumb

- The host phone runs the server. Remote players are never `isHost`; the host is a local player.
- Identity is the server-issued `playerId`; a `rejoinToken` restores a seat after a drop. Don't key
  game state by player *name*.
- Protocol changes must stay backward compatible: add fields with defaults, don't rename or
  remove (`ProtocolCompatibilityTest` pins this).
- Full details: [docs/architecture/multiplayer.md](docs/architecture/multiplayer.md).

## Conventions

- Shared logic goes in `commonMain` and should be pure/unit-testable (see `TiltClassifier`).
  `expect`/`actual` only for OS facilities.
- Each mode has a view model exposing `StateFlow<UiState>` (sealed class) and a screen that
  collects it.
- A new Act Tou deck also needs an accent color and icon in `ui/screens/menus/CharadesDeckStyle.kt`
  (deck-select card) and a gradient in `getCharadesTheme` (in-game screen), or it falls back to blue.
  Same for Toucan Talk About It decks (`DiscussDeckStyle.kt`) and Toucan Party decks
  (`PartyDeckStyle.kt`, no alcohol imagery).
- New navigation routes go in `ui/navigation/Navigation.kt` and are wired in `App.kt`.
- Prefer small, additive protocol/data-model changes with defaults.

## Where the docs are

[docs/README.md](docs/README.md) indexes everything. Historical build notes are in
`docs/archive/`; unbuilt ideas are in `docs/ideas/`.
