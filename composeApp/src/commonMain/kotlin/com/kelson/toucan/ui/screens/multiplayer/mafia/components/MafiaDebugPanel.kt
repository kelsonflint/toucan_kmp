package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.MafiaGameState
import com.kelson.toucan.domain.models.MafiaTeam
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors

/**
 * Debug panel for testing the Mafia game.
 * Shows all player roles and allows simulating actions as any player.
 */
@Composable
fun MafiaDebugPanel(
    mafiaState: MafiaGameState,
    currentSimulatedPlayer: String?,
    onSimulateAs: (String) -> Unit,
    onClearSimulation: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 64.dp),
        colors = CardDefaults.cardColors(
            containerColor = MafiaColors.NightBackground.copy(alpha = 0.95f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DEBUG PANEL",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MafiaColors.DebugPurple
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(8.dp))

            // Current phase info
            Text(
                text = "Phase: ${mafiaState.phase.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Text(
                text = "Day: ${mafiaState.dayNumber}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Simulate as player section
            Text(
                text = "Simulate as player:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Player selection row (horizontally scrollable)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Clear button
                FilterChip(
                    onClick = onClearSimulation,
                    label = { Text("None", fontSize = 12.sp) },
                    selected = currentSimulatedPlayer == null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MafiaColors.DebugPurple,
                        selectedLabelColor = Color.White
                    )
                )

                // Player chips
                mafiaState.players.forEach { player ->
                    FilterChip(
                        onClick = { onSimulateAs(player.id) },
                        label = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(player.character.emoji, fontSize = 16.sp)
                                Text(
                                    player.role?.displayName?.take(4) ?: "?",
                                    fontSize = 10.sp
                                )
                            }
                        },
                        selected = currentSimulatedPlayer == player.id,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = when (player.role?.team) {
                                MafiaTeam.PREDATOR -> MafiaColors.PredatorColor.copy(alpha = 0.5f)
                                MafiaTeam.FLOCK -> MafiaColors.FlockColor.copy(alpha = 0.5f)
                                else -> Color.Gray.copy(alpha = 0.5f)
                            },
                            selectedContainerColor = when (player.role?.team) {
                                MafiaTeam.PREDATOR -> MafiaColors.PredatorColor
                                MafiaTeam.FLOCK -> MafiaColors.FlockColor
                                else -> Color.Gray
                            },
                            labelColor = Color.White,
                            selectedLabelColor = Color.White
                        ),
                        enabled = player.isAlive
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // All players with roles revealed
            Text(
                text = "All Roles (DEBUG):",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            mafiaState.players.forEach { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = player.character.emoji,
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = player.character.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = if (currentSimulatedPlayer == player.id) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = player.role?.displayName ?: "?",
                            style = MaterialTheme.typography.bodySmall,
                            color = when (player.role?.team) {
                                MafiaTeam.PREDATOR -> MafiaColors.PredatorLight
                                MafiaTeam.FLOCK -> MafiaColors.FlockLight
                                else -> Color.Gray
                            },
                            fontWeight = FontWeight.Bold
                        )
                        if (!player.isAlive) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("\uD83D\uDC80", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
