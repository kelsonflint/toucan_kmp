package com.kelson.toucan.ui.viewmodel.multiplayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelson.toucan.domain.multiplayer.MultiplayerGameClient
import com.kelson.toucan.domain.multiplayer.MultiplayerGameEngine
import com.kelson.toucan.network.ConnectionState
import com.kelson.toucan.network.ToucanClient
import com.kelson.toucan.network.ToucanServer
import com.kelson.toucan.network.discovery.DiscoveredLobby
import com.kelson.toucan.network.discovery.DiscoveryState
import com.kelson.toucan.network.discovery.ServiceDiscovery
import com.kelson.toucan.network.messages.GameMessage
import com.kelson.toucan.network.messages.Player
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for the host lobby screen
 */
sealed class HostLobbyUiState {
    data object Starting : HostLobbyUiState()
    data class Lobby(
        val lobbyName: String,
        val players: List<Player>,
        val allReady: Boolean,
        val canStart: Boolean
    ) : HostLobbyUiState()
    data class Error(val message: String) : HostLobbyUiState()
    data object GameStarting : HostLobbyUiState()
}

/**
 * UI state for the join lobby screen
 */
sealed class JoinLobbyUiState {
    data object Idle : JoinLobbyUiState()
    data object Searching : JoinLobbyUiState()
    data class Found(val lobbies: List<DiscoveredLobby>) : JoinLobbyUiState()
    data class Connecting(val lobbyName: String) : JoinLobbyUiState()
    data class Error(val message: String) : JoinLobbyUiState()
}

/**
 * UI state for the waiting room (client view after joining)
 */
sealed class WaitingRoomUiState {
    data object Connecting : WaitingRoomUiState()
    data class InLobby(
        val lobbyName: String,
        val players: List<Player>,
        val myPlayer: Player?,
        val isReady: Boolean
    ) : WaitingRoomUiState()
    data class Error(val message: String) : WaitingRoomUiState()
    data class GameStarting(val gameModeId: String, val deckId: String) : WaitingRoomUiState()
    data object Disconnected : WaitingRoomUiState()
}

/**
 * ViewModel for managing multiplayer lobby state.
 * Handles both host and client scenarios.
 *
 * ## Singleton Pattern
 *
 * This ViewModel uses a singleton pattern to survive app backgrounding and activity recreation.
 *
 * **Why Singleton?**
 * - Multiplayer connections (ToucanServer/ToucanClient) must persist when the screen turns off
 * - Active lobbies and games should survive activity recreation (screen rotation, backgrounding)
 * - Network state cannot be easily serialized and restored
 *
 * **Lifecycle:**
 * - Created on first access via `getInstance()`
 * - Survives activity recreation and short backgrounding
 * - Cleaned up only when `resetInstance()` is called or app process is killed
 *
 * **Usage:**
 * ```kotlin
 * val lobbyViewModel = LobbyViewModel.getInstance()
 * ```
 *
 * See docs/architecture/state-persistence.md for full details on state management.
 */
class LobbyViewModel : ViewModel() {

    companion object {
        const val DEFAULT_PORT = 8080
        const val DEFAULT_MAX_PLAYERS = 8

        private var instance: LobbyViewModel? = null

        /**
         * Get the singleton instance of LobbyViewModel.
         * This ensures multiplayer state survives app backgrounding and activity recreation.
         *
         * Note: Safe for single-threaded access (Compose main thread).
         */
        fun getInstance(): LobbyViewModel {
            return instance ?: LobbyViewModel().also { instance = it }
        }

        /**
         * Reset the singleton instance.
         * This cleans up all network connections and game state.
         *
         * Call this when:
         * - User explicitly leaves all multiplayer games/lobbies
         * - Testing/debugging to get a fresh state
         *
         * NOT needed for normal app lifecycle (backgrounding, rotation, etc.)
         */
        fun resetInstance() {
            instance?.onCleared()
            instance = null
        }
    }

    // Server (for host)
    private var server: ToucanServer? = null
    private var discovery: ServiceDiscovery? = null

    // Client (for joining)
    private var client: ToucanClient? = null

    // Multiplayer game engine (host) and client
    private var _multiplayerEngine: MultiplayerGameEngine? = null
    val multiplayerEngine: MultiplayerGameEngine? get() = _multiplayerEngine

    private var _multiplayerClient: MultiplayerGameClient? = null
    val multiplayerClient: MultiplayerGameClient? get() = _multiplayerClient

