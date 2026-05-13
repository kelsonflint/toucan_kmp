package com.kelson.toucan.domain.permissions

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Android implementation of NetworkPermissionChecker.
 *
 * On Android, the required permissions (INTERNET, ACCESS_WIFI_STATE) are
 * "normal" permissions that are automatically granted at install time.
 * This implementation always returns true for permissions.
 *
 * The only thing we check is if WiFi/network is actually enabled on the device.
 */
class AndroidNetworkPermissionChecker(
    private val context: Context
) : NetworkPermissionChecker {

    override suspend fun checkPermissions(): NetworkPermissionStatus {
        // Check if device has network connectivity
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val hasNetworkAccess = connectivityManager?.let { cm ->
            val activeNetwork = cm.activeNetwork
            val capabilities = activeNetwork?.let { cm.getNetworkCapabilities(it) }
            capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } ?: false

        return NetworkPermissionStatus(
            isGranted = true, // Permissions are auto-granted on Android
            canRequestPermission = false,
            settingsMessage = if (!hasNetworkAccess) {
                "Network access is required for multiplayer. Please enable WiFi or mobile data."
            } else {
                ""
            }
        )
    }

    override fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

@Composable
actual fun rememberNetworkPermissionChecker(): NetworkPermissionChecker {
    val context = LocalContext.current
    return remember { AndroidNetworkPermissionChecker(context) }
}
