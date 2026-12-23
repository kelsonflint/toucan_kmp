# Phase 2: Service Discovery Implementation

**Status:** Complete
**Branch:** `feature/multiplayer-network`
**Date:** January 2025

---

## Overview

Phase 2 adds automatic lobby discovery using mDNS/Bonjour. Players can now find game lobbies on the local network without manually entering IP addresses.

Key features:
- Automatic lobby discovery via DNS-SD (Bonjour)
- Service publishing for hosts
- Cross-platform support (Android NSD, iOS Bonjour)
- TXT records for lobby metadata

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                  Service Discovery Layer                     │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              ServiceDiscovery                        │   │
│  │                                                      │   │
│  │  - startDiscovery()     - discoveredLobbies (Flow)  │   │
│  │  - stopDiscovery()      - discoveryState (Flow)     │   │
│  │  - publishLobby()       - isPublishing (Flow)       │   │
│  │  - unpublishLobby()                                 │   │
│  └─────────────────────────────────────────────────────┘   │
│                          │                                  │
│                          ▼                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              dns-sd-kt Library                       │   │
│  │                                                      │   │
│  │  Android: NsdManager        iOS: NetService         │   │
│  │  (Network Service Discovery) (Bonjour)              │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## File Structure

```
composeApp/src/
├── commonMain/kotlin/com/kelson/toucan/network/discovery/
│   └── ServiceDiscovery.kt          # Common API and expect declarations
├── androidMain/kotlin/com/kelson/toucan/network/discovery/
│   └── ServiceDiscovery.android.kt  # Android actual implementations
└── iosMain/kotlin/com/kelson/toucan/network/discovery/
    └── ServiceDiscovery.ios.kt      # iOS actual implementations
```

---

## Key Components

### ServiceDiscovery

The main wrapper class that provides a simple API for discovering and publishing lobbies.

```kotlin
val discovery = ServiceDiscovery(coroutineScope)

// Start searching for lobbies
discovery.startDiscovery()

// React to discovered lobbies
discovery.discoveredLobbies.collect { lobbies ->
    lobbies.forEach { lobby ->
        println("Found: ${lobby.name} at ${lobby.host}:${lobby.port}")
    }
}

// Publish your own lobby (as host)
discovery.publishLobby(
    serviceName = "kelson-lobby",
    port = 8080,
    lobbyName = "Kelson's Party",
    playerCount = 3,
    maxPlayers = 8,
    gameMode = "toucan_drink"
)

// Clean up
discovery.dispose()
```

### DiscoveredLobby

Data class containing all information about a discovered lobby:

```kotlin
data class DiscoveredLobby(
    val name: String,       // Display name from TXT record
    val hostName: String,   // mDNS service name
    val host: String,       // IP address
    val port: Int,          // WebSocket port
    val playerCount: Int,   // Current players
    val maxPlayers: Int,    // Maximum players
    val gameMode: String    // Game mode identifier
)
```

### Service Type

All Toucan lobbies are published under the service type:
```
_toucan._tcp
```

### TXT Records

Metadata is transmitted via DNS TXT records:

| Key | Description | Example |
|-----|-------------|---------|
| `name` | Lobby display name | "Kelson's Party" |
| `players` | Current player count | "3" |
| `max` | Maximum players | "8" |
| `mode` | Game mode ID | "toucan_drink" |

---

## Dependencies

```toml
# gradle/libs.versions.toml
dns-sd-kt = "1.0.5"

# Library
dns-sd-kt = { module = "com.appstractive:dns-sd-kt", version.ref = "dns-sd-kt" }
```

**Note:** dns-sd-kt version must be compatible with your Kotlin version. Version 1.0.5 requires Kotlin 2.3.0+. Use version 1.0.4 for Kotlin 2.2.x.

---

## Platform Configuration

### Android

Permissions added to `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
<uses-permission android:name="android.permission.CHANGE_WIFI_MULTICAST_STATE" />
```

### iOS

Entries added to `Info.plist`:

```xml
<key>NSLocalNetworkUsageDescription</key>
<string>Toucan uses your local network to discover and connect to nearby game lobbies for multiplayer games.</string>
<key>NSBonjourServices</key>
<array>
    <string>_toucan._tcp</string>
</array>
```

**Important:** iOS will show a permission dialog the first time the app tries to access the local network.

---

## Integration with Phase 1

Service discovery works alongside the network layer from Phase 1:

```kotlin
// Host flow
val server = ToucanServer(port = 8080, lobbyName = "My Party")
val discovery = ServiceDiscovery(scope)

server.start()
discovery.publishLobby(
    serviceName = "my-party",
    port = 8080,
    lobbyName = server.lobbyName,
    playerCount = server.getPlayerCount(),
    maxPlayers = server.maxPlayers,
    gameMode = "toucan_drink"
)

// Update player count when it changes
server.events.collect { event ->
    if (event is ServerEvent.PlayerJoined || event is ServerEvent.PlayerLeft) {
        discovery.updateLobbyInfo(
            playerCount = server.getPlayerCount(),
            maxPlayers = server.maxPlayers
        )
    }
}

// Client flow
val client = ToucanClient()
val discovery = ServiceDiscovery(scope)

discovery.startDiscovery()
discovery.discoveredLobbies.collect { lobbies ->
    // Show lobbies in UI
    // When user selects one:
    val selected = lobbies.first()
    client.connect(selected.host, selected.port)
    client.joinLobby("PlayerName", "toucan")
}
```