    // Host state
    private val _hostState = MutableStateFlow<HostLobbyUiState>(HostLobbyUiState.Starting)
    val hostState: StateFlow<HostLobbyUiState> = _hostState.asStateFlow()

    // Join state
    private val _joinState = MutableStateFlow<JoinLobbyUiState>(JoinLobbyUiState.Idle)
    val joinState: StateFlow<JoinLobbyUiState> = _joinState.asStateFlow()

    // Waiting room state (client after joining)
    private val _waitingState = MutableStateFlow<WaitingRoomUiState>(WaitingRoomUiState.Connecting)
    val waitingState: StateFlow<WaitingRoomUiState> = _waitingState.asStateFlow()

    // Track current game mode and deck for the host
    private var currentGameModeId: String = ""
    private var currentDeckId: String = ""
    private var currentPlayerNames: List<String> = emptyList()
    private var currentPlayers: List<Player> = emptyList()

    // Collector of the host's lobby state; tracked so it can be cancelled on stop/restart.
    private var hostLobbyJob: Job? = null

    /**
     * Start hosting a lobby
     */
    fun startHosting(
        hostName: String,
        gameModeId: String,
        maxPlayers: Int = DEFAULT_MAX_PLAYERS
    ) {
        currentGameModeId = gameModeId
        _hostState.value = HostLobbyUiState.Starting

        // Derive lobby name from host name
        val lobbyName = "${hostName}'s Game"

        hostLobbyJob?.cancel()
        hostLobbyJob = viewModelScope.launch {
            try {
                // Make sure a previous lobby is fully shut down (it holds the port).
                server?.stop()
                server = null
                discovery?.dispose()
                discovery = null

                // Create and start server
                server = ToucanServer(
                    port = DEFAULT_PORT,
                    lobbyName = lobbyName,
                    maxPlayers = maxPlayers
                )
                server?.start()

                // Add the host as a player
                server?.setHostPlayer(hostName)

                // Start service discovery publishing
                discovery = ServiceDiscovery(viewModelScope)
                discovery?.publishLobby(
                    serviceName = "toucan-${hostName.take(10).replace(" ", "-").lowercase()}",
                    port = DEFAULT_PORT,
                    lobbyName = lobbyName,
                    playerCount = 1, // Host is already a player
                    maxPlayers = maxPlayers,
                    gameMode = gameModeId
                )

                // Observe lobby state
                server?.lobbyState?.collect { lobbyState ->
                    val players = lobbyState.players
                    // Host is always ready, check if other players are ready
                    val nonHostPlayers = players.filter { !it.isHost }
                    val allReady = nonHostPlayers.isEmpty() || nonHostPlayers.all { it.isReady }
                    val canStart = players.size >= 2 && allReady

                    _hostState.value = HostLobbyUiState.Lobby(
                        lobbyName = lobbyName,
                        players = players,
                        allReady = allReady,
                        canStart = canStart
                    )

                    // Update discovery with new player count
                    discovery?.updateLobbyInfo(
                        playerCount = players.size,
                        maxPlayers = maxPlayers
                    )
                }
            } catch (e: CancellationException) {
                throw e  // stopHosting()/restart: not an error
            } catch (e: Exception) {
                _hostState.value = HostLobbyUiState.Error(e.message ?: "Failed to start server")
            }
        }
    }

    /**
     * Start game (host only).
     * Creates the MultiplayerGameEngine with the appropriate handler.
     */
    fun startGame(deckId: String) {
        currentDeckId = deckId
        // Capture players before changing state
        val state = _hostState.value
        if (state is HostLobbyUiState.Lobby) {
            currentPlayers = state.players
            currentPlayerNames = state.players.map { it.name }
        }
        viewModelScope.launch {
            _hostState.value = HostLobbyUiState.GameStarting
            // Broadcast GameStarting to all clients so they navigate to game screen
            server?.broadcast(
                GameMessage.GameStarting(
                    countdown = 3,
                    gameMode = currentGameModeId,
                    deckId = deckId
                )
            )
        }
    }

    /**
     * Create and start the multiplayer game engine (called after navigation to game screen).
     */
    fun createMultiplayerEngine(handler: com.kelson.toucan.domain.multiplayer.GameModeHandler): MultiplayerGameEngine? {
        val srv = server ?: return null
        _multiplayerEngine = MultiplayerGameEngine(srv, handler, viewModelScope)
        _multiplayerEngine?.startListening()
        _multiplayerEngine?.startGame()
        return _multiplayerEngine
    }

