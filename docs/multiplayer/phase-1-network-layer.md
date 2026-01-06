# Phase 1: Network Layer Implementation

**Status:** Complete
**Branch:** `feature/multiplayer-network`
**Date:** January 2025

---

## Overview

Phase 1 establishes the foundational network layer for Toucan multiplayer. This includes:
- WebSocket server that can run on any device (Android or iOS)
- WebSocket client for connecting to game lobbies
- Message protocol for all game communication
- Unit tests for message serialization

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Network Module                           │
│                                                             │
│  ┌─────────────────┐          ┌─────────────────┐          │
│  │  ToucanServer   │          │  ToucanClient   │          │
│  │                 │          │                 │          │
│  │  - WebSocket    │◄────────►│  - WebSocket    │          │
│  │  - Player mgmt  │   JSON   │  - Auto-reconnect│         │
│  │  - Broadcasts   │          │  - State flows   │          │
│  └─────────────────┘          └─────────────────┘          │
│           │                            │                    │
│           └──────────┬─────────────────┘                    │
│                      ▼                                      │
│           ┌─────────────────┐                               │
│           │  GameMessage    │                               │
│           │  (sealed class) │                               │
│           │                 │                               │
│           │  - Lobby msgs   │                               │
│           │  - Game msgs    │                               │
│           │  - System msgs  │                               │
│           └─────────────────┘                               │
│                      │                                      │
│                      ▼                                      │
│           ┌─────────────────┐                               │
│           │MessageSerializer│                               │
│           │                 │                               │
│           │  JSON encode/   │                               │
│           │  decode         │                               │
│           └─────────────────┘                               │
└─────────────────────────────────────────────────────────────┘
```

---

## File Structure

```
composeApp/src/commonMain/kotlin/com/kelson/toucan/network/
├── ToucanServer.kt           # WebSocket server implementation
├── ToucanClient.kt           # WebSocket client implementation
└── messages/
    ├── Player.kt             # Player data model
    ├── GameMessage.kt        # Sealed class message hierarchy
    └── MessageSerializer.kt  # JSON serialization utilities
```

---

## Key Components

### ToucanServer

The server can run on any device using Ktor's CIO engine.

```kotlin
val server = ToucanServer(
    port = 8080,
    lobbyName = "Kelson's Party",
    maxPlayers = 8
)

// Start the server
server.start()

// React to events
server.events.collect { event ->
    when (event) {
        is ServerEvent.PlayerJoined -> updateUI(event.player)
        is ServerEvent.GameStarting -> navigateToGame()
    }
}

// Broadcast to all players
server.broadcast(GameMessage.PromptSync(
    promptText = "%s, drink 3 sips!",
    promptType = "normal",
    targetPlayerIds = listOf("player_123")
))

// Stop when done
server.stop()
```

**Key Features:**
- Runs on Android AND iOS (CIO engine)
- Manages player connections automatically
- Handles join/leave/kick operations
- Exposes `lobbyState` as a StateFlow for UI binding
- Emits `ServerEvent` for game logic to react to

### ToucanClient

The client connects to any ToucanServer on the network.

```kotlin
val client = ToucanClient()

// Connect to server
val success = client.connect("192.168.1.100", 8080)
if (success) {
    client.joinLobby("MyName", "toucan")
}

// Monitor lobby state
client.lobbyState.collect { state ->
    state?.let { updatePlayerList(it.players) }
}

// Monitor all messages
client.messages.collect { message ->
    when (message) {
        is GameMessage.PromptSync -> showPrompt(message.promptText)
        is GameMessage.GameStarting -> showCountdown(message.countdown)
    }
}

// Toggle ready state
client.setReady(true)

