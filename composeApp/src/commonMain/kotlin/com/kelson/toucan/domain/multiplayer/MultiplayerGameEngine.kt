package com.kelson.toucan.domain.multiplayer

import com.kelson.toucan.network.ServerEvent
import com.kelson.toucan.network.ToucanServer
import com.kelson.toucan.network.messages.GameEndReason
import com.kelson.toucan.network.messages.GameMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Generic multiplayer game coordinator that runs on the HOST device.
 *
 * This engine:
 * - Wraps a game mode-specific handler
 * - Broadcasts game state to all connected clients
 * - Receives and processes player actions
 * - Stays game-mode agnostic
 *
 * ## Usage:
 * ```kotlin
 * val handler = DrinkModeHandler(gameEngine, players)
 * val mpEngine = MultiplayerGameEngine(server, handler, scope)
 *
 * mpEngine.startGame()
 *
 * // React to state changes
 * mpEngine.gameState.collect { state ->
 *     updateHostUI(state)
 * }
 * ```
 */
class MultiplayerGameEngine(
    private val server: ToucanServer,
    private val handler: GameModeHandler,
    private val scope: CoroutineScope
) {
    private val json = Json { encodeDefaults = true }

    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    /**
     * Start the game and broadcast initial state to all clients.
     */
    fun startGame() {
        _isRunning.value = true
        val initialState = handler.onStart()
        broadcastState(initialState)
    }

    /**
     * Process a player action and broadcast resulting state.
     *
     * @param playerId The player who performed the action
     * @param action The action type
     * @param data Optional action data
     */
    fun onPlayerAction(playerId: String, action: String, data: String? = null) {
        if (!_isRunning.value) return

        val newState = handler.onAction(playerId, action, data)
        if (newState != null) {
            broadcastState(newState)

            if (newState.isGameOver) {
                _isRunning.value = false
            }
        }
    }

    /**
     * Convenience method for the "next" action (most common).
     */
    fun nextTurn(playerId: String) {
        onPlayerAction(playerId, GameActions.NEXT)
    }

    /**
     * Get current state for a reconnecting player.
     */
    fun getCurrentState(): GameState? {
        return if (_isRunning.value) {
            handler.getCurrentState()
        } else {
            null
        }
    }

    /**
     * End the game prematurely (e.g., host exits).
     */
    fun endGame(reason: String = "host_ended") {
        if (!_isRunning.value) return

        val endState = GameState(
            promptText = "",
            promptType = "",
            isGameOver = true,
            gameOverReason = reason
        )
        broadcastState(endState)
        _isRunning.value = false
    }

    /**
     * Start listening for player actions from the server.
     */
    fun startListening() {
        scope.launch {
            server.events.collect { event ->
                when (event) {
                    is ServerEvent.MessageReceived -> {
                        handleMessage(event.playerId, event.message)
                    }
                    is ServerEvent.PlayerActionReceived -> {
                        // Handle player actions from clients
                        onPlayerAction(event.playerId, event.action, event.data)
                    }
                    is ServerEvent.PlayerLeft -> {
                        // Could handle player leaving mid-game
                    }
                    else -> {}
                }
            }
        }
    }

    private fun handleMessage(playerId: String, message: GameMessage) {
        when (message) {
            is GameMessage.PlayerAction -> {
                onPlayerAction(message.playerId, message.action, message.data)
            }
            is GameMessage.NextTurn -> {
                nextTurn(playerId)
            }
            else -> {}
        }
    }

    private fun broadcastState(state: GameState) {
        _gameState.value = state

        // Convert to GameMessage.PromptSync for network transmission
        val message = if (state.isGameOver) {
            val reason = when (state.gameOverReason) {
                "host_ended" -> GameEndReason.HOST_LEFT
                "cancelled" -> GameEndReason.CANCELLED
                "error" -> GameEndReason.ERROR
                else -> GameEndReason.COMPLETED
            }
            GameMessage.GameEnded(reason = reason)
        } else {
            GameMessage.PromptSync(
                promptText = state.promptText,
                promptType = state.promptType,
                targetPlayerIds = emptyList(), // Names already interpolated
                promptIndex = 0,
                isVirusCure = state.isVirusCure,
                activeVirusCount = state.activeVirusCount,
                hasMinigameSecondary = state.hasMinigameSecondary,
                isMinigameSecondary = state.isMinigameSecondary,
                metadata = state.metadata
            )
        }

        scope.launch {
            server.broadcast(message)
        }
    }
}
