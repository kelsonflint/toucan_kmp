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
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        settings.putString(THEME_MODE_KEY, mode.name)
    }

    companion object {
        private const val THEME_MODE_KEY = "theme_mode"

        private var instance: SettingsRepository? = null

        fun getInstance(): SettingsRepository {
            return instance ?: SettingsRepository().also { instance = it }
        }
    }
}
