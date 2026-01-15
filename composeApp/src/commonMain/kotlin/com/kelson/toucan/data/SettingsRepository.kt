package com.kelson.toucan.data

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

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _devModeEnabled.value = settings.getBoolean(DEV_MODE_KEY, false)
        _playerUsername.value = settings.getStringOrNull(PLAYER_USERNAME_KEY)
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

    /**
     * Check if the user has set up a player profile.
     */
    fun hasPlayerProfile(): Boolean = _playerUsername.value != null

    companion object {
        private const val DEV_MODE_KEY = "dev_mode_enabled"
        private const val PLAYER_USERNAME_KEY = "player_username"

        private var instance: SettingsRepository? = null

        fun getInstance(): SettingsRepository {
            return instance ?: SettingsRepository().also { instance = it }
        }
    }
}
