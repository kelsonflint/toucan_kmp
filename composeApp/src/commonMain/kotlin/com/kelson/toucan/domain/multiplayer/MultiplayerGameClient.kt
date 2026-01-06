package com.kelson.toucan.domain.multiplayer

import com.kelson.toucan.network.ToucanClient
import com.kelson.toucan.network.messages.GameMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Client-side game state receiver for multiplayer.
 *
 * This runs on CLIENT devices (non-host) and:
 * - Receives game state broadcasts from the host
 * - Converts network messages to GameState for UI
 * - Sends player actions back to the host
 *
 * ## Usage:
 * ```kotlin
 * val mpClient = MultiplayerGameClient(client, scope)
 * mpClient.startListening()
 *
 * // React to state changes
 * mpClient.gameState.collect { state ->
 *     updateClientUI(state)
 * }
 *
 * // Send actions
 * mpClient.sendAction("next")
 * ```
 */
class MultiplayerGameClient(
    private val client: ToucanClient,
    private val scope: CoroutineScope
) {
    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    private val _isGameOver = MutableStateFlow(false)
    val isGameOver: StateFlow<Boolean> = _isGameOver.asStateFlow()

    private val _gameOverReason = MutableStateFlow<String?>(null)
    val gameOverReason: StateFlow<String?> = _gameOverReason.asStateFlow()

    /**
     * Start listening for game state messages from the host.
     */
    fun startListening() {
        scope.launch {
            client.messages.collect { message ->
                handleMessage(message)
            }
        }
    }

    /**
     * Send a player action to the host.
     *
     * @param action The action type (e.g., "next", "buzz", "vote")
     * @param data Optional action data
     */
    fun sendAction(action: String, data: String? = null) {
        scope.launch {
            val playerId = client.playerId.value ?: return@launch
            client.send(GameMessage.PlayerAction(playerId, action, data))
        }
    }

    /**
     * Convenience method to request next turn.
     */
    fun requestNextTurn() {
        sendAction(GameActions.NEXT)
    }

    /**
     * Send a buzz-in action (for trivia, etc.).
     */
    fun buzz() {
        sendAction(GameActions.BUZZ)
    }

    /**
     * Send a vote action.
     */
    fun vote(targetId: String) {
        sendAction(GameActions.VOTE, targetId)
    }

    /**
     * Send a selection action.
     */
    fun select(selection: String) {
        sendAction(GameActions.SELECT, selection)
    }

    private fun handleMessage(message: GameMessage) {
        when (message) {
            is GameMessage.PromptSync -> {
                _gameState.value = GameState(
                    promptText = message.promptText,
                    promptType = message.promptType,
                    playerNames = emptyList(), // Already interpolated in text
                    isVirusCure = message.isVirusCure,
                    activeVirusCount = message.activeVirusCount,
                    hasMinigameSecondary = message.hasMinigameSecondary,
                    isMinigameSecondary = message.isMinigameSecondary,
                    isGameOver = false,
                    metadata = message.metadata
                )
            }

            is GameMessage.GameEnded -> {
                _isGameOver.value = true
                _gameOverReason.value = message.reason.name
                _gameState.value = GameState(
                    promptText = "",
                    promptType = "",
                    isGameOver = true,
                    gameOverReason = message.reason.name
                )
            }

            is GameMessage.GameStarted -> {
                // Game has started - reset state
                _isGameOver.value = false
                _gameOverReason.value = null
            }

            else -> {
                // Other messages handled elsewhere (lobby state, etc.)
            }
        }
    }

    /**
     * Reset client state for a new game.
     */
    fun reset() {
        _gameState.value = null
        _isGameOver.value = false
        _gameOverReason.value = null
    }
}
