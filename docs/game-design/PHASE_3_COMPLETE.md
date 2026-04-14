# Phase 3 Implementation Complete: Wild Card Asymmetric Messaging

**Status**: ✅ **COMPLETE**
**Date**: 2026-04-11
**Build Status**: Compiles successfully

---

## Overview

Phase 3 adds **asymmetric multiplayer features** to Wild Card prompts, enabling secret missions, hidden roles, and social deduction gameplay. This leverages targeted messaging to send different game states to different players simultaneously.

### What Was Added

1. **Targeted Messaging API** - Send custom states to specific players
2. **Wild Card Modes** - Five asymmetric game modes for complex interactions
3. **Secret Missions** - One player gets hidden objective, others see generic prompt
4. **Hidden Roles** - Randomly assign special roles (spy, mole, etc.)
5. **Social Deduction** - Spy games, truth/lie challenges
6. **Example Deck** - 25 Wild Card prompts showcasing all modes

---

## Architecture

### Targeted Messaging

Added three new public methods to `MultiplayerGameEngine`:

```kotlin
/**
 * Send a custom game state to a specific player only.
 */
fun sendToPlayer(playerId: String, state: GameState)

/**
 * Broadcast a game state to all players except the specified ones.
 */
fun broadcastExcept(excludedPlayerIds: List<String>, state: GameState)

/**
 * Send different game states to different players simultaneously.
 */
fun sendAsymmetric(playerStates: Map<String, GameState>)
```

**Helper methods:**
```kotlin
/**
 * Get all connected player IDs.
 */
fun getConnectedPlayerIds(): List<String>

/**
 * Broadcast a game state to all clients (made public for manual control).
 */
fun broadcastState(state: GameState)
```

### Wild Card Modes

Defined in `PartyModeHandler.kt`:

```kotlin
enum class WildCardMode {
    NORMAL,           // Regular wild card, symmetric
    SECRET_MISSION,   // One player gets secret mission, others see generic prompt
    HIDDEN_ROLE,      // One player is assigned special role (spy, mole, etc.)
    SPY_GAME,         // One spy, everyone else tries to find them
    TRUTH_LIE         // Players tell truths/lies, one player judges
}
```

Mode is determined by `metadata["wild_card_mode"]` in the prompt JSON.

---

## Implementation Details

### 1. SECRET_MISSION Mode

**How It Works:**
1. One player is randomly selected (or specified) for the mission
2. That player receives the secret objective
3. Everyone else sees a generic "someone has a mission" prompt
4. The agent must complete their mission without being obvious

**Prompt JSON:**
```json
{
  "type": "wild card",
  "text": "Secret Mission Time!",
  "numTargets": 1,
  "metadata": {
    "wild_card_mode": "secret_mission",
    "secret_text": "SECRET MISSION: Make someone laugh in the next 60 seconds!",
    "public_text": "Someone just received a secret mission. Watch closely..."
  }
}
```

**What Players See:**

**Agent (chosen player):**
> **SECRET MISSION:** Make someone laugh in the next 60 seconds without anyone else realizing you're trying!

**Everyone else:**
> Someone just received a secret mission. Watch closely...

**Code:**
```kotlin
private fun handleSecretMission(engine: MultiplayerGameEngine, baseState: GameState) {
    val missionPlayerId = baseState.playerNames.randomOrNull() ?: return

    // Send secret mission to chosen player
    engine.sendToPlayer(missionPlayerId, GameState(
        promptText = baseState.metadata["secret_text"] ?: "SECRET MISSION: ${baseState.promptText}",
        promptType = "wild_card_secret",
        metadata = mapOf(
            "is_secret_mission" to "true",
            "role" to "agent"
        )
    ))

    // Everyone else sees generic prompt
    engine.broadcastExcept(
        excludedPlayerIds = listOf(missionPlayerId),
        state = GameState(
            promptText = baseState.metadata["public_text"] ?: "Someone has a secret mission...",
            promptType = "wild_card",
            metadata = mapOf(
                "wild_card_mode" to "secret_mission",
                "has_secret_agent" to "true"
            )
        )
    )
}
```