    /**
     * Create the multiplayer client (for non-host players).
     */
    fun createMultiplayerClient(): MultiplayerGameClient? {
        val cli = client ?: return null
        _multiplayerClient = MultiplayerGameClient(cli, viewModelScope)
        _multiplayerClient?.startListening()
        return _multiplayerClient
    }

    /**
     * Get the current deck ID (for game start).
     */
    fun getCurrentDeckId(): String = currentDeckId

    /**
     * Get the current game mode ID.
     */
    fun getCurrentGameModeId(): String = currentGameModeId

    /**
     * Get the player names for the current game.
     */
    fun getPlayerNames(): List<String> = currentPlayerNames

    /**
     * Get the players (with IDs) for the current game.
     */
    fun getPlayers(): List<Player> = currentPlayers

    /**
     * Kick a player (host only)
     */
    fun kickPlayer(playerId: String) {
        viewModelScope.launch {
            server?.kickPlayer(playerId)
        }
    }

    /**
     * Fill the lobby with bot players (dev mode only).
     * Adds bots up to the specified count.
     */
    fun fillWithBots(count: Int) {
        viewModelScope.launch {
            val botNames = listOf(
                "Bot Alpha", "Bot Beta", "Bot Gamma", "Bot Delta",
                "Bot Epsilon", "Bot Zeta", "Bot Eta", "Bot Theta",
                "Bot Iota", "Bot Kappa", "Bot Lambda", "Bot Mu"
            )
            val currentPlayerCount = (hostState.value as? HostLobbyUiState.Lobby)?.players?.size ?: 1
            val botsToAdd = (count - currentPlayerCount).coerceAtLeast(1)

            repeat(botsToAdd) { index ->
                val botName = botNames.getOrElse(index) { "Bot ${index + 1}" }
                server?.addBotPlayer(botName)
            }
        }
    }

    /**
     * Add a bot
     */
    fun addBot() {
        viewModelScope.launch {
            val botNames = listOf(
                "Bot Alpha", "Bot Beta", "Bot Gamma", "Bot Delta",
                "Bot Epsilon", "Bot Zeta", "Bot Eta", "Bot Theta",
                "Bot Iota", "Bot Kappa", "Bot Lambda", "Bot Mu"
            )
            val currentPlayerCount = (hostState.value as? HostLobbyUiState.Lobby)?.players?.size ?: 1
            val botName = botNames.getOrElse(currentPlayerCount) { "Bot ${currentPlayerCount + 1}" }
            server?.addBotPlayer(botName)
        }
    }

    /**
     * Stop hosting and clean up
     */
    fun stopHosting() {
        hostLobbyJob?.cancel()
        hostLobbyJob = null
        viewModelScope.launch {
            _multiplayerEngine = null
            discovery?.dispose()
            discovery = null
            server?.stop()
            server = null
            _hostState.value = HostLobbyUiState.Starting
        }
    }

    // --- Client/Join methods ---

