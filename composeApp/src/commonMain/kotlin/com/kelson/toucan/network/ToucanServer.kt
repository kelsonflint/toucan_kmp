package com.kelson.toucan.network

import com.kelson.toucan.network.messages.*
import io.ktor.server.application.*
import io.ktor.server.cio.*
import io.ktor.server.engine.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

/**
 * Toucan multiplayer game server.
 *
 * Hosts a WebSocket server that manages player connections, lobby state,
 * and game synchronization. Can run on both Android and iOS devices
 * using the CIO (Coroutine-based I/O) engine.
 *
 * ## Usage:
 * ```kotlin
 * val server = ToucanServer(
 *     port = 8080,
 *     lobbyName = "Kelson's Party"
 * )
 * server.start()
 *
 * // React to events
 * server.events.collect { event ->
 *     when (event) {
 *         is ServerEvent.PlayerJoined -> { /* update UI */ }
 *         is ServerEvent.MessageReceived -> { /* handle message */ }
 *     }
 * }
 *
 * // Broadcast to all players
 * server.broadcast(GameMessage.PromptSync(...))
 *
 * // Clean up
 * server.stop()
 * ```
 */
class ToucanServer(
    private val port: Int = DEFAULT_PORT,
    private val lobbyName: String = "Toucan Party",
    private val maxPlayers: Int = 8
) {
    companion object {
        const val DEFAULT_PORT = 8080
        private const val PING_INTERVAL_SECONDS = 30L
    }

    private var server: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // Connected players: playerId -> PlayerConnection
    private val connections = mutableMapOf<String, PlayerConnection>()
    private val connectionsMutex = Mutex()

    // Lobby state
    private val _lobbyState = MutableStateFlow(createInitialLobbyState())
    val lobbyState: StateFlow<GameMessage.LobbyState> = _lobbyState.asStateFlow()

    // Server events for UI consumption
    private val _events = MutableSharedFlow<ServerEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<ServerEvent> = _events.asSharedFlow()

    // Host player ID (first player to join, or assigned)
    private var hostId: String? = null

    // Local host player (not a WebSocket connection)
    private var hostPlayer: Player? = null

    // Bot players (for dev testing, no WebSocket connections)
    private val botPlayers = mutableListOf<Player>()

    // Counter for unique IDs
    private var idCounter = 0L

    /**
     * Starts the WebSocket server.
     *
     * @param wait If true, blocks until server is stopped. Set to false for async operation.
     */
    fun start(wait: Boolean = false) {
        server = embeddedServer(CIO, port = port) {
            install(WebSockets) {
                pingPeriodMillis = PING_INTERVAL_SECONDS * 1000
                timeoutMillis = 60_000
            }

            routing {
                webSocket("/game") {
                    handleConnection(this)
                }
            }
        }

        server?.start(wait = wait)
        _events.tryEmit(ServerEvent.ServerStarted(port))
    }

    /**
     * Stops the server and disconnects all players.
     */
    fun stop() {
        scope.launch {
            // Notify all players
            broadcast(GameMessage.GameEnded(
                reason = GameEndReason.HOST_LEFT,
                results = null
            ))

            connectionsMutex.withLock {
                connections.values.forEach { it.session.cancel() }
                connections.clear()
            }
        }

        server?.stop(gracePeriodMillis = 1000, timeoutMillis = 2000)
        server = null

        _events.tryEmit(ServerEvent.ServerStopped)
    }

    /**
     * Broadcast a message to all connected players.
     */
    suspend fun broadcast(message: GameMessage) {
        val json = MessageSerializer.encode(message)
        val currentConnections = connectionsMutex.withLock { connections.values.toList() }

        currentConnections.forEach { connection ->
            try {
                connection.session.send(Frame.Text(json))
            } catch (e: Exception) {
                // Connection might be dead, will be cleaned up
            }
        }
    }

    /**
     * Send a message to a specific player.
     */
    suspend fun sendTo(playerId: String, message: GameMessage) {
        val connection = connectionsMutex.withLock { connections[playerId] } ?: return
        try {
            val json = MessageSerializer.encode(message)
            connection.session.send(Frame.Text(json))
        } catch (e: Exception) {
            // Connection might be dead
        }
    }

    /**
     * Kick a player from the lobby.
     */
    suspend fun kickPlayer(playerId: String) {
        val connection = connectionsMutex.withLock { connections.remove(playerId) } ?: return
        sendTo(playerId, GameMessage.Error(ErrorCode.UNKNOWN, "You have been kicked"))
        connection.session.close(CloseReason(CloseReason.Codes.NORMAL, "Kicked"))
        handlePlayerLeft(playerId, LeaveReason.KICKED)
    }

    /**
     * Get current player count.
     */
    suspend fun getPlayerCount(): Int = connectionsMutex.withLock { connections.size }

    /**
     * Check if server is running.
     */
    fun isRunning(): Boolean = server != null

    /**
     * Set the host player name. Call this after starting the server.
     * The host is automatically added as a player and marked as ready.
     */
    suspend fun setHostPlayer(name: String, avatar: String? = null) {
        val playerId = generatePlayerId()
        hostId = playerId

        hostPlayer = Player(
            id = playerId,
            name = name,
            avatar = avatar ?: "toucan",
            isHost = true,
            isReady = true  // Host is always ready
        )

        updateLobbyState()
        _events.tryEmit(ServerEvent.PlayerJoined(hostPlayer!!))
    }

    /**
     * Get the host player.
     */
    fun getHostPlayer(): Player? = hostPlayer

    /**
     * Add a bot player to the lobby (for dev testing).
     * Bots are automatically marked as ready and have no WebSocket connection.
     */
    suspend fun addBotPlayer(name: String): Player {
        val playerId = generatePlayerId()
        val botPlayer = Player(
            id = playerId,
            name = name,
            avatar = "bot",
            isHost = false,
            isReady = true,
            isBot = true
        )

        connectionsMutex.withLock {
            // Store bot in a way that it appears in the player list
            // Bots don't have a real WebSocket session, so we track them separately
            botPlayers.add(botPlayer)
        }

        updateLobbyState()
        _events.tryEmit(ServerEvent.PlayerJoined(botPlayer))

        return botPlayer
    }

    /**
     * Get all bot players in the lobby.
     */
    fun getBotPlayers(): List<Player> = botPlayers.toList()

    // ==================== PRIVATE METHODS ====================

    private suspend fun handleConnection(session: DefaultWebSocketServerSession) {
        var playerId: String? = null

        try {
            for (frame in session.incoming) {
                if (frame is Frame.Text) {
                    val text = frame.readText()
                    val message = MessageSerializer.decodeOrNull(text) ?: continue

                    when (message) {
                        is GameMessage.JoinRequest -> {
                            playerId = handleJoinRequest(session, message)
                        }
                        is GameMessage.Ping -> {
                            session.send(Frame.Text(MessageSerializer.encode(GameMessage.Pong)))
                        }
                        else -> {
                            playerId?.let { id ->
                                handlePlayerMessage(id, message)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Connection closed or error
        } finally {
            playerId?.let { handlePlayerLeft(it, LeaveReason.DISCONNECTED) }
        }
    }

    private suspend fun handleJoinRequest(
        session: DefaultWebSocketServerSession,
        request: GameMessage.JoinRequest
    ): String? {
        return connectionsMutex.withLock {
            // Check if lobby is full
            if (connections.size >= maxPlayers) {
                scope.launch {
                    session.send(Frame.Text(MessageSerializer.encode(
                        GameMessage.Error(ErrorCode.LOBBY_FULL, "Lobby is full")
                    )))
                    session.close(CloseReason(CloseReason.Codes.NORMAL, "Lobby full"))
                }
                return@withLock null
            }

            // Check if name is taken
            val nameTaken = connections.values.any {
                it.player.name.equals(request.playerName, ignoreCase = true)
            }
            if (nameTaken) {
                scope.launch {
                    session.send(Frame.Text(MessageSerializer.encode(
                        GameMessage.Error(ErrorCode.NAME_TAKEN, "Name already taken")
                    )))
                    session.close(CloseReason(CloseReason.Codes.NORMAL, "Name taken"))
                }
                return@withLock null
            }

            // Create player
            val playerId = generatePlayerId()
            // Remote players are never the host - the local host player is
            val isHost = false

            val player = Player(
                id = playerId,
                name = request.playerName,
                avatar = request.avatar,
                isHost = isHost,
                isReady = false
            )

            val connection = PlayerConnection(playerId, player, session)
            connections[playerId] = connection

            // Send welcome message to new player (outside lock to avoid blocking)
            scope.launch {
                session.send(Frame.Text(MessageSerializer.encode(
                    GameMessage.Welcome(playerId)
                )))

                // Update and broadcast lobby state
                updateLobbyState()
                session.send(Frame.Text(MessageSerializer.encode(_lobbyState.value)))

                // Notify others
                broadcast(GameMessage.PlayerJoined(player))
            }

            _events.tryEmit(ServerEvent.PlayerJoined(player))

            playerId
        }
    }

    private suspend fun handlePlayerLeft(playerId: String, reason: LeaveReason) {
        val player = connectionsMutex.withLock {
            val connection = connections.remove(playerId) ?: return
            val player = connection.player

            // If host left, assign new host or end lobby
            if (player.isHost && connections.isNotEmpty()) {
                val newHostEntry = connections.entries.first()
                val newHostConnection = newHostEntry.value
                val updatedPlayer = newHostConnection.player.copy(isHost = true)
                connections[newHostEntry.key] = PlayerConnection(
                    playerId = newHostConnection.playerId,
                    player = updatedPlayer,
                    session = newHostConnection.session
                )
                hostId = newHostEntry.key
            }

            player
        }

        updateLobbyState()
        broadcast(GameMessage.PlayerLeft(playerId, reason))

        _events.tryEmit(ServerEvent.PlayerLeft(player, reason))
    }

    private suspend fun handlePlayerMessage(playerId: String, message: GameMessage) {
        val connection = connectionsMutex.withLock { connections[playerId] } ?: return

        when (message) {
            is GameMessage.ReadyToggle -> {
                connectionsMutex.withLock {
                    val current = connections[playerId] ?: return
                    val updatedPlayer = current.player.copy(isReady = message.isReady)
                    connections[playerId] = PlayerConnection(
                        playerId = current.playerId,
                        player = updatedPlayer,
                        session = current.session
                    )
                }
                updateLobbyState()
                broadcast(GameMessage.PlayerReadyChanged(playerId, message.isReady))
            }

            is GameMessage.StartGame -> {
                if (connection.player.isHost) {
                    val allReady = connectionsMutex.withLock {
                        connections.values.all { it.player.isReady || it.player.isHost }
                    }
                    val playerCount = connectionsMutex.withLock { connections.size }
                    if (allReady || playerCount == 1) {
                        broadcast(GameMessage.GameStarting(
                            countdown = 3,
                            gameMode = message.gameMode,
                            deckId = message.deckId
                        ))
                        _events.tryEmit(ServerEvent.GameStarting(message.gameMode, message.deckId))
                    }
                }
            }

            is GameMessage.NextTurn -> {
                if (connection.player.isHost) {
                    _events.tryEmit(ServerEvent.NextTurnRequested)
                }
            }

            is GameMessage.PlayerAction -> {
                _events.tryEmit(ServerEvent.PlayerActionReceived(playerId, message.action, message.data))
            }

            is GameMessage.Emote -> {
                // Broadcast emote to all players (including sender for confirmation)
                broadcast(message)
                _events.tryEmit(ServerEvent.EmoteReceived(message.playerId, message.playerName, message.emoji))
            }

            else -> {
                _events.tryEmit(ServerEvent.MessageReceived(playerId, message))
            }
        }
    }

    private suspend fun updateLobbyState() {
        val connectedPlayers = connectionsMutex.withLock {
            connections.values.map { it.player }
        }
        // Include host player (who isn't a WebSocket connection) at the start, plus bots
        val allPlayers = listOfNotNull(hostPlayer) + connectedPlayers + botPlayers

        _lobbyState.value = GameMessage.LobbyState(
            lobbyId = "lobby_${port}",
            lobbyName = lobbyName,
            players = allPlayers,
            hostId = hostId ?: "",
            maxPlayers = maxPlayers
        )
    }

    private fun createInitialLobbyState() = GameMessage.LobbyState(
        lobbyId = "lobby_${port}",
        lobbyName = lobbyName,
        players = emptyList(),
        hostId = "",
        maxPlayers = maxPlayers
    )

    private fun generatePlayerId(): String {
        idCounter++
        return "player_${idCounter}_${Random.nextInt(10000)}"
    }
}

/**
 * Internal class to track a player's connection.
 */
data class PlayerConnection(
    val playerId: String,
    val player: Player,
    val session: DefaultWebSocketServerSession
)

/**
 * Events emitted by the server for UI consumption.
 */
sealed class ServerEvent {
    data class ServerStarted(val port: Int) : ServerEvent()
    data object ServerStopped : ServerEvent()
    data class PlayerJoined(val player: Player) : ServerEvent()
    data class PlayerLeft(val player: Player, val reason: LeaveReason) : ServerEvent()
    data class GameStarting(val gameMode: String, val deckId: String?) : ServerEvent()
    data object NextTurnRequested : ServerEvent()
    data class PlayerActionReceived(val playerId: String, val action: String, val data: String?) : ServerEvent()
    data class MessageReceived(val playerId: String, val message: GameMessage) : ServerEvent()
    data class EmoteReceived(val playerId: String, val playerName: String, val emoji: String) : ServerEvent()
}
