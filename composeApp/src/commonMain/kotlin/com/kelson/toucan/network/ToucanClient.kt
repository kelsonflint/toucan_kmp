package com.kelson.toucan.network

import com.kelson.toucan.network.messages.*
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.time.Duration.Companion.seconds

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
            pingIntervalMillis = 30_000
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
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5
    private val reconnectDelayMs = 2000L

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
        reconnectAttempts = 0
        send(GameMessage.JoinRequest(name, avatar))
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
            handleDisconnect()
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
                handleDisconnect()
            }
        }
    }

    private suspend fun handleMessage(message: GameMessage) {
        // Handle special messages internally
        when (message) {
            is GameMessage.Welcome -> {
                _playerId.value = message.playerId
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

    private fun handleDisconnect() {
        if (_connectionState.value != ConnectionState.DISCONNECTED &&
            _connectionState.value != ConnectionState.RECONNECTING) {
            session = null

            // Start auto-reconnect if enabled
            if (autoReconnect && reconnectAttempts < maxReconnectAttempts) {
                startAutoReconnect()
            } else {
                _connectionState.value = ConnectionState.DISCONNECTED
            }
        }
    }

    private fun startAutoReconnect() {
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            _connectionState.value = ConnectionState.RECONNECTING

            while (autoReconnect && reconnectAttempts < maxReconnectAttempts) {
                reconnectAttempts++
                delay(reconnectDelayMs)

                val host = currentHost ?: break
                val port = currentPort ?: break

                try {
                    session = client.webSocketSession(
                        host = host,
                        port = port,
                        path = "/game"
                    )

                    _connectionState.value = ConnectionState.CONNECTED
                    reconnectAttempts = 0
                    startMessageListener()

                    // Re-join lobby with original credentials
                    val name = lastPlayerName
                    val avatar = lastAvatar
                    if (name != null && avatar != null) {
                        send(GameMessage.JoinRequest(name, avatar))
                    }

                    return@launch // Successfully reconnected
                } catch (e: Exception) {
                    // Retry on next iteration
                }
            }

            // Failed to reconnect after max attempts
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
        reconnectJob?.cancel()
        reconnectJob = null
        if (_connectionState.value == ConnectionState.RECONNECTING) {
            _connectionState.value = ConnectionState.DISCONNECTED
        }
    }
}

/**
 * Connection state for the client.
 */
enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING
}
