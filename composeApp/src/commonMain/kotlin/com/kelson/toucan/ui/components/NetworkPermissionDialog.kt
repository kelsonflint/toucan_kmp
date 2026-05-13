package com.kelson.toucan.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.permissions.NetworkPermissionChecker
import com.kelson.toucan.domain.permissions.NetworkPermissionStatus
import com.kelson.toucan.domain.permissions.rememberNetworkPermissionChecker
import kotlinx.coroutines.launch

/**
 * Dialog shown when network permissions are missing or there are connectivity issues.
 * Provides guidance on how to fix the issue and a button to open system settings.
 */
@Composable
fun NetworkPermissionDialog(
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onContinueAnyway: () -> Unit,
    permissionStatus: NetworkPermissionStatus,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                text = "Network Access",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Toucan needs local network access to discover and connect to nearby game lobbies.",
                    textAlign = TextAlign.Center
                )

                if (permissionStatus.settingsMessage.isNotEmpty()) {
                    Text(
                        text = permissionStatus.settingsMessage,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onContinueAnyway) {
                    Text("Continue Anyway")
                }
                OutlinedButton(onClick = onOpenSettings) {
                    Text("Open Settings")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        modifier = modifier
    )
}

/**
 * Helper composable that checks network permissions and shows a dialog if needed.
 * Returns true if permissions are granted, false if showing dialog.
 */
@Composable
fun CheckNetworkPermissions(
    onPermissionGranted: () -> Unit,
    onCancelled: () -> Unit = {}
): Boolean {
    val permissionChecker = rememberNetworkPermissionChecker()
    var permissionStatus by remember { mutableStateOf<NetworkPermissionStatus?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val status = permissionChecker.checkPermissions()
        permissionStatus = status

        if (status.isGranted && status.settingsMessage.isEmpty()) {
            // Permissions granted and no issues
            onPermissionGranted()
        } else {
            // Show warning dialog
            showDialog = true
        }
    }

    if (showDialog && permissionStatus != null) {
        NetworkPermissionDialog(
            onDismiss = {
                showDialog = false
                onCancelled()
            },
            onOpenSettings = {
                permissionChecker.openAppSettings()
                showDialog = false
                onCancelled()
            },
            onContinueAnyway = {
                showDialog = false
                onPermissionGranted()
            },
            permissionStatus = permissionStatus!!
        )
    }

    return permissionStatus?.isGranted == true && permissionStatus?.settingsMessage?.isEmpty() == true
}

/**
 * Lightweight permission check that doesn't show UI.
 * Use this when you just need to know the permission status.
 */
@Composable
fun rememberNetworkPermissionStatus(): NetworkPermissionStatus? {
    val permissionChecker = rememberNetworkPermissionChecker()
    var status by remember { mutableStateOf<NetworkPermissionStatus?>(null) }

    LaunchedEffect(Unit) {
        status = permissionChecker.checkPermissions()
    }

    return status
}
