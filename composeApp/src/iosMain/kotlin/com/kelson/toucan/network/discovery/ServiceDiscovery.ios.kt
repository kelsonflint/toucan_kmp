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
                        // TXT records - values are ByteArrays, need to decode to String
                        val txt = service.txt
                        fun getTxt(key: String): String? {
                            val value = txt[key] ?: txt[key.lowercase()]
                            return when (value) {
                                is ByteArray -> value.decodeToString()
                                is String -> value
                                else -> value?.toString()
                            }
                        }

                        val lobby = DiscoveredLobby(
                            name = getTxt(ServiceDiscovery.TXT_NAME) ?: service.name,
                            hostName = service.name,
                            host = address,
                            port = service.port,
                            playerCount = getTxt(ServiceDiscovery.TXT_PLAYERS)?.toIntOrNull() ?: 0,
                            maxPlayers = getTxt(ServiceDiscovery.TXT_MAX_PLAYERS)?.toIntOrNull() ?: 8,
                            gameMode = getTxt(ServiceDiscovery.TXT_GAME_MODE) ?: "unknown"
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
