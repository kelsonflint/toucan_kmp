package com.kelson.toucan.domain.multiplayer.handlers

import com.kelson.toucan.domain.models.*
import com.kelson.toucan.domain.multiplayer.GameModeHandler
import com.kelson.toucan.domain.multiplayer.GameState
import com.kelson.toucan.util.currentTimeMillis
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Simple player info passed from the lobby.
 */
data class PlayerInfo(
    val id: String,
    val name: String
)

/**
 * Multiplayer handler for Funny Birds game mode.
 *
 * This is a party game where:
 * - Each player gets 2 prompts (questions or fill-in-the-blank)
 * - Everyone writes answers during the Writing phase (90 sec)
 * - During Voting, pairs of answers are shown and players vote for their favorite
 * - Points are awarded based on votes received
 * - Game runs for 3 rounds, highest score wins
 */
class FunnyBirdsModeHandler(
    private val playerInfos: List<PlayerInfo>,
    private val prompts: List<FunnyBirdsPrompt>,
    private val settings: FunnyBirdsSettings = FunnyBirdsSettings()
) : GameModeHandler {

    private var gameState: FunnyBirdsGameState
    private val json = Json { ignoreUnknownKeys = true }

    // Track prompts that have been used across all rounds to prevent duplicates
    private val usedPromptIds = mutableSetOf<String>()

    init {
        // Initialize with empty state, will be populated in onStart
        gameState = FunnyBirdsGameState(
            phase = FunnyBirdsPhase.WAITING_TO_START,
            players = emptyList(),
            settings = settings,
            totalRounds = settings.totalRounds
        )
    }

    override fun onStart(): GameState {
        // Create players using actual IDs from lobby
        val players = playerInfos.map { info ->
            FunnyBirdsPlayer(
                id = info.id,
                name = info.name
            )
        }

        // Assign prompts to players (2 per player, each prompt to 2 players)
        val assignedPlayers = assignPromptsToPlayers(players)

        // Start with GET_READY phase
        val phaseEndTime = currentTimeMillis() + (settings.getReadyDuration * 1000L)

        gameState = FunnyBirdsGameState(
            phase = FunnyBirdsPhase.GET_READY,
            roundNumber = 1,
            totalRounds = settings.totalRounds,
            players = assignedPlayers,
            prompts = gameState.prompts,
            phaseEndTime = phaseEndTime,
            settings = settings
        )

        return toNetworkState()
    }

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        return when (action) {
            FunnyBirdsActions.SUBMIT_ANSWER -> handleSubmitAnswer(playerId, data)
            FunnyBirdsActions.VOTE -> handleVote(playerId, data)
            FunnyBirdsActions.ADVANCE_PHASE -> handleAdvancePhase()
            FunnyBirdsActions.START_NEW_ROUND -> handleStartNewRound()
            else -> null
        }
    }

    override fun isGameOver(): Boolean = gameState.phase == FunnyBirdsPhase.GAME_OVER

    override fun getCurrentState(): GameState = toNetworkState()

    // ==================== ACTION HANDLERS ====================

    private fun handleSubmitAnswer(playerId: String, data: String?): GameState? {
        if (gameState.phase != FunnyBirdsPhase.WRITING) return null
        if (data == null) return null

        // data format: "promptId:answerText"
        val parts = data.split(":", limit = 2)
        if (parts.size != 2) return null
        val (promptId, answerText) = parts

        val player = gameState.getPlayerById(playerId) ?: return null

        // Check if player is assigned this prompt
        if (promptId !in player.assignedPromptIds) return null

        // Check if already submitted for this prompt
        if (player.submittedAnswers.any { it.promptId == promptId }) return null

        val answer = FunnyBirdsAnswer(
            promptId = promptId,
            playerId = playerId,
            answerText = answerText.trim()
        )

        val updatedPlayers = gameState.players.map { p ->
            if (p.id == playerId) {
                p.copy(submittedAnswers = p.submittedAnswers + answer)
            } else p
        }

        gameState = gameState.copy(players = updatedPlayers)

        // Auto-advance if everyone has submitted
        if (gameState.copy(players = updatedPlayers).allPlayersSubmitted) {
            return handleAdvancePhase()
        }

        return toNetworkState()
    }

    private fun handleVote(playerId: String, votedForPlayerId: String?): GameState? {
        if (gameState.phase != FunnyBirdsPhase.VOTING) return null
        if (votedForPlayerId == null) return null

        val currentMatchup = gameState.currentMatchup ?: return null

        // Can't vote if you're one of the answerers
        if (playerId == currentMatchup.answer1.playerId ||
            playerId == currentMatchup.answer2.playerId) return null

        // Can't vote twice
        if (currentMatchup.votes.containsKey(playerId)) return null

        // Validate votedForPlayerId is one of the answerers
        if (votedForPlayerId != currentMatchup.answer1.playerId &&
            votedForPlayerId != currentMatchup.answer2.playerId) return null

        val updatedMatchup = currentMatchup.copy(
            votes = currentMatchup.votes + (playerId to votedForPlayerId)
        )

        val updatedMatchups = gameState.matchups.toMutableList()
        updatedMatchups[gameState.currentMatchupIndex] = updatedMatchup

        gameState = gameState.copy(matchups = updatedMatchups)

        // Auto-advance if all votes are in
        if (gameState.copy(matchups = updatedMatchups).allVotesInForCurrentMatchup) {
            return handleAdvancePhase()
        }

        return toNetworkState()
    }

    private fun handleAdvancePhase(): GameState? {
        val newPhase = when (gameState.phase) {
            FunnyBirdsPhase.WAITING_TO_START -> {
                // This shouldn't happen, game starts via onStart()
                return null
            }
            FunnyBirdsPhase.GET_READY -> {
                // Countdown finished, move to WRITING
                FunnyBirdsPhase.WRITING
            }
            FunnyBirdsPhase.WRITING -> {
                // Fill in default answers for players who didn't submit
                fillDefaultAnswers()
                // Create matchups from submitted answers
                createMatchups()
                FunnyBirdsPhase.VOTING
            }
            FunnyBirdsPhase.VOTING -> {
                // Award points for current matchup
                awardPointsForCurrentMatchup()
                // Show matchup results before moving to next matchup
                FunnyBirdsPhase.MATCHUP_RESULTS
            }
            FunnyBirdsPhase.MATCHUP_RESULTS -> {
                // After showing results, either move to next matchup or round results
                if (gameState.isLastMatchup) {
                    FunnyBirdsPhase.ROUND_RESULTS
                } else {
                    // Move to next matchup
                    gameState = gameState.copy(
                        currentMatchupIndex = gameState.currentMatchupIndex + 1
                    )
                    FunnyBirdsPhase.VOTING
                }
            }
            FunnyBirdsPhase.ROUND_RESULTS -> {
                if (gameState.isLastRound) {
                    FunnyBirdsPhase.GAME_OVER
                } else {
                    // Start new round via separate action
                    return null
                }
            }
            FunnyBirdsPhase.GAME_OVER -> FunnyBirdsPhase.GAME_OVER
        }

        val phaseDuration = getPhaseDuration(newPhase)
        val phaseEndTime = if (phaseDuration > 0 && newPhase != FunnyBirdsPhase.GAME_OVER) {
            currentTimeMillis() + (phaseDuration * 1000L)
        } else null

        gameState = gameState.copy(
            phase = newPhase,
            phaseEndTime = phaseEndTime
        )

        return toNetworkState()
    }

    private fun handleStartNewRound(): GameState? {
        if (gameState.phase != FunnyBirdsPhase.ROUND_RESULTS) return null
        if (gameState.isLastRound) return null

        // Keep scores, reset everything else for new round
        val playersWithoutAnswers = gameState.players.map { p ->
            p.copy(
                assignedPromptIds = emptyList(),
                submittedAnswers = emptyList()
            )
        }

        // Re-assign prompts for the new round
        val assignedPlayers = assignPromptsToPlayers(playersWithoutAnswers)

        val phaseEndTime = currentTimeMillis() + (settings.writingDuration * 1000L)

        gameState = gameState.copy(
            phase = FunnyBirdsPhase.WRITING,
            roundNumber = gameState.roundNumber + 1,
            players = assignedPlayers,
            matchups = emptyList(),
            currentMatchupIndex = 0,
            phaseEndTime = phaseEndTime
        )

        return toNetworkState()
    }

    // ==================== HELPER METHODS ====================

    private fun assignPromptsToPlayers(players: List<FunnyBirdsPlayer>): List<FunnyBirdsPlayer> {
        val playerCount = players.size
        val promptsNeeded = playerCount  // N prompts for N players (each prompt to 2 players)

        // Get unused prompts first
        val unusedPrompts = prompts.filter { it.id !in usedPromptIds }

        // If we don't have enough unused prompts, reset the used set (reshuffle all)
        val availablePrompts = if (unusedPrompts.size < promptsNeeded) {
            usedPromptIds.clear()
            prompts
        } else {
            unusedPrompts
        }

        // Shuffle and select prompts for this round (ensuring no duplicates)
        val selectedPrompts = availablePrompts.shuffled().take(promptsNeeded)

        // Mark these prompts as used
        selectedPrompts.forEach { usedPromptIds.add(it.id) }

        // Store selected prompts
        gameState = gameState.copy(prompts = selectedPrompts)

        // Create assignment pairs - each prompt goes to 2 adjacent players
        val shuffledPlayers = players.shuffled()
        val updatedPlayers = shuffledPlayers.mapIndexed { index, player ->
            // Player gets prompt at their index and the next index (wrapping)
            val prompt1Index = index
            val prompt2Index = (index + 1) % promptsNeeded

            val assignedIds = if (promptsNeeded >= 2) {
                listOf(
                    selectedPrompts[prompt1Index].id,
                    selectedPrompts[prompt2Index].id
                )
            } else {
                // Edge case: only 1 prompt available
                listOf(selectedPrompts[0].id)
            }

            player.copy(assignedPromptIds = assignedIds)
        }

        return updatedPlayers
    }

    private fun fillDefaultAnswers() {
        // List of default random answers for players who didn't submit
        val defaultAnswers = listOf(
            "I forgot to think of something funny",
            "My cat wrote this answer",
            "Error 404: Humor not found",
            "I was too busy eating snacks",
            "Insert clever answer here",
            "My brain went on vacation",
            "Ask me again in 5 minutes",
            "I'm not creative enough for this",
            "The dog ate my answer",
            "I plead the fifth",
            "Something something funny",
            "This is definitely the right answer",
            "I meant to write something better",
            "Technical difficulties, please stand by",
            "My lawyer advised me not to answer"
        )

        val updatedPlayers = gameState.players.map { player ->
            val missingPromptIds = player.assignedPromptIds.filter { promptId ->
                player.submittedAnswers.none { it.promptId == promptId }
            }

            if (missingPromptIds.isEmpty()) {
                player
            } else {
                val newAnswers = missingPromptIds.map { promptId ->
                    FunnyBirdsAnswer(
                        promptId = promptId,
                        playerId = player.id,
                        answerText = defaultAnswers.random()
                    )
                }
                player.copy(submittedAnswers = player.submittedAnswers + newAnswers)
            }
        }

        gameState = gameState.copy(players = updatedPlayers)
    }

    private fun createMatchups() {
        // Group answers by prompt
        val answersByPrompt = mutableMapOf<String, MutableList<FunnyBirdsAnswer>>()

        gameState.players.forEach { player ->
            player.submittedAnswers.forEach { answer ->
                answersByPrompt.getOrPut(answer.promptId) { mutableListOf() }.add(answer)
            }
        }

        // Create matchups - each prompt should have 2 answers
        val matchups = answersByPrompt.mapNotNull { (promptId, answers) ->
            if (answers.size >= 2) {
                FunnyBirdsMatchup(
                    promptId = promptId,
                    answer1 = answers[0],
                    answer2 = answers[1]
                )
            } else null
        }.shuffled()

        gameState = gameState.copy(
            matchups = matchups,
            currentMatchupIndex = 0,
            phaseEndTime = currentTimeMillis() + (settings.votingDuration * 1000L)
        )
    }

    private fun awardPointsForCurrentMatchup() {
        val matchup = gameState.currentMatchup ?: return

        val updatedPlayers = gameState.players.map { player ->
            val votesReceived = when (player.id) {
                matchup.answer1.playerId -> matchup.answer1Votes
                matchup.answer2.playerId -> matchup.answer2Votes
                else -> 0
            }
            // Award points equal to votes received (could multiply by 100 for bigger numbers)
            player.copy(score = player.score + (votesReceived * 100))
        }

        gameState = gameState.copy(players = updatedPlayers)
    }

    private fun getPhaseDuration(phase: FunnyBirdsPhase): Int {
        return when (phase) {
            FunnyBirdsPhase.WAITING_TO_START -> 0
            FunnyBirdsPhase.GET_READY -> settings.getReadyDuration
            FunnyBirdsPhase.WRITING -> settings.writingDuration
            FunnyBirdsPhase.VOTING -> settings.votingDuration
            FunnyBirdsPhase.MATCHUP_RESULTS -> settings.matchupResultsDuration
            FunnyBirdsPhase.ROUND_RESULTS -> settings.resultsDuration
            FunnyBirdsPhase.GAME_OVER -> 0
        }
    }

    private fun toNetworkState(): GameState {
        val metadata = mapOf(
            "funnyBirdsState" to json.encodeToString(gameState)
        )

        return GameState(
            promptText = getPhasePrompt(),
            promptType = gameState.phase.name,
            playerNames = gameState.players.map { it.name },
            isGameOver = gameState.phase == FunnyBirdsPhase.GAME_OVER,
            gameOverReason = if (gameState.phase == FunnyBirdsPhase.GAME_OVER) {
                "Game Over! ${gameState.rankedPlayers.firstOrNull()?.name ?: "Someone"} wins!"
            } else null,
            metadata = metadata
        )
    }

    private fun getPhasePrompt(): String {
        return when (gameState.phase) {
            FunnyBirdsPhase.WAITING_TO_START -> "Waiting for game to start..."
            FunnyBirdsPhase.GET_READY -> "Get Ready!"
            FunnyBirdsPhase.WRITING -> "Write your funniest answers!"
            FunnyBirdsPhase.VOTING -> "Vote for your favorite answer!"
            FunnyBirdsPhase.MATCHUP_RESULTS -> "And the winner is..."
            FunnyBirdsPhase.ROUND_RESULTS -> "Round ${gameState.roundNumber} Results!"
            FunnyBirdsPhase.GAME_OVER -> "Game Over!"
        }
    }

    companion object {
        /**
         * Parse FunnyBirdsGameState from network GameState metadata
         */
        fun parseState(state: GameState): FunnyBirdsGameState? {
            val stateJson = state.metadata["funnyBirdsState"] ?: return null
            return try {
                Json.decodeFromString<FunnyBirdsGameState>(stateJson)
            } catch (e: Exception) {
                null
            }
        }
    }
}

/**
 * Action constants for Funny Birds game
 */
object FunnyBirdsActions {
    const val SUBMIT_ANSWER = "funny_birds_submit_answer"
    const val VOTE = "funny_birds_vote"
    const val ADVANCE_PHASE = "funny_birds_advance_phase"
    const val START_NEW_ROUND = "funny_birds_start_new_round"
}