---

## Testing

### Testing Matrix

| Host | Client | Discovery Works? | Notes |
|------|--------|-----------------|-------|
| iOS Simulator | iOS Simulator | Yes | Both use host machine network |
| iOS Simulator | Android Emulator | Limited | See Android Emulator notes |
| iOS Simulator | Physical Android | Yes | Same WiFi required |
| iOS Simulator | Physical iOS | Yes | Same WiFi required |
| Physical iOS | Physical Android | Yes | Same WiFi required |
| Android Emulator | Any | Limited | Multicast issues |

### iOS Simulator Testing

The iOS Simulator shares the host Mac's network stack, making it excellent for testing:

```bash
# Run two simulator instances
# 1. Open Xcode > Window > Devices and Simulators
# 2. Create/use two different simulator devices
# 3. Run the app on both
```

One simulator can host, the other can discover and join.

### Android Emulator Limitations

Android Emulator has known issues with multicast/mDNS:
- The emulator's virtual network may not properly forward multicast packets
- Discovery between two Android emulators often fails
- Discovery from Android emulator to iOS Simulator may work inconsistently

**Workarounds:**
1. Use a physical Android device for testing discovery
2. For development, use manual IP entry (bypass discovery)
3. Test discovery features on physical devices

### Physical Device Testing

This is the most reliable testing method:

1. **Same WiFi Network:** All devices must be on the same network
2. **No AP Isolation:** Some routers isolate clients - disable this feature
3. **5GHz vs 2.4GHz:** Some routers treat these as separate networks

**Steps:**
```
1. Connect all devices to the same WiFi
2. Launch app on Host device
3. Host creates a lobby (starts server + publishes service)
4. Launch app on Client device(s)
5. Client opens "Join Game" screen (starts discovery)
6. Lobby should appear within 1-3 seconds
7. Client taps lobby to connect
```

### Hybrid Testing (Simulator + Physical)

A practical setup for development:

```
┌─────────────────┐     WiFi     ┌─────────────────┐
│  iOS Simulator  │◄───────────►│ Physical Phone  │
│  (on your Mac)  │             │  (any platform) │
└─────────────────┘             └─────────────────┘
        │                               │
        └───── Same Network ────────────┘
```

1. Run host on iOS Simulator (convenient for debugging)
2. Join from physical device (realistic client testing)

### Verifying Discovery Works

Add debug logging to verify discovery:

```kotlin
discovery.discoveryState.collect { state ->
    println("Discovery state: $state")
}

discovery.discoveredLobbies.collect { lobbies ->
    println("Found ${lobbies.size} lobbies:")
    lobbies.forEach { println("  - ${it.name} @ ${it.host}:${it.port}") }
}
```

### Testing Without Discovery

For development when discovery isn't working:

```kotlin
// Bypass discovery - connect directly
val client = ToucanClient()

// iOS Simulator to iOS Simulator: use localhost
client.connect("127.0.0.1", 8080)

// Physical device to Mac: use Mac's IP address
// Find with: ifconfig | grep "inet " | grep -v 127.0.0.1
client.connect("192.168.1.100", 8080)

// Android Emulator to host Mac
client.connect("10.0.2.2", 8080)
```

---

## Troubleshooting

### iOS: "Would Like to Find and Connect to Devices"

This is the local network permission dialog. User must allow it for discovery to work.

### Android: No lobbies found

1. Check that `CHANGE_WIFI_MULTICAST_STATE` permission is granted
2. Ensure both devices are on the same WiFi network
3. Some routers block multicast traffic - try a different network

### Discovery takes too long

mDNS discovery typically takes 1-3 seconds. If it takes longer:
- Check network connectivity
- Ensure no firewall is blocking UDP port 5353 (mDNS)

### Service not publishing

- Verify port is not already in use
- Check that the server is actually running before publishing

---

## API Reference

### ServiceDiscovery

| Method | Description |
|--------|-------------|
| `startDiscovery()` | Begin searching for lobbies |
| `stopDiscovery()` | Stop searching and clear results |
| `publishLobby(...)` | Advertise a lobby on the network |
| `updateLobbyInfo(...)` | Update TXT records for published lobby |
| `unpublishLobby()` | Stop advertising the lobby |
| `dispose()` | Clean up all resources |

| Property | Type | Description |
|----------|------|-------------|
| `discoveredLobbies` | `StateFlow<List<DiscoveredLobby>>` | Currently visible lobbies |
| `discoveryState` | `StateFlow<DiscoveryState>` | Idle, Searching, or Error |
| `isPublishing` | `StateFlow<Boolean>` | Whether we're advertising a lobby |

### DiscoveryState

```kotlin
sealed class DiscoveryState {
    data object Idle : DiscoveryState()
    data object Searching : DiscoveryState()
    data class Error(val message: String) : DiscoveryState()
}
```

---

## What's Next: Phase 3

Phase 3 will build the lobby UI screens:
- Host lobby screen (start server, see players, launch game)
- Join lobby screen (discover lobbies, join, show waiting state)
- Player list with ready states
- Game mode selection for host

---

## References

- [dns-sd-kt GitHub](https://github.com/Appstractive/dns-sd-kt)
- [Apple Bonjour Documentation](https://developer.apple.com/bonjour/)
- [Android NSD Guide](https://developer.android.com/develop/connectivity/wifi/use-nsd)
