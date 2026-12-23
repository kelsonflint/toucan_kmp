package com.kelson.toucan.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository for managing player state across game modes.
 * Players persist across app sessions using Settings.
 */
class PlayerRepository(
    private val settings: Settings = Settings()
) {
    private val _players = MutableStateFlow<List<String>>(emptyList())
    val players: StateFlow<List<String>> = _players.asStateFlow()

    init {
        // Load persisted players on init
        loadPlayers()
    }

    private fun loadPlayers() {
        val saved = settings.getStringOrNull(PLAYERS_KEY)
        if (saved != null && saved.isNotEmpty()) {
            _players.value = saved.split(DELIMITER)
        }
    }

    private fun persistPlayers() {
        settings.putString(PLAYERS_KEY, _players.value.joinToString(DELIMITER))
    }

    fun setPlayers(players: List<String>) {
        _players.value = players
        persistPlayers()
    }

    fun addPlayer(name: String): Boolean {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || _players.value.contains(trimmedName)) {
            return false
        }
        _players.value = _players.value + trimmedName
        persistPlayers()
        return true
    }

    /** Renames the player at [index]. Returns false if the name is blank or already used. */
    fun renamePlayer(index: Int, newName: String): Boolean {
        val trimmed = newName.trim()
        val current = _players.value
        if (index !in current.indices || trimmed.isEmpty()) return false
        if (current.withIndex().any { (i, n) -> i != index && n.equals(trimmed, ignoreCase = true) }) return false
        _players.value = current.mapIndexed { i, n -> if (i == index) trimmed else n }
        persistPlayers()
        return true
    }

    fun removePlayer(index: Int) {
        _players.value = _players.value.filterIndexed { i, _ -> i != index }
        persistPlayers()
    }

    fun removePlayer(name: String) {
        _players.value = _players.value.filter { it != name }
        persistPlayers()
    }

    fun clearPlayers() {
        _players.value = emptyList()
        persistPlayers()
    }

    fun getPlayers(): List<String> = _players.value

    fun playerCount(): Int = _players.value.size

    companion object {
        private const val PLAYERS_KEY = "saved_players"
        private const val DELIMITER = "|||"

        // Singleton instance for app-wide player state
        private var instance: PlayerRepository? = null

        fun getInstance(): PlayerRepository {
            return instance ?: PlayerRepository().also { instance = it }
        }
    }
}
