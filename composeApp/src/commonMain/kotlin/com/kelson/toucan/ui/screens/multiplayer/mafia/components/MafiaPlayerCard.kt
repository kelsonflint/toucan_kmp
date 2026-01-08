package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
 */
@Composable
fun MafiaPlayerCard(
    player: MafiaPlayer,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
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
                    fontWeight = FontWeight.Bold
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
            if (!player.isAlive) {
                Spacer(modifier = Modifier.weight(1f))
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
