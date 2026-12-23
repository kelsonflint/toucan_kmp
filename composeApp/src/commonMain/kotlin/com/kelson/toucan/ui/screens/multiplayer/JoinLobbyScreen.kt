package com.kelson.toucan.ui.screens.multiplayer

import com.kelson.toucan.ui.utils.ScreenInsets
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.domain.permissions.rememberNetworkPermissionChecker
import com.kelson.toucan.network.discovery.DiscoveredLobby
import com.kelson.toucan.ui.components.NetworkPermissionDialog
import com.kelson.toucan.ui.viewmodel.multiplayer.JoinLobbyUiState
import com.kelson.toucan.ui.viewmodel.multiplayer.LobbyViewModel
import kotlinx.coroutines.launch

@Composable
fun JoinLobbyScreen(
    viewModel: LobbyViewModel,
    onJoined: (lobbyName: String, host: String, port: Int) -> Unit,
    onBack: () -> Unit
) {
    val settingsRepository = remember { SettingsRepository.getInstance() }
    val savedUsername by settingsRepository.playerUsername.collectAsState()

    // Initialize playerName from saved username if available
    var playerName by remember { mutableStateOf(savedUsername ?: "") }
    var showManualEntry by remember { mutableStateOf(false) }
    var manualHost by remember { mutableStateOf("") }
    var manualPort by remember { mutableStateOf("8080") }

    val uiState by viewModel.joinState.collectAsState()

    // Network permission checking
    val permissionChecker = rememberNetworkPermissionChecker()
    var showPermissionDialog by remember { mutableStateOf(false) }
    var permissionStatus by remember { mutableStateOf<com.kelson.toucan.domain.permissions.NetworkPermissionStatus?>(null) }
    var permissionsChecked by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Start discovery when screen loads (after checking permissions)
    LaunchedEffect(Unit) {
        // Check permissions first
        val status = permissionChecker.checkPermissions()
        permissionStatus = status
        permissionsChecked = true

        if (status.isGranted && status.settingsMessage.isEmpty()) {
            // Permissions OK, start discovery
            viewModel.startDiscovery()
        } else {
            // Show permission dialog
            showPermissionDialog = true
        }
    }

    // Clean up on back
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopDiscovery()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(ScreenInsets.asPaddingValues())
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                viewModel.stopDiscovery()
                onBack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Join Game",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            // First-time profile setup message
            if (savedUsername == null) {
                Text(
                    text = "Set Up Your Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose a username for multiplayer games",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Player name input
            OutlinedTextField(
                value = playerName,
                onValueChange = { playerName = it },
                label = { Text(if (savedUsername == null) "Username" else "Your Name") },
                placeholder = { Text("Enter your name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (savedUsername == null && playerName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "This will be saved for future games",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Toggle between discovery and manual
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showManualEntry) "Manual Entry" else "Available Lobbies",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { showManualEntry = !showManualEntry }) {
                    Text(if (showManualEntry) "Search Lobbies" else "Enter IP")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (showManualEntry) {
                // Manual IP entry
                ManualEntryContent(
                    host = manualHost,
                    port = manualPort,
                    playerName = playerName,
                    onHostChange = { manualHost = it },
                    onPortChange = { manualPort = it },
                    onConnect = {
                        if (playerName.isNotBlank() && manualHost.isNotBlank()) {
                            // Save username for future use
                            settingsRepository.setPlayerUsername(playerName)
                            val portNum = manualPort.toIntOrNull() ?: 8080
                            viewModel.joinByAddress(manualHost, portNum, playerName)
                            onJoined("Manual Connection", manualHost, portNum)
                        }
                    }
                )
            } else {
                // Discovery content
                when (val state = uiState) {
                    is JoinLobbyUiState.Idle -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Button(onClick = { viewModel.startDiscovery() }) {
                                Text("Search for Lobbies")
                            }
                        }
                    }

                    is JoinLobbyUiState.Searching -> {
                        SearchingContent()
                    }

                    is JoinLobbyUiState.Found -> {
                        LobbiesListContent(
                            lobbies = state.lobbies,
                            playerName = playerName,
                            onJoinLobby = { lobby ->
                                if (playerName.isNotBlank()) {
                                    // Save username for future use
                                    settingsRepository.setPlayerUsername(playerName)
                                    viewModel.joinLobby(lobby, playerName)
                                    onJoined(lobby.name, lobby.host, lobby.port)
                                }
                            },
                            onRefresh = {
                                viewModel.stopDiscovery()
                                viewModel.startDiscovery()
                            }
                        )
                    }

                    is JoinLobbyUiState.Connecting -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Connecting to ${state.lobbyName}...")
                            }
                        }
                    }

                    is JoinLobbyUiState.Error -> {
                        ErrorContent(
                            message = state.message,
                            onRetry = {
                                viewModel.stopDiscovery()
                                viewModel.startDiscovery()
                            }
                        )
                    }
                }
            }
        }
    }

    // Network permission dialog
    if (showPermissionDialog && permissionStatus != null) {
        NetworkPermissionDialog(
            onDismiss = {
                showPermissionDialog = false
                // Don't go back, let user try again or navigate back manually
            },
            onOpenSettings = {
                permissionChecker.openAppSettings()
                showPermissionDialog = false
            },
            onContinueAnyway = {
                showPermissionDialog = false
                // Continue with discovery despite warning
                viewModel.startDiscovery()
            },
            permissionStatus = permissionStatus!!
        )
    }
}

@Composable
private fun SearchingContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Searching for lobbies...",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Make sure you're on the same WiFi network",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun LobbiesListContent(
    lobbies: List<DiscoveredLobby>,
    playerName: String,
    onJoinLobby: (DiscoveredLobby) -> Unit,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (lobbies.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SearchOff,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No lobbies found",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ask the host to create a lobby",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Refresh")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lobbies, key = { "${it.host}:${it.port}" }) { lobby ->
                    LobbyCard(
                        lobby = lobby,
                        enabled = playerName.isNotBlank(),
                        onClick = { onJoinLobby(lobby) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Refresh")
            }
        }

        if (playerName.isBlank() && lobbies.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter your name above to join",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun LobbyCard(
    lobby: DiscoveredLobby,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lobby.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${lobby.playerCount}/${lobby.maxPlayers}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = lobby.gameMode.replace("_", " ").replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Join",
                tint = if (enabled)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
private fun ManualEntryContent(
    host: String,
    port: String,
    playerName: String,
    onHostChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onConnect: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Enter the host's IP address",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = host,
                    onValueChange = onHostChange,
                    label = { Text("IP Address") },
                    placeholder = { Text("192.168.1.100") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = port,
                    onValueChange = onPortChange,
                    label = { Text("Port") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onConnect,
            enabled = playerName.isNotBlank() && host.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "Connect",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (playerName.isBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Enter your name above to connect",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Error,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Error",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRetry) {
            Text("Try Again")
        }
    }
}
