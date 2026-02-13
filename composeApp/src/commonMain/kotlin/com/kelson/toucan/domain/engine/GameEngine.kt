package com.kelson.toucan.domain.engine

import com.kelson.toucan.domain.models.*
import kotlin.random.Random

data class ActiveVirus(
    val primaryText: String,
    val cureText: String,
    val playerNames: List<String>,
    var promptsRemaining: Int
)

class GameEngine(
    private val deck: PromptDeck,
    private val players: List<String>,
    private val enabledPromptTypes: Set<PromptType> = PromptType.entries.toSet(),
    private val promptsPerGame: Int = 30
) {
    private val gamePrompts: MutableList<Prompt>
    private var currentPromptIndex = 0

    // Support multiple active viruses
    private val activeViruses = mutableListOf<ActiveVirus>()

    // For minigame secondary prompts (shown on next tap)
    private var pendingMinigameSecondary: String? = null
    private var pendingMinigameSecondaryPlayers: List<String> = emptyList()

    val availablePromptTypes: Set<PromptType>
        get() = deck.prompts.map { it.type }.toSet()

    fun getActiveViruses(): List<ActiveVirus> = activeViruses.toList()

    init {
        require(players.size >= 2) { "At least 2 players required" }
        require(deck.prompts.isNotEmpty()) { "Deck must have at least one prompt" }

        // Always include Normal prompts, plus any enabled types
        val typesToInclude = enabledPromptTypes + PromptType.Normal

        // Filter prompts by player count and enabled types
        val eligiblePrompts = deck.prompts.filter {
            it.numTargets <= players.size && it.type in typesToInclude
        }
        require(eligiblePrompts.isNotEmpty()) { "No prompts available for ${players.size} players" }

        // Shuffle and take a random subset for this game
        gamePrompts = eligiblePrompts
            .shuffled()
            .take(promptsPerGame)
            .toMutableList()

        // Ensure the first prompt is Normal (if possible)
        val normalIndex = gamePrompts.indexOfFirst { it.type == PromptType.Normal }
        if (normalIndex > 0) {
            val normalPrompt = gamePrompts.removeAt(normalIndex)
            gamePrompts.add(0, normalPrompt)
        }
    }

    fun startGame(): PromptResult {
        currentPromptIndex = 0
        activeViruses.clear()
        pendingMinigameSecondary = null
        pendingMinigameSecondaryPlayers = emptyList()

        return drawNextPrompt()!!
    }

    fun nextPrompt(): PromptResult? {
        // Check for pending minigame secondary first
        if (pendingMinigameSecondary != null) {
            val secondaryResult = PromptResult(
                text = pendingMinigameSecondary!!,
                type = PromptType.Minigame,
                isVirusCure = false,
                activeVirusCount = activeViruses.size,
                isMinigameSecondary = true,
                playerNames = pendingMinigameSecondaryPlayers
            )
            pendingMinigameSecondary = null
            pendingMinigameSecondaryPlayers = emptyList()
            return secondaryResult
        }

        // Decrement all virus counters
        activeViruses.forEach { it.promptsRemaining-- }

        // Check if any virus is ready to cure
        val virusToCure = activeViruses.find { it.promptsRemaining <= 0 }
        if (virusToCure != null) {
            activeViruses.remove(virusToCure)
            return PromptResult(
                text = virusToCure.cureText,
                type = PromptType.Virus,
                isVirusCure = true,
                activeVirusCount = activeViruses.size,
                playerNames = virusToCure.playerNames
            )
        }

        // Try to draw the next prompt
        val nextPrompt = drawNextPrompt()
        if (nextPrompt != null) {
            return nextPrompt
        }

        // No more prompts in deck - resolve remaining viruses
        if (activeViruses.isNotEmpty()) {
            val virus = activeViruses.removeAt(0)
            return PromptResult(
                text = virus.cureText,
                type = PromptType.Virus,
                isVirusCure = true,
                activeVirusCount = activeViruses.size,
                playerNames = virus.playerNames
            )
        }

        // Game is truly over
        return null
    }

    private fun drawNextPrompt(): PromptResult? {
        if (currentPromptIndex >= gamePrompts.size) {
            return null
        }

        val prompt = gamePrompts[currentPromptIndex]
        currentPromptIndex++

        // For virus prompts, use the same player order for both primary and secondary text
        val targetPlayers = if (prompt.numTargets > 0) players.shuffled().take(prompt.numTargets) else emptyList()
        val interpolatedText = interpolateWithPlayers(prompt.text, targetPlayers)

        if (prompt is VirusPrompt) {
            activeViruses.add(
                ActiveVirus(
                    primaryText = interpolatedText,
                    cureText = interpolateWithPlayers(prompt.secondary, targetPlayers),
                    playerNames = targetPlayers,
                    promptsRemaining = Random.nextInt(3, 6)
                )
            )
        }

        // Queue up minigame secondary if present
        if (prompt is MinigamePrompt && prompt.secondary != null) {
            pendingMinigameSecondary = interpolateWithPlayers(prompt.secondary, targetPlayers)
            pendingMinigameSecondaryPlayers = targetPlayers
        }

        return PromptResult(
            text = interpolatedText,
            type = prompt.type,
            isVirusCure = false,
            activeVirusCount = activeViruses.size,
            hasMinigameSecondary = prompt is MinigamePrompt && prompt.secondary != null,
            playerNames = targetPlayers
        )
    }

    private fun interpolateWithPlayers(text: String, targetPlayers: List<String>): String {
        var result = text
        for (player in targetPlayers) {
            if (!result.contains("%s")) break
            result = result.replaceFirst("%s", player)
        }
        return result
    }

    fun isGameOver(): Boolean {
        return currentPromptIndex >= gamePrompts.size &&
               activeViruses.isEmpty() &&
               pendingMinigameSecondary == null
    }
}
