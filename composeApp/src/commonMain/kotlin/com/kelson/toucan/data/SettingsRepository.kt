package com.kelson.toucan.data

import com.kelson.toucan.domain.models.GameMode
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository for managing app settings and preferences.
 */
class SettingsRepository(
    private val settings: Settings = Settings()
) {
    private val _devModeEnabled = MutableStateFlow(false)
    val devModeEnabled: StateFlow<Boolean> = _devModeEnabled.asStateFlow()

    private val _playerUsername = MutableStateFlow<String?>(null)
    val playerUsername: StateFlow<String?> = _playerUsername.asStateFlow()

    private val _ageVerified = MutableStateFlow(false)
    val ageVerified: StateFlow<Boolean> = _ageVerified.asStateFlow()

    private val _devModeUnlocked = MutableStateFlow(false)
    val devModeUnlocked: StateFlow<Boolean> = _devModeUnlocked.asStateFlow()

    private val _playedGameModes = MutableStateFlow<Set<String>>(emptySet())
    val playedGameModes: StateFlow<Set<String>> = _playedGameModes.asStateFlow()

    private val _completedDecks = MutableStateFlow<Set<String>>(emptySet())
    val completedDecks: StateFlow<Set<String>> = _completedDecks.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _devModeEnabled.value = settings.getBoolean(DEV_MODE_KEY, false)
        _playerUsername.value = settings.getStringOrNull(PLAYER_USERNAME_KEY)
        _ageVerified.value = settings.getBoolean(AGE_VERIFIED_KEY, false)
        _devModeUnlocked.value = settings.getBoolean(DEV_MODE_UNLOCKED_KEY, false)

        // Load played game modes from comma-separated string
        val playedModesString = settings.getStringOrNull(PLAYED_GAME_MODES_KEY) ?: ""
        _playedGameModes.value = if (playedModesString.isNotBlank()) {
            playedModesString.split(",").toSet()
        } else {
            emptySet()
        }

        // Load completed decks from comma-separated string
        val completedDecksString = settings.getStringOrNull(COMPLETED_DECKS_KEY) ?: ""
        _completedDecks.value = if (completedDecksString.isNotBlank()) {
            completedDecksString.split(",").toSet()
        } else {
            emptySet()
        }
    }

    fun setDevModeEnabled(enabled: Boolean) {
        _devModeEnabled.value = enabled
        settings.putBoolean(DEV_MODE_KEY, enabled)
    }

    fun setPlayerUsername(username: String?) {
        _playerUsername.value = username?.takeIf { it.isNotBlank() }
        if (username.isNullOrBlank()) {
            settings.remove(PLAYER_USERNAME_KEY)
        } else {
            settings.putString(PLAYER_USERNAME_KEY, username.trim())
        }
    }

    fun setAgeVerified(verified: Boolean) {
        _ageVerified.value = verified
        settings.putBoolean(AGE_VERIFIED_KEY, verified)
    }

    fun setDevModeUnlocked(unlocked: Boolean) {
        _devModeUnlocked.value = unlocked
        settings.putBoolean(DEV_MODE_UNLOCKED_KEY, unlocked)
    }

    /**
     * Check if the user has set up a player profile.
     */
    fun hasPlayerProfile(): Boolean = _playerUsername.value != null

    /**
     * Mark a game mode as played.
     */
    fun markGameModePlayed(gameMode: GameMode) {
        val currentPlayed = _playedGameModes.value.toMutableSet()
        if (currentPlayed.add(gameMode.id)) {
            _playedGameModes.value = currentPlayed
            settings.putString(PLAYED_GAME_MODES_KEY, currentPlayed.joinToString(","))
        }
    }

    /**
     * Check if a game mode has been played before.
     */
    fun hasPlayedGameMode(gameMode: GameMode): Boolean {
        return _playedGameModes.value.contains(gameMode.id)
    }

    /**
     * Reset played game modes (for testing/dev purposes).
     */
    fun resetPlayedGameModes() {
        _playedGameModes.value = emptySet()
        settings.remove(PLAYED_GAME_MODES_KEY)
    }

    /**
     * Mark a deck as completed (for Connection Journeys progression).
     */
    fun markDeckCompleted(deckId: String) {
        val currentCompleted = _completedDecks.value.toMutableSet()
        if (currentCompleted.add(deckId)) {
            _completedDecks.value = currentCompleted
            settings.putString(COMPLETED_DECKS_KEY, currentCompleted.joinToString(","))
        }
    }

    /**
     * Check if a deck has been completed.
     */
    fun isDeckCompleted(deckId: String): Boolean {
        return _completedDecks.value.contains(deckId)
    }

    /**
     * Reset completed decks (for testing/dev purposes).
     */
    fun resetCompletedDecks() {
        _completedDecks.value = emptySet()
        settings.remove(COMPLETED_DECKS_KEY)
    }

    companion object {
        private const val DEV_MODE_KEY = "dev_mode_enabled"
        private const val PLAYER_USERNAME_KEY = "player_username"
        private const val AGE_VERIFIED_KEY = "age_verified"
        private const val DEV_MODE_UNLOCKED_KEY = "dev_mode_unlocked"
        private const val PLAYED_GAME_MODES_KEY = "played_game_modes"
        private const val COMPLETED_DECKS_KEY = "completed_decks"

        private var instance: SettingsRepository? = null

        fun getInstance(): SettingsRepository {
            return instance ?: SettingsRepository().also { instance = it }
        }
    }
}
