package com.kelson.toucan.domain.models

import kotlinx.serialization.Serializable

/**
 * Game phases for Funny Birds
 */
@Serializable
enum class FunnyBirdsPhase {
    WAITING_TO_START,   // Players in lobby, waiting for host to start
    GET_READY,          // Countdown before writing phase begins (3 sec)
    WRITING,            // Players write answers to their prompts (90 sec)
    VOTING,             // Players vote on pairs of answers (30 sec per matchup)
    MATCHUP_RESULTS,    // Show winner and points for current matchup (5 sec)
    ROUND_RESULTS,      // Show rankings after all matchups (10 sec)
    GAME_OVER           // Final results after all rounds
}

/**
 * A prompt that players answer
 */
@Serializable
data class FunnyBirdsPrompt(
    val id: String,
    val text: String,
    val isBlank: Boolean = false  // true for fill-in-the-blank, false for questions
)

/**
 * An answer submitted by a player
 */
@Serializable
data class FunnyBirdsAnswer(
    val promptId: String,
    val playerId: String,
    val answerText: String
)

/**
 * A matchup between two answers for the same prompt
 */
@Serializable
data class FunnyBirdsMatchup(
    val promptId: String,
    val answer1: FunnyBirdsAnswer,
    val answer2: FunnyBirdsAnswer,
    val votes: Map<String, String> = emptyMap()  // voterId -> answerer's playerId
) {
    val answer1Votes: Int get() = votes.count { it.value == answer1.playerId }
    val answer2Votes: Int get() = votes.count { it.value == answer2.playerId }
}

/**
 * A player in the Funny Birds game
 */
@Serializable
data class FunnyBirdsPlayer(
    val id: String,
    val name: String,
    val score: Int = 0,
    val assignedPromptIds: List<String> = emptyList(),  // 2 prompts per player
    val submittedAnswers: List<FunnyBirdsAnswer> = emptyList()
) {
    val hasSubmittedAll: Boolean get() = submittedAnswers.size >= assignedPromptIds.size
}

/**
 * Complete game state for Funny Birds
 */
@Serializable
data class FunnyBirdsGameState(
    val phase: FunnyBirdsPhase,
    val roundNumber: Int = 1,
    val totalRounds: Int = 3,
    val players: List<FunnyBirdsPlayer>,
    val prompts: List<FunnyBirdsPrompt> = emptyList(),
    val matchups: List<FunnyBirdsMatchup> = emptyList(),
    val currentMatchupIndex: Int = 0,
    val phaseEndTime: Long? = null,
    val settings: FunnyBirdsSettings = FunnyBirdsSettings()
) {
    val currentMatchup: FunnyBirdsMatchup?
        get() = matchups.getOrNull(currentMatchupIndex)

    val allPlayersSubmitted: Boolean
        get() = players.all { it.hasSubmittedAll }

    val allVotesInForCurrentMatchup: Boolean
        get() {
            val matchup = currentMatchup ?: return true
            // Players who submitted this matchup's answers can't vote
            val eligibleVoters = players.filter {
                it.id != matchup.answer1.playerId && it.id != matchup.answer2.playerId
            }
            return eligibleVoters.all { matchup.votes.containsKey(it.id) }
        }

    val isLastMatchup: Boolean
        get() = currentMatchupIndex >= matchups.size - 1

    val isLastRound: Boolean
        get() = roundNumber >= totalRounds

    fun getPlayerById(id: String): FunnyBirdsPlayer? = players.find { it.id == id }

    fun getPromptById(id: String): FunnyBirdsPrompt? = prompts.find { it.id == id }

    val rankedPlayers: List<FunnyBirdsPlayer>
        get() = players.sortedByDescending { it.score }
}

/**
 * Game settings for Funny Birds
 */
@Serializable
data class FunnyBirdsSettings(
    val getReadyDuration: Int = 3,          // seconds for get ready countdown
    val writingDuration: Int = 90,          // seconds for writing phase
    val votingDuration: Int = 30,           // seconds per matchup voting
    val matchupResultsDuration: Int = 5,    // seconds to show each matchup results
    val resultsDuration: Int = 10,          // seconds for round results
    val totalRounds: Int = 3,
    val promptsPerPlayer: Int = 2,
    val autoAdvance: Boolean = true
)

/**
 * JSON format for loading prompts from deck files
 */
@Serializable
data class FunnyBirdsPromptJson(
    val text: String,
    val isBlank: Boolean = false
)

@Serializable
data class FunnyBirdsDeckJson(
    val id: String,
    val name: String,
    val description: String,
    val prompts: List<FunnyBirdsPromptJson>
)
