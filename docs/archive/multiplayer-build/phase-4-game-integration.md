# Phase 4: Game Integration

**Status:** Complete
**Branch:** `feature/multiplayer-network`
**Date:** January 2025

---

## Overview

Phase 4 integrates the multiplayer network layer with actual gameplay. The key design principle is:

**The existing `GameEngine` stays untouched.** A new `MultiplayerGameEngine` wraps it on the host side and broadcasts state to clients.

```
┌─────────────────┐                    ┌─────────────────┐
│       HOST      │                    │      CLIENT     │
│                 │                    │                 │
│  GameEngine     │  ──PromptSync───►  │ MultiplayerGame │
│       ↓         │                    │ Client          │
│ DrinkModeHandler│                    │       ↓         │
│       ↓         │  ◄──PlayerAction── │ sendAction()    │
│ MultiplayerGame │                    │                 │
│ Engine          │                    │                 │
└─────────────────┘                    └─────────────────┘
```

---

## Architecture

### Layer Separation

```
domain/
├── engine/
│   └── GameEngine.kt              # EXISTING - untouched
└── multiplayer/
    ├── GameModeHandler.kt         # Interface for mode-specific logic
    ├── MultiplayerGameEngine.kt   # Host-side coordinator
    ├── MultiplayerGameClient.kt   # Client-side receiver
    └── handlers/
        └── DrinkModeHandler.kt    # Wraps GameEngine for network
```

### How It Works

1. **Host starts game** → Creates `DrinkModeHandler` with `GameEngine`
2. **Host creates `MultiplayerGameEngine`** → Wraps handler, connects to server
3. **MultiplayerGameEngine.startGame()** → Calls handler.onStart(), broadcasts result
4. **Any player taps "Next"** → Sends `PlayerAction` to host
5. **Host receives action** → Calls handler.onAction(), broadcasts new state
6. **Clients receive `PromptSync`** → Update UI with new GameState

---

## File Structure

```
composeApp/src/commonMain/kotlin/com/kelson/toucan/
├── domain/
│   ├── engine/
│   │   └── GameEngine.kt              # Existing, untouched
│   └── multiplayer/
│       ├── GameModeHandler.kt         # Handler interface + GameState
│       ├── MultiplayerGameEngine.kt   # Host coordinator
│       ├── MultiplayerGameClient.kt   # Client receiver
│       └── handlers/
│           └── DrinkModeHandler.kt    # ToucanDrink/ItTakesTou handler
├── network/
│   └── messages/
│       └── GameMessage.kt             # Added fields to PromptSync
└── ui/
    ├── navigation/
    │   └── Navigation.kt              # Added MultiplayerGameRoute
    └── screens/
        └── multiplayer/
            └── MultiplayerGameScreen.kt   # Shared game display
```

---

## Key Components

### GameModeHandler Interface

Defines how a game mode integrates with multiplayer:

```kotlin
interface GameModeHandler {
    fun onStart(): GameState
    fun onAction(playerId: String, action: String, data: String?): GameState?
    fun isGameOver(): Boolean
    fun getCurrentState(): GameState
}
```

### GameState

Serializable state broadcast to all players:

```kotlin
@Serializable
data class GameState(
    val promptText: String,
    val promptType: String,
    val playerNames: List<String> = emptyList(),
    val isVirusCure: Boolean = false,
    val activeVirusCount: Int = 0,
    val hasMinigameSecondary: Boolean = false,
    val isMinigameSecondary: Boolean = false,
    val isGameOver: Boolean = false,
    val gameOverReason: String? = null,
    val metadata: Map<String, String> = emptyMap()
)
```

### MultiplayerGameEngine (Host)

Coordinates network and game logic:

```kotlin
class MultiplayerGameEngine(
    private val server: ToucanServer,
    private val handler: GameModeHandler,
    private val scope: CoroutineScope
) {
    val gameState: StateFlow<GameState?>

    fun startGame()
    fun onPlayerAction(playerId: String, action: String, data: String?)
    fun nextTurn(playerId: String)
    fun endGame(reason: String)
    fun startListening()
}
```

### MultiplayerGameClient (Client)

Receives state and sends actions:

```kotlin
class MultiplayerGameClient(
    private val client: ToucanClient,
    private val scope: CoroutineScope
) {
    val gameState: StateFlow<GameState?>
    val isGameOver: StateFlow<Boolean>

    fun startListening()
    fun sendAction(action: String, data: String?)
    fun requestNextTurn()
}
```

### DrinkModeHandler

Wraps existing GameEngine for ToucanDrink/ItTakesTou:

```kotlin
class DrinkModeHandler(
    private val engine: GameEngine
) : GameModeHandler {

    override fun onStart(): GameState {
        val result = engine.startGame()
        return result.toGameState()
    }

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        return when (action) {
            GameActions.NEXT -> engine.nextPrompt()?.toGameState()
            else -> null
        }
    }
}
```

---

## Message Flow

### Game Start

```
Host                              Server                           Clients
  │                                  │                                 │
  │  startGame()                     │                                 │
  │ ─────────────────────────────────>                                 │
  │                                  │                                 │
  │  handler.onStart()               │                                 │
  │ <────────────────────────────────│                                 │
  │                                  │                                 │
  │  broadcast(PromptSync)           │  PromptSync                     │
  │ ─────────────────────────────────> ─────────────────────────────────>
  │                                  │                                 │
  │                                  │  Client shows prompt            │
```

