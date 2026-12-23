package com.kelson.toucan.network

import com.kelson.toucan.network.messages.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

/**
 * Toucan multiplayer game client.
 *
 * Connects to a [ToucanServer] via WebSocket and handles message exchange.
 * Provides reactive flows for connection state, lobby state, and game events.
 *
 * ## Usage:
 * ```kotlin
 * val client = ToucanClient()
 *
 * // Monitor connection state
 * client.connectionState.collect { state ->
 *     when (state) {
 *         ConnectionState.Connected -> { /* update UI */ }
 *         ConnectionState.Disconnected -> { /* show reconnect option */ }
 *     }
 * }
 *
 * // Connect and join lobby
 * client.connect("192.168.1.100", 8080)
 * client.joinLobby("MyName", "toucan")
 *
 * // React to game messages
 * client.messages.collect { message ->
 *     when (message) {
 *         is GameMessage.PromptSync -> { /* show prompt */ }
 *         is GameMessage.LobbyState -> { /* update player list */ }
 *     }
 * }
 *
 * // Send messages
 * client.send(GameMessage.ReadyToggle(true))
 *
 * // Disconnect
 * client.disconnect()
 * ```
 */
class ToucanClient {

    private val client = HttpClient(CIO) {
        install(WebSockets) {
            pingIntervalMillis = 10_000
        }
    }

    private var session: DefaultClientWebSocketSession? = null
    private var messageJob: Job? = null
    private var reconnectJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // Reconnection settings
    private var autoReconnect = false
    private var lastPlayerName: String? = null
    private var lastAvatar: String? = null

    // Secret from the server's Welcome; lets us resume our seat (same player id) after a drop.
    private var rejoinToken: String? = null

    // Start of the current reconnect window; cleared once the server welcomes us back.
    // Keeping it across socket-level successes stops a flapping/rejecting server from
    // resetting the window and being retried forever.
    private var reconnectStartedAt: TimeMark? = null

    // Connection state
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    // Incoming messages
    private val _messages = MutableSharedFlow<GameMessage>(extraBufferCapacity = 64)
    val messages: SharedFlow<GameMessage> = _messages.asSharedFlow()

    // Current lobby state (updated when LobbyState message received)
    private val _lobbyState = MutableStateFlow<GameMessage.LobbyState?>(null)
    val lobbyState: StateFlow<GameMessage.LobbyState?> = _lobbyState.asStateFlow()

    // Our player ID (assigned by server)
    private val _playerId = MutableStateFlow<String?>(null)
    val playerId: StateFlow<String?> = _playerId.asStateFlow()

    // Connection info
    private var currentHost: String? = null
    private var currentPort: Int? = null

    /**
     * Connect to a Toucan server.
     *
     * @param host Server IP address or hostname
     * @param port Server port (default 8080)
     * @return true if connection successful
     */
    suspend fun connect(host: String, port: Int = ToucanServer.DEFAULT_PORT): Boolean {
        if (_connectionState.value == ConnectionState.CONNECTED) {
            disconnect()
        }

        _connectionState.value = ConnectionState.CONNECTING
        currentHost = host
        currentPort = port

        return try {
            session = client.webSocketSession(
                host = host,
                port = port,
                path = "/game"
            )

            _connectionState.value = ConnectionState.CONNECTED
            startMessageListener()
            true
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.DISCONNECTED
            false
        }
    }

    /**
     * Disconnect from the server.
     * @param intentional If true, disables auto-reconnect
     */
    suspend fun disconnect(intentional: Boolean = true) {
        if (intentional) {
            autoReconnect = false
            rejoinToken = null
            reconnectStartedAt = null
        }
        reconnectJob?.cancel()
        reconnectJob = null
        messageJob?.cancel()
        messageJob = null

        try {
            session?.close(CloseReason(CloseReason.Codes.NORMAL, "Client disconnected"))
        } catch (e: Exception) {
            // Ignore close errors
        }

        session = null
        _connectionState.value = ConnectionState.DISCONNECTED
        _playerId.value = null
        _lobbyState.value = null
    }

    /**
     * Join the lobby with a player name and avatar.
     *
     * @param name Display name for this player
     * @param avatar Animal persona identifier
     */
    suspend fun joinLobby(name: String, avatar: String = "toucan") {
        lastPlayerName = name
        lastAvatar = avatar
        autoReconnect = true
        reconnectStartedAt = null
        send(GameMessage.JoinRequest(name, avatar, rejoinToken))
    }

    /**
     * Toggle ready state.
     */
    suspend fun setReady(isReady: Boolean) {
        send(GameMessage.ReadyToggle(isReady))
    }

    /**
     * Request to start the game (host only).
     */
    suspend fun startGame(gameMode: String, deckId: String? = null) {
        send(GameMessage.StartGame(gameMode, deckId))
    }

    /**
     * Request next turn/prompt (host only).
     */
    suspend fun nextTurn() {
        send(GameMessage.NextTurn)
    }

    /**
     * Send a player action.
     */
    suspend fun sendAction(action: String, data: String? = null) {
        val id = _playerId.value ?: return
        send(GameMessage.PlayerAction(id, action, data))
    }

    /**
     * Send any message to the server.
     */
    suspend fun send(message: GameMessage) {
        val currentSession = session ?: return
        try {
            val json = MessageSerializer.encode(message)
            currentSession.send(Frame.Text(json))
        } catch (e: Exception) {
            // Connection might be dead
            handleDisconnect(currentSession)
        }
    }

    /**
     * Attempt to reconnect to the last server.
     */
    suspend fun reconnect(): Boolean {
        val host = currentHost ?: return false
        val port = currentPort ?: return false
        return connect(host, port)
    }

    /**
     * Check if currently connected.
     */
    fun isConnected(): Boolean = _connectionState.value == ConnectionState.CONNECTED

    /**
     * Get our player from the lobby state.
     */
    fun getMyPlayer(): Player? {
        val id = _playerId.value ?: return null
        return _lobbyState.value?.players?.find { it.id == id }
    }

    /**
     * Check if we are the host.
     */
    fun isHost(): Boolean {
        val id = _playerId.value ?: return false
        return _lobbyState.value?.hostId == id
    }

    // ==================== PRIVATE METHODS ====================

    private fun startMessageListener() {
        messageJob = scope.launch {
            val currentSession = session ?: return@launch

            try {
                for (frame in currentSession.incoming) {
                    if (frame is Frame.Text) {
                        val text = frame.readText()
                        val message = MessageSerializer.decodeOrNull(text)

                        message?.let { handleMessage(it) }
                    }
                }
            } catch (e: Exception) {
                // Connection closed
            } finally {
                handleDisconnect(currentSession)
            }
        }
    }

    private suspend fun handleMessage(message: GameMessage) {
        // Handle special messages internally
        when (message) {
            is GameMessage.Welcome -> {
                _playerId.value = message.playerId
                message.rejoinToken?.let { rejoinToken = it }
                // Seat confirmed: any reconnect window is over.
                reconnectStartedAt = null
            }
            is GameMessage.PlayerConnectionChanged -> {
                _lobbyState.value?.let { current ->
                    _lobbyState.value = current.copy(
                        players = current.players.map { player ->
                            if (player.id == message.playerId) {
                                player.copy(isConnected = message.isConnected)
                            } else {
                                player
                            }
                        }
                    )
                }
            }
            is GameMessage.Error -> {
                // The server rejected us for a reason that retrying cannot fix.
                when (message.code) {
                    ErrorCode.KICKED,
                    ErrorCode.NAME_TAKEN,
                    ErrorCode.INVALID_NAME,
                    ErrorCode.LOBBY_FULL,
                    ErrorCode.GAME_IN_PROGRESS -> stopReconnecting()
                    else -> {}
                }
            }
            is GameMessage.GameEnded -> {
                // The host shut the lobby down on purpose: don't chase a server that is gone.
                if (message.reason == GameEndReason.HOST_LEFT) stopReconnecting()
            }
            is GameMessage.LobbyState -> {
                _lobbyState.value = message
            }
            is GameMessage.PlayerJoined -> {
                // Update local lobby state
                _lobbyState.value?.let { current ->
                    if (current.players.none { it.id == message.player.id }) {
                        _lobbyState.value = current.copy(
                            players = current.players + message.player
                        )
                    }
                }
            }
            is GameMessage.PlayerLeft -> {
                _lobbyState.value?.let { current ->
                    _lobbyState.value = current.copy(
                        players = current.players.filter { it.id != message.playerId }
                    )
                }
            }
            is GameMessage.PlayerReadyChanged -> {
                _lobbyState.value?.let { current ->
                    _lobbyState.value = current.copy(
                        players = current.players.map { player ->
                            if (player.id == message.playerId) {
                                player.copy(isReady = message.isReady)
                            } else {
                                player
                            }
                        }
                    )
                }
            }
            is GameMessage.Ping -> {
                send(GameMessage.Pong)
            }
            else -> { /* handled below */ }
        }

        // Emit to observers
        _messages.tryEmit(message)
    }

    /** Stop auto-reconnect without touching the socket (the server is about to close it). */
    private fun stopReconnecting() {
        autoReconnect = false
        reconnectStartedAt = null
    }

    /**
     * @param from The session that closed. Ignored if it is no longer the current session
     *   (e.g. an old listener finishing after a successful reconnect).
     */
    private fun handleDisconnect(from: DefaultClientWebSocketSession? = null) {
        if (from != null && from !== session) return

        if (_connectionState.value != ConnectionState.DISCONNECTED &&
            _connectionState.value != ConnectionState.RECONNECTING) {
            session = null

            // Start auto-reconnect if enabled and still inside the reconnect window
            if (autoReconnect && !reconnectWindowExpired()) {
                startAutoReconnect()
            } else {
                _connectionState.value = ConnectionState.DISCONNECTED
            }
        }
    }

    private fun reconnectWindowExpired(): Boolean {
        val startedAt = reconnectStartedAt ?: return false
        return startedAt.elapsedNow() >= RECONNECT_WINDOW
    }

    private fun startAutoReconnect() {
        reconnectJob?.cancel()
        if (reconnectStartedAt == null) {
            reconnectStartedAt = TimeSource.Monotonic.markNow()
        }
        reconnectJob = scope.launch {
            _connectionState.value = ConnectionState.RECONNECTING

            var attempt = 0
            while (autoReconnect && !reconnectWindowExpired()) {
                attempt++
                // 1s, 2s, 3s, then every 4s: quick for a blip, gentle for a longer outage.
                delay(minOf(RECONNECT_BASE_DELAY_MS * attempt, RECONNECT_MAX_DELAY_MS))
                if (!autoReconnect) break

                val host = currentHost ?: break
                val port = currentPort ?: break

                try {
                    session = client.webSocketSession(
                        host = host,
                        port = port,
                        path = "/game"
                    )

                    _connectionState.value = ConnectionState.CONNECTED
                    startMessageListener()

                    // Resume our seat. The window stays open until the server sends Welcome.
                    val name = lastPlayerName
                    val avatar = lastAvatar
                    if (name != null && avatar != null) {
                        send(GameMessage.JoinRequest(name, avatar, rejoinToken))
                    }

                    return@launch // Socket is back; Welcome (or an Error) decides what happens next
                } catch (e: Exception) {
                    // Retry on next iteration
                }
            }

            // Gave up (window expired or reconnect cancelled)
            if (_connectionState.value == ConnectionState.RECONNECTING) {
                _connectionState.value = ConnectionState.DISCONNECTED
            }
        }
    }

    /**
     * Cancel any ongoing reconnection attempts.
     */
    fun cancelReconnect() {
        autoReconnect = false
        reconnectStartedAt = null
        reconnectJob?.cancel()
        reconnectJob = null
        if (_connectionState.value == ConnectionState.RECONNECTING) {
            _connectionState.value = ConnectionState.DISCONNECTED
        }
    }
}

/** How long the client keeps trying to resume after losing the host. */
private val RECONNECT_WINDOW = 45.seconds
private const val RECONNECT_BASE_DELAY_MS = 1_000L
private const val RECONNECT_MAX_DELAY_MS = 4_000L

/**
 * Connection state for the client.
 */
enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING
}
