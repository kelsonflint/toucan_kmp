package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.domain.models.VillageBackstory
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.DialoguePanel
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.GatheringCircle
import kotlinx.coroutines.delay

/**
 * The stages of the gathering phase story
 */
private enum class StoryStage {
    WELCOME,        // Village name and welcome
    INTRODUCTION,   // Setting the scene
    HISTORY,        // What happened before
    THREAT,         // The danger among them
    CALL_TO_ACTION  // What must be done
}

/**
 * Content shown during the gathering phase.
 * Players gather around the campfire as the Talking Toucan
 * tells the village's backstory.
 */
@Composable
fun GatheringPhaseContent(
    players: List<MafiaPlayer>,
    backstory: VillageBackstory,
    isHost: Boolean,
    onContinue: () -> Unit
) {
    var currentStage by remember { mutableStateOf(StoryStage.WELCOME) }
    var canAdvance by remember { mutableStateOf(false) }
    var showCircle by remember { mutableStateOf(false) }

    // Animate the circle appearing
    LaunchedEffect(Unit) {
        delay(500)
        showCircle = true
    }

    // Background gradient for evening atmosphere
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e), // Dark sky at top
                        MafiaColors.GatheringBackground,
                        Color(0xFF2C3E50).copy(alpha = 0.9f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Village name header
            AnimatedVisibility(
                visible = currentStage.ordinal >= StoryStage.WELCOME.ordinal,
                enter = fadeIn(tween(1000)) + expandVertically()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "\u2728", // Sparkles
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = backstory.villageName,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE0C068), // Gold color
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\u2728",
                        fontSize = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Gathering circle
            AnimatedVisibility(
                visible = showCircle,
                enter = fadeIn(tween(1500)) + scaleIn(
                    initialScale = 0.5f,
                    animationSpec = tween(1000, easing = FastOutSlowInEasing)
                )
            ) {
                GatheringCircle(
                    players = players,
                    showCampfire = true,
                    circleRadius = 100.dp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Host continue button
            if (isHost && canAdvance && currentStage == StoryStage.CALL_TO_ACTION) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE0C068)
                    )
                ) {
                    Text(
                        text = "Begin the Game",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Story dialogue
            StoryDialogue(
                backstory = backstory,
                currentStage = currentStage,
                onStageComplete = { completedStage ->
                    canAdvance = true
                    // Auto-advance through story stages
                    val nextStage = StoryStage.entries.getOrNull(completedStage.ordinal + 1)
                    if (nextStage != null) {
                        currentStage = nextStage
                        canAdvance = false
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Displays the current story text with typewriter effect.
 * Advances through stages automatically.
 */
@Composable
private fun StoryDialogue(
    backstory: VillageBackstory,
    currentStage: StoryStage,
    onStageComplete: (StoryStage) -> Unit
) {
    val storyText = when (currentStage) {
        StoryStage.WELCOME -> "Gather 'round the fire, my friends..."
        StoryStage.INTRODUCTION -> backstory.introduction
        StoryStage.HISTORY -> backstory.history
        StoryStage.THREAT -> backstory.threat
        StoryStage.CALL_TO_ACTION -> backstory.callToAction
    }

    // Delay before auto-advancing to next stage
    var shouldAdvance by remember(currentStage) { mutableStateOf(false) }

    LaunchedEffect(shouldAdvance, currentStage) {
        if (shouldAdvance) {
            // Wait a bit after typing completes before advancing
            delay(if (currentStage == StoryStage.CALL_TO_ACTION) 0 else 1500)
            onStageComplete(currentStage)
        }
    }

    DialoguePanel(
        text = storyText,
        speakerName = "Talking Toucan",
        typingSpeed = when (currentStage) {
            StoryStage.WELCOME -> 50L
            else -> 30L
        },
        onTypingComplete = {
            shouldAdvance = true
        }
    )
}
