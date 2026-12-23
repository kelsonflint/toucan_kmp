package com.kelson.toucan.ui.screens.multiplayer

import com.kelson.toucan.ui.utils.ScreenInsets
import com.kelson.toucan.ui.utils.KeepScreenOn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.permissions.rememberNetworkPermissionChecker
import com.kelson.toucan.network.messages.Player
import com.kelson.toucan.ui.components.NetworkPermissionDialog
import com.kelson.toucan.ui.viewmodel.multiplayer.HostLobbyUiState
import com.kelson.toucan.ui.viewmodel.multiplayer.LobbyViewModel
import kotlinx.coroutines.launch

@Composable
fun HostLobbyScreen(
    gameMode: GameMode,
    deckId: String,
    viewModel: LobbyViewModel,
    onGameStart: () -> Unit,
    onBack: () -> Unit
) {
    KeepScreenOn()

    val settingsRepository = remember { SettingsRepository.getInstance() }
    val savedUsername by settingsRepository.playerUsername.collectAsState()

    // Initialize hostName from saved username if available
    var hostName by remember { mutableStateOf(savedUsername ?: "") }
    // Auto-start if we already have a saved username
    var hasStarted by remember { mutableStateOf(savedUsername != null) }
    val uiState by viewModel.hostState.collectAsState()

    // Check if dev mode is enabled
    val devModeEnabled by settingsRepository.devModeEnabled.collectAsState()

    // Network permission checking
    val permissionChecker = rememberNetworkPermissionChecker()
    var showPermissionDialog by remember { mutableStateOf(false) }
    var permissionStatus by remember { mutableStateOf<com.kelson.toucan.domain.permissions.NetworkPermissionStatus?>(null) }
    val scope = rememberCoroutineScope()

    // Start hosting when host name is set and permissions are granted
    LaunchedEffect(hasStarted) {
        if (hasStarted && hostName.isNotBlank()) {
            // Check permissions before starting
            val status = permissionChecker.checkPermissions()
            permissionStatus = status

            if (status.isGranted && status.settingsMessage.isEmpty()) {
                // Permissions OK, start hosting
                viewModel.startHosting(hostName, gameMode.id)
            } else {
                // Show permission dialog
                showPermissionDialog = true
                hasStarted = false // Reset so user can try again
            }
        }
    }

    // Handle game starting
    LaunchedEffect(uiState) {
        if (uiState is HostLobbyUiState.GameStarting) {
            onGameStart()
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
                viewModel.stopHosting()
                onBack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = gameMode.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.width(48.dp))
        }

        when (val state = uiState) {
            is HostLobbyUiState.Starting -> {
                if (!hasStarted) {
                    // Setup screen - enter host name (first-time profile setup)
                    LobbySetupContent(
                        hostName = hostName,
                        isFirstTime = savedUsername == null,
                        onHostNameChange = { hostName = it },
                        onStart = {
                            // Save username for future use
                            settingsRepository.setPlayerUsername(hostName)
                            hasStarted = true
                        }
                    )
                } else {
                    // Loading
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Starting server...")
                        }
                    }
                }
            }

            is HostLobbyUiState.Lobby -> {
                LobbyContent(
                    lobbyName = state.lobbyName,
                    players = state.players,
                    canStart = state.canStart,
                    allReady = state.allReady,
                    gameMode = gameMode,
                    devModeEnabled = devModeEnabled,
                    onKickPlayer = { viewModel.kickPlayer(it) },
                    onStartGame = { viewModel.startGame(deckId) },
                    onFillWithBots = { count -> viewModel.fillWithBots(count) },
                    addBot = { viewModel.addBot() }
                )
            }

            is HostLobbyUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(onClick = {
                            hasStarted = false
                            viewModel.stopHosting()
                        }) {
                            Text("Try Again")
                        }
                    }
                }
            }

            is HostLobbyUiState.GameStarting -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Starting game...",
                            style = MaterialTheme.typography.titleMedium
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
                // Don't auto-retry, let user manually start again
            },
            onOpenSettings = {
                permissionChecker.openAppSettings()
                showPermissionDialog = false
            },
            onContinueAnyway = {
                showPermissionDialog = false
                // Continue with hosting despite warning
                viewModel.startHosting(hostName, gameMode.id)
            },
            permissionStatus = permissionStatus!!
        )
    }
}

@Composable
private fun LobbySetupContent(
    hostName: String,
    isFirstTime: Boolean,
    onHostNameChange: (String) -> Unit,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Groups,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isFirstTime) "Set Up Your Profile" else "Host Game",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isFirstTime)
                "Choose a username for multiplayer games"
            else
                "Enter your name to create a lobby",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        if (isFirstTime) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "You can change this later in Settings",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = hostName,
            onValueChange = onHostNameChange,
            label = { Text(if (isFirstTime) "Username" else "Your Name") },
            placeholder = { Text("e.g., Alex") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onStart,
            enabled = hostName.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = if (isFirstTime) "Save & Create Lobby" else "Create Lobby",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LobbyContent(
    lobbyName: String,
    players: List<Player>,
    canStart: Boolean,
    allReady: Boolean,
    gameMode: GameMode,
    devModeEnabled: Boolean,
    onKickPlayer: (String) -> Unit,
    onStartGame: () -> Unit,
    onFillWithBots: (Int) -> Unit,
    addBot: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        // Lobby header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lobbyName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Waiting for players to join...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Players header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Players (${players.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (!allReady && players.isNotEmpty()) {
                Text(
                    text = "Waiting for ready...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Player list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (players.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonSearch,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No players yet",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "Share your lobby name with friends!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            items(players, key = { it.id }) { player ->
                PlayerCard(
                    player = player,
                    isHost = player.isHost,
                    onKick = { onKickPlayer(player.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dev mode: Fill with Bots button
        if (devModeEnabled) {
            val minPlayers = gameMode.minPlayers
            val currentCount = players.size
            val needsMorePlayers = currentCount < minPlayers

            OutlinedButton(
                onClick = { addBot() },
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.tertiary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
//                Text(
//                    text = if (needsMorePlayers)
//                        "Fill with Bots (need ${minPlayers - currentCount} more)"
//                    else
//                        "Enough players (${currentCount}/${minPlayers})",
//                    style = MaterialTheme.typography.bodyMedium
//                )
                Text(
                    text= "Add Bot",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Start button
        Button(
            onClick = onStartGame,
            enabled = canStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = if (canStart) "Start Game" else "Waiting for players...",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PlayerCard(
    player: Player,
    isHost: Boolean,
    onKick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    if (isHost) {
                        Text(
                            text = "Host",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ready indicator
                if (player.isReady) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Ready",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Not ready",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Kick button (not for host)
                if (!isHost) {
                    IconButton(onClick = onKick) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kick player",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
