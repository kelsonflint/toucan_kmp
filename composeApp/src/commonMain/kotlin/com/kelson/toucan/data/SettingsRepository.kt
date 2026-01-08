package com.kelson.toucan.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Theme mode options for the app.
 */
enum class ThemeMode {
    System,  // Follow system setting
    Light,   // Always light
    Dark     // Always dark
}

/**
 * Repository for managing app settings and preferences.
 */
class SettingsRepository(
    private val settings: Settings = Settings()
) {
    private val _themeMode = MutableStateFlow(ThemeMode.System)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _devModeEnabled = MutableStateFlow(false)
    val devModeEnabled: StateFlow<Boolean> = _devModeEnabled.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val savedTheme = settings.getStringOrNull(THEME_MODE_KEY)
        _themeMode.value = savedTheme?.let {
            try {
                ThemeMode.valueOf(it)
            } catch (e: IllegalArgumentException) {
                ThemeMode.System
            }
        } ?: ThemeMode.System

        _devModeEnabled.value = settings.getBoolean(DEV_MODE_KEY, false)
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        settings.putString(THEME_MODE_KEY, mode.name)
    }

    fun setDevModeEnabled(enabled: Boolean) {
        _devModeEnabled.value = enabled
        settings.putBoolean(DEV_MODE_KEY, enabled)
    }

    companion object {
        private const val THEME_MODE_KEY = "theme_mode"
        private const val DEV_MODE_KEY = "dev_mode_enabled"

        private var instance: SettingsRepository? = null

        fun getInstance(): SettingsRepository {
            return instance ?: SettingsRepository().also { instance = it }
        }
    }
}