### Next Turn (from Client)

```
Client                            Server                             Host
  │                                  │                                 │
  │  requestNextTurn()               │                                 │
  │ ─────────────────────────────────>                                 │
  │                                  │                                 │
  │  PlayerAction("next")            │  MessageReceived                │
  │ ─────────────────────────────────> ─────────────────────────────────>
  │                                  │                                 │
  │                                  │  handler.onAction("next")       │
  │                                  │ <────────────────────────────────│
  │                                  │                                 │
  │  PromptSync                      │  broadcast(PromptSync)          │
  │ <───────────────────────────────── <────────────────────────────────│
  │                                  │                                 │
  │  Update UI                       │                                 │
```

---

## Adding New Game Modes

To add multiplayer support for a new game mode:

### 1. Create Handler

```kotlin
class TriviaModeHandler(
    private val engine: TriviaEngine
) : GameModeHandler {

    override fun onStart(): GameState {
        return GameState(
            promptText = "Select a category",
            promptType = "trivia_board",
            metadata = mapOf("board" to engine.getBoardJson())
        )
    }

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        return when (action) {
            "select_question" -> {
                val question = engine.selectQuestion(data!!)
                GameState(promptText = question.text, promptType = "question")
            }
            "reveal_answer" -> {
                GameState(promptText = engine.currentAnswer, promptType = "answer")
            }
            "award_points" -> {
                engine.awardPoints(playerId, data!!.toInt())
                GameState(promptText = "Points awarded", promptType = "board")
            }
            else -> null
        }
    }
}
```

### 2. Register Handler

```kotlin
fun createHandler(gameMode: GameMode, deck: PromptDeck, players: List<String>): GameModeHandler {
    return when (gameMode) {
        GameMode.ToucanDrink, GameMode.ItTakesTou ->
            DrinkModeHandler(GameEngine(deck, players))
        GameMode.ToucanTrivia ->
            TriviaModeHandler(TriviaEngine(deck))
        // Add new modes here
    }
}
```

---

## Common Actions

Pre-defined action constants in `GameActions`:

| Action | Use Case |
|--------|----------|
| `NEXT` | Advance to next prompt/turn |
| `READY` | Signal ready for next phase |
| `BUZZ` | Buzz in (trivia) |
| `VOTE` | Submit a vote |
| `SELECT` | Select an option |
| `SKIP` | Skip current prompt |
| `CORRECT` | Mark answer correct |
| `INCORRECT` | Mark answer incorrect |

---

## UI Integration

### MultiplayerGameScreen

Shared screen for both host and client:

```kotlin
@Composable
fun MultiplayerGameScreen(
    gameState: GameState?,
    playerCount: Int,
    isHost: Boolean,
    onNextTurn: () -> Unit,
    onExit: () -> Unit
)
```

The caller wires `onNextTurn` differently:
- **Host:** Calls `MultiplayerGameEngine.nextTurn()`
- **Client:** Calls `MultiplayerGameClient.requestNextTurn()`

---

## PromptSync Message Updates

Added fields for full game state synchronization:

```kotlin
data class PromptSync(
    val promptText: String,
    val promptType: String,
    val targetPlayerIds: List<String> = emptyList(),
    val promptIndex: Int = 0,
    // New fields:
    val isVirusCure: Boolean = false,
    val activeVirusCount: Int = 0,
    val hasMinigameSecondary: Boolean = false,
    val isMinigameSecondary: Boolean = false,
    val metadata: Map<String, String> = emptyMap()
)
```

---

## What's Next

### Remaining Integration Work

1. **Wire up App.kt** - Connect MultiplayerGameRoute to actual screens
2. **Update LobbyViewModel** - Create engine/client instances when game starts
3. **Handle reconnection** - Send current state to reconnecting players
4. **Add more handlers** - TriviaHandler, CharadesHandler, DiscussHandler

### Future Enhancements

- Player disconnect handling mid-game
- Spectator mode
- Game pause/resume
- Results screen with network sync

---

## Testing

### Host Flow
1. Start as host from HostLobbyScreen
2. Players join and ready up
3. Host taps "Start Game"
4. MultiplayerGameEngine broadcasts first prompt
5. Anyone taps → next prompt broadcasts

### Client Flow
1. Join lobby from JoinLobbyScreen
2. Mark ready in LobbyWaitingScreen
3. Host starts game
4. Client receives PromptSync, shows prompt
5. Client taps → sends PlayerAction → receives new PromptSync

---

## API Reference

### GameModeHandler

| Method | Description |
|--------|-------------|
| `onStart()` | Called when game starts, returns initial state |
| `onAction(playerId, action, data)` | Handle player action, return new state |
| `isGameOver()` | Check if game has ended |
| `getCurrentState()` | Get current state (for reconnection) |

### MultiplayerGameEngine

| Method | Description |
|--------|-------------|
| `startGame()` | Start game and broadcast initial state |
| `onPlayerAction(...)` | Process action and broadcast result |
| `nextTurn(playerId)` | Shorthand for "next" action |
| `endGame(reason)` | End game prematurely |
| `startListening()` | Begin listening for server events |

### MultiplayerGameClient

| Method | Description |
|--------|-------------|
| `startListening()` | Begin listening for game messages |
| `sendAction(action, data)` | Send action to host |
| `requestNextTurn()` | Send "next" action |
| `buzz()` | Send "buzz" action |
| `vote(targetId)` | Send "vote" action |
| `select(selection)` | Send "select" action |
