package com.kelson.toucan.ui.screens.multiplayer.funnybirds.phases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.FunnyBirdsGameState
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.PlayerScoreCard
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.preview.FunnyBirdsPreviewData

/**
 * Content shown at game over.
 * Shows final rankings and crown the winner.
 */
@Composable
fun GameOverContent(
    gameState: FunnyBirdsGameState,
    isHost: Boolean,
    onPlayAgain: () -> Unit = {},
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedPlayers = gameState.rankedPlayers
    val winner = rankedPlayers.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Trophy icon
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = "Trophy",
            tint = FunnyBirdsColors.ScoreGold,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Winner announcement
        Text(
            text = "GAME OVER",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        if (winner != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${winner.name} Wins!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = FunnyBirdsColors.ScoreGold,
                fontSize = 36.sp
            )
            Text(
                text = "with ${winner.score} points",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }

        if (!isHost) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Waiting for host to start next game...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Final standings
        Text(
            text = "Final Standings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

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

        Spacer(modifier = Modifier.height(24.dp))

        // Buttons
        if (isHost) {
            // Host gets "Play Again" and "Exit"
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = FunnyBirdsColors.GameOverBackground
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Play Again",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onExit,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Exit",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            // Clients only get "Exit"
            OutlinedButton(
                onClick = onExit,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Exit",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewGameOverContent() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.GameOverBackground) {
            GameOverContent(
                gameState = FunnyBirdsPreviewData.gameOverState,
                isHost = true,
                onPlayAgain = {},
                onExit = {}
            )
        }
    }
}
