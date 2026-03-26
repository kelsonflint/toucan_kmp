package com.kelson.toucan.ui.screens.multiplayer.funnybirds.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.FunnyBirdsPlayer
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.preview.FunnyBirdsPreviewData

/**
 * Card showing a player's rank and score.
 */
@Composable
fun PlayerScoreCard(
    player: FunnyBirdsPlayer,
    rank: Int,
    modifier: Modifier = Modifier,
    showTrophy: Boolean = true
) {
    val trophyColor = when (rank) {
        1 -> FunnyBirdsColors.ScoreGold
        2 -> FunnyBirdsColors.ScoreSilver
        3 -> FunnyBirdsColors.ScoreBronze
        else -> null
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = if (rank == 1) BorderStroke(3.dp, FunnyBirdsColors.ScoreGold) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank number or trophy
            Box(
                modifier = Modifier.width(48.dp),
                contentAlignment = Alignment.Center
            ) {
                if (showTrophy && trophyColor != null) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Rank $rank",
                        tint = trophyColor,
                        modifier = Modifier.size(32.dp)
                    )
                } else {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF666666)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Player name
            Text(
                text = player.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (rank == 1) FontWeight.Bold else FontWeight.Medium,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.weight(1f)
            )

            // Score
            Text(
                text = "${player.score}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = trophyColor ?: Color(0xFFFF6D00), // Use Toucan orange as primary
                fontSize = if (rank == 1) 24.sp else 20.sp
            )

            Text(
                text = " pts",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF666666)
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewPlayerScoreCard1st() {
    MaterialTheme {
        PlayerScoreCard(
            player = FunnyBirdsPreviewData.samplePlayers[0].copy(score = 1500),
            rank = 1
        )
    }
}

@Preview
@Composable
private fun PreviewPlayerScoreCard2nd() {
    MaterialTheme {
        PlayerScoreCard(
            player = FunnyBirdsPreviewData.samplePlayers[1].copy(score = 1200),
            rank = 2
        )
    }
}

@Preview
@Composable
private fun PreviewPlayerScoreCard4th() {
    MaterialTheme {
        PlayerScoreCard(
            player = FunnyBirdsPreviewData.samplePlayers[2].copy(score = 800),
            rank = 4
        )
    }
}
