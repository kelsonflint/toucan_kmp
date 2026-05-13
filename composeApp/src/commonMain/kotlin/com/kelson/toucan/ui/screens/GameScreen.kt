package com.kelson.toucan.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelson.toucan.data.FunFacts
import com.kelson.toucan.domain.engine.ActiveVirus
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.ui.components.AnimatedPromptBackground
import com.kelson.toucan.ui.components.GameSettingsDialog
import com.kelson.toucan.ui.components.ToucanInstructor
import com.kelson.toucan.ui.components.WaterReminderDialog
import com.kelson.toucan.domain.models.PromptType
import com.kelson.toucan.ui.theme.getPromptTypeColors
import com.kelson.toucan.ui.viewmodel.GameUiState
import com.kelson.toucan.ui.viewmodel.GameViewModel
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.SunriseBackground
import com.kelson.toucan.ui.components.SpicyBackground
import com.kelson.toucan.ui.components.VirusBackground
import com.kelson.toucan.ui.components.NormalBackground
import com.kelson.toucan.ui.components.SpaceBackground

@Composable
fun GameScreen(
    gameMode: GameMode,
    deckId: String,
    players: List<String>,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit,
    viewModel: GameViewModel = viewModel { GameViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(gameMode, deckId, players) {
        viewModel.initialize(gameMode, deckId, players)
    }

    if (showSettings) {
        GameSettingsDialog(
            players = viewModel.getPlayers(),
            enabledPromptTypes = viewModel.getEnabledPromptTypes(),
            availablePromptTypes = viewModel.getAvailablePromptTypes(),
            minPlayers = gameMode.minPlayers,
            onSettingsUpdated = { settings ->
                viewModel.updateSettings(settings)
            },
            onDismiss = { showSettings = false }
        )
    }

    when (val state = uiState) {
        is GameUiState.Loading -> LoadingContent()
        is GameUiState.GetReady -> GetReadyContent(
            gameMode = state.gameMode,
            onStart = { viewModel.startGame() }
        )
        is GameUiState.Active -> ActiveGameContent(
            state = state,
            gameMode = gameMode,
            deckId = deckId,
            onTap = { viewModel.nextPrompt() },
            onExit = onExit,
            onSettings = { showSettings = true }
        )
        is GameUiState.GameOver -> GameOverContent(
            onPlayAgain = onPlayAgain,
            onExit = onExit
        )
        is GameUiState.Error -> ErrorContent(
            message = state.message,
            onRetry = { viewModel.initialize(gameMode, deckId, players) }
        )
    }
}

@Composable
private fun LoadingContent() {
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
                text = "Loading...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GetReadyContent(
    gameMode: GameMode,
    onStart: () -> Unit
) {
    var isReady by remember { mutableStateOf(true) }  // Always ready

    val instructions = when (gameMode) {
        GameMode.ToucanParty ->
            "Pass the phone around! Each person reads their prompt, follows the challenge, then taps the screen to pass it on. Have fun!"
        GameMode.ItTakesTou ->
            "Take turns asking each other questions. Be honest, be open, and enjoy connecting on a deeper level."
        else ->
            "Tap to reveal prompts and follow the instructions. Have a blast!"
    }

    // Jungle-themed gradient background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1B4332), // Deep jungle green
                        Color(0xFF2D6A4F), // Forest green
                        Color(0xFF40916C), // Lighter tropical green
                        Color(0xFF52B788)  // Bright tropical accent
                    )
                )
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(0.5f))

            // Toucan with instructions
            ToucanInstructor(
                message = instructions
            )

            Spacer(modifier = Modifier.weight(1f))

            // Start button - bright and ready to go
            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD700),  // Bright gold
                    contentColor = Color(0xFF1B4332)
                ),
                shape = RoundedCornerShape(32.dp)
            ) {
                Text(
                    text = "START GAME",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ActiveGameContent(
    state: GameUiState.Active,
    gameMode: GameMode,
    deckId: String,
    onTap: () -> Unit,
    onExit: () -> Unit,
    onSettings: () -> Unit
) {
    val baseColors = getPromptTypeColors(state.promptType, state.isVirusCure)
    var showMenu by remember { mutableStateOf(false) }
    var showVirusDialog by remember { mutableStateOf(false) }

    // Track current prompt type for smooth transitions
    // Only change background when prompt type actually changes
    val currentPromptType = if (state.isVirusCure) null else state.promptType
    var displayedPromptType by remember { mutableStateOf(currentPromptType) }
    var displayedIsVirusCure by remember { mutableStateOf(state.isVirusCure) }

    // Update displayed type with a slight delay for crossfade
    LaunchedEffect(currentPromptType, state.isVirusCure) {
        displayedPromptType = currentPromptType
        displayedIsVirusCure = state.isVirusCure
    }

    if (showVirusDialog && state.activeViruses.isNotEmpty()) {
        ActiveVirusesDialog(
            viruses = state.activeViruses,
            onDismiss = { showVirusDialog = false }
        )
    }

    // Override text colors for It Takes Tou collections based on background
    val colors = if (gameMode == GameMode.ItTakesTou) {
        when (deckId) {
            // Friends & Groups - dark wave background needs white text
            "hot_takes", "never_have_i_ever", "friendship_check_in" ->
                baseColors.copy(text = Color.White, label = "")
            // Couples - spicy background, white text works
            "date_night", "relationship_check_in", "spicy" ->
                baseColors.copy(text = Color.White, label = "")
            // Growth & Reflection - virus background, white text works
            "life_lessons", "dreams_goals", "gratitude" ->
                baseColors.copy(text = Color.White, label = "")
            // Perspective - dark space background needs white text
            "stardust", "new_horizons", "infinite" ->
                baseColors.copy(text = Color.White, label = "")
            // Getting Started - sunrise, white text
            else -> baseColors.copy(text = Color.White, label = "")
        }
    } else {
        baseColors
    }

    // Use SunriseBackground for ItTakesTou mode, animated backgrounds for ToucanParty
    val content: @Composable () -> Unit = {
        ActiveGameInnerContent(
            state = state,
            colors = colors,
            showMenu = showMenu,
            onShowMenuChange = { showMenu = it },
            showVirusDialog = { showVirusDialog = true },
            onTap = onTap,
            onExit = onExit,
            onSettings = onSettings
        )
    }

    when (gameMode) {
        GameMode.ItTakesTou -> {
            // Select background based on collection
            // Getting Started: the_basics (level 1), getting_closer (level 2), deep_dive (level 3) -> SunriseBackground with progression
            // Friends & Groups: hot_takes, never_have_i_ever, friendship_check_in -> NormalBackground (waves)
            // Couples: date_night, relationship_check_in, spicy -> SpicyBackground (flames)
            // Self-Discovery: life_lessons (level 1), dreams_goals (level 2), gratitude (level 3) -> VirusBackground with progression
            // Perspective: stardust (level 1), new_horizons (level 2), infinite (level 3) -> SpaceBackground with progression
            when (deckId) {
                // Friends & Groups collection - calm ambient waves
                "hot_takes", "never_have_i_ever", "friendship_check_in" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        NormalBackground(modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                // Couples collection - romantic flames
                "date_night", "relationship_check_in", "spicy" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SpicyBackground(modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                // Self-Discovery collection - calming blobs with progression
                "life_lessons" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        VirusBackground(level = 1, modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                "dreams_goals" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        VirusBackground(level = 2, modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                "gratitude" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        VirusBackground(level = 3, modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                // Perspective collection - space background with level progression
                "stardust" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SpaceBackground(level = 1, modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                "new_horizons" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SpaceBackground(level = 2, modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                "infinite" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SpaceBackground(level = 3, modifier = Modifier.fillMaxSize())
                        content()
                    }
                }
                // Getting Started collection - day progression
                "the_basics" -> {
                    SunriseBackground(level = 1, modifier = Modifier.fillMaxSize()) {
                        content()
                    }
                }
                "getting_closer" -> {
                    SunriseBackground(level = 2, modifier = Modifier.fillMaxSize()) {
                        content()
                    }
                }
                "deep_dive" -> {
                    SunriseBackground(level = 3, modifier = Modifier.fillMaxSize()) {
                        content()
                    }
                }
                // Fallback - sunrise level 1
                else -> {
                    SunriseBackground(level = 1, modifier = Modifier.fillMaxSize()) {
                        content()
                    }
                }
            }
        }
        GameMode.ToucanParty -> {
            // Animated backgrounds with crossfade for Toucan Party
            Box(modifier = Modifier.fillMaxSize()) {
                // Crossfade between background types for smooth transitions
                Crossfade(
                    targetState = Pair(displayedPromptType ?: PromptType.Normal, displayedIsVirusCure),
                    animationSpec = tween(500),
                    label = "backgroundCrossfade"
                ) { (promptType, isVirusCure) ->
                    AnimatedPromptBackground(
                        promptType = promptType,
                        isVirusCure = isVirusCure,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Empty - content is rendered on top
                    }
                }

                // Content always on top of background
                content()
            }
        }
        else -> {
            // Fallback for other modes - simple animated color
            val animatedBackground by animateColorAsState(
                targetValue = colors.background,
                animationSpec = tween(durationMillis = 300),
                label = "background"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(animatedBackground)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun ActiveGameInnerContent(
    state: GameUiState.Active,
    colors: com.kelson.toucan.ui.theme.PromptTypeColors,
    showMenu: Boolean,
    onShowMenuChange: (Boolean) -> Unit,
    showVirusDialog: () -> Unit,
    onTap: () -> Unit,
    onExit: () -> Unit,
    onSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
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
            // Top section - Prompt type label + menu + virus indicator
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
                    if (state.hasActiveVirus && !state.isVirusCure) {
                        BadgedBox(
                            badge = {

                            }
                        ) {
                            IconButton(
                                onClick = { showVirusDialog() }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "View active viruses",
                                    modifier = Modifier.size(32.dp),
                                    tint = colors.text.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { onShowMenuChange(true) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                modifier = Modifier.size(32.dp),
                                tint = colors.text.copy(alpha = 0.8f)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { onShowMenuChange(false) }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                onClick = {
                                    onShowMenuChange(false)
                                    onSettings()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Exit Game") },
                                onClick = {
                                    onShowMenuChange(false)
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

            // Bottom section - Tap hint
            Text(
                text = "Tap anywhere to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.text.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun GameOverContent(
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    val funFact = remember { FunFacts.getRandom() }
    var showWaterReminder by remember { mutableStateOf(false) }

    if (showWaterReminder) {
        WaterReminderDialog(
            onDismiss = { showWaterReminder = false },
            onContinue = {
                showWaterReminder = false
                onPlayAgain()
            }
        )
    }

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

            // Fun fact card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Fun Fact",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = funFact,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { showWaterReminder = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "Play Again",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Exit to Home")
            }
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Oops!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Retry")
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
        // Find the earliest occurrence of any player name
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
            // No more player names found
            append(remaining)
            break
        }

        // Append text before the player name
        if (earliestIndex > 0) {
            append(remaining.substring(0, earliestIndex))
        }

        // Append the player name with bold + black styling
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

@Composable
private fun ActiveVirusesDialog(
    viruses: List<ActiveVirus>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Active Viruses (${viruses.size})",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                viruses.forEachIndexed { index, virus ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Virus ${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = virus.primaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${virus.promptsRemaining} turns remaining",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
