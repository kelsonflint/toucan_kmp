package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.domain.models.MafiaTeam
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors

/**
 * A card displaying a Mafia player's character and status.
 * Used in day discussion, voting, and other phases.
 *
 * @param nominationVoteCount Optional count of votes this player has received for nomination
 * @param hasMyVote Whether the current player has voted to nominate this player
 */
@Composable
fun MafiaPlayerCard(
    player: MafiaPlayer,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    nominationVoteCount: Int = 0,
    hasMyVote: Boolean = false
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                hasMyVote -> MaterialTheme.colorScheme.tertiaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = player.character.emoji,
                fontSize = 32.sp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.character.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (player.isRoleRevealed) {
                    Text(
                        text = player.role?.displayName ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (player.role?.team == MafiaTeam.PREDATOR)
                            MafiaColors.PredatorColor else MafiaColors.FlockColor
                    )
                }
            }
            // Show nomination vote count
            if (nominationVoteCount > 0) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.9f),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "👆",
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$nominationVoteCount",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            if (!player.isAlive) {
                Text(
                    text = "\uD83D\uDC80",
                    fontSize = 24.sp
                )
            }
        }
    }
}

/**
 * A card for displaying player in game over with team coloring.
 */
@Composable
fun GameOverPlayerCard(
    player: MafiaPlayer,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = when (player.role?.team) {
                MafiaTeam.PREDATOR -> MafiaColors.PredatorColor.copy(alpha = 0.8f)
                MafiaTeam.FLOCK -> MafiaColors.FlockColor.copy(alpha = 0.8f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = player.character.emoji,
                fontSize = 32.sp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = player.character.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "${player.role?.displayName} (${player.name})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            if (!player.isAlive) {
                Text(
                    text = "\uD83D\uDC80",
                    fontSize = 24.sp
                )
            }
        }
    }
}
