package com.kelson.toucan.ui.screens.menus

import com.kelson.toucan.ui.utils.ScreenInsets
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.data.PlayerRepository
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.ui.utils.isLandscape
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.big_toucan
import toucan.composeapp.generated.resources.toucan_flipped

@Composable
fun PlayerSetupScreen(
    gameMode: GameMode,
    playerRepository: PlayerRepository,
    deckId: String? = null,
    onContinue: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    var playerName by remember { mutableStateOf("") }
    val players by playerRepository.players.collectAsState()
    var showError by remember { mutableStateOf(false) }
    // Index of the player being renamed, or null when the edit dialog is closed
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    val deckName = remember(deckId) {
        deckId?.let { id ->
            DeckRepository().getAllCollections().flatMap { it.decks }.firstOrNull { it.id == id }?.name
        }
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun addPlayer() {
        if (playerRepository.addPlayer(playerName)) {
            playerName = ""
            showError = false
        }
    }

    val isValidPlayerCount = gameMode.isValidPlayerCount(players.size)
    val canAddMorePlayers = gameMode.maxPlayers == null || players.size < gameMode.maxPlayers!!

    fun dismissKeyboard() {
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { dismissKeyboard() }
            .padding(ScreenInsets.asPaddingValues())
    ) {
        // Top bar with back and settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isLandscape()) {
                    Image(painterResource(Res.drawable.big_toucan), null, modifier = Modifier.size(128.dp))
                    Image(painterResource(Res.drawable.toucan_flipped), null, modifier = Modifier.size(96.dp))
                }
            }

            Text(
                text = "Add Players",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${gameMode.displayName} • ${gameMode.playerCountDescription()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (deckName != null) {
                Text(
                    text = "Deck: $deckName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Player name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        addPlayer()
                        dismissKeyboard()
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )

                FilledIconButton(
                    onClick = { addPlayer() },
                    enabled = playerName.isNotBlank() && canAddMorePlayers
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add player")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Players (${players.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (players.isNotEmpty()) {
                    TextButton(onClick = { playerRepository.clearPlayers() }) {
                        Text("Clear all", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            players.forEachIndexed { index, player ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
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
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = player,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { editingIndex = index }) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit player name",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { playerRepository.removePlayer(index) }
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove player",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            if (showError && !isValidPlayerCount) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Need ${gameMode.playerCountDescription()} to continue",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (isValidPlayerCount) {
                    onContinue()
                } else {
                    showError = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            enabled = isValidPlayerCount
        ) {
            Text(if (deckId != null) "Start Game" else "Continue")
        }
    }

    editingIndex?.let { index ->
        players.getOrNull(index)?.let { current ->
            EditPlayerDialog(
                currentName = current,
                onSave = { newName ->
                    val ok = playerRepository.renamePlayer(index, newName)
                    if (ok) editingIndex = null
                    ok
                },
                onDismiss = { editingIndex = null }
            )
        } ?: run { editingIndex = null }
    }
}

@Composable
private fun EditPlayerDialog(
    currentName: String,
    onSave: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit player") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    error = false
                },
                label = { Text("Player name") },
                singleLine = true,
                isError = error,
                supportingText = if (error) {
                    { Text("Enter a name that isn't already in the list") }
                } else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { error = !onSave(name) })
            )
        },
        confirmButton = {
            TextButton(onClick = { error = !onSave(name) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
