# Toucan Multiplayer Network Architecture

## Executive Summary

This document outlines the technical architecture for adding local network multiplayer to Toucan. The design enables any device (Android or iOS) to host a game lobby that other devices on the same WiFi network can discover and join.

---

## Key Findings from Research

### What's Possible

| Component | Technology | Cross-Platform Support |
|-----------|------------|----------------------|
| **Embedded Server** | Ktor Server + CIO Engine | Android, iOS, Desktop |
| **WebSocket Client** | Ktor Client | Android, iOS, Desktop |
| **Service Discovery** | dns-sd-kt library | Android (NSD), iOS (Bonjour) |
| **Serialization** | kotlinx.serialization | All KMP targets |

### Critical Insight: Ktor Server Works on iOS!

Contrary to common belief, Ktor server CAN run on iOS using the CIO (Coroutine-based I/O) engine. This means **any device can be the host** - not just Android.

```kotlin
// Works on both Android AND iOS
embeddedServer(CIO, port = 8080) {
    install(WebSockets)
    // game logic
}.start()
```

**iOS Caveat:** Must set `reuseAddress = true` to avoid port binding issues.

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      LOCAL NETWORK                          │
│                                                             │
│  ┌─────────────┐      ┌─────────────┐      ┌─────────────┐ │
│  │   HOST      │      │   PLAYER    │      │   PLAYER    │ │
│  │  (Any OS)   │      │  (Any OS)   │      │  (Any OS)   │ │
│  │             │      │             │      │             │ │
│  │ ┌─────────┐ │      │ ┌─────────┐ │      │ ┌─────────┐ │ │
│  │ │  Ktor   │ │◄────►│ │  Ktor   │ │      │ │  Ktor   │ │ │
│  │ │ Server  │ │  WS  │ │ Client  │ │      │ │ Client  │ │ │
│  │ └─────────┘ │      │ └─────────┘ │      │ └─────────┘ │ │
│  │      │      │      │      ▲      │      │      ▲      │ │
│  │      ▼      │      │      │      │      │      │      │ │
│  │ ┌─────────┐ │      │      │      │      │      │      │ │
│  │ │ dns-sd  │ │ mDNS │      │      │      │      │      │ │
│  │ │broadcast│ │─────►│  discover   │      │  discover   │ │
│  │ └─────────┘ │      │             │      │             │ │
│  └─────────────┘      └─────────────┘      └─────────────┘ │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### Communication Flow

1. **Host creates lobby** → Starts Ktor WebSocket server on port 8080
2. **Host broadcasts presence** → Uses dns-sd-kt to announce `_toucan._tcp` service
3. **Players discover lobbies** → dns-sd-kt finds all `_toucan._tcp` services on network
4. **Players connect** → Ktor WebSocket client connects to host's IP:port
5. **Game state syncs** → Host broadcasts game events via WebSocket to all clients

---

## Module Structure

```
shared/
├── network/
│   ├── ToucanServer.kt          # Ktor embedded server (host)
│   ├── ToucanClient.kt          # Ktor WebSocket client (player)
│   ├── ServiceDiscovery.kt      # dns-sd-kt wrapper
│   ├── messages/
│   │   ├── GameMessage.kt       # Sealed class for all messages
│   │   ├── LobbyMessage.kt      # Join, leave, ready, etc.
│   │   └── GameStateMessage.kt  # Game-specific state updates
│   └── LobbyManager.kt          # Manages connected players
```

---

## Message Protocol

All messages are JSON-serialized using kotlinx.serialization.

```kotlin
@Serializable
sealed class GameMessage {
    // Lobby messages
    @Serializable data class PlayerJoined(val player: Player) : GameMessage()
    @Serializable data class PlayerLeft(val playerId: String) : GameMessage()
    @Serializable data class LobbyState(val players: List<Player>, val hostId: String) : GameMessage()
    @Serializable data class GameStarting(val countdown: Int) : GameMessage()

    // Game messages
    @Serializable data class PromptSync(val prompt: String, val targetPlayers: List<String>) : GameMessage()
    @Serializable data class PlayerAction(val playerId: String, val action: String) : GameMessage()
    @Serializable data class GameOver(val results: GameResults) : GameMessage()
}

@Serializable
data class Player(
    val id: String,           // UUID
    val name: String,
    val avatar: String,       // Animal persona
    val isHost: Boolean = false,
    val isReady: Boolean = false
)
```

---

## Service Discovery Details

### Registering a Lobby (Host)

```kotlin
class ToucanServiceDiscovery {
    private var netService: NetService? = null

    suspend fun registerLobby(lobbyName: String, port: Int) {
        netService = createNetService(
            type = "_toucan._tcp",
            name = lobbyName
        ) {
            this.port = port
            txt = mapOf(
                "version" to "1.0",
                "gameMode" to "party",
                "playerCount" to "1"
            )
        }
        netService?.register()
    }

    fun unregisterLobby() {
        netService?.unregister()
        netService = null
    }
}
```

### Discovering Lobbies (Player)

