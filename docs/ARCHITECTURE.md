# Architecture

How the Toucan codebase is organised. For the multiplayer wire protocol and reconnect rules see
[architecture/multiplayer.md](architecture/multiplayer.md).

## Overview

- **Kotlin Multiplatform** with a single `composeApp` module targeting Android and iOS
  (arm64 device + arm64 simulator). Shared UI is **Compose Multiplatform**.
- Almost everything lives in `commonMain`. Platform code is limited to `expect`/`actual`
  declarations for things the OS owns (sensors, haptics, billing, discovery, permissions).
- The iOS app in `iosApp/` is a thin SwiftUI host that embeds the static `ToucanKMP` framework.

```
composeApp/src/commonMain/kotlin/com/kelson/toucan/
  App.kt                  NavHost, wires every route to a screen + view model
  Platform.kt             getPlatform(): isAndroid / isIOS
  data/                   Repositories: decks, settings, unlocks, players
  domain/
    models/               GameMode, Prompt (sealed), PromptDeck/DeckInfo/DeckCollection, Trivia, Mafia, FunnyBirds
    engine/GameEngine.kt  Single-device turn + prompt engine
    multiplayer/          MultiplayerGameEngine (host), MultiplayerGameClient, GameModeHandler + handlers/
    sensor/               TiltSensor (expect), TiltClassifier (shared math)
    purchase/             PurchaseManager (expect/actual)
    ...                   haptics, orientation, permissions
  network/                ToucanServer, ToucanClient, discovery/, messages/
  ui/
    navigation/Navigation.kt   Type-safe @Serializable routes
    screens/              Per-mode screens + menus/ + multiplayer/
    viewmodel/            One view model per mode, + multiplayer/LobbyViewModel
    components/           Shared dialogs, overlays, backgrounds
    theme/ utils/
composeApp/src/commonMain/composeResources/files/decks/<mode id>/<deck id>.json
```

## Game modes

Defined once in `domain/models/GameMode.kt`. Each mode declares its player limits, whether it needs
player setup or a deck, and flags that control where it appears:

| Flag | Meaning |
|------|---------|
| `visibleInMenu` | `false` hides the mode from every menu. Used for prototypes. |
| `supportsMultiplayer` | Listed under *Multiplayer*. |
| `multiplayerOnly` | Not listed under single-device play. |
| `requiresDeckSelection` / `requiresPlayerSetup` | Controls the navigation flow. |

**Prototype modes** (`ToucanTrivia`, `ToucanMafia`) are hidden with `visibleInMenu = false`. Their
code and routes remain in the build, so they are reachable only if the flag is flipped. Keep them
out of release scope; a proper build-time/runtime feature flag is still to be done.

## Navigation

Type-safe routes in `ui/navigation/Navigation.kt`, hosted by the `NavHost` in `App.kt`.

```
Single device:  Home -> GameModeSelection -> DeckSelection -> [PlayerSetup] -> Game   (PlayerSetup only for modes with requiresPlayerSetup, e.g. Toucan Party; it comes after the deck is picked)
Host:           Home -> MultiplayerMenu -> HostGameModeSelection -> HostDeckSelection -> HostLobby -> MultiplayerGame
Join:           Home -> MultiplayerMenu -> JoinLobby -> LobbyWaiting -> MultiplayerGame
Settings is reachable from most screens.
```

## State

- Each mode has a view model exposing a `StateFlow<UiState>` (sealed class). Screens collect it
  with `collectAsState()`.
- `LobbyViewModel` is a **singleton** (`getInstance()`), deliberately outliving a screen/Activity
  so a hosted lobby or joined game survives rotation and short backgrounding. See
  [architecture/state-persistence.md](architecture/state-persistence.md).
- `SettingsRepository` and `UnlockRepository` are also singletons backed by
  `multiplatform-settings` (SharedPreferences / NSUserDefaults).

## Content (decks)

