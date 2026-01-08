package com.kelson.toucan.ui.screens.multiplayer.funnybirds.phases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.FunnyBirdsGameState
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.FunnyBirdsTimer
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.PlayerScoreCard
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.preview.FunnyBirdsPreviewData

/**
 * Content shown during the round results phase.
 * Shows player rankings after all matchups in a round.
 */
@Composable
fun RoundResultsContent(
    gameState: FunnyBirdsGameState,
    secondsRemaining: Int,
    isHost: Boolean,
    onStartNextRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedPlayers = gameState.rankedPlayers

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Round ${gameState.roundNumber} Results",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            FunnyBirdsTimer(secondsRemaining = secondsRemaining)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (gameState.isLastRound) "Final Standings!" else "Standings after Round ${gameState.roundNumber}",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Rankings list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(rankedPlayers) { index, player ->
                PlayerScoreCard(
                    player = player,
                    rank = index + 1
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Next round or game over info
        if (gameState.isLastRound) {
            Text(
                text = "Game Over coming up...",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        } else if (isHost) {
            Button(
                onClick = onStartNextRound,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = FunnyBirdsColors.ResultsBackground
                )
            ) {
                Text("Start Round ${gameState.roundNumber + 1}")
            }
        } else {
            Text(
                text = "Waiting for host to start next round...",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewRoundResultsContent() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.ResultsBackground) {
            RoundResultsContent(
                gameState = FunnyBirdsPreviewData.resultsState,
                secondsRemaining = 8,
                isHost = true,
                onStartNextRound = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRoundResultsFinalRound() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.ResultsBackground) {
            RoundResultsContent(
                gameState = FunnyBirdsPreviewData.resultsState.copy(
                    roundNumber = 3,
                    totalRounds = 3
                ),
                secondsRemaining = 5,
                isHost = false,
                onStartNextRound = {}
            )
        }
    }
}
