package com.kelson.toucan.ui.screens.multiplayer.funnybirds.preview

import com.kelson.toucan.domain.models.*
import com.kelson.toucan.util.currentTimeMillis

/**
 * Preview data for Funny Birds UI components.
 */
object FunnyBirdsPreviewData {

    val samplePrompts = listOf(
        FunnyBirdsPrompt(
            id = "prompt_1",
            text = "What's the worst thing to say on a first date?",
            isBlank = false
        ),
        FunnyBirdsPrompt(
            id = "prompt_2",
            text = "The last thing you want to hear from your doctor is ____.",
            isBlank = true
        ),
        FunnyBirdsPrompt(
            id = "prompt_3",
            text = "What would be the worst superpower to have?",
            isBlank = false
        ),
        FunnyBirdsPrompt(
            id = "prompt_4",
            text = "My secret talent is ____.",
            isBlank = true
        )
    )

    val samplePlayers = listOf(
        FunnyBirdsPlayer(
            id = "player_0",
            name = "Alice",
            score = 500,
            assignedPromptIds = listOf("prompt_1", "prompt_2"),
            submittedAnswers = listOf(
                FunnyBirdsAnswer("prompt_1", "player_0", "I'm actually your long-lost twin"),
                FunnyBirdsAnswer("prompt_2", "player_0", "Oops, wrong patient!")
            )
        ),
        FunnyBirdsPlayer(
            id = "player_1",
            name = "Bob",
            score = 300,
            assignedPromptIds = listOf("prompt_2", "prompt_3"),
            submittedAnswers = listOf(
                FunnyBirdsAnswer("prompt_2", "player_1", "I've only seen this on YouTube"),
                FunnyBirdsAnswer("prompt_3", "player_1", "Reading minds, but only boring thoughts")
            )
        ),
        FunnyBirdsPlayer(
            id = "player_2",
            name = "Charlie",
            score = 400,
            assignedPromptIds = listOf("prompt_3", "prompt_4"),
            submittedAnswers = listOf(
                FunnyBirdsAnswer("prompt_3", "player_2", "Turning invisible but only when sneezing"),
                FunnyBirdsAnswer("prompt_4", "player_2", "Professional pillow fluffing")
            )
        ),
        FunnyBirdsPlayer(
            id = "player_3",
            name = "Diana",
            score = 600,
            assignedPromptIds = listOf("prompt_4", "prompt_1"),
            submittedAnswers = listOf(
                FunnyBirdsAnswer("prompt_4", "player_3", "Crying on command"),
                FunnyBirdsAnswer("prompt_1", "player_3", "Want to see my stamp collection?")
            )
        )
    )

    val sampleMatchups = listOf(
        FunnyBirdsMatchup(
            promptId = "prompt_1",
            answer1 = FunnyBirdsAnswer("prompt_1", "player_0", "I'm actually your long-lost twin"),
            answer2 = FunnyBirdsAnswer("prompt_1", "player_3", "Want to see my stamp collection?"),
            votes = mapOf("player_1" to "player_3", "player_2" to "player_0")
        ),
        FunnyBirdsMatchup(
            promptId = "prompt_2",
            answer1 = FunnyBirdsAnswer("prompt_2", "player_0", "Oops, wrong patient!"),
            answer2 = FunnyBirdsAnswer("prompt_2", "player_1", "I've only seen this on YouTube"),
            votes = mapOf("player_2" to "player_1", "player_3" to "player_1")
        )
    )

    // Writing phase state
    val writingState = FunnyBirdsGameState(
        phase = FunnyBirdsPhase.WRITING,
        roundNumber = 1,
        totalRounds = 3,
        players = samplePlayers.map { it.copy(submittedAnswers = emptyList()) },
        prompts = samplePrompts,
        phaseEndTime = currentTimeMillis() + 45_000
    )

    // Voting phase state
    val votingState = FunnyBirdsGameState(
        phase = FunnyBirdsPhase.VOTING,
        roundNumber = 1,
        totalRounds = 3,
        players = samplePlayers,
        prompts = samplePrompts,
        matchups = sampleMatchups,
        currentMatchupIndex = 0,
        phaseEndTime = currentTimeMillis() + 20_000
    )

    // Round results state
    val resultsState = FunnyBirdsGameState(
        phase = FunnyBirdsPhase.ROUND_RESULTS,
        roundNumber = 1,
        totalRounds = 3,
        players = samplePlayers,
        prompts = samplePrompts,
        matchups = sampleMatchups,
        phaseEndTime = currentTimeMillis() + 10_000
    )

    // Game over state
    val gameOverState = FunnyBirdsGameState(
        phase = FunnyBirdsPhase.GAME_OVER,
        roundNumber = 3,
        totalRounds = 3,
        players = samplePlayers.mapIndexed { index, player ->
            player.copy(score = (4 - index) * 500) // Diana: 2000, Alice: 1500, Bob: 1000, Charlie: 500
        }
    )
}