- Decks are JSON in `composeResources/files/decks/<gameMode.id>/<deckId>.json`, loaded by
  `DeckRepository.loadDeck(gameMode, deckId)`. Prompt types: `normal`, `minigame`, `virus`,
  `spotlight`, `challenge`, `wild card`, plus legacy `punishment` and `spicy`.
- Decks are grouped into **collections** (`DeckCollection`) for It Takes Tou and Act Tou. A
  collection can be free, premium, hidden, or a progressive "Connection Journey"
  (`level` per deck, unlocked by completing the previous one - tracked in `SettingsRepository`).
- A deck file must be registered in `DeckRepository` to appear in the app. **Unregistered files
  are inert**: `it_takes_tou_premium/` currently contains three decks that nothing references.
- Content rules and schemas: [content/](content/).

## Monetization

- A single non-consumable "premium unlock" (`premium_unlock` on Google Play,
  `com.kelson.toucan.premium_unlock` on the App Store).
- `UnlockRepository.hasPremium` unlocks every collection. It is persisted locally; there is no
  server-side receipt validation.
- **Android** uses Play Billing Library 9.x (`AndroidPurchaseManager`), **iOS** uses StoreKit. Both sit
  behind the common `PurchaseManager` interface. Android acknowledges purchases (required within 3
  days or Google refunds), restores them on startup, and `App.kt` unlocks premium when Play reports
  the product as owned. Before this release Android auto-granted premium to everyone; those
  installs keep it. Setup: [iap/android-billing-setup.md](iap/android-billing-setup.md).
- See [architecture/collection-system.md](architecture/collection-system.md) and [iap/](iap/).

## Platform code (`expect` / `actual`)

| Capability | Common declaration | Android | iOS |
|------------|--------------------|---------|-----|
| Platform info | `Platform.kt` | `Platform.android.kt` | `Platform.ios.kt` |
| Tilt (Act Tou) | `domain/sensor/TiltSensor.kt` | accelerometer + `TiltClassifier` | CoreMotion roll |
| Orientation lock | `domain/orientation/OrientationLock.kt` | `requestedOrientation` | UIKit |
| Haptics | `domain/haptics`, `ui/utils/HapticFeedback.kt` | `Vibrator` | UIKit feedback |
| In-app purchase | `domain/purchase/PurchaseManager.kt` | Play Billing | StoreKit |
| Service discovery | `network/discovery/ServiceDiscovery.kt` | `dns-sd-kt` | `dns-sd-kt` |
| Network permission | `domain/permissions/NetworkPermissions.kt` | connectivity check | Local Network permission |
| Keep screen on | `ui/utils/KeepScreenOn.kt` | `View.keepScreenOn` | `idleTimerDisabled` |
| Time | `util/TimeUtils.kt` | yes | yes |

## Act Tou tilt detection

`TiltClassifier` (shared, unit-tested) turns a gravity vector into `TILTED_DOWN` (screen facing the
floor = correct), `TILTED_UP` (screen facing the ceiling = skip) or `NEUTRAL`. It uses
`pitch = atan2(z, hypot(x, y))`, which does not depend on which landscape direction the phone is
held in. A direction fires only when the screen is within 20 degrees of flat and releases at 30,
and a gesture must return to neutral before the next one registers - matching the iOS behaviour.

On Android the activity declares `configChanges` so locking/unlocking orientation does not
recreate the Activity (which previously restarted the game).

## Testing

- `commonTest`: serialization (`MessageSerializerTest`, `ProtocolCompatibilityTest`), Mafia
  handler, tilt classification, and `ToucanServerTest` (real server on loopback driven by raw
  WebSocket clients: join validation, kick, rejoin, emote spoofing, shutdown).
- Not yet covered: `GameEngine`, Funny Birds / Party handlers, repositories, unlock logic, UI.

## Known gaps

- Game-mode handlers do not yet react to a player dropping mid-game (the server holds the seat and
  restores state on rejoin, but a round that depends on the missing player is not specially handled - unverified per mode).
- Per-player secret state (Wild Card missions, Mafia roles) is not re-sent on rejoin; only the
  shared game state is.
- No feature-flag system beyond `visibleInMenu`.
