# Toucan

A party game app for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform.
Pass one phone around the room, or put everyone's phone to work over the same WiFi network.

## Game modes

| Mode | In-app name | Players | Notes |
|------|-------------|---------|-------|
| `ItTakesTou` | It Takes Tou | 2-8 | Questions for couples, friends and families, with progressive "Connection Journeys". Local or multiplayer. |
| `ToucanCharades` | Act Tou | any | Phone on your forehead; tilt to answer or skip. Single device. |
| `ToucanParty` | Toucan Party | 2+ | Challenges, dares and group activities. Single device. |
| `ToucanDiscuss` | Toucan Talk About It | any | Discussion prompts, three topics at a time. Single device. |
| `FunnyBirds` | Funny Birds | 3-12 | Write answers, vote for favourites. Multiplayer only. |
| `ToucanTrivia` | Toucan Trivia | any | Jeopardy-style team trivia. **Hidden (prototype).** |
| `ToucanMafia` | Toucan Mafia | 5-12 | Social deduction. **Hidden (prototype), multiplayer only.** |

Hidden modes are compiled in but excluded from the menus (`visibleInMenu = false` in
[`GameMode.kt`](composeApp/src/commonMain/kotlin/com/kelson/toucan/domain/models/GameMode.kt)).
Treat them as out of scope for releases.

## Requirements

- JDK 17
- Android Studio (recent stable) with Android SDK 36
- For iOS: macOS with **Xcode 26 or later** (the App Store requires the iOS 26 SDK for uploads)

Versions are pinned in [`gradle/libs.versions.toml`](gradle/libs.versions.toml)
(Kotlin, Compose Multiplatform, AGP, Ktor, ...). Gradle itself is pinned by the wrapper.

## Build and run

```shell
# Android debug build
./gradlew :composeApp:assembleDebug

# Run the shared + Android unit tests
./gradlew :composeApp:testDebugUnitTest

# Run the tests on the iOS simulator (macOS only)
./gradlew :composeApp:iosSimulatorArm64Test
```

iOS: open [`iosApp/`](iosApp) in Xcode and run the `iosApp` scheme. The first build compiles the
shared Kotlin framework (`ToucanKMP`), which takes a while. See
[docs/setup/ios-setup-guide.md](docs/setup/ios-setup-guide.md) for the project wiring.

### Release builds

Release signing secrets are **not** stored in the repo. See
[docs/release/RELEASING.md](docs/release/RELEASING.md) for the Gradle properties to set, the
version-bump checklist and store submission notes.

## Project layout

```
composeApp/src/
  commonMain/   Shared code: domain, data, networking, UI (Compose), decks (composeResources)
  androidMain/  Android actuals: sensors, haptics, billing, service discovery, manifest
  iosMain/      iOS actuals: CoreMotion, StoreKit, Bonjour, permissions
  commonTest/   Shared tests
iosApp/         Thin Xcode host app that embeds the shared framework
docs/           Architecture, multiplayer protocol, content guides, release notes
```

Start with [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for how the pieces fit, then
[docs/architecture/multiplayer.md](docs/architecture/multiplayer.md) if you are touching
networking. The full index is in [docs/README.md](docs/README.md).

## Multiplayer in one paragraph

One phone hosts (it runs a small WebSocket server); the others discover it over mDNS/Bonjour and
join. Everyone must be on the **same local network**. If discovery is blocked (guest WiFi,
client isolation), players can join by typing the host's IP address. Dropped players get a short
grace period and can resume their seat automatically. Details in
[docs/architecture/multiplayer.md](docs/architecture/multiplayer.md).

## Adding content

Decks are JSON files under `composeApp/src/commonMain/composeResources/files/decks/<mode>/`.
See [docs/content/deck-development-guide.md](docs/content/deck-development-guide.md) and
[docs/content/deck-json-schemas.md](docs/content/deck-json-schemas.md).