```kotlin
fun discoverLobbies(): Flow<List<ToucanLobby>> =
    discoverServices("_toucan._tcp")
        .map { events ->
            events.filterIsInstance<DiscoveryEvent.Resolved>()
                .map { event ->
                    ToucanLobby(
                        name = event.service.name,
                        host = event.service.host,
                        port = event.service.port,
                        playerCount = event.service.txt["playerCount"]?.toInt() ?: 0
                    )
                }
        }
```

---

## Platform Permissions

### Android (AndroidManifest.xml)
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
<uses-permission android:name="android.permission.CHANGE_WIFI_MULTICAST_STATE" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### iOS (Info.plist)
```xml
<key>NSLocalNetworkUsageDescription</key>
<string>Toucan uses local network to connect with other players</string>
<key>NSBonjourServices</key>
<array>
    <string>_toucan._tcp</string>
</array>
```

---

## Testing Strategy

### 1. Unit Tests (No Network)
- Test message serialization/deserialization
- Test game state logic
- Mock network layer with in-memory transport

### 2. Integration Tests (Single Machine)

**Desktop JVM Tests:**
```kotlin
@Test
fun `host and client can exchange messages`() = runTest {
    // Start server on localhost
    val server = ToucanServer(port = 8080)
    server.start()

    // Connect client
    val client = ToucanClient("localhost", 8080)
    client.connect()

    // Test message exchange
    client.send(GameMessage.PlayerJoined(testPlayer))

    // Verify server received message
    val received = server.messages.first()
    assertEquals(testPlayer, (received as GameMessage.PlayerJoined).player)

    client.disconnect()
    server.stop()
}
```

### 3. Emulator Testing

| Scenario | Setup | Notes |
|----------|-------|-------|
| iOS Sim → iOS Sim | Both use `localhost` | Works out of the box |
| Android Emu → Android Emu | Use `10.0.2.2` redirection | Requires `adb reverse` |
| iOS Sim → Android Emu | Host on Mac, connect via Mac's IP | Both access host machine |
| Android Emu → iOS Sim | Same as above | Use Mac's local IP |

**Recommended Test Setup:**
```bash
# Terminal 1: Run iOS Simulator with host
# Terminal 2: Run Android Emulator with client

# On Android emulator, redirect port:
adb reverse tcp:8080 tcp:8080

# Now Android can connect to localhost:8080 which reaches Mac
```

### 4. Physical Device Testing
- Connect all devices to same WiFi network
- Service discovery will find lobbies automatically
- This is the only way to fully test mDNS discovery

---

## Implementation Phases

### Phase 1: Core Network Layer
1. Add Ktor server/client dependencies
2. Implement `ToucanServer` with WebSocket support
3. Implement `ToucanClient` with reconnection logic
4. Define message protocol with sealed classes
5. Write unit tests for serialization

### Phase 2: Service Discovery
1. Add dns-sd-kt dependency
2. Implement `ServiceDiscovery` wrapper
3. Add platform permissions
4. Test discovery on physical devices

### Phase 3: Lobby System
1. Create `LobbyManager` for player tracking
2. Build Lobby UI screens (Host/Join)
3. Implement player ready states
4. Handle disconnections gracefully

### Phase 4: Game Integration
1. Adapt existing game modes to use network
2. Sync game state across all clients
3. Handle host migration (stretch goal)

---

## Dependencies to Add

```kotlin
// build.gradle.kts - commonMain
implementation("io.ktor:ktor-server-core:2.3.7")
implementation("io.ktor:ktor-server-cio:2.3.7")
implementation("io.ktor:ktor-server-websockets:2.3.7")
implementation("io.ktor:ktor-client-core:2.3.7")
implementation("io.ktor:ktor-client-cio:2.3.7")
implementation("io.ktor:ktor-client-websockets:2.3.7")
implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.7")

// Service Discovery
implementation("com.appstractive:dns-sd-kt:0.2.0")
```

---

## Risk Assessment

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| iOS App Store rejection for local network | Low | High | Clear privacy descriptions, legitimate use case |
| Firewall blocks connections | Medium | Medium | Fallback to manual IP entry |
| mDNS discovery unreliable | Medium | Low | Manual IP entry as backup |
| Host disconnects mid-game | High | High | Implement host migration or graceful end |
| Message ordering issues | Medium | Medium | Sequence numbers, state reconciliation |

---

## Open Questions

1. **Host Migration:** If the host disconnects, should another player become host automatically?
2. **Guest Mode:** Should non-app users be able to join via web browser?
3. **Persistence:** Should lobby state survive app backgrounding?
4. **Maximum Players:** What's the reasonable limit for WebSocket connections on mobile?

---

## Sources

- [Ktor Native Server Documentation](https://ktor.io/docs/server-native.html)
- [dns-sd-kt GitHub](https://github.com/Appstractive/dns-sd-kt)
- [Android Emulator Networking](https://developer.android.com/studio/run/emulator-networking)
- [iOS Simulator vs Android Emulator Networking](https://dev.to/sskinfinite/understanding-localhost-networking-in-ios-simulator-vs-android-emulator-5ekb)
