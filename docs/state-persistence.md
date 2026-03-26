# State Persistence & Lifecycle Management

## Problem

When the app goes to the background or the screen turns off on Android, the activity can be destroyed and recreated by the system. This causes several issues:

1. **ViewModels are recreated** - Any state stored in ViewModels is lost
2. **Network connections are dropped** - Multiplayer game connections (ToucanServer/ToucanClient) are lost
3. **Game state is reset** - Active games are interrupted and players must restart

This is especially problematic for **multiplayer games** where:
- The host's server is shut down, disconnecting all players
- Clients lose their connection and can't rejoin
- All game progress is lost

## Solution: Singleton Pattern for Multiplayer State

### LobbyViewModel Singleton

The `LobbyViewModel` is converted to a **singleton** to ensure multiplayer state survives across lifecycle events:

```kotlin
val lobbyViewModel = LobbyViewModel.getInstance()
```

**Why Singleton?**
- Survives activity recreation (screen rotation, backgrounding)
- Maintains network connections (ToucanServer/ToucanClient)
- Preserves game state (player list, lobby info, game engine)
- Single source of truth for multiplayer state across the app

**Lifecycle:**
- Created on first access
- Persists until app process is killed
- Can be manually reset with `LobbyViewModel.resetInstance()`

### Network Connection Resilience

The ToucanServer and ToucanClient connections are:
- Stored in the singleton LobbyViewModel
- Not recreated on activity recreation
- Maintain their TCP connections and state
- Continue running even when the activity is in background

### Usage in App

**Before (loses state on background):**
```kotlin
val lobbyViewModel = remember { LobbyViewModel() }
```

**After (survives backgrounding):**
```kotlin
val lobbyViewModel = remember { LobbyViewModel.getInstance() }
```

## Other ViewModels

Single-player game ViewModels (GameViewModel, CharadesViewModel, etc.) are **not singletons** because:
- Games can be restarted from deck selection
- No network connections to maintain
- Simpler to recreate than persist complex game state
- Users expect games to restart after long backgrounding

However, these ViewModels are scoped to their screen composables, so they survive:
- Short backgrounding (< 30 seconds typically)
- Screen rotation (as long as the NavHost persists)

If longer persistence is needed for single-player, consider:
1. Saving game state to DataStore/SharedPreferences
2. Implementing a repository pattern similar to PlayerRepository
3. Using SavedStateHandle (Android-specific)

## Testing State Persistence

To verify multiplayer state survives:

1. **Start hosting a multiplayer lobby**
2. **Turn off screen** (lock device)
3. **Wait 10-30 seconds**
4. **Turn on screen** (unlock device)
5. **Verify:** Lobby is still active, players still connected

To verify it works during gameplay:

1. **Start a multiplayer game**
2. **Background the app** (home button or switch apps)
3. **Wait 10-30 seconds**
4. **Return to app**
5. **Verify:** Game continues, connections maintained

## Known Limitations

1. **Process death** - If Android kills the app process entirely, state is still lost. This typically happens after hours in background or under extreme memory pressure.

2. **Network timeout** - If backgrounded for too long (several minutes), network connections may timeout at the OS level.

3. **Platform differences** - iOS has different lifecycle behaviors. The singleton pattern works on both platforms, but iOS may be more aggressive about suspending apps.

## Future Improvements

1. **State serialization** - Serialize game state to disk for full recovery
2. **Reconnection logic** - Automatic reconnection for clients after network drops
3. **State restoration callbacks** - Allow games to save/restore their specific state
4. **Background keepalive** - Request background execution permissions to maintain connections (with user permission)