### 2. HIDDEN_ROLE Mode

**How It Works:**
1. One player is randomly assigned a hidden role
2. That player sees their role and instructions
3. Everyone else sees the main prompt about finding/dealing with the role
4. The role player must act out their role without being caught

**Prompt JSON:**
```json
{
  "type": "wild card",
  "text": "Hidden Role: THE MOLE",
  "numTargets": 0,
  "metadata": {
    "wild_card_mode": "hidden_role",
    "role_name": "THE MOLE",
    "role_instructions": "Your mission: Subtly sabotage the next 3 prompts without getting caught!"
  }
}
```

**What Players See:**

**Role player:**
> You are THE MOLE!
>
> Your mission: Subtly sabotage the next 3 prompts without getting caught!

**Everyone else:**
> Hidden Role: THE MOLE
> (One of you is THE MOLE)

**Code:**
```kotlin
private fun handleHiddenRole(engine: MultiplayerGameEngine, baseState: GameState) {
    val playerIds = getConnectedPlayerIds(engine)
    val rolePlayerId = playerIds.randomOrNull() ?: return

    val roleName = baseState.metadata["role_name"] ?: "THE MOLE"

    // Send role assignment to chosen player
    engine.sendToPlayer(rolePlayerId, GameState(
        promptText = "You are $roleName!\n${baseState.metadata["role_instructions"] ?: baseState.promptText}",
        promptType = "wild_card_role",
        metadata = mapOf(
            "has_role" to "true",
            "role_name" to roleName
        )
    ))

    // Everyone else sees the generic prompt
    engine.broadcastExcept(
        excludedPlayerIds = listOf(rolePlayerId),
        state = baseState.copy(
            metadata = baseState.metadata + mapOf(
                "has_hidden_role" to "true",
                "role_name" to roleName
            )
        )
    )
}
```

### 3. SPY_GAME Mode

**How It Works:**
1. One player is the spy
2. Spy sees their spy role and objective
3. Everyone else sees that there's a spy and must find them
4. Social deduction gameplay ensues

**Prompt JSON:**
```json
{
  "type": "wild card",
  "text": "SPY GAME: One player is a spy!",
  "numTargets": 0,
  "metadata": {
    "wild_card_mode": "spy_game",
    "spy_instructions": "You are the SPY! The group will ask questions. Blend in perfectly!",
    "hunter_text": "One of you is a SPY! Take turns asking yes/no questions to find them!",
    "spy_objective": "survival"
  }
}
```

**What Players See:**

**Spy:**
> You are the SPY! The group will ask questions. Blend in perfectly!

**Hunters:**
> One of you is a SPY! Take turns asking yes/no questions to find them!

### 4. TRUTH_LIE Mode

**How It Works:**
1. One player is designated as judge
2. Judge sees judging instructions
3. Everyone else is told to tell stories (some truth, some lies)
4. Judge must determine who's lying

**Prompt JSON:**
```json
{
  "type": "wild card",
  "text": "Truth or Lie Challenge",
  "numTargets": 0,
  "metadata": {
    "wild_card_mode": "truth_lie",
    "judge_instructions": "You are the JUDGE. Everyone will tell you a story. Decide who's lying!",
    "public_text": "Everyone tell the judge a crazy story from your life. One of you should LIE!"
  }
}
```

**What Players See:**

**Judge:**
> You are the JUDGE! Everyone will tell you a story. Decide who's lying!

**Storytellers:**
> Everyone tell the judge a crazy story from your life. One of you should LIE!

---

## Example Prompts

### Secret Mission Examples

