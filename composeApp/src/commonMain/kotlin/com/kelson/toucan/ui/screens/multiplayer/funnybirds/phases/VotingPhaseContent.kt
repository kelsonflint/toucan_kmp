package com.kelson.toucan.ui.screens.multiplayer.funnybirds.phases

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.FunnyBirdsGameState
import com.kelson.toucan.domain.models.FunnyBirdsMatchup
import com.kelson.toucan.domain.models.FunnyBirdsPlayer
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.AnswerCard
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.FunnyBirdsTimer
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.PromptCard
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.preview.FunnyBirdsPreviewData
import com.kelson.toucan.ui.theme.ToucanWhite

/**
 * Content shown during the voting phase.
 * Players vote for their favorite answer in each matchup.
 */
@Composable
fun VotingPhaseContent(
    gameState: FunnyBirdsGameState,
    myPlayer: FunnyBirdsPlayer?,
    secondsRemaining: Int,
    onVote: (answerPlayerId: String) -> Unit,
    isHost: Boolean,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val matchup = gameState.currentMatchup
    val prompt = matchup?.let { gameState.getPromptById(it.promptId) }
    val myVote = myPlayer?.id?.let { matchup?.votes?.get(it) }

    // Check if player is one of the answerers (can't vote on own matchup)
    val isAnswerer = myPlayer?.id == matchup?.answer1?.playerId ||
            myPlayer?.id == matchup?.answer2?.playerId

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header with timer and progress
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
                    text = "Vote!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            FunnyBirdsTimer(secondsRemaining = secondsRemaining)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Progress
        Text(
            text = "Matchup ${gameState.currentMatchupIndex + 1} of ${gameState.matchups.size}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f)
        )

        LinearProgressIndicator(
            progress = { (gameState.currentMatchupIndex + 1).toFloat() / gameState.matchups.size.coerceAtLeast(1) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.3f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (matchup != null && prompt != null) {
            // Prompt card
            PromptCard(prompt = prompt)

            Spacer(modifier = Modifier.height(20.dp))

            if (isAnswerer) {

                Spacer(modifier = Modifier.height(16.dp))

                // Show both answers (without vote capability)
                AnswerCard(
                    answer = matchup.answer1,
                    cardColor = FunnyBirdsColors.Answer1Color,
                    voteCount = matchup.answer1Votes
                )
                Spacer(modifier = Modifier.height(12.dp))
                AnswerCard(
                    answer = matchup.answer2,
                    cardColor = FunnyBirdsColors.Answer2Color,
                    voteCount = matchup.answer2Votes
                )

                Spacer(Modifier.weight(1f))
                // This player wrote one of the answers

                Button(
                    enabled = false,
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ToucanWhite, // Toucan orange
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        text = "This is your prompt! Wait for others to vote...",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }

            } else {
                // Show answers to vote on
                Text(
                    text = if (myVote != null) "You voted!" else "Pick your favorite:",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                AnswerCard(
                    answer = matchup.answer1,
                    cardColor = FunnyBirdsColors.Answer1Color,
                    isSelected = myVote == matchup.answer1.playerId,
                    onClick = if (myVote == null) {
                        { onVote(matchup.answer1.playerId) }
                    } else null
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "VS",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                AnswerCard(
                    answer = matchup.answer2,
                    cardColor = FunnyBirdsColors.Answer2Color,
                    isSelected = myVote == matchup.answer2.playerId,
                    onClick = if (myVote == null) {
                        { onVote(matchup.answer2.playerId) }
                    } else null
                )
            }
        } else {
            Text(
                text = "No matchup available",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Host advance button
        if (isHost) {
            Button(
                onClick = onAdvance,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF6D00), // Toucan orange
                    contentColor = Color.White
                )
            ) {
                Text(if (gameState.isLastMatchup) "Show Results" else "Next Matchup")
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewVotingPhaseContent() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.GameBackground) {
            VotingPhaseContent(
                gameState = FunnyBirdsPreviewData.votingState,
                myPlayer = FunnyBirdsPreviewData.samplePlayers[2], // Not an answerer
                secondsRemaining = 20,
                onVote = {},
                isHost = false,
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewVotingPhaseVoted() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.GameBackground) {
            VotingPhaseContent(
                gameState = FunnyBirdsPreviewData.votingState,
                myPlayer = FunnyBirdsPreviewData.samplePlayers[1], // Has already voted
                secondsRemaining = 15,
                onVote = {},
                isHost = true,
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewVotingPhaseIsAnswerer() {
    MaterialTheme {
        Surface(color = FunnyBirdsColors.GameBackground) {
            VotingPhaseContent(
                gameState = FunnyBirdsPreviewData.votingState,
                myPlayer = FunnyBirdsPreviewData.samplePlayers[0], // Is an answerer
                secondsRemaining = 25,
                onVote = {},
                isHost = false,
                onAdvance = {}
            )
        }
    }
}
