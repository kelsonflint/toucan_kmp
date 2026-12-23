package com.kelson.toucan.ui.screens

import com.kelson.toucan.ui.utils.KeepScreenOn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelson.toucan.domain.haptics.Haptics
import com.kelson.toucan.domain.haptics.rememberHaptics
import com.kelson.toucan.domain.models.CharadesRoundResult
import com.kelson.toucan.domain.sensor.TiltDirection
import com.kelson.toucan.ui.components.ToucanInstructor
import com.kelson.toucan.ui.components.WaterReminderDialog
import com.kelson.toucan.ui.theme.CharadesTheme
import com.kelson.toucan.ui.theme.getCharadesTheme
import com.kelson.toucan.ui.utils.isLandscape
import com.kelson.toucan.ui.viewmodel.CharadesUiState
import com.kelson.toucan.ui.viewmodel.CharadesViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.delay

@Composable
fun CharadesGameScreen(
    deckId: String,
    tiltDirectionFlow: Flow<TiltDirection>,
    onExit: () -> Unit,
    onPlayAgain: () -> Unit,
    onLockOrientation: () -> Unit = {},
    onUnlockOrientation: () -> Unit = {},
    viewModel: CharadesViewModel = viewModel { CharadesViewModel() }
) {
    KeepScreenOn()

    val uiState by viewModel.uiState.collectAsState()
    val haptics = rememberHaptics()

    // Get theme based on deck - use deckId directly since it doesn't change
    val theme = remember(deckId) { getCharadesTheme(deckId) }

    // Initialize the game
    LaunchedEffect(deckId) {
        viewModel.initialize(deckId)
    }

    // Mark game mode as played when user starts a round
    LaunchedEffect(uiState) {
        if (uiState is CharadesUiState.GetReadyCountdown || uiState is CharadesUiState.Playing) {
            viewModel.markAsPlayed()
        }
    }

    // Landscape is required for the forehead game. The lock is first requested when the player taps
    // Start; request it again as soon as the countdown/round begins so a lost or overridden request
    // can never leave a round running in portrait. Re-requesting the same orientation is a no-op.
    val roundInProgress = uiState is CharadesUiState.GetReadyCountdown || uiState is CharadesUiState.Playing
    LaunchedEffect(roundInProgress) {
        if (roundInProgress) onLockOrientation()
    }

    // Collect tilt events and forward to viewmodel
    LaunchedEffect(Unit) {
        tiltDirectionFlow.collect { direction ->
            viewModel.onTiltDetected(direction)
        }
    }

    // Trigger haptics on state changes and unlock orientation when round ends
    LaunchedEffect(uiState) {
        when (uiState) {
            is CharadesUiState.Correct -> haptics.success()
            is CharadesUiState.Skipped -> haptics.error()
            is CharadesUiState.RoundOver -> onUnlockOrientation()
            else -> { /* no haptic */ }
        }
    }

    // Exit control sits above every in-round state. The Round Over and Error screens already have
    // their own exit buttons, so it is hidden there.
    val showExit = uiState is CharadesUiState.GetReady ||
        uiState is CharadesUiState.GetReadyCountdown ||
        uiState is CharadesUiState.Playing ||
        uiState is CharadesUiState.Correct ||
        uiState is CharadesUiState.Skipped

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            is CharadesUiState.Loading -> LoadingContent(theme = theme)
            is CharadesUiState.GetReady -> GetReadyContent(onStart = {
                onLockOrientation()
                viewModel.startRound()
            })
            is CharadesUiState.GetReadyCountdown -> GetReadyCountdownContent(
                secondsRemaining = state.secondsRemaining,
                theme = theme
            )
            is CharadesUiState.Playing -> PlayingContent(
                prompt = state.currentPrompt,
                timeRemaining = state.timeRemaining,
                theme = theme
            )
            is CharadesUiState.Correct -> FeedbackContent(
                prompt = state.prompt,
                isCorrect = true
            )
            is CharadesUiState.Skipped -> FeedbackContent(
                prompt = state.prompt,
                isCorrect = false
            )
            is CharadesUiState.RoundOver -> RoundOverContent(
                result = state.result,
                onRoundOver = {
                    onUnlockOrientation()
                },
                onPlayAgain = {
                    onLockOrientation()
                    viewModel.playAgain()
                },
                onExit = onExit
            )
            is CharadesUiState.Error -> CharadesErrorContent(
                message = state.message,
                onExit = onExit
            )
        }

        if (showExit) {
            ExitControl(
                onExit = onExit,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(WindowInsets.safeDrawing.asPaddingValues())
                    .padding(12.dp)
            )
        }
    }
}