| Prompt | Secret Text | Public Text |
|--------|-------------|-------------|
| Secret Mission Time | Make someone laugh in 60 seconds without being obvious | Someone just received a secret mission. Watch closely... |
| Agent Assignment | Get %s to say the word "TOUCAN" in the next 2 minutes! | A secret agent has been assigned a target... |
| Silent Mission | Get someone to offer you their drink in 90 seconds! | A silent operator is working the room... |
| Mimic Mission | Subtly copy %s's body language for 2 minutes! | Someone is being mimicked... can you spot it? |

### Hidden Role Examples

| Role Name | Instructions | Effect |
|-----------|--------------|--------|
| THE MOLE | Subtly sabotage the next 3 prompts without getting caught | Creates paranoia and distrust |
| THE SABOTEUR | When anyone tries to do something fun, subtly discourage them | Tests observation skills |
| THE IMPOSTER | Pretend you don't know the group very well | Hilarious for close friends |
| CHAOS AGENT | Make everything slightly more confusing | Controlled chaos |
| THE REVERSER | Disagree with everything, but naturally | Argumentative fun |

### Spy Game Examples

| Variant | Spy Objective | Hunter Instructions |
|---------|--------------|---------------------|
| Classic Spy | Blend in perfectly | Ask yes/no questions to find the spy |
| Double Agent | Give half-truths | Expose the double agent |
| Mind Reader | Predict what someone will say | Watch for suspicious predictions |
| Time Traveler | Pretend you know the future | Catch them making impossible predictions |
| Robot | Don't show emotion | Test their emotions |

---

## Integration Points

### PartyModeHandler Changes

**Constructor:**
```kotlin
class PartyModeHandler(
    private val engine: GameEngine,
    private val totalPlayers: Int,
    private var mpEngine: MultiplayerGameEngine? = null  // Phase 3: For asymmetric messaging
) : GameModeHandler
```

**New Method:**
```kotlin
/**
 * Phase 3: Set the multiplayer engine reference for asymmetric messaging.
 * Called by MultiplayerGameEngine after handler construction.
 */
fun setMultiplayerEngine(engine: MultiplayerGameEngine) {
    this.mpEngine = engine
}
```

**Asymmetric Handling:**
```kotlin
private fun handleNext(): GameState? {
    // ... clear state ...

    val result = engine.nextPrompt()
    return if (result != null) {
        val state = result.toGameState()
        currentState = state

        // Phase 3: Check if this is an asymmetric Wild Card prompt
        if (state.promptType.uppercase() == "WILD_CARD" && mpEngine != null) {
            handleWildCardAsymmetric(state)
            // Return null because we handled broadcasting manually
            null
        } else {
            state
        }
    } else {
        // Game over...
    }
}
```

### App.kt Integration

```kotlin
LaunchedEffect(Unit) {
    val deckRepository = DeckRepository()
    val deck = deckRepository.loadDeck(gameMode, route.deckId)
    val engine = GameEngine(deck, playerNames)
    val handler = PartyModeHandler(engine, totalPlayers = playerNames.size)
    val mpEngine = lobbyViewModel.createMultiplayerEngine(handler)

    // Phase 3: Inject engine reference for Wild Card asymmetric messaging
    mpEngine?.let { handler.setMultiplayerEngine(it) }

    engineState.value = mpEngine
}
```

---

## Client Implementation Guide

### Detecting Asymmetric Prompts

```kotlin
val gameState: GameState = /* from WebSocket */

// Check for secret mission
val isSecretMission = gameState.metadata["is_secret_mission"] == "true"
val isAgent = gameState.metadata["role"] == "agent"

// Check for hidden role
val hasRole = gameState.metadata["has_role"] == "true"
val roleName = gameState.metadata["role_name"]

// Check for spy game
val isSpy = gameState.metadata["is_spy"] == "true"
val isHunter = gameState.metadata["is_hunter"] == "true"

// Check for judge
val isJudge = gameState.metadata["is_judge"] == "true"
```

