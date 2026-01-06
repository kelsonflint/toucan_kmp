package com.kelson.toucan.domain.multiplayer.handlers

import com.kelson.toucan.domain.engine.GameEngine
import com.kelson.toucan.domain.models.PromptResult
import com.kelson.toucan.domain.multiplayer.GameActions
import com.kelson.toucan.domain.multiplayer.GameModeHandler
import com.kelson.toucan.domain.multiplayer.GameState

/**
 * Multiplayer handler for ToucanDrink and ItTakesTou game modes.
 *
 * These modes are simple turn-based prompt displays where:
 * - Host draws prompts from the deck
 * - Any player can tap "Next" to advance
 * - Game ends when deck is exhausted
 *
 * This handler wraps the existing [GameEngine] to add multiplayer support
 * without modifying the engine itself.
 */
class DrinkModeHandler(
    private val engine: GameEngine
) : GameModeHandler {

    private var currentState: GameState? = null
    private var isOver = false

    override fun onStart(): GameState {
        isOver = false
        val result = engine.startGame()
        currentState = result.toGameState()
        return currentState!!
    }

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        return when (action) {
            GameActions.NEXT -> {
                val result = engine.nextPrompt()
                if (result != null) {
                    currentState = result.toGameState()
                    currentState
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
            else -> null // Unknown action, no state change
        }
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
     */
    private fun PromptResult.toGameState(): GameState {
        return GameState(
            promptText = text,
            promptType = type.name,
            playerNames = playerNames,
            isVirusCure = isVirusCure,
            activeVirusCount = activeVirusCount,
            hasMinigameSecondary = hasMinigameSecondary,
            isMinigameSecondary = isMinigameSecondary,
            isGameOver = false
        )
    }
}
