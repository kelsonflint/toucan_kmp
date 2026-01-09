package com.kelson.toucan.domain.multiplayer

import kotlinx.serialization.Serializable

/**
 * Represents the current game state to be synced across all devices.
 * This is what gets broadcast from host to all clients.
 */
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
    // Additional metadata for specific game modes
    val metadata: Map<String, String> = emptyMap()
)

/**
 * Interface for game mode-specific logic in multiplayer.
 *
 * Each game mode implements this to define:
 * - How the game starts
 * - How player actions are handled
 * - When the game ends
 *
 * The MultiplayerGameEngine uses this to coordinate networking
 * while staying game-mode agnostic.
 */
interface GameModeHandler {

    /**
     * Called when the game starts.
     * @return Initial game state to broadcast to all clients
     */
    fun onStart(): GameState

    /**
     * Called when a player performs an action.
     *
     * @param playerId The player who performed the action
     * @param action The action type (e.g., "next", "buzz", "vote")
     * @param data Optional action data
     * @return New game state to broadcast, or null if no broadcast needed
     */
    fun onAction(playerId: String, action: String, data: String?): GameState?

    /**
     * Check if the game is over.
     */
    fun isGameOver(): Boolean

    /**
     * Get the current game state without advancing.
     * Useful for reconnecting players.
     */
    fun getCurrentState(): GameState
}

/**
 * Common action types used across game modes.
 */
object GameActions {
    const val NEXT = "next"
    const val READY = "ready"
    const val BUZZ = "buzz"
    const val VOTE = "vote"
    const val SELECT = "select"
    const val SKIP = "skip"
    const val CORRECT = "correct"
    const val INCORRECT = "incorrect"
}

/**
 * Represents an emote received from another player.
 */
data class EmoteEvent(
    val playerId: String,
    val playerName: String,
    val emoji: String
)
