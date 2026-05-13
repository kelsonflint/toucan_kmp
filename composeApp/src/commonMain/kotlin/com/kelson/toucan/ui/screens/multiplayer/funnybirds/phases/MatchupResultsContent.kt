package com.kelson.toucan.ui.screens.multiplayer.funnybirds.phases

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.FunnyBirdsGameState
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.components.PromptCard
import kotlinx.coroutines.delay

/**
 * Content shown after voting on a matchup is complete.
 * Shows both answers, the vote counts with animation, and highlights the winner.
 */
@Composable
fun MatchupResultsContent(
    gameState: FunnyBirdsGameState,
    secondsRemaining: Int,
    isHost: Boolean,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val matchup = gameState.currentMatchup
    val prompt = matchup?.let { gameState.getPromptById(it.promptId) }

    // Animation state for revealing votes
    var showVotes by remember { mutableStateOf(false) }
    var showWinner by remember { mutableStateOf(false) }

    // Winner animation pulse
    val infiniteTransition = rememberInfiniteTransition(label = "winner_pulse")
    val winnerScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winner_scale"
    )

    // Staged reveal animation
    LaunchedEffect(Unit) {
        delay(300)  // Small delay before showing votes
        showVotes = true
        delay(800)  // Show winner after votes are visible
        showWinner = true
    }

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
            Column {
                Text(
                    text = "Round ${gameState.roundNumber}/${gameState.totalRounds}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = if (showWinner) "Winner!" else "Results",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (matchup != null && prompt != null) {
            // Prompt card
            PromptCard(prompt = prompt)

            Spacer(modifier = Modifier.height(24.dp))

            // Determine winner
            val isAnswer1Winner = matchup.answer1Votes > matchup.answer2Votes
            val isAnswer2Winner = matchup.answer2Votes > matchup.answer1Votes
            val isTie = matchup.answer1Votes == matchup.answer2Votes

            // Answer 1 with vote reveal
            AnswerResultCard(
                answerText = matchup.answer1.answerText,
                playerName = gameState.getPlayerById(matchup.answer1.playerId)?.name ?: "Unknown",
                voteCount = matchup.answer1Votes,
                cardColor = FunnyBirdsColors.Answer1Color,
                showVotes = showVotes,
                isWinner = isAnswer1Winner && showWinner,
                isTie = isTie && showWinner,
                winnerScale = if (isAnswer1Winner && showWinner) winnerScale else 1f
            )

            Spacer(modifier = Modifier.height(16.dp))

            // VS or Winner announcement
            if (showWinner && !isTie) {
                Text(
                    text = "🎉",
                    fontSize = 32.sp
                )
            } else {
                Text(
                    text = "VS",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Answer 2 with vote reveal
            AnswerResultCard(
                answerText = matchup.answer2.answerText,
                playerName = gameState.getPlayerById(matchup.answer2.playerId)?.name ?: "Unknown",
                voteCount = matchup.answer2Votes,
                cardColor = FunnyBirdsColors.Answer2Color,
                showVotes = showVotes,
                isWinner = isAnswer2Winner && showWinner,
                isTie = isTie && showWinner,
                winnerScale = if (isAnswer2Winner && showWinner) winnerScale else 1f
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Points awarded message
            if (showWinner) {
                val pointsAwarded = if (isTie) {
                    0
                } else {
                    val winnerVotes = maxOf(matchup.answer1Votes, matchup.answer2Votes)
                    winnerVotes * 100
                }

                if (pointsAwarded > 0) {
                    Text(
                        text = "+$pointsAwarded points!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD700) // Gold color
                    )
                } else {
                    Text(
                        text = "It's a tie!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Progress info
        Text(
            text = if (gameState.isLastMatchup) {
                "Get ready for round results!"
            } else {
                "Next matchup in ${secondsRemaining}s..."
            },
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Host advance button
        if (isHost) {
            Button(
                onClick = onAdvance,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF6D00),
                    contentColor = Color.White
                )
            ) {
                Text(if (gameState.isLastMatchup) "Show Round Results" else "Next Matchup")
            }
        }
    }
}

/**
 * Card showing an answer with animated vote count reveal and winner highlight.
 */
@Composable
private fun AnswerResultCard(
    answerText: String,
    playerName: String,
    voteCount: Int,
    cardColor: Color,
    showVotes: Boolean,
    isWinner: Boolean,
    isTie: Boolean,
    winnerScale: Float
) {
    val targetCardColor = when {
        isWinner -> Color(0xFFFFD700) // Gold for winner
        isTie -> Color(0xFFFFA500) // Orange for tie
        else -> cardColor
    }

    val animatedColor by animateColorAsState(
        targetValue = targetCardColor,
        animationSpec = tween(durationMillis = 500),
        label = "card_color"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(winnerScale),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = animatedColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isWinner) 12.dp else 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Player name
            Text(
                text = playerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Answer text
            Text(
                text = answerText,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            // Vote count with animation
            if (showVotes) {
                Spacer(modifier = Modifier.height(12.dp))

                // Animated vote count
                val animatedVoteCount by animateIntAsState(
                    targetValue = voteCount,
                    animationSpec = tween(durationMillis = 600),
                    label = "vote_count"
                )

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$animatedVoteCount",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (voteCount == 1) "vote" else "votes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black.copy(alpha = 0.7f)
                    )
                }
            }

            // Winner badge
            if (isWinner) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFF4CAF50),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "👑 WINNER",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
