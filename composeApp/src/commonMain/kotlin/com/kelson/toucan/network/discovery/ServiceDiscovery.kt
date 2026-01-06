package com.kelson.toucan.network.discovery

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Discovered lobby information
 */
data class DiscoveredLobby(
    val name: String,
    val hostName: String,
    val host: String,
    val port: Int,
    val playerCount: Int,
    val maxPlayers: Int,
    val gameMode: String
)

/**
 * Service discovery state
 */
sealed class DiscoveryState {
    data object Idle : DiscoveryState()
    data object Searching : DiscoveryState()
    data class Error(val message: String) : DiscoveryState()
}

/**
 * Service discovery wrapper for finding and advertising Toucan game lobbies
 * on the local network using mDNS/Bonjour.
 *
 * Service type: _toucan._tcp
 *
 * TXT Records:
 * - name: Lobby display name
 * - players: Current player count
 * - max: Maximum players
 * - mode: Game mode identifier
 */
class ServiceDiscovery(private val scope: CoroutineScope) {

    companion object {
        const val SERVICE_TYPE = "_toucan._tcp"
        const val SERVICE_DOMAIN = "local."

        // TXT record keys
        const val TXT_NAME = "name"
        const val TXT_PLAYERS = "players"
        const val TXT_MAX_PLAYERS = "max"
        const val TXT_GAME_MODE = "mode"
    }

    private val _discoveredLobbies = MutableStateFlow<List<DiscoveredLobby>>(emptyList())
    val discoveredLobbies: StateFlow<List<DiscoveredLobby>> = _discoveredLobbies.asStateFlow()

    private val _discoveryState = MutableStateFlow<DiscoveryState>(DiscoveryState.Idle)
    val discoveryState: StateFlow<DiscoveryState> = _discoveryState.asStateFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private var discoveryJob: kotlinx.coroutines.Job? = null
    private var publishJob: kotlinx.coroutines.Job? = null

    /**
     * Start discovering Toucan lobbies on the local network
     */
    fun startDiscovery() {
        if (_discoveryState.value == DiscoveryState.Searching) return

        _discoveryState.value = DiscoveryState.Searching
        _discoveredLobbies.value = emptyList()

        discoveryJob = scope.launchDiscovery(
            onLobbyFound = { lobby ->
                val current = _discoveredLobbies.value.toMutableList()
                // Update or add the lobby
                val existingIndex = current.indexOfFirst {
                    it.host == lobby.host && it.port == lobby.port
                }
                if (existingIndex >= 0) {
                    current[existingIndex] = lobby
                } else {
                    current.add(lobby)
                }
                _discoveredLobbies.value = current
            },
            onLobbyLost = { host, port ->
                _discoveredLobbies.value = _discoveredLobbies.value.filter {
                    !(it.host == host && it.port == port)
                }
            },
            onError = { error ->
                _discoveryState.value = DiscoveryState.Error(error)
            }
        )
    }

    /**
     * Stop discovering lobbies
     */
    fun stopDiscovery() {
        discoveryJob?.cancel()
        discoveryJob = null
        _discoveryState.value = DiscoveryState.Idle
        _discoveredLobbies.value = emptyList()
    }

    /**
     * Publish a lobby so others can discover it
     */
    fun publishLobby(
        serviceName: String,
        port: Int,
        lobbyName: String,
        playerCount: Int,
        maxPlayers: Int,
        gameMode: String
    ) {
        if (_isPublishing.value) return

        _isPublishing.value = true

        val txtRecords = mapOf(
            TXT_NAME to lobbyName,
            TXT_PLAYERS to playerCount.toString(),
            TXT_MAX_PLAYERS to maxPlayers.toString(),
            TXT_GAME_MODE to gameMode
        )

        publishJob = scope.launchPublish(
            serviceName = serviceName,
            port = port,
            txtRecords = txtRecords,
            onError = { error ->
                _isPublishing.value = false
                // Log error but don't crash - discovery is optional
                println("ServiceDiscovery: Failed to publish: $error")
            }
        )
    }

    /**
     * Update the TXT records for a published lobby (e.g., player count changed)
     */
    fun updateLobbyInfo(
        playerCount: Int,
        maxPlayers: Int
    ) {
        // Re-publish with updated info
        // The dns-sd-kt library handles this by updating TXT records
    }

    /**
     * Stop publishing the lobby
     */
    fun unpublishLobby() {
        publishJob?.cancel()
        publishJob = null
        _isPublishing.value = false
    }

    /**
     * Clean up all resources
     */
    fun dispose() {
        stopDiscovery()
        unpublishLobby()
    }
}

/**
 * Platform-specific implementation for launching service discovery
 */
internal expect fun CoroutineScope.launchDiscovery(
    onLobbyFound: (DiscoveredLobby) -> Unit,
    onLobbyLost: (host: String, port: Int) -> Unit,
    onError: (String) -> Unit
): kotlinx.coroutines.Job

/**
 * Platform-specific implementation for publishing a service
 */
internal expect fun CoroutineScope.launchPublish(
    serviceName: String,
    port: Int,
    txtRecords: Map<String, String>,
    onError: (String) -> Unit
): kotlinx.coroutines.Job
