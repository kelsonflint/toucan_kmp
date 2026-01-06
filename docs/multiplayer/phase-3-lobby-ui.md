# Phase 3: Lobby UI Implementation

**Status:** Complete
**Branch:** `feature/multiplayer-network`
**Date:** January 2025

---

## Overview

Phase 3 adds the user interface for multiplayer lobbies. Players can now:
- Host a game lobby from the home screen
- Join existing lobbies via discovery or manual IP entry
- See other players and their ready status
- Mark themselves as ready
- Start the game when all players are ready (host only)

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      UI Layer                                │
│                                                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │
│  │MultiplayerMenu  │  │  HostLobby      │  │ JoinLobby   │ │
│  │Screen           │  │  Screen         │  │ Screen      │ │
│  │                 │  │                 │  │             │ │
│  │ - Host Game     │  │ - Create lobby  │  │ - Discovery │ │
│  │ - Join Game     │  │ - Player list   │  │ - Manual IP │ │
│  └────────┬────────┘  │ - Start button  │  │ - Join      │ │
│           │           └────────┬────────┘  └──────┬──────┘ │
│           │                    │                   │        │
│           └────────────────────┼───────────────────┘        │
│                                ▼                            │
│                    ┌─────────────────────┐                  │
│                    │   LobbyWaiting      │                  │
│                    │   Screen            │                  │
│                    │                     │                  │
│                    │ - Player list       │                  │
│                    │ - Ready toggle      │                  │
│                    │ - Wait for start    │                  │
│                    └─────────────────────┘                  │
│                                │                            │
│                                ▼                            │
│                    ┌─────────────────────┐                  │
│                    │   LobbyViewModel    │                  │
│                    │                     │                  │
│                    │ - Host state        │                  │
│                    │ - Join state        │                  │
│                    │ - Waiting state     │                  │
│                    └─────────────────────┘                  │
└─────────────────────────────────────────────────────────────┘
```

---

## File Structure

```
composeApp/src/commonMain/kotlin/com/kelson/toucan/
├── ui/
│   ├── navigation/
│   │   └── Navigation.kt              # Added multiplayer routes
│   ├── screens/
│   │   ├── HomeScreen.kt              # Added Multiplayer button
│   │   └── multiplayer/
│   │       ├── MultiplayerMenuScreen.kt   # Host vs Join selection
│   │       ├── HostLobbyScreen.kt         # Host creates and manages lobby
│   │       ├── JoinLobbyScreen.kt         # Client discovers/joins lobbies
│   │       └── LobbyWaitingScreen.kt      # Client waiting room
│   └── viewmodel/
│       └── multiplayer/
│           └── LobbyViewModel.kt      # State management for all lobby screens
└── App.kt                             # Added navigation for multiplayer routes
```

---

## Navigation Flow

```
HomeScreen
    │
    ├── "Start Game" → GameModeSelectionScreen (existing flow)
    │
    └── "Multiplayer" → MultiplayerMenuScreen
                            │
                            ├── "Host Game" → HostLobbyScreen
                            │                      │
                            │                      └── Start Game → GameScreen
                            │
                            └── "Join Game" → JoinLobbyScreen
                                                   │
                                                   └── Join → LobbyWaitingScreen
                                                                   │
                                                                   └── Game Starts → GameScreen
```

---

## Key Components

### Navigation Routes

```kotlin
// New routes in Navigation.kt
@Serializable
object MultiplayerMenuRoute

@Serializable
data class HostLobbyRoute(val gameModeId: String)

@Serializable
object JoinLobbyRoute

@Serializable
data class LobbyWaitingRoute(
    val lobbyName: String,
    val hostAddress: String,
    val port: Int
)
```

### LobbyViewModel

Central state management for all multiplayer lobby screens.

**UI States:**

```kotlin
// Host state
sealed class HostLobbyUiState {
    data object Starting : HostLobbyUiState()
    data class Lobby(
        val lobbyName: String,
        val players: List<Player>,
        val allReady: Boolean,
        val canStart: Boolean
    ) : HostLobbyUiState()
    data class Error(val message: String) : HostLobbyUiState()
    data object GameStarting : HostLobbyUiState()
}

// Join state
sealed class JoinLobbyUiState {
    data object Idle : JoinLobbyUiState()
    data object Searching : JoinLobbyUiState()
    data class Found(val lobbies: List<DiscoveredLobby>) : JoinLobbyUiState()
    data class Connecting(val lobbyName: String) : JoinLobbyUiState()
    data class Error(val message: String) : JoinLobbyUiState()
}