/**
 * Small back arrow in the top-left corner. Tapping it expands it into an "Exit" pill; tapping the
 * pill leaves the game. It collapses by itself after a few seconds, so a stray tap mid-round can
 * never quit the game on its own.
 */
@Composable
private fun ExitControl(
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(expanded) {
        if (expanded) {
            delay(3_000)
            expanded = false
        }
    }

    Surface(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.45f),
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier
                .clickable { if (expanded) onExit() else expanded = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = if (expanded) "Exit game" else "Open exit menu",
                modifier = Modifier.size(22.dp)
            )
            if (expanded) {
                Text(
                    text = "Exit",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LoadingContent(theme: CharadesTheme) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = theme.gradientColors
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = theme.textColor,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
private fun GetReadyContent(onStart: () -> Unit) {
    var isReady by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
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

            // Toucan with dialogue
            ToucanInstructor(
                speakerName = "Toucan",
                message = "Time for Act Tou! Hold the phone to your forehead. Your friends will give you hints to guess what's on screen. Tilt the phone to answer!",
                typingSpeed = 25L,
                onTypingComplete = { isReady = true }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tilt instructions - shown prominently below the dialogue
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF17202A).copy(alpha = 0.9f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tilt Forward = Correct!",
                            fontSize = 18.sp,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tilt Up = Skip!",
                            fontSize = 18.sp,
                            color = Color(0xFFFF5722),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
            ) {
                Text(
                    text = if (isReady) "LET'S GO!" else "...",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GetReadyCountdownContent(secondsRemaining: Int, theme: CharadesTheme) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = theme.gradientColors
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "GET READY!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = theme.textColor
            )

            Text(
                text = secondsRemaining.toString(),
                fontSize = 120.sp,
                fontWeight = FontWeight.Black,
                color = theme.textColor
            )

            Text(
                text = "Hold the phone to your forehead",
                fontSize = 18.sp,
                color = theme.textColor.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun PlayingContent(
    prompt: String,
    timeRemaining: Int,
    theme: CharadesTheme
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = theme.gradientColors
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Timer in top corner
        Text(
            text = timeRemaining.toString(),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = if (timeRemaining <= 10) Color(0xFFFF5722) else theme.textColor,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )

        // Main prompt - large and centered for forehead viewing
        Text(
            text = prompt.uppercase(),
            fontSize = 56.sp,
            fontWeight = FontWeight.Black,
            color = theme.textColor,
            textAlign = TextAlign.Center,
            lineHeight = 64.sp
        )

        // Instructions at bottom
        Text(
            text = "⬇️ DOWN = Got it!  •  ⬆️ UP = Pass",
            fontSize = 16.sp,
            color = theme.textColor.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Composable
private fun FeedbackContent(
    prompt: String,
    isCorrect: Boolean
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFFF5722),
        animationSpec = tween(200),
        label = "feedback_bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Icon(
                imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                contentDescription = if (isCorrect) "Correct" else "Skipped",
                tint = Color.White,
                modifier = Modifier.size(120.dp)
            )

            Text(
                text = if (isCorrect) "CORRECT!" else "PASS",
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )

            Text(
                text = prompt,
                fontSize = 24.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RoundOverContent(
    result: CharadesRoundResult,
    onRoundOver: () -> Unit,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(24.dp)
    ) {
        // Score header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TIME'S UP!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = result.correctCount.toString(),
                fontSize = 72.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF4CAF50)
            )

            Text(
                text = "correct answers",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${result.skippedCount} skipped • ${result.totalAttempted} total",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Results list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(result.prompts) { index, prompt ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (prompt.wasCorrect == true)
                            Color(0xFF4CAF50).copy(alpha = 0.1f)
                        else
                            Color(0xFFFF5722).copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prompt.text,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Icon(
                            imageVector = if (prompt.wasCorrect == true)
                                Icons.Default.Check else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (prompt.wasCorrect == true)
                                Color(0xFF4CAF50) else Color(0xFFFF5722)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onExit,
                modifier = Modifier.weight(1f)
            ) {
                Text("Exit")
            }

            Button(
                onClick = { onPlayAgain() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Play Again")
            }
        }
    }
}

@Composable
private fun CharadesErrorContent(
    message: String,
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

            Button(onClick = onExit) {
                Text("Go Back")
            }
        }
    }
}