// Disconnect when done
client.disconnect()
```

**Key Features:**
- Automatic reconnection support
- StateFlows for connection state, lobby state, and player ID
- Helper methods: `isHost()`, `getMyPlayer()`
- Handles ping/pong automatically

### GameMessage Protocol

All communication uses a sealed class hierarchy serialized as JSON.

| Category | Messages |
|----------|----------|
| **Lobby** | `JoinRequest`, `PlayerJoined`, `PlayerLeft`, `LobbyState`, `ReadyToggle`, `PlayerReadyChanged` |
| **Game Control** | `StartGame`, `GameStarting`, `GameStarted`, `GameEnded` |
| **Game State** | `PromptSync`, `PlayerAction`, `NextTurn` |
| **System** | `Error`, `Ping`, `Pong`, `Welcome` |

**Example JSON:**
```json
{
  "type": "prompt_sync",
  "promptText": "%s and %s, thumb wrestle!",
  "promptType": "normal",
  "targetPlayerIds": ["player_123", "player_456"],
  "promptIndex": 5
}
```

---

## Dependencies Added

```toml
# gradle/libs.versions.toml
ktor = "3.0.3"
kotlinx-coroutines = "1.9.0"

# Libraries
ktor-server-core
ktor-server-cio
ktor-server-websockets
ktor-server-content-negotiation
ktor-client-core
ktor-client-cio
ktor-client-websockets
ktor-client-content-negotiation
ktor-serialization-json
kotlinx-coroutines-core
kotlinx-coroutines-test
```

---

## Testing

### Unit Tests

Located at: `composeApp/src/commonTest/kotlin/com/kelson/toucan/network/MessageSerializerTest.kt`

Tests cover:
- All message types serialize/deserialize correctly
- Type discriminator is included in JSON
- Enums serialize with correct values
- Edge cases (empty lists, special characters, null values)
- Invalid JSON handling

Run tests via Android:
```bash
./gradlew :composeApp:testDebugUnitTest
```

### Manual Testing

1. **Same Machine (Emulators):**
   - Run iOS Simulator with server
   - Run Android Emulator with client
   - Use `adb reverse tcp:8080 tcp:8080` for Android to reach localhost

2. **Physical Devices:**
   - Connect to same WiFi network
   - Host gets IP from device settings
   - Client enters host IP manually (for now)

---

## What's Next: Phase 2

Phase 2 will add service discovery so players can find lobbies automatically:
- Integrate `dns-sd-kt` library
- Implement `ServiceDiscovery` wrapper
- Add platform permissions (Android Manifest, iOS Info.plist)
- Build discovery UI

---

## Troubleshooting

### iOS: "Address already in use"
The CIO engine on iOS needs `reuseAddress = true`. This is already configured in `ToucanServer`.

### Android Emulator: Can't connect to localhost
Android emulator uses a virtual network. Use:
- `10.0.2.2` to reach host machine
- Or run `adb reverse tcp:8080 tcp:8080`

### Connection drops immediately
Check that both devices are on the same network and no firewall is blocking port 8080.

---

## API Reference

### ToucanServer

| Method | Description |
|--------|-------------|
| `start(wait: Boolean)` | Start the WebSocket server |
| `stop()` | Stop server and disconnect all players |
| `broadcast(message)` | Send message to all connected players |
| `sendTo(playerId, message)` | Send message to specific player |
| `kickPlayer(playerId)` | Remove player from lobby |
| `getPlayerCount()` | Get current number of connected players |
| `isRunning()` | Check if server is running |

| Property | Type | Description |
|----------|------|-------------|
| `lobbyState` | `StateFlow<LobbyState>` | Current lobby state |
| `events` | `SharedFlow<ServerEvent>` | Server events for game logic |

### ToucanClient

| Method | Description |
|--------|-------------|
| `connect(host, port)` | Connect to a server |
| `disconnect()` | Disconnect from server |
| `joinLobby(name, avatar)` | Join lobby with player info |
| `setReady(isReady)` | Toggle ready state |
| `startGame(gameMode, deckId)` | Request game start (host only) |
| `nextTurn()` | Request next turn (host only) |
| `sendAction(action, data)` | Send player action |
| `send(message)` | Send any message |
| `reconnect()` | Reconnect to last server |
| `isConnected()` | Check connection status |
| `isHost()` | Check if we are the host |
| `getMyPlayer()` | Get our Player object |

| Property | Type | Description |
|----------|------|-------------|
| `connectionState` | `StateFlow<ConnectionState>` | Connection status |
| `messages` | `SharedFlow<GameMessage>` | All incoming messages |
| `lobbyState` | `StateFlow<LobbyState?>` | Current lobby state |
| `playerId` | `StateFlow<String?>` | Our assigned player ID |
