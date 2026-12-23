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
 * server.stop()   // suspend: notifies clients before shutting down
 * ```
 *
 * ## Reliability model
 * - Every joined player gets a secret `rejoinToken` in [GameMessage.Welcome].
 * - If a socket drops while a game is in progress the player's seat is held for
 *   [RECONNECT_GRACE_MS]; presenting the token in [GameMessage.JoinRequest] restores the
 *   same player id (and the engine re-sends current state).
 * - Outside a game, dropped players are removed immediately, but a token still lets a client
 *   take over its own stale socket instead of being rejected as a duplicate name.
 * - New players are rejected with [ErrorCode.GAME_IN_PROGRESS] while a game is running.
 * - Kicked players are told ([ErrorCode.KICKED]) before the socket is closed and their name
 *   is blocked for the lifetime of this lobby.
 */
class ToucanServer(
    private val port: Int = DEFAULT_PORT,
    private val lobbyName: String = "Toucan Party",
    private val maxPlayers: Int = 8
) {
    companion object {
        const val DEFAULT_PORT = 8080
        private const val PING_INTERVAL_SECONDS = 10L
        private const val TIMEOUT_SECONDS = 20L

        /** How long a dropped player's seat is held during a game. */
        const val RECONNECT_GRACE_MS = 60_000L
        const val MAX_NAME_LENGTH = 20
        private const val MAX_EMOJI_LENGTH = 16
    }

    private var server: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // Connected players: playerId -> PlayerConnection.
    // connections, disconnectedPlayers, rejoinTokens, kickedNames and botPlayers are all
    // guarded by connectionsMutex.
    private val connections = mutableMapOf<String, PlayerConnection>()
    private val connectionsMutex = Mutex()

    // Players whose socket dropped mid-game, held for RECONNECT_GRACE_MS.
    private val disconnectedPlayers = mutableMapOf<String, DisconnectedPlayer>()

    // rejoinToken -> playerId
    private val rejoinTokens = mutableMapOf<String, String>()

    // Lower-cased names of players kicked by the host; they may not rejoin this lobby.
    private val kickedNames = mutableSetOf<String>()

    // Whether a game is running (new joins rejected, drops get a grace period).
    private val _gameInProgress = MutableStateFlow(false)
    val gameInProgress: StateFlow<Boolean> = _gameInProgress.asStateFlow()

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
                timeoutMillis = TIMEOUT_SECONDS * 1000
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
     * Stops the server. Every connected client is told the host left (so it stops trying to
     * reconnect) *before* its socket is closed.
     */
    suspend fun stop() {
        val toClose = connectionsMutex.withLock {
            val open = connections.values.toList()
            connections.clear()
            disconnectedPlayers.values.forEach { it.timeoutJob.cancel() }
            disconnectedPlayers.clear()
            rejoinTokens.clear()
            open
        }

        val goodbye = MessageSerializer.encode(
            GameMessage.GameEnded(reason = GameEndReason.HOST_LEFT, results = null)
        )
        toClose.forEach { connection ->
            try {
                connection.session.send(Frame.Text(goodbye))
                connection.session.close(CloseReason(CloseReason.Codes.NORMAL, "Host left"))
            } catch (e: Exception) {
                // Already gone
            }
        }

        val engine = server
        server = null
        // Ktor's stop() blocks; keep it off the caller's (often main) thread.
        withContext(Dispatchers.Default) {
            engine?.stop(gracePeriodMillis = 500, timeoutMillis = 2000)
        }

        _gameInProgress.value = false
        _events.tryEmit(ServerEvent.ServerStopped)
        scope.cancel()
    }

    /**
     * Mark whether a game is currently running. While true, new players are rejected and a
     * dropped player's seat is held so they can rejoin with their token.
     */
    fun setGameInProgress(inProgress: Boolean) {
        _gameInProgress.value = inProgress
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
     * Kick a player (or bot) from the lobby.
     *
     * The player is told why *before* the socket closes so their client does not try to
     * reconnect, and their name is blocked from rejoining this lobby.
     */
    suspend fun kickPlayer(playerId: String) {
        // Bots have no socket: just remove them.
        val bot = connectionsMutex.withLock {
            botPlayers.firstOrNull { it.id == playerId }?.also { botPlayers.remove(it) }
        }
        if (bot != null) {
            updateLobbyState()
            broadcast(GameMessage.PlayerLeft(playerId, LeaveReason.KICKED))
            _events.tryEmit(ServerEvent.PlayerLeft(bot, LeaveReason.KICKED))
            return
        }

        val connection = connectionsMutex.withLock {
            connections[playerId]?.also { kickedNames.add(it.player.name.lowercase()) }
        }

        if (connection == null) {
            // Possibly a player whose connection dropped and is being held for rejoin.
            val parked = connectionsMutex.withLock {
                disconnectedPlayers.remove(playerId)?.also {
                    it.timeoutJob.cancel()
                    kickedNames.add(it.player.name.lowercase())
                    rejoinTokens.entries.removeAll { entry -> entry.value == playerId }
                }
            } ?: return
            updateLobbyState()
            broadcast(GameMessage.PlayerLeft(playerId, LeaveReason.KICKED))
            _events.tryEmit(ServerEvent.PlayerLeft(parked.player, LeaveReason.KICKED))
            return
        }

        try {
            connection.session.send(
                Frame.Text(
                    MessageSerializer.encode(
                        GameMessage.Error(ErrorCode.KICKED, "You were removed from the lobby by the host")
                    )
                )
            )
            connection.session.close(CloseReason(CloseReason.Codes.NORMAL, "Kicked"))
        } catch (e: Exception) {
            // Socket already dead; removal below still applies
        }
        handlePlayerLeft(playerId, LeaveReason.KICKED)
    }

    /**
     * Get current player count (remote connections only).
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
                            // One player per socket: ignore repeat JoinRequests.
                            if (playerId == null) {
                                playerId = handleJoinRequest(session, message)
                            }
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
            playerId?.let { handleSocketClosed(it, session) }
        }
    }

    private fun reject(session: DefaultWebSocketServerSession, code: ErrorCode, message: String) {
        scope.launch {
            try {
                session.send(Frame.Text(MessageSerializer.encode(GameMessage.Error(code, message))))
                session.close(CloseReason(CloseReason.Codes.NORMAL, message))
            } catch (e: Exception) {
                // Client already gone
            }
        }
    }

    private suspend fun handleJoinRequest(
        session: DefaultWebSocketServerSession,
        request: GameMessage.JoinRequest
    ): String? {
        val name = request.playerName.trim()
        if (name.isEmpty() || name.length > MAX_NAME_LENGTH) {
            reject(session, ErrorCode.INVALID_NAME, "Name must be 1-$MAX_NAME_LENGTH characters")
            return null
        }
        val nameKey = name.lowercase()

        // Computed inside the lock, acted on after it is released.
        var welcomeToken: String? = null
        var restored: Player? = null
        var staleSession: DefaultWebSocketServerSession? = null
        var created: Player? = null
        var rejection: Pair<ErrorCode, String>? = null
        var resultId: String? = null

        connectionsMutex.withLock {
            // ---- Rejoin path: valid token for a known seat ----
            val tokenOwner = request.rejoinToken?.let { rejoinTokens[it] }
            if (tokenOwner != null) {
                val live = connections[tokenOwner]
                val parked = disconnectedPlayers.remove(tokenOwner)
                if (live != null || parked != null) {
                    parked?.timeoutJob?.cancel()
                    val player = (live?.player ?: parked!!.player).copy(isConnected = true)
                    staleSession = live?.session
                    connections[tokenOwner] = PlayerConnection(tokenOwner, player, session)
                    welcomeToken = request.rejoinToken
                    restored = player
                    resultId = tokenOwner
                    return@withLock
                }
            }

            // ---- New player path ----
            val seated = (if (hostPlayer != null) 1 else 0) +
                connections.size + disconnectedPlayers.size + botPlayers.size
            val allNames = buildList {
                hostPlayer?.let { add(it.name) }
                connections.values.forEach { add(it.player.name) }
                disconnectedPlayers.values.forEach { add(it.player.name) }
                botPlayers.forEach { add(it.name) }
            }

            rejection = when {
                nameKey in kickedNames ->
                    ErrorCode.KICKED to "You were removed from this lobby"
                _gameInProgress.value ->
                    ErrorCode.GAME_IN_PROGRESS to "A game is already in progress"
                seated >= maxPlayers ->
                    ErrorCode.LOBBY_FULL to "Lobby is full"
                allNames.any { it.equals(name, ignoreCase = true) } ->
                    ErrorCode.NAME_TAKEN to "Name already taken"
                else -> null
            }
            if (rejection != null) return@withLock

            val playerId = generatePlayerId()
            val token = generateRejoinToken()
            val player = Player(
                id = playerId,
                name = name,
                avatar = request.avatar,
                // Remote players are never the host - the local host player is
                isHost = false,
                isReady = false
            )
            connections[playerId] = PlayerConnection(playerId, player, session)
            rejoinTokens[token] = playerId
            welcomeToken = token
            created = player
            resultId = playerId
        }

        rejection?.let { (code, message) ->
            reject(session, code, message)
            return null
        }

        val id = resultId ?: return null

        // The old socket (if any) is a zombie that the server has not noticed yet.
        staleSession?.let { old ->
            scope.launch {
                try {
                    old.close(CloseReason(CloseReason.Codes.NORMAL, "Replaced by a newer connection"))
                } catch (e: Exception) {
                    // Already closed
                }
            }
        }

        // Send welcome + lobby state outside the lock to avoid blocking other players.
        scope.launch {
            session.send(Frame.Text(MessageSerializer.encode(GameMessage.Welcome(id, rejoinToken = welcomeToken))))
            updateLobbyState()
            session.send(Frame.Text(MessageSerializer.encode(_lobbyState.value)))

            restored?.let { player ->
                broadcast(GameMessage.PlayerConnectionChanged(player.id, isConnected = true))
                _events.tryEmit(ServerEvent.PlayerReconnected(player))
            }
            created?.let { player ->
                broadcast(GameMessage.PlayerJoined(player))
                _events.tryEmit(ServerEvent.PlayerJoined(player))
            }
        }

        return id
    }

    /**
     * A socket closed. If it has already been replaced by a newer connection for the same
     * player, ignore it. Mid-game the seat is held for a rejoin; otherwise the player leaves.
     */
    private suspend fun handleSocketClosed(playerId: String, session: DefaultWebSocketServerSession) {
        val parkedPlayer = connectionsMutex.withLock {
            val connection = connections[playerId] ?: return
            if (connection.session !== session) return  // superseded by a rejoin

            if (_gameInProgress.value) {
                connections.remove(playerId)
                val player = connection.player.copy(isConnected = false)
                val timeoutJob = scope.launch {
                    delay(RECONNECT_GRACE_MS)
                    expireDisconnected(playerId)
                }
                disconnectedPlayers[playerId] = DisconnectedPlayer(player, timeoutJob)
                player
            } else {
                null
            }
        }

        if (parkedPlayer != null) {
            updateLobbyState()
            broadcast(GameMessage.PlayerConnectionChanged(playerId, isConnected = false))
            _events.tryEmit(ServerEvent.PlayerDisconnected(parkedPlayer))
        } else {
            handlePlayerLeft(playerId, LeaveReason.DISCONNECTED)
        }
    }

    /** Grace period over: the dropped player is gone for good. */
    private suspend fun expireDisconnected(playerId: String) {
        val expired = connectionsMutex.withLock {
            val parked = disconnectedPlayers.remove(playerId) ?: return
            rejoinTokens.entries.removeAll { it.value == playerId }
            parked.player
        }
        updateLobbyState()
        broadcast(GameMessage.PlayerLeft(playerId, LeaveReason.TIMEOUT))
        _events.tryEmit(ServerEvent.PlayerLeft(expired, LeaveReason.TIMEOUT))
    }

    private suspend fun handlePlayerLeft(playerId: String, reason: LeaveReason) {
        val player = connectionsMutex.withLock {
            val connection = connections.remove(playerId) ?: return
            rejoinTokens.entries.removeAll { it.value == playerId }
            // Note: remote players are never the host (the host is a local, non-socket
            // player), so there is no host migration to perform here.
            connection.player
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
                // Never trust the client's claimed identity: stamp the real sender.
                val safe = GameMessage.Emote(
                    playerId = playerId,
                    playerName = connection.player.name,
                    emoji = message.emoji.take(MAX_EMOJI_LENGTH)
                )
                // Broadcast emote to all players (including sender for confirmation)
                broadcast(safe)
                _events.tryEmit(ServerEvent.EmoteReceived(safe.playerId, safe.playerName, safe.emoji))
            }

            else -> {
                _events.tryEmit(ServerEvent.MessageReceived(playerId, message))
            }
        }
    }

    private suspend fun updateLobbyState() {
        val allPlayers = connectionsMutex.withLock {
            // Host player (who isn't a WebSocket connection) first, then remote players,
            // players being held for rejoin, and bots.
            listOfNotNull(hostPlayer) +
                connections.values.map { it.player } +
                disconnectedPlayers.values.map { it.player } +
                botPlayers
        }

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

    /**
     * Opaque secret for resuming a seat. Not cryptographic: this is a local-network party
     * game and the token only guards against accidental or casual seat takeover.
     */
    private fun generateRejoinToken(): String =
        Random.nextLong().toULong().toString(36) + Random.nextLong().toULong().toString(36)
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
 * A player whose socket dropped mid-game; their seat is held until [timeoutJob] fires.
 */
internal class DisconnectedPlayer(
    val player: Player,
    val timeoutJob: Job
)

/**
 * Events emitted by the server for UI consumption.
 */
sealed class ServerEvent {
    data class ServerStarted(val port: Int) : ServerEvent()
    data object ServerStopped : ServerEvent()
    data class PlayerJoined(val player: Player) : ServerEvent()
    data class PlayerLeft(val player: Player, val reason: LeaveReason) : ServerEvent()
    /** A player's connection dropped mid-game; their seat is held for a rejoin. */
    data class PlayerDisconnected(val player: Player) : ServerEvent()
    /** A dropped (or stale-socket) player came back with a valid rejoin token. */
    data class PlayerReconnected(val player: Player) : ServerEvent()
    data class GameStarting(val gameMode: String, val deckId: String?) : ServerEvent()
    data object NextTurnRequested : ServerEvent()
    data class PlayerActionReceived(val playerId: String, val action: String, val data: String?) : ServerEvent()
    data class MessageReceived(val playerId: String, val message: GameMessage) : ServerEvent()
    data class EmoteReceived(val playerId: String, val playerName: String, val emoji: String) : ServerEvent()
}