    /**
     * Start searching for lobbies
     */
    fun startDiscovery() {
        _joinState.value = JoinLobbyUiState.Searching

        discovery = ServiceDiscovery(viewModelScope)
        discovery?.startDiscovery()

        viewModelScope.launch {
            discovery?.discoveryState?.collect { state ->
                when (state) {
                    is DiscoveryState.Error -> {
                        _joinState.value = JoinLobbyUiState.Error(state.message)
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            discovery?.discoveredLobbies?.collect { lobbies ->
                if (lobbies.isEmpty() && _joinState.value is JoinLobbyUiState.Searching) {
                    // Still searching, no lobbies yet
                } else {
                    _joinState.value = JoinLobbyUiState.Found(lobbies)
                }
            }
        }
    }

    /**
     * Stop searching for lobbies
     */
    fun stopDiscovery() {
        discovery?.stopDiscovery()
        discovery?.dispose()
        discovery = null
        _joinState.value = JoinLobbyUiState.Idle
    }

    /**
     * Join a discovered lobby
     */
    fun joinLobby(lobby: DiscoveredLobby, playerName: String) {
        _joinState.value = JoinLobbyUiState.Connecting(lobby.name)
        _waitingState.value = WaitingRoomUiState.Connecting

        viewModelScope.launch {
            try {
                client = ToucanClient()
                val connected = client?.connect(lobby.host, lobby.port) ?: false

                if (connected) {
                    client?.joinLobby(playerName, "toucan")

                    // Stop discovery since we're now connected
                    discovery?.stopDiscovery()

                    // Observe lobby state
                    observeClientState()
                } else {
                    _joinState.value = JoinLobbyUiState.Error("Failed to connect")
                    _waitingState.value = WaitingRoomUiState.Error("Failed to connect to lobby")
                }
            } catch (e: Exception) {
                _joinState.value = JoinLobbyUiState.Error(e.message ?: "Connection failed")
                _waitingState.value = WaitingRoomUiState.Error(e.message ?: "Connection failed")
            }
        }
    }

    /**
     * Join a lobby by IP address (manual entry)
     */
    fun joinByAddress(host: String, port: Int, playerName: String) {
        _waitingState.value = WaitingRoomUiState.Connecting

        viewModelScope.launch {
            try {
                client = ToucanClient()
                val connected = client?.connect(host, port) ?: false

                if (connected) {
                    client?.joinLobby(playerName, "toucan")
                    observeClientState()
                } else {
                    _waitingState.value = WaitingRoomUiState.Error("Failed to connect")
                }
            } catch (e: Exception) {
                _waitingState.value = WaitingRoomUiState.Error(e.message ?: "Connection failed")
            }
        }
    }

    private fun observeClientState() {
        viewModelScope.launch {
            client?.lobbyState?.collect { lobbyState ->
                if (lobbyState != null) {
                    val myPlayer = client?.getMyPlayer()
                    _waitingState.value = WaitingRoomUiState.InLobby(
                        lobbyName = lobbyState.lobbyName,
                        players = lobbyState.players,
                        myPlayer = myPlayer,
                        isReady = myPlayer?.isReady ?: false
                    )
                }
            }
        }

        viewModelScope.launch {
            client?.messages?.collect { message ->
                when (message) {
                    is GameMessage.GameStarting -> {
                        // Capture player names before changing state
                        val currentState = _waitingState.value
                        if (currentState is WaitingRoomUiState.InLobby) {
                            currentPlayerNames = currentState.players.map { it.name }
                        }
                        _waitingState.value = WaitingRoomUiState.GameStarting(
                            gameModeId = message.gameMode,
                            deckId = message.deckId ?: "default"
                        )
                    }
                    is GameMessage.Error -> {
                        _waitingState.value = WaitingRoomUiState.Error(message.message)
                    }
                    else -> {}
                }
            }
        }

        viewModelScope.launch {
            client?.connectionState?.collect { state ->
                // Keep a more specific error (kicked, game in progress, ...) on screen.
                if (state == ConnectionState.DISCONNECTED &&
                    _waitingState.value !is WaitingRoomUiState.Error
                ) {
                    _waitingState.value = WaitingRoomUiState.Disconnected
                }
            }
        }
    }

    /**
     * Toggle ready state (client)
     */
    fun toggleReady() {
        viewModelScope.launch {
            val currentState = _waitingState.value
            if (currentState is WaitingRoomUiState.InLobby) {
                client?.setReady(!currentState.isReady)
            }
        }
    }

    /**
     * Leave the lobby (client)
     */
    fun leaveLobby() {
        viewModelScope.launch {
            _multiplayerClient = null
            client?.disconnect()
            client = null
            _waitingState.value = WaitingRoomUiState.Connecting
            _joinState.value = JoinLobbyUiState.Idle
        }
    }

    /**
     * Get the ToucanClient (for multiplayer game client).
     */
    fun getClient(): ToucanClient? = client

    /**
     * Get the current player's ID (client only).
     */
    fun getMyPlayerId(): String? = client?.playerId?.value

    /**
     * Get the client's connection state as a StateFlow.
     * Used for showing connection status overlay during gameplay.
     */
    val clientConnectionState: StateFlow<ConnectionState>
        get() = client?.connectionState ?: MutableStateFlow(ConnectionState.CONNECTED)

    /**
     * Cancel any ongoing reconnection attempts and disconnect.
     */
    fun cancelReconnect() {
        client?.cancelReconnect()
        viewModelScope.launch {
            client?.disconnect(intentional = true)
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Clean up all resources
        discovery?.dispose()
        viewModelScope.launch {
            server?.stop()
            client?.disconnect()
        }
    }
}
