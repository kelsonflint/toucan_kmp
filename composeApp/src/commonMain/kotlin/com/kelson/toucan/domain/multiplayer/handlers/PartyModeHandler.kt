package com.kelson.toucan.domain.multiplayer.handlers

import com.kelson.toucan.domain.engine.GameEngine
import com.kelson.toucan.domain.models.PromptResult
import com.kelson.toucan.domain.multiplayer.GameActions
import com.kelson.toucan.domain.multiplayer.GameModeHandler
import com.kelson.toucan.domain.multiplayer.GameState
import com.kelson.toucan.domain.multiplayer.MultiplayerGameEngine
import kotlin.random.Random

/**
 * Phase 3: Wild Card modes that use asymmetric messaging.
 */
enum class WildCardMode {
    NORMAL,           // Regular wild card, symmetric
    SECRET_MISSION,   // One player gets secret mission, others see generic prompt
    HIDDEN_ROLE,      // One player is assigned special role (spy, mole, etc.)
    SPY_GAME,         // One spy, everyone else tries to find them
    TRUTH_LIE         // Players tell truths/lies, one player judges
}

/**
 * Multiplayer handler for ToucanParty and ItTakesTou game modes.
 *
 * These modes are simple turn-based prompt displays where:
 * - Host draws prompts from the deck
 * - Any player can tap "Next" to advance
 * - Game ends when deck is exhausted
 *
 * Phase 2 Enhancements:
 * - Voting support for Spotlight and Challenge prompts
 * - Challenge leaderboard tracking across game session
 * - Buzz-in support for reaction prompts
 *
 * Phase 3 Enhancements:
 * - Wild Card asymmetric messaging (secret missions, hidden roles)
 * - Player-specific game states for complex interactions
 *
 * This handler wraps the existing [GameEngine] to add multiplayer support
 * without modifying the engine itself.
 */
