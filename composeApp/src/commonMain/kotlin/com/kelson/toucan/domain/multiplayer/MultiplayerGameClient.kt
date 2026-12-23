package com.kelson.toucan.domain.multiplayer

import com.kelson.toucan.network.ToucanClient
import com.kelson.toucan.network.messages.GameMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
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

    // Emote events - use SharedFlow to emit multiple emotes
    private val _emoteReceived = MutableSharedFlow<EmoteEvent>(extraBufferCapacity = 16)
    val emoteReceived: SharedFlow<EmoteEvent> = _emoteReceived.asSharedFlow()

    /**
     * Start listening for game state messages from the host.
     * Also requests the current game state in case we missed the initial broadcast.
     */
    fun startListening() {
        scope.launch {
            client.messages.collect { message ->
                handleMessage(message)
            }
        }
        // Request current state in case we missed the initial broadcast
        scope.launch {
            client.send(GameMessage.RequestState)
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

    /**
     * Send an emote to all players.
     */
    fun sendEmote(emoji: String) {
        scope.launch {
            val playerId = client.playerId.value ?: return@launch
            val playerName = client.getMyPlayer()?.name ?: "Player"
            client.send(GameMessage.Emote(playerId, playerName, emoji))
        }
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

            is GameMessage.Welcome -> {
                // (Re)joined after a drop: ask the host for the current game state.
                scope.launch { client.send(GameMessage.RequestState) }
            }

            is GameMessage.GameStarted -> {
                // Game has started - reset state
                _isGameOver.value = false
                _gameOverReason.value = null
            }

            is GameMessage.Emote -> {
                // Emit emote event for UI to display
                _emoteReceived.tryEmit(
                    EmoteEvent(
                        playerId = message.playerId,
                        playerName = message.playerName,
                        emoji = message.emoji
                    )
                )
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