// Waiting room state (client)
sealed class WaitingRoomUiState {
    data object Connecting : WaitingRoomUiState()
    data class InLobby(
        val lobbyName: String,
        val players: List<Player>,
        val myPlayer: Player?,
        val isReady: Boolean
    ) : WaitingRoomUiState()
    data class Error(val message: String) : WaitingRoomUiState()
    data object GameStarting : WaitingRoomUiState()
    data object Disconnected : WaitingRoomUiState()
}
```

**Key Methods:**

| Method | Description |
|--------|-------------|
| `startHosting(name, gameMode, maxPlayers)` | Start server and publish discovery |
| `stopHosting()` | Stop server and clean up |
| `startGame(deckId)` | Broadcast game start (host only) |
| `kickPlayer(playerId)` | Remove player from lobby |
| `startDiscovery()` | Begin searching for lobbies |
| `stopDiscovery()` | Stop searching |
| `joinLobby(lobby, playerName)` | Connect to discovered lobby |
| `joinByAddress(host, port, playerName)` | Connect via manual IP |
| `toggleReady()` | Toggle ready state |
| `leaveLobby()` | Disconnect and return to join screen |

### Screen Components

#### MultiplayerMenuScreen
- Two large buttons: "Host Game" and "Join Game"
- Info card explaining how multiplayer works
- Simple, clean entry point

#### HostLobbyScreen
1. **Setup Phase:** Enter lobby name
2. **Lobby Phase:** Shows player list with ready indicators, kick buttons, start button

Features:
- Lobby header with WiFi icon and name
- Player cards showing ready status
- Kick button for each non-host player
- Start button enabled when 2+ players and all ready
- Back button stops server and cleans up

#### JoinLobbyScreen
- Player name input field
- Toggle between discovery view and manual IP entry
- Discovery: Shows list of found lobbies with player count
- Manual: IP address and port text fields
- Refresh button for discovery
- Error handling with retry option

#### LobbyWaitingScreen
- Shows lobby name and "waiting for host" message
- Your status card with ready toggle button
- Full player list with ready indicators
- Leave button to disconnect

---

## Integration Points

### HomeScreen Changes

Added "Multiplayer" button below "Start Game":

```kotlin
OutlinedButton(
    onClick = onMultiplayer,
    // ...
) {
    Icon(Icons.Default.Groups, null)
    Spacer(Modifier.width(8.dp))
    Text("Multiplayer")
}
```

### App.kt Changes

Added `LobbyViewModel` instance and navigation composables for all multiplayer routes.

---

## Known Issues

### dns-sd-kt Version Compatibility

The dns-sd-kt library version 1.0.5 requires Kotlin 2.3.0+. If using Kotlin 2.2.x:
- Android builds will work
- iOS builds will fail with ABI version mismatch

**Solutions:**
1. Downgrade dns-sd-kt to 1.0.4: `dns-sd-kt = "1.0.4"`
2. Or upgrade Kotlin to 2.3.0+

---

## What's Next: Phase 4

Phase 4 will integrate multiplayer with actual gameplay:
- Sync game state across all devices
- Handle turn-based mechanics over network
- Adapt existing game modes for multiplayer
- Handle reconnection during gameplay

---

## API Reference

### LobbyViewModel Properties

| Property | Type | Description |
|----------|------|-------------|
| `hostState` | `StateFlow<HostLobbyUiState>` | Current host lobby state |
| `joinState` | `StateFlow<JoinLobbyUiState>` | Current join/discovery state |
| `waitingState` | `StateFlow<WaitingRoomUiState>` | Current waiting room state |

### Screen Signatures

```kotlin
@Composable
fun MultiplayerMenuScreen(
    onHostGame: () -> Unit,
    onJoinGame: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
)

@Composable
fun HostLobbyScreen(
    gameMode: GameMode,
    viewModel: LobbyViewModel,
    onGameStart: (deckId: String) -> Unit,
    onBack: () -> Unit
)

@Composable
fun JoinLobbyScreen(
    viewModel: LobbyViewModel,
    onJoined: (lobbyName: String, host: String, port: Int) -> Unit,
    onBack: () -> Unit
)

@Composable
fun LobbyWaitingScreen(
    viewModel: LobbyViewModel,
    onGameStart: () -> Unit,
    onLeave: () -> Unit
)
```
