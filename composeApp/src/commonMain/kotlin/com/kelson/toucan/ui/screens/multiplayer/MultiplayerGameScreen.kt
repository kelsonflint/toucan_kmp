package com.kelson.toucan.ui.screens.multiplayer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.PromptType
import com.kelson.toucan.domain.multiplayer.EmoteEvent
import com.kelson.toucan.domain.multiplayer.GameState
import com.kelson.toucan.network.ConnectionState
import com.kelson.toucan.ui.components.ActiveEmote
import com.kelson.toucan.ui.components.ConnectionStatusOverlay
import com.kelson.toucan.ui.components.EmoteButton
import com.kelson.toucan.ui.components.EmoteOverlay
import com.kelson.toucan.ui.theme.getPromptTypeColors
import com.kelson.toucan.util.currentTimeMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

/**
 * Multiplayer game screen that displays synced game state from network.
 *
 * This screen is used by both HOST and CLIENT:
 * - Both see the same prompt (from GameState)
 * - Both can tap to request "next" (host processes, clients send action)
 * - Visual display is identical
 *
 * The difference is handled by the caller:
 * - Host: onNextTurn triggers MultiplayerGameEngine.nextTurn()
 * - Client: onNextTurn triggers MultiplayerGameClient.requestNextTurn()
 */
@Composable
fun MultiplayerGameScreen(
    gameState: GameState?,
    playerCount: Int,
    isHost: Boolean,
    onNextTurn: () -> Unit,
    onExit: () -> Unit,
    emoteFlow: SharedFlow<EmoteEvent>? = null,
    onSendEmote: ((String) -> Unit)? = null,
    connectionState: ConnectionState = ConnectionState.CONNECTED,
    onConnectionCancel: () -> Unit = onExit
) {
    // Manage active emotes for overlay
    var activeEmotes by remember { mutableStateOf(listOf<ActiveEmote>()) }
    var emoteIdCounter by remember { mutableStateOf(0L) }

    // Listen for incoming emotes
    LaunchedEffect(emoteFlow) {
        emoteFlow?.collect { event ->
            val newEmote = ActiveEmote(
                id = emoteIdCounter++,
                playerName = event.playerName,
                emoji = event.emoji,
                timestamp = currentTimeMillis()
            )
            activeEmotes = activeEmotes + newEmote

            // Remove emote after 2 seconds
            delay(2000)
            activeEmotes = activeEmotes.filter { it.id != newEmote.id }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            gameState == null -> {
                WaitingForGameContent()
            }
            gameState.isGameOver -> {
                MultiplayerGameOverContent(
                    reason = gameState.gameOverReason,
                    onExit = onExit
                )
            }
            else -> {
                ActiveMultiplayerGameContent(
                    state = gameState,
                    playerCount = playerCount,
                    isHost = isHost,
                    onTap = onNextTurn,
                    onExit = onExit,
                    onSendEmote = onSendEmote
                )
            }
        }

        // Emote overlay on top of everything
        EmoteOverlay(
            activeEmotes = activeEmotes,
            modifier = Modifier.fillMaxSize()
        )

        // Connection status overlay (shown when disconnected/reconnecting)
        if (!isHost) {
            ConnectionStatusOverlay(
                connectionState = connectionState,
                onCancel = onConnectionCancel
            )
        }
    }
}

@Composable
private fun WaitingForGameContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Waiting for game to start...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActiveMultiplayerGameContent(
    state: GameState,
    playerCount: Int,
    isHost: Boolean,
    onTap: () -> Unit,
    onExit: () -> Unit,
    onSendEmote: ((String) -> Unit)? = null
) {
    val promptType = try {
        PromptType.valueOf(state.promptType)
    } catch (e: Exception) {
        PromptType.Normal
    }

    val colors = getPromptTypeColors(promptType, state.isVirusCure)
    val animatedBackground by animateColorAsState(
        targetValue = colors.background,
        animationSpec = tween(durationMillis = 300),
        label = "background"
    )
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedBackground)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onTap
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section - Prompt type label + player count + menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = colors.label,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = colors.text.copy(alpha = 0.9f),
                    letterSpacing = 4.sp
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Player count indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = "Players",
                            tint = colors.text.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "$playerCount",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.text.copy(alpha = 0.7f)
                        )
                    }

                    // Virus indicator
                    if (state.activeVirusCount > 0 && !state.isVirusCure) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Active virus",
                            modifier = Modifier.size(24.dp),
                            tint = colors.text.copy(alpha = 0.8f)
                        )
                    }

                    // Emote button
                    if (onSendEmote != null) {
                        EmoteButton(
                            onEmoteSelected = onSendEmote,
                            tint = colors.text.copy(alpha = 0.8f)
                        )
                    }

                    // Menu
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                modifier = Modifier.size(32.dp),
                                tint = colors.text.copy(alpha = 0.8f)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Exit Game") },
                                onClick = {
                                    showMenu = false
                                    onExit()
                                }
                            )
                        }
                    }
                }
            }

            // Center section - Prompt text
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val styledText = buildStyledPromptText(
                    text = state.promptText,
                    playerNames = state.playerNames,
                    baseColor = colors.text
                )
                Text(
                    text = styledText,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                    textAlign = TextAlign.Center,
                    lineHeight = 48.sp,
                    fontSize = 32.sp
                )
            }

            // Bottom section - Tap hint + role indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Tap anywhere to continue",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.text.copy(alpha = 0.6f)
                )
                if (isHost) {
                    Text(
                        text = "You are the host",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiplayerGameOverContent(
    reason: String?,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "GAME OVER",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 4.sp
            )

            if (reason != null && reason != "completed") {
                Text(
                    text = when (reason) {
                        "HOST_LEFT" -> "The host left the game"
                        "CANCELLED" -> "Game was cancelled"
                        "ERROR" -> "An error occurred"
                        else -> "Game ended"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onExit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "Back to Lobby",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun buildStyledPromptText(
    text: String,
    playerNames: List<String>,
    baseColor: Color
) = buildAnnotatedString {
    if (playerNames.isEmpty()) {
        append(text)
        return@buildAnnotatedString
    }

    var remaining = text
    while (remaining.isNotEmpty()) {
        var earliestIndex = -1
        var matchedName: String? = null

        for (name in playerNames) {
            val index = remaining.indexOf(name, ignoreCase = false)
            if (index != -1 && (earliestIndex == -1 || index < earliestIndex)) {
                earliestIndex = index
                matchedName = name
            }
        }

        if (earliestIndex == -1 || matchedName == null) {
            append(remaining)
            break
        }

        if (earliestIndex > 0) {
            append(remaining.substring(0, earliestIndex))
        }

        withStyle(
            SpanStyle(
                fontWeight = FontWeight.Black,
                color = baseColor
            )
        ) {
            append(matchedName)
        }

        remaining = remaining.substring(earliestIndex + matchedName.length)
    }
}
