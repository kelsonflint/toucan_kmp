package com.kelson.toucan.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object GameModeSelectionRoute

@Serializable
data class PlayerSetupRoute(val gameModeId: String, val deckId: String? = null)

@Serializable
data class DeckSelectionRoute(val gameModeId: String, val currentDeckId: String? = null)

@Serializable
data class GameRoute(val gameModeId: String, val deckId: String)

@Serializable
object SettingsRoute

// Multiplayer routes
@Serializable
object MultiplayerMenuRoute

@Serializable
object HostGameModeSelectionRoute

@Serializable
data class HostDeckSelectionRoute(val gameModeId: String, val currentDeckId: String? = null)

@Serializable
data class HostLobbyRoute(val gameModeId: String, val deckId: String)

@Serializable
object JoinLobbyRoute

@Serializable
data class LobbyWaitingRoute(val lobbyName: String, val hostAddress: String, val port: Int)

@Serializable
data class MultiplayerGameRoute(val gameModeId: String, val deckId: String, val isHost: Boolean)
