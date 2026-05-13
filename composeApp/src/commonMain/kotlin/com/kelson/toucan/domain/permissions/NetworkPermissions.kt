package com.kelson.toucan.domain.permissions

import androidx.compose.runtime.Composable

/**
 * Status of network permissions required for multiplayer.
 */
data class NetworkPermissionStatus(
    val isGranted: Boolean,
    val canRequestPermission: Boolean = false,
    val settingsMessage: String = ""
)

/**
 * Platform-specific network permission checker.
 *
 * Checks if the app has the necessary permissions for local network multiplayer:
 * - Android: INTERNET, ACCESS_WIFI_STATE (auto-granted, always true)
 * - iOS: Local Network permission (requested on first network use)
 */
interface NetworkPermissionChecker {
    /**
     * Check if network permissions are granted.
     *
     * @return NetworkPermissionStatus with current permission state
     */
    suspend fun checkPermissions(): NetworkPermissionStatus

    /**
     * Open system settings to the app's permission page.
     * Useful when permissions have been denied and user needs to manually enable them.
     */
    fun openAppSettings()
}

/**
 * Get a platform-specific NetworkPermissionChecker instance.
 */
@Composable
expect fun rememberNetworkPermissionChecker(): NetworkPermissionChecker