### UI Differentiation

**Secret Mission UI:**
```kotlin
when {
    isSecretMission && isAgent -> {
        // Show red "SECRET MISSION" banner
        // Display mission text in dramatic styling
        // Add countdown timer if needed
        showSecretMissionUI(gameState.promptText)
    }
    gameState.metadata["has_secret_agent"] == "true" -> {
        // Show generic "Someone has a mission..." with watchful eye icon
        showAwarenessUI("Watch for suspicious behavior...")
    }
}
```

**Hidden Role UI:**
```kotlin
when {
    hasRole -> {
        // Show role card with special styling
        // Display role name prominently
        // Show role instructions
        showRoleCardUI(roleName, gameState.promptText)
    }
    gameState.metadata["has_hidden_role"] == "true" -> {
        // Show "One of you is $roleName" warning
        showDetectiveUI(roleName)
    }
}
```

**Spy Game UI:**
```kotlin
when {
    isSpy -> {
        // Dark red theme, sunglasses icon
        showSpyUI(gameState.promptText)
    }
    isHunter -> {
        // Detective theme, magnifying glass icon
        showHunterUI(gameState.promptText)
    }
}
```

---

## Testing Guide

### Single Device Testing

Asymmetric features **require multiple devices** to test properly. Single-device mode will show regular Wild Card prompts without asymmetry.

### Multiplayer Testing (Required)

**Setup:**
1. Host device: Start multiplayer lobby
2. Client devices (4+ recommended): Join via QR code
3. Select "Wild Card: Missions & Mayhem" deck
4. Start game

**Test Secret Missions:**
1. Wait for a Secret Mission prompt
2. **One device**: Should see "SECRET MISSION: ..." in red/dramatic styling
3. **All other devices**: Should see "Someone has a secret mission..."
4. Verify the agent can see their specific mission
5. Verify others cannot see the mission details
6. Tap "Next" when mission is complete/failed

**Test Hidden Roles:**
1. Wait for a Hidden Role prompt (e.g., "THE MOLE")
2. **One device**: Should see "You are THE MOLE! ..." with role instructions
3. **All other devices**: Should see generic prompt about finding the role
4. Verify role player knows their role
5. Verify others are unaware who has the role

**Test Spy Games:**
1. Wait for a Spy Game prompt
2. **One device (spy)**: Should see spy instructions
3. **All other devices (hunters)**: Should see hunter instructions
4. Play the social deduction game
5. Verify asymmetric information creates engaging gameplay

**Test Truth/Lie:**
1. Wait for Truth/Lie prompt
2. **One device (judge)**: Should see judge instructions
3. **All other devices**: Should see storytelling prompt
4. Verify judge sees different UI than storytellers

**Test Edge Cases:**
1. **Player disconnects mid-mission**: Verify game continues gracefully
2. **Two Wild Cards in a row**: Verify state clears between prompts
3. **All same mode**: Play 5 Secret Missions in a row - verify random selection works
4. **Next tap during asymmetric**: Verify proper state transition

---

## Files Modified

### Core Engine
- **MultiplayerGameEngine.kt** (+140 lines)
  - Added `sendToPlayer()`, `broadcastExcept()`, `sendAsymmetric()`
  - Added `getConnectedPlayerIds()`
  - Made `broadcastState()` public

### Handler
- **PartyModeHandler.kt** (+220 lines)
  - Added `WildCardMode` enum (5 modes)
  - Added `setMultiplayerEngine()` setter
  - Added `handleWildCardAsymmetric()` dispatcher
  - Added `handleSecretMission()`, `handleHiddenRole()`, `handleSpyGame()`, `handleTruthLie()`
  - Updated `handleNext()` to detect and handle asymmetric prompts

### Integration
- **App.kt** (3 lines)
  - Inject engine reference after handler creation

