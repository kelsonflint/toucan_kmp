package com.kelson.toucan.ui.viewmodel.multiplayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelson.toucan.network.ConnectionState
import com.kelson.toucan.network.ToucanClient
import com.kelson.toucan.network.ToucanServer
import com.kelson.toucan.network.discovery.DiscoveredLobby
import com.kelson.toucan.network.discovery.DiscoveryState
import com.kelson.toucan.network.discovery.ServiceDiscovery
import com.kelson.toucan.network.messages.GameMessage
import com.kelson.toucan.network.messages.Player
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
    data object GameStarting : WaitingRoomUiState()
    data object Disconnected : WaitingRoomUiState()
}

/**
 * ViewModel for managing multiplayer lobby state.
 * Handles both host and client scenarios.
 */
class LobbyViewModel : ViewModel() {

    companion object {
        const val DEFAULT_PORT = 8080
        const val DEFAULT_MAX_PLAYERS = 8
    }

    // Server (for host)
    private var server: ToucanServer? = null
    private var discovery: ServiceDiscovery? = null

    // Client (for joining)
    private var client: ToucanClient? = null

    // Host state
    private val _hostState = MutableStateFlow<HostLobbyUiState>(HostLobbyUiState.Starting)
    val hostState: StateFlow<HostLobbyUiState> = _hostState.asStateFlow()

    // Join state
    private val _joinState = MutableStateFlow<JoinLobbyUiState>(JoinLobbyUiState.Idle)
    val joinState: StateFlow<JoinLobbyUiState> = _joinState.asStateFlow()

    // Waiting room state (client after joining)
    private val _waitingState = MutableStateFlow<WaitingRoomUiState>(WaitingRoomUiState.Connecting)
    val waitingState: StateFlow<WaitingRoomUiState> = _waitingState.asStateFlow()

    // Track current game mode for the host
    private var currentGameModeId: String = ""

    /**
     * Start hosting a lobby
     */
    fun startHosting(
        lobbyName: String,
        gameModeId: String,
        maxPlayers: Int = DEFAULT_MAX_PLAYERS
    ) {
        currentGameModeId = gameModeId
        _hostState.value = HostLobbyUiState.Starting

        viewModelScope.launch {
            try {
                // Create and start server
                server = ToucanServer(
                    port = DEFAULT_PORT,
                    lobbyName = lobbyName,
                    maxPlayers = maxPlayers
                )
                server?.start()

                // Start service discovery publishing
                discovery = ServiceDiscovery(viewModelScope)
                discovery?.publishLobby(
                    serviceName = "toucan-${lobbyName.take(10).replace(" ", "-").lowercase()}",
                    port = DEFAULT_PORT,
                    lobbyName = lobbyName,
                    playerCount = 0,
                    maxPlayers = maxPlayers,
                    gameMode = gameModeId
                )

                // Observe lobby state
                server?.lobbyState?.collect { lobbyState ->
                    val players = lobbyState.players
                    val allReady = players.isNotEmpty() && players.all { it.isReady }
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
            } catch (e: Exception) {
                _hostState.value = HostLobbyUiState.Error(e.message ?: "Failed to start server")
            }
        }
    }

    /**
     * Start game (host only)
     */
    fun startGame(deckId: String) {
        viewModelScope.launch {
            _hostState.value = HostLobbyUiState.GameStarting
            server?.broadcast(
                GameMessage.StartGame(
                    gameMode = currentGameModeId,
                    deckId = deckId
                )
            )
        }
    }

    /**
     * Kick a player (host only)
     */
    fun kickPlayer(playerId: String) {
        viewModelScope.launch {
            server?.kickPlayer(playerId)
        }
    }

    /**
     * Stop hosting and clean up
     */
    fun stopHosting() {
        viewModelScope.launch {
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
                        _waitingState.value = WaitingRoomUiState.GameStarting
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
                if (state == ConnectionState.DISCONNECTED) {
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
            client?.disconnect()
            client = null
            _waitingState.value = WaitingRoomUiState.Connecting
            _joinState.value = JoinLobbyUiState.Idle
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
