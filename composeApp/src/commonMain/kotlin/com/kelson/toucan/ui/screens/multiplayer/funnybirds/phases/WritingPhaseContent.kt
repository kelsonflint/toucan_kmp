package com.kelson.toucan.ui.screens.multiplayer.funnybirds.phases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.FunnyBirdsGameState
import com.kelson.toucan.domain.models.FunnyBirdsPlayer
import com.kelson.toucan.domain.models.FunnyBirdsPrompt
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.FunnyBirdsTimer
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.PromptCard
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.preview.FunnyBirdsPreviewData

/**
 * Content shown during the writing phase.
 * Shows one prompt at a time - after submitting, advances to the next prompt.
 */
@Composable
fun WritingPhaseContent(
    gameState: FunnyBirdsGameState,
    myPlayer: FunnyBirdsPlayer?,
    secondsRemaining: Int,
    onSubmitAnswer: (promptId: String, answer: String) -> Unit,
    isHost: Boolean,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val myPrompts = myPlayer?.assignedPromptIds?.mapNotNull { id ->
        gameState.getPromptById(id)
    } ?: emptyList()

    val submittedPromptIds = myPlayer?.submittedAnswers?.map { it.promptId }?.toSet() ?: emptySet()

    // Find the first unanswered prompt
    val currentPromptIndex = myPrompts.indexOfFirst { it.id !in submittedPromptIds }
    val currentPrompt = if (currentPromptIndex >= 0) myPrompts[currentPromptIndex] else null
    val allDone = currentPrompt == null && myPrompts.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Round ${gameState.roundNumber}/${gameState.totalRounds}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = if (allDone) "All Done!" else "Write Your Answer!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            FunnyBirdsTimer(secondsRemaining = secondsRemaining)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress indicator
        val submitted = submittedPromptIds.size
        val total = myPrompts.size
        LinearProgressIndicator(
            progress = { if (total > 0) submitted.toFloat() / total else 0f },
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.3f)
        )
        Text(
            text = if (allDone) "All answers submitted!" else "Question ${submitted + 1} of $total",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Show current prompt or waiting state
        if (allDone) {
            // Player has submitted all answers
            WaitingForOthersContent()
        } else if (currentPrompt != null) {
            // Show single prompt input
            SinglePromptInput(
                prompt = currentPrompt,
                promptNumber = currentPromptIndex + 1,
                totalPrompts = total,
                onSubmit = { answer -> onSubmitAnswer(currentPrompt.id, answer) },
                modifier = Modifier.weight(1f)
            )
        }

        // Host advance button (if needed)
        if (isHost && gameState.allPlayersSubmitted) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAdvance,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF6D00), // Toucan orange
                    contentColor = Color.White
                )
            ) {
                Text("Continue to Voting")
            }
        }
    }
}

@Composable
private fun WaitingForOthersContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Great job!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Waiting for other players to finish...",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun SinglePromptInput(
    prompt: FunnyBirdsPrompt,
    promptNumber: Int,
    totalPrompts: Int,
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var answerText by remember(prompt.id) { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Prompt card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PromptCard(prompt = prompt)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Answer input
        OutlinedTextField(
            value = answerText,
            onValueChange = { answerText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your answer") },
            placeholder = { Text("Type something funny...") },
            leadingIcon = {
                Icon(Icons.Default.Edit, contentDescription = null)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (answerText.isNotBlank()) {
                        onSubmit(answerText)
                    }
                }
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Submit button
        Button(
            onClick = {
                if (answerText.isNotBlank()) {
                    onSubmit(answerText)
                }
            },
            enabled = answerText.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = FunnyBirdsColors.GameBackground
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (promptNumber < totalPrompts) "Submit & Next" else "Submit Answer",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewWritingPhaseFirstPrompt() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.GameBackground) {
            WritingPhaseContent(
                gameState = FunnyBirdsPreviewData.writingState,
                myPlayer = FunnyBirdsPreviewData.samplePlayers[0].copy(submittedAnswers = emptyList()),
                secondsRemaining = 45,
                onSubmitAnswer = { _, _ -> },
                isHost = true,
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewWritingPhaseSecondPrompt() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.GameBackground) {
            WritingPhaseContent(
                gameState = FunnyBirdsPreviewData.writingState,
                myPlayer = FunnyBirdsPreviewData.samplePlayers[0].copy(
                    submittedAnswers = listOf(
                        FunnyBirdsPreviewData.samplePlayers[0].submittedAnswers[0]
                    )
                ),
                secondsRemaining = 30,
                onSubmitAnswer = { _, _ -> },
                isHost = false,
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewWritingPhaseAllDone() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.GameBackground) {
            WritingPhaseContent(
                gameState = FunnyBirdsPreviewData.writingState,
                myPlayer = FunnyBirdsPreviewData.samplePlayers[0],
                secondsRemaining = 20,
                onSubmitAnswer = { _, _ -> },
                isHost = false,
                onAdvance = {}
            )
        }
    }
}