class PartyModeHandler(
    private val engine: GameEngine,
    private val totalPlayers: Int,  // Total number of connected players
    private var mpEngine: MultiplayerGameEngine? = null  // Phase 3: For asymmetric messaging
) : GameModeHandler {

    private var currentState: GameState? = null
    private var isOver = false

    // Phase 2: Voting state
    private val votes = mutableMapOf<String, String>()  // playerId -> vote (player ID they voted for)
    private var votingInProgress = false
    private var votingForPlayerIds: List<String> = emptyList()  // Who can be voted for

    // Phase 2: Challenge leaderboard
    private val challengeWins = mutableMapOf<String, Int>()  // playerId -> win count

    // Phase 2: Reaction/Buzz state
    private var reactionWinner: String? = null

    // Phase 3: Wild Card state
    private var wildCardMode: WildCardMode? = null
    private val wildCardData = mutableMapOf<String, String>()  // Player-specific wild card data

    /**
     * Phase 3: Set the multiplayer engine reference for asymmetric messaging.
     * Called by MultiplayerGameEngine after handler construction.
     */
    fun setMultiplayerEngine(engine: MultiplayerGameEngine) {
        this.mpEngine = engine
    }

    /**
     * Phase 3: Get all connected player IDs from the engine.
     */
    private fun getAllPlayerIds(): List<String> {
        val lobbyState = mpEngine?.let {
            // Access server through reflection or add a public getter
            // For now, return empty list - will need to add proper API
            emptyList<String>()
        } ?: emptyList()
        return lobbyState
    }

    override fun onStart(): GameState {
        isOver = false
        val result = engine.startGame()
        currentState = result.toGameState()
        return currentState!!
    }

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        return when (action) {
            GameActions.NEXT -> handleNext()
            GameActions.VOTE -> handleVote(playerId, data)
            GameActions.BUZZ -> handleBuzz(playerId)
            else -> null // Unknown action, no state change
        }
    }

    /**
     * Handle advancing to next prompt.
     * Clears any voting state from previous prompt.
     * Phase 3: Handles Wild Card asymmetric messaging.
     */
    private fun handleNext(): GameState? {
        // Clear voting state for new prompt
        votes.clear()
        votingInProgress = false
        votingForPlayerIds = emptyList()
        reactionWinner = null
        wildCardMode = null
        wildCardData.clear()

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
            // Game over
            isOver = true
            currentState = GameState(
                promptText = "",
                promptType = "",
                isGameOver = true,
                gameOverReason = "completed"
            )
            currentState
        }
    }

    /**
     * Handle a player voting.
     * Used for Spotlight (rating performance) and Challenge (voting for winner).
     *
     * @param playerId Who voted
     * @param vote The vote data (could be player ID for winner, or star rating)
     */
    private fun handleVote(playerId: String, vote: String?): GameState? {
        vote ?: return null

        // Record the vote
        votes[playerId] = vote

        val currentPromptType = currentState?.promptType ?: return null

        // Check if all players have voted (excluding the person being voted on for Spotlight)
        val expectedVotes = when (currentPromptType.uppercase()) {
            "SPOTLIGHT" -> totalPlayers - 1  // Everyone except spotlight player
            "CHALLENGE" -> totalPlayers - votingForPlayerIds.size  // Everyone except competitors
            else -> totalPlayers
        }

        return if (votes.size >= expectedVotes) {
            // All votes in - tally and reveal results
            tallyVotesAndShowResults(currentPromptType)
        } else {
            // Still waiting for more votes
            GameState(
                promptText = currentState?.promptText ?: "Waiting for votes...",
                promptType = currentPromptType,
                playerNames = currentState?.playerNames ?: emptyList(),
                metadata = mapOf(
                    "voting_in_progress" to "true",
                    "votes_collected" to votes.size.toString(),
                    "votes_needed" to expectedVotes.toString()
                )
            )
        }
    }

    /**
     * Tally votes and create result state.
     */
    private fun tallyVotesAndShowResults(promptType: String): GameState {
        val voteCounts = votes.values.groupingBy { it }.eachCount()
        val winner = voteCounts.maxByOrNull { it.value }?.key

        return when (promptType.uppercase()) {
            "CHALLENGE" -> {
                // Award challenge win
                if (winner != null) {
                    challengeWins[winner] = (challengeWins[winner] ?: 0) + 1
                }

                GameState(
                    promptText = "Winner: ${getWinnerDisplay(winner)}!",
                    promptType = "challenge_result",
                    metadata = buildMap {
                        put("winner_id", winner ?: "tie")
                        put("vote_counts", voteCounts.toString())
                        put("leaderboard", challengeWins.toString())
                        // Format leaderboard nicely
                        val sortedLeaders = challengeWins.entries
                            .sortedByDescending { it.value }
                            .take(5)
                            .joinToString(", ") { "${it.key}: ${it.value}" }
                        put("leaderboard_display", sortedLeaders)
                    }
                )
            }

            "SPOTLIGHT" -> {
                // Calculate average rating if votes are numeric (1-5 stars)
                val averageRating = votes.values.mapNotNull { it.toIntOrNull() }.average()

                GameState(
                    promptText = if (averageRating.isNaN()) {
                        "Results are in!"
                    } else {
                        val rounded = (averageRating * 10).toInt() / 10.0
                        "Rating: $rounded stars!"
                    },
                    promptType = "spotlight_result",
                    metadata = mapOf(
                        "vote_counts" to voteCounts.toString(),
                        "average_rating" to if (averageRating.isNaN()) "0" else averageRating.toString()
                    )
                )
            }

            else -> {
                // Generic vote result
                GameState(
                    promptText = "Voting complete!",
                    promptType = "vote_result",
                    metadata = mapOf("vote_counts" to voteCounts.toString())
                )
            }
        }
    }

    /**
     * Handle buzz-in for reaction prompts.
     * First player to buzz wins.
     */
    private fun handleBuzz(playerId: String): GameState? {
        if (reactionWinner != null) {
            // Already have a winner, ignore subsequent buzzes
            return null
        }

        reactionWinner = playerId

        return GameState(
            promptText = "${getWinnerDisplay(playerId)} was FIRST!",
            promptType = "reaction_result",
            metadata = mapOf("winner_id" to playerId)
        )
    }

    /**
     * Phase 3: Handle Wild Card asymmetric prompts.
     * Uses targeted messaging to send different states to different players.
     */
    private fun handleWildCardAsymmetric(baseState: GameState) {
        val engine = mpEngine ?: return

        // Determine Wild Card mode from metadata
        val mode = when (baseState.metadata["wild_card_mode"]) {
            "secret_mission" -> WildCardMode.SECRET_MISSION
            "hidden_role" -> WildCardMode.HIDDEN_ROLE
            "spy_game" -> WildCardMode.SPY_GAME
            "truth_lie" -> WildCardMode.TRUTH_LIE
            else -> WildCardMode.NORMAL
        }

        wildCardMode = mode

        when (mode) {
            WildCardMode.SECRET_MISSION -> handleSecretMission(engine, baseState)
            WildCardMode.HIDDEN_ROLE -> handleHiddenRole(engine, baseState)
            WildCardMode.SPY_GAME -> handleSpyGame(engine, baseState)
            WildCardMode.TRUTH_LIE -> handleTruthLie(engine, baseState)
            WildCardMode.NORMAL -> {
                // Regular wild card, just broadcast normally
                engine.broadcastState(baseState)
            }
        }
    }

    /**
     * SECRET MISSION: One player gets a secret mission, others see generic prompt.
     * Example: "Make Bob laugh without him realizing it's your mission"
     */
    private fun handleSecretMission(engine: MultiplayerGameEngine, baseState: GameState) {
        val missionPlayerId = baseState.metadata["mission_player_id"]
            ?: baseState.playerNames.randomOrNull()
            ?: return

        wildCardData["mission_player"] = missionPlayerId

        // Send secret mission to chosen player
        engine.sendToPlayer(missionPlayerId, GameState(
            promptText = baseState.metadata["secret_text"]
                ?: "SECRET MISSION: ${baseState.promptText}",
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
                promptText = baseState.metadata["public_text"]
                    ?: "Someone has a secret mission...",
                promptType = "wild_card",
                metadata = mapOf(
                    "wild_card_mode" to "secret_mission",
                    "has_secret_agent" to "true"
                )
            )
        )
    }

    /**
     * HIDDEN ROLE: One player is assigned a special role (spy, mole, etc.)
     * Example: "One of you is the MOLE. The mole must sabotage without being caught."
     */
    private fun handleHiddenRole(engine: MultiplayerGameEngine, baseState: GameState) {
        // Pick random player for the role
        val playerIds = getConnectedPlayerIds(engine)
        val rolePlayerId = playerIds.randomOrNull() ?: return

        wildCardData["role_player"] = rolePlayerId
        wildCardData["role_name"] = baseState.metadata["role_name"] ?: "THE MOLE"

        // Send role assignment to chosen player
        engine.sendToPlayer(rolePlayerId, GameState(
            promptText = "You are ${wildCardData["role_name"]}!\n${baseState.metadata["role_instructions"] ?: baseState.promptText}",
            promptType = "wild_card_role",
            metadata = mapOf(
                "has_role" to "true",
                "role_name" to wildCardData["role_name"]!!
            )
        ))

        // Everyone else sees the generic prompt
        engine.broadcastExcept(
            excludedPlayerIds = listOf(rolePlayerId),
            state = baseState.copy(
                metadata = baseState.metadata + mapOf(
                    "has_hidden_role" to "true",
                    "role_name" to wildCardData["role_name"]!!
                )
            )
        )
    }

    /**
     * SPY GAME: One spy, everyone else tries to find them.
     * Example: "One player is a SPY. Everyone else: Ask questions to find the spy!"
     */
    private fun handleSpyGame(engine: MultiplayerGameEngine, baseState: GameState) {
        val playerIds = getConnectedPlayerIds(engine)
        val spyId = playerIds.randomOrNull() ?: return

        wildCardData["spy_player"] = spyId

        // Send spy role
        engine.sendToPlayer(spyId, GameState(
            promptText = "You are the SPY! ${baseState.metadata["spy_instructions"] ?: "Blend in and don't get caught!"}",
            promptType = "wild_card_spy",
            metadata = mapOf(
                "is_spy" to "true",
                "spy_objective" to (baseState.metadata["spy_objective"] ?: "survival")
            )
        ))

        // Everyone else tries to find the spy
        engine.broadcastExcept(
            excludedPlayerIds = listOf(spyId),
            state = GameState(
                promptText = baseState.metadata["hunter_text"]
                    ?: "One of you is a SPY! Ask questions to find them!",
                promptType = "wild_card",
                metadata = mapOf(
                    "wild_card_mode" to "spy_game",
                    "is_hunter" to "true"
                )
            )
        )
    }

    /**
     * TRUTH/LIE: Players tell truths or lies, one judges.
     */
    private fun handleTruthLie(engine: MultiplayerGameEngine, baseState: GameState) {
        val playerIds = getConnectedPlayerIds(engine)
        val judgeId = playerIds.randomOrNull() ?: return

        wildCardData["judge_player"] = judgeId

        // Judge sees instructions
        engine.sendToPlayer(judgeId, GameState(
            promptText = "You are the JUDGE! ${baseState.metadata["judge_instructions"] ?: "Listen and determine truth from lies."}",
            promptType = "wild_card_judge",
            metadata = mapOf("is_judge" to "true")
        ))

        // Everyone else sees the challenge
        engine.broadcastExcept(
            excludedPlayerIds = listOf(judgeId),
            state = baseState.copy(
                metadata = baseState.metadata + mapOf(
                    "has_judge" to "true",
                    "wild_card_mode" to "truth_lie"
                )
            )
        )
    }

    /**
     * Get all connected player IDs from the multiplayer engine.
     */
    private fun getConnectedPlayerIds(engine: MultiplayerGameEngine): List<String> {
        return engine.getConnectedPlayerIds()
    }

    /**
     * Helper to get displayable winner name.
     * In practice, you'd look up the player name from the player ID.
     */
    private fun getWinnerDisplay(playerId: String?): String {
        return playerId ?: "Nobody"
    }

    override fun isGameOver(): Boolean {
        return isOver || engine.isGameOver()
    }

    override fun getCurrentState(): GameState {
        return currentState ?: GameState(
            promptText = "",
            promptType = "",
            isGameOver = true,
            gameOverReason = "not_started"
        )
    }

    /**
     * Convert a PromptResult to a GameState for network transmission.
     * Includes metadata hints for voting UI.
     */
    private fun PromptResult.toGameState(): GameState {
        val metadata = mutableMapOf<String, String>()

        // Add voting hints based on prompt type
        when (type.name.uppercase()) {
            "SPOTLIGHT" -> {
                metadata["supports_voting"] = "true"
                metadata["vote_type"] = "rating"  // 1-5 star rating
                metadata["vote_instruction"] = "Rate the performance!"
                // Store who's in spotlight so they don't vote for themselves
                if (playerNames.isNotEmpty()) {
                    votingForPlayerIds = playerNames  // The spotlight player(s)
                    metadata["spotlight_player_ids"] = playerNames.joinToString(",")
                }
            }

            "CHALLENGE" -> {
                metadata["supports_voting"] = "true"
                metadata["vote_type"] = "winner"  // Vote for who won
                metadata["vote_instruction"] = "Who won?"
                // Store competitors so they don't vote for themselves
                votingForPlayerIds = playerNames
                metadata["competitor_ids"] = playerNames.joinToString(",")
                metadata["leaderboard"] = challengeWins.toString()
            }

            "WILDCARD" -> {
                // Could support voting for future wild card variants
                metadata["supports_voting"] = "false"
            }
        }

        return GameState(
            promptText = text,
            promptType = type.name,
            playerNames = playerNames,
            isVirusCure = isVirusCure,
            activeVirusCount = activeVirusCount,
            hasMinigameSecondary = hasMinigameSecondary,
            isMinigameSecondary = isMinigameSecondary,
            isGameOver = false,
            metadata = metadata
        )
    }
}
