package com.kelson.toucan.network.messages

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sealed hierarchy of all messages that can be sent between Toucan clients and server.
 *
 * Messages are JSON-serialized using kotlinx.serialization with a "type" discriminator field.
 *
 * ## Message Categories:
 * - **Lobby Messages**: Player join/leave, ready states, lobby configuration
 * - **Game Messages**: Game state synchronization, player actions, results
 * - **System Messages**: Errors, heartbeats, connection management
 */
@Serializable
sealed class GameMessage {

    // ==================== LOBBY MESSAGES ====================

    /**
     * Sent by client when joining a lobby.
     * Server responds with [LobbyState] on success or [Error] on failure.
     */
    @Serializable
    @SerialName("join_request")
    data class JoinRequest(
        val playerName: String,
        val avatar: String = "toucan",
        /**
         * Token from a previous [Welcome]. When present and still valid, the server restores
         * the original player (same id, same game state) instead of creating a new one.
         */
        val rejoinToken: String? = null
    ) : GameMessage()

    /**
     * Broadcast by server when a new player joins the lobby.
     */
    @Serializable
    @SerialName("player_joined")
    data class PlayerJoined(
        val player: Player
    ) : GameMessage()

    /**
     * Broadcast by server when a player leaves the lobby.
     */
    @Serializable
    @SerialName("player_left")
    data class PlayerLeft(
        val playerId: String,
        val reason: LeaveReason = LeaveReason.DISCONNECTED
    ) : GameMessage()

    /**
     * Sent by server to provide full lobby state.
     * Sent on initial join and whenever significant state changes occur.
     */
    @Serializable
    @SerialName("lobby_state")
    data class LobbyState(
        val lobbyId: String,
        val lobbyName: String,
        val players: List<Player>,
        val hostId: String,
        val gameMode: String? = null,
        val maxPlayers: Int = 8
    ) : GameMessage()

    /**
     * Broadcast by server when a player's connection drops mid-game (isConnected = false)
     * or when they successfully rejoin (isConnected = true). A dropped player is kept for a
     * grace period before a [PlayerLeft] is sent.
     */
    @Serializable
    @SerialName("player_connection_changed")
    data class PlayerConnectionChanged(
        val playerId: String,
        val isConnected: Boolean
    ) : GameMessage()

    /**
     * Sent by client to toggle their ready state.
     */
    @Serializable
    @SerialName("ready_toggle")
    data class ReadyToggle(
        val isReady: Boolean
    ) : GameMessage()

    /**
     * Broadcast by server when a player's ready state changes.
     */
    @Serializable
    @SerialName("player_ready_changed")
    data class PlayerReadyChanged(
        val playerId: String,
        val isReady: Boolean
    ) : GameMessage()

    // ==================== GAME CONTROL MESSAGES ====================

    /**
     * Sent by host to start the game.
     * Only valid when all players are ready.
     */
    @Serializable
    @SerialName("start_game")
    data class StartGame(
        val gameMode: String,
        val deckId: String? = null
    ) : GameMessage()

    /**
     * Broadcast by server when game is about to start.
     */
    @Serializable
    @SerialName("game_starting")
    data class GameStarting(
        val countdown: Int,
        val gameMode: String,
        val deckId: String? = null
    ) : GameMessage()

    /**
     * Broadcast by server when game has officially started.
     */
    @Serializable
    @SerialName("game_started")
    data class GameStarted(
        val gameMode: String,
        val initialState: String? = null // JSON-encoded game-specific state
    ) : GameMessage()

    /**
     * Broadcast by server when game ends.
     */
    @Serializable
    @SerialName("game_ended")
    data class GameEnded(
        val reason: GameEndReason,
        val results: String? = null // JSON-encoded game-specific results
    ) : GameMessage()

    // ==================== GAME STATE MESSAGES ====================

    /**
     * Broadcast by server to sync a prompt to all players.
     * Used in ToucanDrink, ItTakesTou, ToucanDiscuss modes.
     */
    @Serializable
    @SerialName("prompt_sync")
    data class PromptSync(
        val promptText: String,
        val promptType: String,
        val targetPlayerIds: List<String> = emptyList(),
        val promptIndex: Int = 0,
        val isVirusCure: Boolean = false,
        val activeVirusCount: Int = 0,
        val hasMinigameSecondary: Boolean = false,
        val isMinigameSecondary: Boolean = false,
        val metadata: Map<String, String> = emptyMap()
    ) : GameMessage()

    /**
     * Sent by a player to indicate they've completed their action.
     * Server may use this to advance the game state.
     */
    @Serializable
    @SerialName("player_action")
    data class PlayerAction(
        val playerId: String,
        val action: String,
        val data: String? = null // JSON-encoded action-specific data
    ) : GameMessage()

    /**
     * Sent by host to advance to the next prompt/turn.
     */
    @Serializable
    @SerialName("next_turn")
    data object NextTurn : GameMessage()

    /**
     * Sent by client to request current game state (for late joiners or reconnects).
     */
    @Serializable
    @SerialName("request_state")
    data object RequestState : GameMessage()

    // ==================== EMOTE MESSAGES ====================

    /**
     * Sent by a player to broadcast an emote to all players.
     * Server broadcasts this to all connected clients.
     */
    @Serializable
    @SerialName("emote")
    data class Emote(
        val playerId: String,
        val playerName: String,
        val emoji: String
    ) : GameMessage()

    // ==================== SYSTEM MESSAGES ====================

    /**
     * Sent by server to indicate an error.
     */
    @Serializable
    @SerialName("error")
    data class Error(
        val code: ErrorCode,
        val message: String
    ) : GameMessage()

    /**
     * Heartbeat message to keep connection alive.
     * Both client and server can send this.
     */
    @Serializable
    @SerialName("ping")
    data object Ping : GameMessage()

    /**
     * Response to a Ping message.
     */
    @Serializable
    @SerialName("pong")
    data object Pong : GameMessage()

    /**
     * Sent by server to assign a player their ID after joining.
     */
    @Serializable
    @SerialName("welcome")
    data class Welcome(
        val playerId: String,
        val serverVersion: String = "1.0",
        /** Secret the client presents in [JoinRequest.rejoinToken] to resume after a drop. */
        val rejoinToken: String? = null
    ) : GameMessage()
}

// ==================== ENUMS ====================

@Serializable
enum class LeaveReason {
    @SerialName("disconnected") DISCONNECTED,
    @SerialName("kicked") KICKED,
    @SerialName("left") LEFT,
    @SerialName("timeout") TIMEOUT
}

@Serializable
enum class GameEndReason {
    @SerialName("completed") COMPLETED,
    @SerialName("host_left") HOST_LEFT,
    @SerialName("cancelled") CANCELLED,
    @SerialName("error") ERROR
}

@Serializable
enum class ErrorCode {
    @SerialName("lobby_full") LOBBY_FULL,
    @SerialName("name_taken") NAME_TAKEN,
    @SerialName("not_host") NOT_HOST,
    @SerialName("game_in_progress") GAME_IN_PROGRESS,
    @SerialName("invalid_state") INVALID_STATE,
    @SerialName("invalid_name") INVALID_NAME,
    @SerialName("kicked") KICKED,
    @SerialName("unknown") UNKNOWN
}
