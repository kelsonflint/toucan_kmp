package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.domain.models.MafiaTeam
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors

/**
 * Content shown during the role assignment phase.
 * Displays the player's character and secret role.
 */
@Composable
fun RoleRevealContent(
    myPlayer: MafiaPlayer?,
    allPlayers: List<MafiaPlayer>,
    isHost: Boolean,
    onReady: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Your Identity",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Character card
        Card(
            modifier = Modifier.size(200.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = myPlayer?.character?.emoji ?: "?",
                    fontSize = 64.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = myPlayer?.character?.displayName ?: "Unknown",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Role card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = when (myPlayer?.role?.team) {
                    MafiaTeam.PREDATOR -> MafiaColors.PredatorColor
                    MafiaTeam.FLOCK -> MafiaColors.FlockColor
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = myPlayer?.role?.displayName ?: "Unknown",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = myPlayer?.role?.description ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Show teammates for predators
        if (myPlayer?.role?.team == MafiaTeam.PREDATOR) {
            Spacer(modifier = Modifier.height(16.dp))
            val teammates = allPlayers.filter {
                it.role?.team == MafiaTeam.PREDATOR && it.id != myPlayer.id
            }
            if (teammates.isNotEmpty()) {
                Text(
                    text = "Your fellow predators:",
                    style = MaterialTheme.typography.bodyMedium
                )
                teammates.forEach { teammate ->
                    Text(
                        text = "${teammate.character.emoji} ${teammate.character.displayName}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (isHost) {
            Button(onClick = onReady) {
                Text("Everyone Ready - Start Night")
            }
        } else {
            Text(
                text = "Waiting for host to start...",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
