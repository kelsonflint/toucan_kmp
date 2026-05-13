package com.kelson.toucan.domain.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.Foundation.NSURL
import platform.SystemConfiguration.SCNetworkReachabilityCreateWithName
import platform.SystemConfiguration.SCNetworkReachabilityGetFlags
import platform.SystemConfiguration.kSCNetworkReachabilityFlagsReachable
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

/**
 * iOS implementation of NetworkPermissionChecker.
 *
 * On iOS, the Local Network permission is requested automatically when the app
 * first tries to use local network services (like Bonjour/mDNS discovery).
 *
 * Unfortunately, iOS doesn't provide an API to directly check if the permission
 * has been granted or denied. The best we can do is:
 * 1. Check if network interfaces are reachable
 * 2. Guide users to Settings if discovery fails
 *
 * The permission dialog will appear automatically when ServiceDiscovery starts.
 */
class IOSNetworkPermissionChecker : NetworkPermissionChecker {

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun checkPermissions(): NetworkPermissionStatus {
        // Check if network is reachable
        val reachability = SCNetworkReachabilityCreateWithName(null, "www.apple.com")
        var flags = 0u

        val isReachable = if (reachability != null) {
            kotlinx.cinterop.memScoped {
                val flagsPtr = alloc<UIntVar>()
                val success = SCNetworkReachabilityGetFlags(reachability, flagsPtr.ptr)
                if (success) {
                    flags = flagsPtr.value
                }
                success && (flags and kSCNetworkReachabilityFlagsReachable) != 0u
            }
        } else {
            false
        }

        // Note: We can't directly check local network permission on iOS
        // It's requested automatically when network services are used
        // We assume it's granted unless proven otherwise
        return NetworkPermissionStatus(
            isGranted = true, // Assume granted, will be requested on first use
            canRequestPermission = false,
            settingsMessage = if (!isReachable) {
                "Please check your WiFi connection. For multiplayer, you may need to enable Local Network access in Settings > Privacy & Security > Local Network > Toucan."
            } else {
                "If you're having trouble connecting, check Settings > Privacy & Security > Local Network > Toucan and ensure it's enabled."
            }
        )
    }

    override fun openAppSettings() {
        val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
        if (settingsUrl != null && UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
            UIApplication.sharedApplication.openURL(settingsUrl)
        }
    }
}

@Composable
actual fun rememberNetworkPermissionChecker(): NetworkPermissionChecker {
    return remember { IOSNetworkPermissionChecker() }
}
