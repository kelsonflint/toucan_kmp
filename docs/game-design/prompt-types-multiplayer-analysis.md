# Toucan Party Prompt Types: Multiplayer Integration Analysis

**Date:** 2026-04-11
**Context:** Analysis of how new prompt types (Spotlight, Challenge, Wild Card) can leverage local multiplayer with synced devices

---

## Table of Contents
1. [Multiplayer Architecture Overview](#multiplayer-architecture-overview)
2. [Current Prompt Types](#current-prompt-types)
3. [New Prompt Types Analysis](#new-prompt-types-analysis)
4. [Multiplayer-Exclusive Prompt Types](#multiplayer-exclusive-prompt-types)
5. [Implementation Recommendations](#implementation-recommendations)
6. [Technical Integration](#technical-integration)

---

## Multiplayer Architecture Overview

### How It Works

Toucan Party uses a **local network WebSocket architecture** where one device acts as host and others connect as clients:

```
┌─────────────────┐                    ┌─────────────────┐
│       HOST      │                    │      CLIENT     │
│                 │                    │                 │
│  GameEngine     │  ──PromptSync───►  │ Displays prompt │
│       ↓         │                    │                 │
│ PartyModeHandler│                    │                 │
│       ↓         │  ◄──PlayerAction── │ sendAction()    │
│ MultiplayerGame │                    │                 │
│ Engine          │                    │                 │
└─────────────────┘                    └─────────────────┘
```

### Key Components

**Technology Stack:**
- **Ktor WebSocket Server** (CIO engine) - runs on host device (iOS or Android)
- **Ktor WebSocket Client** - connects from player devices
- **dns-sd-kt** - automatic lobby discovery via mDNS/Bonjour
- **JSON message protocol** - kotlinx.serialization

**Message Flow:**
1. Host creates `MultiplayerGameEngine` wrapping `PartyModeHandler`
2. Host calls `startGame()` → broadcasts initial `PromptSync` message
3. All clients receive `PromptSync` → display prompt on their screens
4. Any player taps "Next" → sends `PlayerAction` to host
5. Host's `PartyModeHandler.onAction()` processes action → returns new `GameState`
6. Host broadcasts new `PromptSync` → all clients update simultaneously

**GameState Structure:**
```kotlin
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
    val metadata: Map<String, String> = emptyMap()  // ← Custom data per prompt type
)
```

**Available Actions:**
```kotlin
object GameActions {
    const val NEXT = "next"        // Advance to next prompt
    const val READY = "ready"      // Signal ready
    const val BUZZ = "buzz"        // Buzz in (trivia)
    const val VOTE = "vote"        // Submit a vote
    const val SELECT = "select"    // Select an option
    const val SKIP = "skip"        // Skip prompt
    const val CORRECT = "correct"  // Mark correct
    const val INCORRECT = "incorrect" // Mark incorrect
}
```

---

## Current Prompt Types

### Status of Existing Types

| Type | Status | Single Device | Multiplayer | Notes |
|------|--------|---------------|-------------|-------|
| **Normal** | ✅ Keep | Works | Enhanced | Basic prompts, works everywhere |
| **Minigame** | ✅ Keep | Works | Enhanced | Interactive challenges |
| **Virus** | ✅ Keep (repurpose) | Works | Enhanced | Can become "Chain Reaction" |
| **BottomsUp** | ❌ Remove | Alcohol-related | - | Being eliminated |
| **Punishment** | 🔄 Replace | Penalty-themed | - | Replace with Challenge |
| **Spicy** | 🔄 Replace | Adult content | - | Replace with Spotlight |

---

## New Prompt Types Analysis

### 1. Spotlight (Hot Seat, Theatrical Attention)

**Concept:** One player becomes the center of attention for a challenge or question.

#### Single Device Mode
- Phone shows: "🎭 SPOTLIGHT ON [Player Name]!"
- Player reads their challenge/dare aloud
- Group participates as instructed
- Next player taps to continue

**Example Prompts:**
- "🎭 SPOTLIGHT ON %s! Everyone ask them a rapid-fire question. No thinking allowed!"
- "🎭 SPOTLIGHT ON %s! Convince the group you're from the future. You have 30 seconds."
- "🎭 SPOTLIGHT ON %s! Name 10 items in this room. But you can only use animal sounds to describe them!"

#### Multiplayer Enhanced Mode
When all devices are synced:

**Enhanced Features:**
1. **Synchronized Display**
   - All devices show: "🎭 SPOTLIGHT ON [name]" simultaneously
   - Spotlight player's device shows: "YOU'RE IN THE SPOTLIGHT!"
   - Other players see: "Watch [name] perform!"

2. **Group Voting**
   - After spotlight moment, prompt: "Rate [name]'s performance!"
   - All devices show 1-5 star rating buttons
   - Results appear on all screens: "[name] scored 4.2 ⭐"

3. **Question Submission**
   - Metadata flag: `"allow_questions": "true"`
   - Other players' devices show: "Submit a question for [name]"
   - Questions appear on spotlight player's device one by one
   - Host controls advancement

4. **Timer Synchronization**
   - Countdown appears on all devices simultaneously
   - Creates urgency and group focus

**Implementation:**
```kotlin
// GameState for Spotlight prompt
GameState(
    promptText = "SPOTLIGHT ON Sarah! Everyone ask them a rapid-fire question.",
    promptType = "spotlight",
    playerNames = listOf("Sarah"),  // Who's in the spotlight
    metadata = mapOf(
        "spotlight_player_id" to "player_123",
        "duration_seconds" to "30",
        "allow_voting" to "true",
        "allow_questions" to "false"
    )
)

// Actions:
// - VOTE with data = "4" (star rating)
// - NEXT (advance past spotlight)
```

**Multiplayer Modes:**
- ✅ **Works single-device** - Basic spotlight experience
- 🌟 **Enhanced by multiplayer** - Voting, questions, synchronized timers
- ❌ **Not exclusive to multiplayer** - Still fun on one device

---

### 2. Challenge (Competitive Arcade, Head-to-Head)

**Concept:** Two or more players compete in a direct challenge with winner determination.

#### Single Device Mode
- Phone shows: "⚔️ CHALLENGE: [Player A] vs [Player B]"
- Describes the challenge
- Group watches and determines winner
- Winner taps to continue

**Example Prompts:**
- "⚔️ %s vs %s: Thumb wrestling championship! Best 2 out of 3. GO!"
- "⚔️ %s vs %s: Staring contest. First to blink loses!"
- "⚔️ %s vs %s: Name more US states in 15 seconds. Group counts!"

#### Multiplayer Enhanced Mode

**Enhanced Features:**
1. **VS Screen on All Devices**
   - All devices show split-screen: "[Player A] ⚔️ [Player B]"
   - Competitors' devices could show: "YOU'RE COMPETING!"
   - Spectators see: "WHO WILL WIN?"

2. **Judge Voting System**
   - After challenge completion, non-competitors vote
   - Devices show: "Who won? [Button A] [Button B] [Tie]"
   - Results tallied and displayed: "[Player A] wins 4-2!"
   - Winner announced on all devices

3. **Leaderboard Tracking**
   - Track challenge wins across game session
   - Display running scores
   - Crown "Challenge Champion" at game end

4. **Tournament Bracket Mode**
   - Multiple sequential challenges
   - Winners advance to next round
   - All devices show bracket progression

5. **Timed Challenges with Sync**
   - Synchronized countdown on all devices
   - Buzzer button for completion: first to tap wins
   - Action: BUZZ with timestamp

**Implementation:**
```kotlin
// GameState for Challenge prompt
GameState(
    promptText = "Thumb wrestling championship! Best 2 out of 3.",
    promptType = "challenge",
    playerNames = listOf("Sarah", "Mike"),  // Competitors
    metadata = mapOf(
        "competitor_ids" to "player_123,player_456",
        "challenge_type" to "physical",  // physical, trivia, speed, creative
        "requires_voting" to "true",
        "timer_seconds" to "0",  // 0 = no timer
        "current_scores" to "0:0"  // Track wins in session
    )
)

// Actions:
// - VOTE with data = "player_123" (vote for winner)
// - BUZZ (signal completion if timed)
// - NEXT (advance after winner determined)

// Handler could track scores across challenges:
private val challengeScores = mutableMapOf<String, Int>()

override fun onAction(playerId: String, action: String, data: String?): GameState? {
    return when (action) {
        GameActions.VOTE -> {
            // Collect votes, determine winner
            val winnerId = tallyVotes()
            challengeScores[winnerId] = (challengeScores[winnerId] ?: 0) + 1

            // Return state showing winner
            GameState(
                promptText = "Player ${getPlayerName(winnerId)} wins!",
                promptType = "challenge_result",
                metadata = mapOf(
                    "winner_id" to winnerId,
                    "leaderboard" to challengeScores.toJsonString()
                )
            )
        }
        else -> handleOtherActions(action, data)
    }
}
```

**Multiplayer Modes:**
- ✅ **Works single-device** - Basic challenge experience
- 🌟 **Enhanced by multiplayer** - Judge voting, leaderboards, tournaments
- ❌ **Not exclusive to multiplayer** - Group can determine winner verbally

---

### 3. Wild Card (Unpredictable Mystery)

**Concept:** Adds surprise and asymmetry. Not everyone gets the same information.

#### Single Device Mode
- Phone shows mysterious prompt with surprise element
- Variable intensity: some prompts are mild, others intense
- Element of unpredictability in what happens next

**Example Prompts:**
- "🎲 WILD CARD! %s, you've been randomly selected for a mystery dare. Draw from the dare hat!"
- "🎲 WILD CARD! Everyone close your eyes. %s gets to swap seats with someone silently."
- "🎲 WILD CARD! Spin the bottle! Where it points... THAT person picks the next prompt."

#### Multiplayer Enhanced Mode

**This is where Wild Card SHINES** - the ability to send different information to different devices creates true asymmetry:

**Enhanced Features:**
1. **Asymmetric Information**
   - One random device gets special prompt: "You have a SECRET MISSION"
   - All other devices show: "Someone has a secret mission..."
   - Creates mystery and intrigue

2. **Secret Role Assignment**
   - One player is "The Spy" - must complete hidden objective
   - Others try to identify who the spy is
   - Spy's device shows different information

3. **Hidden Tasks**
   - Random player receives: "Get someone to say the word 'purple' without being obvious"
   - Other players unaware someone has this task
   - Success/failure revealed later

4. **Cascade Effects**
   - One player's action triggers events on other devices
   - "Player A just activated a chain reaction..."
   - Other devices reveal consequences one by one

5. **Device Lottery**
   - All devices show: "Checking your device... 3... 2... 1..."
   - One random device displays: "YOU WIN!" or "YOU'RE IT!"
   - Creates suspense and group anticipation

**Implementation:**
```kotlin
// GameState for Wild Card with asymmetric info
// This would require CUSTOM MESSAGE SENDING to individual players

// In PartyModeHandler:
override fun onAction(playerId: String, action: String, data: String?): GameState? {
    return when (action) {
        GameActions.NEXT -> {
            if (currentPrompt.type == PromptType.WildCard) {
                // Pick random player for secret mission
                val secretPlayer = players.random()

                // Send DIFFERENT messages to different players
                // This requires MultiplayerGameEngine to support targeted sends

                // For secret player:
                server.sendTo(secretPlayer.id, GameMessage.PromptSync(
                    promptText = "SECRET MISSION: Get someone to say 'banana' in the next minute",
                    promptType = "wild_card_secret",
                    metadata = mapOf("role" to "secret_agent")
                ))

                // For everyone else:
                server.broadcastExcept(secretPlayer.id, GameMessage.PromptSync(
                    promptText = "Someone among you has a secret mission...",
                    promptType = "wild_card_public",
                    metadata = mapOf("has_secret_player" to "true")
                ))

                // Don't return state - we sent custom messages
                null
            } else {
                standardNextPrompt()
            }
        }
    }
}
```

**NEW REQUIREMENT FOR MULTIPLAYER ENGINE:**
```kotlin
// MultiplayerGameEngine needs these methods:
fun sendToPlayer(playerId: String, state: GameState)
fun sendToPlayers(playerIds: List<String>, state: GameState)
fun broadcastExcept(excludedPlayerId: String, state: GameState)
```

**Multiplayer Modes:**
- ⚠️ **Works single-device** - But limited to surprise/randomness
- 🌟🌟 **BEST with multiplayer** - Asymmetric info is the killer feature
- ⭐ **Could be multiplayer-enhanced** - Some variations work solo, others need devices

---

## Multiplayer-Exclusive Prompt Types

These prompt types **require** synced devices to function:

### 4. Group Vote (Multiplayer-Only)

**Concept:** Everyone votes on their device, results tallied and revealed.

**Use Cases:**
- "Who is most likely to survive a zombie apocalypse?"
- "Which player gives the best advice?"
- "Vote: Should we skip this prompt or do it?"
- "Pick the next challenge: A) Dance-off, B) Trivia, C) Dare"

**Implementation:**
```kotlin
GameState(
    promptText = "Who is most likely to become famous?",
    promptType = "group_vote",
    metadata = mapOf(
        "vote_type" to "player_selection",  // or "yes_no", "multiple_choice"
        "options" to "player_list",  // Uses connected players as options
        "voting_open" to "true"
    )
)

// Actions:
// - VOTE with data = "player_123"
// - When all votes in, handler tallies and broadcasts results

override fun onAction(playerId: String, action: String, data: String?): GameState? {
    return when (action) {
        GameActions.VOTE -> {
            votes[playerId] = data  // Store vote

            if (votes.size == players.size) {
                // Everyone voted - tally and reveal
                val results = tallyVotes()
                val winner = results.maxByOrNull { it.value }?.key

                GameState(
                    promptText = "${getPlayerName(winner)} won with ${results[winner]} votes!",
                    promptType = "vote_results",
                    metadata = mapOf(
                        "results" to results.toJsonString(),
                        "winner_id" to winner
                    )
                )
            } else {
                // Still waiting for votes
                GameState(
                    promptText = "Waiting for votes... (${votes.size}/${players.size})",
                    promptType = "group_vote_waiting",
                    metadata = mapOf("votes_in" to votes.size.toString())
                )
            }
        }
    }
}
```

**Required Multiplayer Features:**
- ✅ Device synchronization
- ✅ Vote collection from all clients
- ✅ Results tallying on host
- ✅ Simultaneous results reveal

---

### 5. Reaction Speed (Multiplayer-Only)

**Concept:** First player to react wins/loses. Tests reflexes across devices.

**Use Cases:**
- "First to tap WINS! Ready... GO!" (race to tap)
- "FREEZE! Last to tap is OUT!" (reverse race)
- "Raise your hand if you've ever..." (everyone who has done it taps)
- "Tap if you think the answer is TRUE!" (fast voting)

**Implementation:**
```kotlin
GameState(
    promptText = "First to tap their screen WINS!",
    promptType = "reaction",
    metadata = mapOf(
        "reaction_type" to "first_wins",  // or "last_wins", "all_who_apply"
        "countdown_seconds" to "3",
        "reaction_started_at" to System.currentTimeMillis().toString()
    )
)

// Actions:
// - BUZZ (sent when player taps, includes timestamp)

override fun onAction(playerId: String, action: String, data: String?): GameState? {
    return when (action) {
        GameActions.BUZZ -> {
            val reactionTime = System.currentTimeMillis() - reactionStartTime
            reactions[playerId] = reactionTime

            // First player to buzz wins immediately
            GameState(
                promptText = "${getPlayerName(playerId)} was FIRST! (${reactionTime}ms)",
                promptType = "reaction_result",
                metadata = mapOf(
                    "winner_id" to playerId,
                    "reaction_time_ms" to reactionTime.toString()
                )
            )
        }
    }
}
```

**Technical Considerations:**
- Network latency varies between devices (10-50ms typical on local network)
- Could show each player's latency at game start
- Or normalize by subtracting baseline latency per device
- Or just accept it as part of the chaos 😄

**Required Multiplayer Features:**
- ✅ Simultaneous prompt display
- ✅ Timestamp-based action tracking
- ✅ Real-time response handling
- ⚠️ Latency consideration (may need calibration)

---

### 6. Chain Reaction (Multiplayer-Enhanced)

**Concept:** Story/idea builds from player to player sequentially.

**Use Cases:**
- "Start a story with 5 words. Next player adds 5 more."
- "Build a conspiracy theory. Each person adds one piece of 'evidence'."
- "Create the world's worst advice. Each player contributes."
- "Describe the perfect vacation. Each person adds one detail."

**Single Device:**
- Players verbally contribute in turn
- Phone shows current accumulated story

**Multiplayer Enhanced:**
- Story prompt appears on each device in sequence
- Player types their contribution
- Contribution sent to host, broadcast to all devices
- Next player's device highlights: "YOUR TURN!"
- Final story revealed on all screens simultaneously

**Implementation:**
```kotlin
GameState(
    promptText = "Start a story: 'Once upon a time...'",
    promptType = "chain_reaction",
    metadata = mapOf(
        "chain_type" to "story",  // story, advice, conspiracy, description
        "current_player_index" to "0",
        "accumulated_content" to "",  // Story so far
        "word_limit" to "10"  // Contribution length limit
    )
)

// Actions:
// - SELECT with data = "player's contribution text"

override fun onAction(playerId: String, action: String, data: String?): GameState? {
    return when (action) {
        GameActions.SELECT -> {
            val contribution = data ?: return null
            val currentStory = currentState.metadata["accumulated_content"] ?: ""
            val newStory = "$currentStory $contribution"

            val nextPlayerIndex = (currentPlayerIndex + 1) % players.size

            if (nextPlayerIndex == 0) {
                // Full round complete - reveal story
                GameState(
                    promptText = "FINAL STORY: $newStory",
                    promptType = "chain_reaction_complete",
                    metadata = mapOf("final_story" to newStory)
                )
            } else {
                // Continue chain
                GameState(
                    promptText = "Story so far: $newStory\n\nNext player: ${players[nextPlayerIndex].name}",
                    promptType = "chain_reaction",
                    metadata = mapOf(
                        "current_player_index" to nextPlayerIndex.toString(),
                        "accumulated_content" to newStory,
                        "current_player_id" to players[nextPlayerIndex].id
                    )
                )
            }
        }
    }
}
```

**Multiplayer Modes:**
- ✅ **Works single-device** - Verbal contributions
- 🌟 **Enhanced by multiplayer** - Text input, sequential highlighting, reveal
- ❌ **Not exclusive** - But much better with devices

---

## Implementation Recommendations

### Priority Matrix

| Prompt Type | Implement First? | Reason | Effort |
|-------------|-----------------|--------|--------|
| **Spotlight** | ✅ HIGH | Works solo, enhanced by MP, user-approved | Medium |
| **Challenge** | ✅ HIGH | Works solo, enhanced by MP, user-approved | Medium |
| **Wild Card** | 🟡 MEDIUM | Best with MP, user-approved, needs new engine features | High |
| **Group Vote** | 🟢 MEDIUM | Pure MP showcase, popular mechanic | Low |
| **Reaction** | 🔴 LOW | Fun but latency concerns, nice-to-have | Low |
| **Chain Reaction** | 🔴 LOW | Repurpose Virus instead | Medium |

### Implementation Phases

#### Phase 1: Foundation (Works Single-Device + MP)
1. **Remove BottomsUp** - Clean up old prompt type
2. **Implement Spotlight** - Replace Spicy prompts
3. **Implement Challenge** - Replace Punishment prompts
4. Create prompt variants for both types

**Result:** Toucan Party works with new prompts in single-device mode immediately.

#### Phase 2: Multiplayer Enhancement
1. **Add voting system** - `GameActions.VOTE` handling in PartyModeHandler
2. **Add vote tallying** - Collect votes, determine winners
3. **Enhance Spotlight** - Add voting for performances
4. **Enhance Challenge** - Add judge voting, leaderboards

**Result:** When playing multiplayer, Spotlight and Challenge become more interactive.

#### Phase 3: Wild Card (Advanced)
1. **Extend MultiplayerGameEngine** - Add `sendToPlayer()`, `broadcastExcept()`
2. **Implement asymmetric messaging** - Different messages to different devices
3. **Create Wild Card variants** - Secret missions, hidden roles
4. **Test extensively** - Complex logic, edge cases

**Result:** True asymmetric gameplay enabled.

#### Phase 4: Multiplayer-Exclusive Types
1. **Implement Group Vote** - Showcase pure MP mechanic
2. **Consider Reaction** - If latency acceptable
3. **Evaluate Chain Reaction** - vs just repurposing Virus prompts

---

## Technical Integration

### Changes Needed in Existing Code

#### 1. PromptType.kt
```kotlin
enum class PromptType {
    Normal,
    Minigame,
    Virus,        // Keep but can repurpose as ChainReaction
    // BottomsUp, // REMOVE
    // Punishment, // REMOVE
    // Spicy,     // REMOVE
    Spotlight,    // NEW
    Challenge,    // NEW
    WildCard,     // NEW
    GroupVote,    // NEW (multiplayer-only)
    Reaction      // NEW (multiplayer-only)
}
```

#### 2. Prompt.kt
```kotlin
@Serializable
data class SpotlightPrompt(
    override val text: String,
    override val numTargets: Int = 1,  // Who's in the spotlight
    val allowVoting: Boolean = false,
    val allowQuestions: Boolean = false,
    val durationSeconds: Int = 0  // 0 = no timer
) : Prompt {
    override val type = PromptType.Spotlight
}

@Serializable
data class ChallengePrompt(
    override val text: String,
    override val numTargets: Int = 2,  // Number of competitors
    val requiresVoting: Boolean = true,
    val timerSeconds: Int = 0,
    val challengeCategory: String = "physical"  // physical, trivia, speed, creative
) : Prompt {
    override val type = PromptType.Challenge
}

@Serializable
data class WildCardPrompt(
    override val text: String,
    override val numTargets: Int = 1,
    val asymmetric: Boolean = false,  // Different info to different players?
    val secretMission: String? = null  // If asymmetric, what's the secret?
) : Prompt {
    override val type = PromptType.WildCard
}

@Serializable
data class GroupVotePrompt(
    override val text: String,
    val voteType: String = "player_selection",  // player_selection, yes_no, multiple_choice
    val options: List<String> = emptyList()  // If multiple_choice, the options
) : Prompt {
    override val type = PromptType.GroupVote
    override val numTargets = 0  // No specific targets
}

@Serializable
data class ReactionPrompt(
    override val text: String,
    val reactionType: String = "first_wins",  // first_wins, last_wins, all_who_apply
    val countdownSeconds: Int = 3
) : Prompt {
    override val type = PromptType.Reaction
    override val numTargets = 0
}
```

#### 3. PartyModeHandler.kt - Voting Support
```kotlin
class PartyModeHandler(
    private val engine: GameEngine,
    private val server: ToucanServer  // NEW: Need server reference for voting
) : GameModeHandler {

    private val votes = mutableMapOf<String, String>()  // playerId -> vote
    private val challengeScores = mutableMapOf<String, Int>()  // Track challenge wins

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        return when (action) {
            GameActions.NEXT -> handleNext()
            GameActions.VOTE -> handleVote(playerId, data)
            GameActions.BUZZ -> handleBuzz(playerId)
            else -> null
        }
    }

    private fun handleVote(playerId: String, vote: String?): GameState? {
        vote ?: return null
        votes[playerId] = vote

        // Check if all players voted
        val connectedPlayers = server.lobbyState.value.players.size

        return if (votes.size >= connectedPlayers - 1) {  // -1 for host or person being voted on
            // Tally votes and reveal winner
            val results = votes.values.groupingBy { it }.eachCount()
            val winnerId = results.maxByOrNull { it.value }?.key ?: return null

            // Update challenge leaderboard if applicable
            if (currentState?.promptType == "challenge") {
                challengeScores[winnerId] = (challengeScores[winnerId] ?: 0) + 1
            }

            votes.clear()

            GameState(
                promptText = "Winner: ${getPlayerName(winnerId)}!",
                promptType = "vote_result",
                metadata = mapOf(
                    "winner_id" to winnerId,
                    "vote_counts" to results.toString(),
                    "leaderboard" to challengeScores.toString()
                )
            )
        } else {
            // Still waiting for votes
            GameState(
                promptText = "Waiting for votes... (${votes.size}/${connectedPlayers - 1})",
                promptType = currentState?.promptType + "_voting",
                metadata = mapOf("votes_collected" to votes.size.toString())
            )
        }
    }

    private fun handleBuzz(playerId: String): GameState? {
        // For reaction prompts - first to buzz wins
        return GameState(
            promptText = "${getPlayerName(playerId)} was FIRST!",
            promptType = "reaction_result",
            metadata = mapOf("winner_id" to playerId)
        )
    }
}
```

#### 4. MultiplayerGameEngine.kt - Targeted Messaging
```kotlin
class MultiplayerGameEngine(
    private val server: ToucanServer,
    private val handler: GameModeHandler,
    private val scope: CoroutineScope
) {
    // EXISTING methods...

    // NEW: Send state to specific player only
    fun sendToPlayer(playerId: String, state: GameState) {
        val message = GameMessage.PromptSync(
            promptText = state.promptText,
            promptType = state.promptType,
            // ... other fields
        )
        scope.launch {
            server.sendTo(playerId, message)
        }
    }

    // NEW: Broadcast to everyone EXCEPT one player
    fun broadcastExcept(excludedPlayerId: String, state: GameState) {
        val message = GameMessage.PromptSync(/* ... */)
        scope.launch {
            server.lobbyState.value.players
                .filter { it.id != excludedPlayerId }
                .forEach { player ->
                    server.sendTo(player.id, message)
                }
        }
    }

    // NEW: Send different states to different player groups
    fun sendAsymmetric(stateMap: Map<String, GameState>) {
        scope.launch {
            stateMap.forEach { (playerId, state) ->
                sendToPlayer(playerId, state)
            }
        }
    }
}
```

#### 5. PromptBackgrounds.kt - New Visuals
```kotlin
@Composable
fun SpotlightBackground() {
    // Stage lights, golden glow, theatrical curtains
    // Animated spotlights sweeping across screen
}

@Composable
fun ChallengeBackground() {
    // Arcade VS screen aesthetic
    // Red vs Blue split screen
    // Lightning bolts, versus symbol
}

@Composable
fun WildCardBackground() {
    // Playing cards shuffling
    // Mystery question marks
    // Unpredictable color shifts
}
```

---

## Summary & Recommendations

### Approved Prompt Types

1. **Spotlight** ⭐ - Hot seat moments, theatrical attention
   - Works solo, enhanced by multiplayer voting
   - Replaces Spicy prompts

2. **Challenge** ⚔️ - Competitive head-to-head battles
   - Works solo, enhanced by judge voting and leaderboards
   - Replaces Punishment prompts

3. **Wild Card** 🎲 - Unpredictable surprises and asymmetric gameplay
   - Works solo (limited), BEST with multiplayer asymmetric messaging
   - Entirely new mechanic

### Multiplayer Integration Strategy

**Tier 1: Single-Device Compatible** (Implement First)
- Spotlight and Challenge work great in single-device mode
- Get these into the app immediately
- Multiplayer features are additive enhancements

**Tier 2: Multiplayer-Enhanced** (Implement When MP Testing)
- Add voting system to Spotlight and Challenge
- Test during multiplayer sessions
- Single-device mode still works without voting

**Tier 3: Multiplayer-Exclusive** (Future)
- Wild Card asymmetric features
- Group Vote prompt type
- Reaction speed prompts

### Technical Requirements

**Immediate:**
- ❌ Remove BottomsUp from PromptType enum
- ✅ Add Spotlight, Challenge, WildCard to PromptType
- ✅ Create prompt data classes
- ✅ Create background animations
- ✅ Write deck content using new types

**For Multiplayer Enhancement:**
- ✅ Add `VOTE` action handling to PartyModeHandler
- ✅ Add vote collection and tallying logic
- ✅ Test voting in multiplayer sessions

**For Asymmetric Play (Wild Card):**
- ✅ Extend MultiplayerGameEngine with targeted messaging
- ✅ Implement asymmetric prompt logic
- ✅ Extensive testing for edge cases

---

## Next Steps

1. **Read this document** ✅ (you are here)
2. **Decide on implementation order** - Confirm priority with team
3. **Start with Spotlight** - Implement prompt type, background, deck content
4. **Implement Challenge** - Similar process
5. **Test single-device mode** - Ensure new prompts work standalone
6. **Add voting during MP testing** - When ready to test multiplayer features
7. **Wild Card later** - After core multiplayer is stable

---

**Questions to Consider:**

1. Should we track challenge scores across entire game session or just per-round?
2. How should we handle latency in reaction prompts? Calibrate? Accept chaos?
3. Should Wild Card asymmetric features be a separate variant or configurable?
4. Do we want a "Multiplayer Only" deck collection in deck selection screen?
5. Should we show different UI hints when playing solo vs multiplayer?

---

**Author:** Claude Sonnet 4.5
**Date:** 2026-04-11
**Status:** ✅ Phase 1 & 2 Complete - Voting & Leaderboards Implemented

---

## Implementation Status

### ✅ Phase 1: Foundation (COMPLETE)

**Completed Tasks:**
- ✅ Removed BottomsUp prompt type from codebase
- ✅ Added Spotlight, Challenge, WildCard to PromptType enum
- ✅ Created simple prompt data classes (no complexity in Phase 1)
- ✅ Updated JSON serialization to support new types
- ✅ Created elegant background animations:
  - Spotlight: Golden stage lights with soft glow
  - Challenge: Red vs Blue competitive split-screen
  - Wild Card: Mysterious shifting colors with sparkles
- ✅ Updated GameSettingsDialog display names
- ✅ Added color definitions to ToucanTheme
- ✅ Created example deck: `spotlight_challenge.json` (25 prompts)
- ✅ Added deck to "Party Starters" collection

**Files Modified:**
- `PromptType.kt` - Added new types
- `Prompt.kt` - Added SpotlightPrompt, ChallengePrompt, WildCardPrompt
- `PromptBackgrounds.kt` - Added 3 new backgrounds, removed BottomsUp
- `DeckRepository.kt` - Updated imports and JSON parsing
- `GameSettingsDialog.kt` - Updated display names
- `ToucanTheme.kt` - Added colors for new types
- `GameScreen.kt` - Replaced BottomsUp background usage
- `MultiplayerGameScreen.kt` - Replaced BottomsUp background usage

**Build Status:** ✅ Compiles successfully

**Testing:** Ready to test in-app with the new `spotlight_challenge` deck

### ✅ Phase 2: Multiplayer Enhancement (COMPLETE)

**Completed Tasks:**
- ✅ Added voting state management to PartyModeHandler
- ✅ Implemented vote collection and tallying
- ✅ Added Spotlight voting for performances (1-5 star ratings)
- ✅ Added Challenge judge voting with persistent leaderboard
- ✅ Added buzz-in support for reaction prompts
- ✅ Added metadata hints for client voting UI
- ✅ Vote progress tracking (X/Y votes collected)

**Files Modified:**
- `PartyModeHandler.kt` (+150 lines) - Core voting logic
- `App.kt` (1 line) - Constructor update

**Build Status:** ✅ Compiles successfully

**Documentation:** See [PHASE_2_COMPLETE.md](./PHASE_2_COMPLETE.md) for detailed implementation guide

**Testing:** Ready for multiplayer testing with 3+ devices

### ✅ Phase 3: Wild Card Asymmetric Features (COMPLETE)

**Completed Tasks:**
- ✅ Added targeted messaging to MultiplayerGameEngine
  - `sendToPlayer()` - Send custom state to one player
  - `broadcastExcept()` - Send to all except specified
  - `sendAsymmetric()` - Send different states to different players
- ✅ Implemented five Wild Card modes:
  - SECRET_MISSION - One player gets hidden objective
  - HIDDEN_ROLE - Random role assignment (spy, mole, etc.)
  - SPY_GAME - One spy vs hunters social deduction
  - TRUTH_LIE - Judge vs storytellers
  - NORMAL - Standard symmetric wild card
- ✅ Created Wild Card handler logic in PartyModeHandler
- ✅ Created example deck with 25 asymmetric prompts
- ✅ Integrated engine reference injection

**Files Modified:**
- `MultiplayerGameEngine.kt` (+140 lines) - Targeted messaging API
- `PartyModeHandler.kt` (+220 lines) - Wild Card asymmetric handlers
- `App.kt` (3 lines) - Engine reference injection
- `wild_card_missions.json` (NEW) - 25 asymmetric prompts
- `DeckRepository.kt` (1 line) - Deck registration

**Build Status:** ✅ Compiles successfully

**Documentation:** See [PHASE_3_COMPLETE.md](./PHASE_3_COMPLETE.md) for detailed implementation guide

**Testing:** Ready for multiplayer testing with 4+ devices to test secret missions, hidden roles, and spy games

---

**Author:** Claude Sonnet 4.5
**Date:** 2026-04-11 (Updated after Phase 3 implementation)
**Status:** ✅ All Phases Complete (1, 2, 3) - Ready for Multiplayer Testing
