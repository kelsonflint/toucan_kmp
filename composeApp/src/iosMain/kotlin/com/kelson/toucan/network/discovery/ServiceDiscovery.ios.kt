package com.kelson.toucan.network.discovery

import com.appstractive.dnssd.DiscoveryEvent
import com.appstractive.dnssd.discoverServices
import com.appstractive.dnssd.publishService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal actual fun CoroutineScope.launchDiscovery(
    onLobbyFound: (DiscoveredLobby) -> Unit,
    onLobbyLost: (host: String, port: Int) -> Unit,
    onError: (String) -> Unit
): Job = launch {
    try {
        discoverServices(ServiceDiscovery.SERVICE_TYPE).collect { event ->
            when (event) {
                is DiscoveryEvent.Discovered -> {
                    // Request resolution to get IP addresses
                    event.resolve()
                }
                is DiscoveryEvent.Resolved -> {
                    val service = event.service
                    val address = service.addresses.firstOrNull()
                    if (address != null) {
                        val lobby = DiscoveredLobby(
                            name = service.txt[ServiceDiscovery.TXT_NAME]?.toString() ?: service.name,
                            hostName = service.name,
                            host = address,
                            port = service.port,
                            playerCount = service.txt[ServiceDiscovery.TXT_PLAYERS]?.toString()?.toIntOrNull() ?: 0,
                            maxPlayers = service.txt[ServiceDiscovery.TXT_MAX_PLAYERS]?.toString()?.toIntOrNull() ?: 8,
                            gameMode = service.txt[ServiceDiscovery.TXT_GAME_MODE]?.toString() ?: "unknown"
                        )
                        onLobbyFound(lobby)
                    }
                }
                is DiscoveryEvent.Removed -> {
                    val service = event.service
                    val address = service.addresses.firstOrNull()
                    if (address != null) {
                        onLobbyLost(address, service.port)
                    }
                }
            }
        }
    } catch (e: Exception) {
        onError(e.message ?: "Discovery failed")
    }
}

internal actual fun CoroutineScope.launchPublish(
    serviceName: String,
    port: Int,
    txtRecords: Map<String, String>,
    onError: (String) -> Unit
): Job = launch {
    try {
        publishService(
            type = ServiceDiscovery.SERVICE_TYPE,
            name = serviceName,
        ) {
            this.port = port
            this.addresses = null // Use platform default addresses
            this.txt = txtRecords
        }
    } catch (e: Exception) {
        onError(e.message ?: "Publish failed")
    }
}
