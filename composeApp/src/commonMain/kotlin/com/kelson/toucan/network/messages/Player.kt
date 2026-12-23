package com.kelson.toucan.network.messages

import kotlinx.serialization.Serializable

/**
 * Represents a player in the Toucan multiplayer lobby.
 *
 * @property id Unique identifier (UUID) for this player session
 * @property name Display name chosen by the player
 * @property avatar Animal persona identifier (e.g., "toucan", "parrot", "flamingo")
 * @property isHost Whether this player is hosting the game
 * @property isReady Whether this player has indicated they're ready to start
 * @property isBot Whether this player is a bot (for dev testing)
 * @property isConnected False while a player's connection has dropped mid-game and the server
 *   is holding their seat for a rejoin
 */
@Serializable
data class Player(
    val id: String,
    val name: String,
    val avatar: String = "toucan",
    val isHost: Boolean = false,
    val isReady: Boolean = false,
    val isBot: Boolean = false,
    val isConnected: Boolean = true
)