### Content
- **wild_card_missions.json** (NEW - 25 prompts)
  - 7 Secret Mission prompts
  - 5 Hidden Role prompts
  - 5 Spy Game prompts
  - 4 Truth/Lie prompts
  - 4 hybrid prompts

- **DeckRepository.kt** (1 line)
  - Added deck to Party Starters collection

---

## Known Limitations

1. **No mission success tracking** - Missions don't have win/fail detection yet
   - Future: Add mission completion voting or automatic detection

2. **No role reveal** - Hidden roles don't have formal reveal mechanism
   - Future: Add "Reveal Role" action that shows who had which role

3. **No spy voting** - Spy games don't have accusation/voting system
   - Future: Integrate with Phase 2 voting for spy accusations

4. **Static player selection** - Random selection can't be influenced by game history
   - Future: Weight selection toward players who haven't had roles recently

5. **No role persistence** - Roles only last for one prompt
   - Future: Add "lasting role" mode where roles persist across multiple prompts

6. **No multi-role support** - Can't have 2+ players with different roles simultaneously
   - Future: Enable complex scenarios like "2 spies vs 1 detective vs civilians"

---

## Performance Considerations

**Network Overhead:**
- Asymmetric messaging sends N separate WebSocket messages (one per player)
- For 8 players, this is 8× the messages vs symmetric broadcast
- Messages are small (~500 bytes each) so overhead is minimal
- Total latency: ~50-200ms depending on network

**Optimization:**
- Use `sendAsymmetric()` for complex multi-role scenarios (single coroutine launch)
- Use `broadcastExcept()` for binary scenarios (agent vs others)
- Use `sendToPlayer()` sparingly for very specific cases

**Best Practices:**
- Limit asymmetric prompts to 30-40% of deck composition
- Mix with symmetric prompts (Spotlight, Challenge, Normal) for balance
- Avoid back-to-back asymmetric prompts (cognitive load on players)

---

## Future Enhancements

### Phase 3.5: Advanced Voting Integration

Combine asymmetric messaging with Phase 2 voting:

```json
{
  "type": "wild card",
  "text": "SPY HUNT: Vote for the spy!",
  "metadata": {
    "wild_card_mode": "spy_game",
    "spy_instructions": "Convince them you're NOT the spy!",
    "hunter_text": "One of you is the SPY. Discuss for 2 minutes, then VOTE!",
    "supports_voting": "true",
    "vote_type": "spy_accusation"
  }
}
```

### Phase 4: Multi-Role Scenarios

Support complex asymmetric gameplay:

```kotlin
enum class WildCardMode {
    // ... existing modes ...
    MULTI_ROLE,    // Multiple players with different roles
    TEAM_SECRETS,  // Teams with internal secrets
    CHAIN_MISSION  // Sequential missions that build on each other
}
```

Example: "2 spies, 1 detective, 5 civilians"

### Phase 5: Dynamic Missions

Missions that respond to player actions:

```kotlin
data class DynamicMission(
    val objective: String,
    val successCondition: (GameState) -> Boolean,
    val failureCondition: (GameState) -> Boolean,
    val reward: String,
    val penalty: String
)
```

---

## Summary

Phase 3 successfully adds:
- ✅ Asymmetric multiplayer messaging infrastructure
- ✅ Five Wild Card game modes (Secret Mission, Hidden Role, Spy Game, Truth/Lie, Normal)
- ✅ 25 example prompts showcasing all modes
- ✅ Seamless integration with existing multiplayer architecture
- ✅ Extensible foundation for future advanced features

**Build Status**: ✅ Compiles successfully
**Ready For**: Multiplayer testing with 4+ devices
**Next Steps**: Test Wild Card asymmetric prompts in real multiplayer sessions, gather feedback, iterate on mode balance

---

**Author**: Claude Sonnet 4.5
**Date**: 2026-04-11
**Status**: ✅ Phase 3 Complete - Wild Card Asymmetric Features Implemented
