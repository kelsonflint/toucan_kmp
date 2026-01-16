package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.MafiaGameState
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.DialoguePanel
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.MafiaPlayerCard

/**
 * Content shown during the day discussion phase.
 * Players discuss and can vote to nominate someone for trial.
 * Vote counts are shown on each player card.
 * When someone is nominated, a dialogue announcement appears.
 */
@Composable
fun DayDiscussionContent(
    mafiaState: MafiaGameState,
    myPlayer: MafiaPlayer?,
    isHost: Boolean,
    onNominationVote: (String) -> Unit,
    onNominate: (String) -> Unit,
    onAdvance: () -> Unit
) {
    var selectedPlayer by remember { mutableStateOf<String?>(null) }
    val nominationVoteCounts = mafiaState.getNominationVoteCounts()
    val myVotedPlayerId = myPlayer?.id?.let { mafiaState.nominationVotes[it] }

    // Check if someone is already nominated
    val nominatedPlayer = mafiaState.nominatedPlayerId?.let { mafiaState.getPlayerById(it) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "\u2600\uFE0F Day ${mafiaState.dayNumber} - Discussion",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (nominatedPlayer != null)
                    "${nominatedPlayer.character.displayName} (${nominatedPlayer.name}) has been nominated!"
                else
                    "Tap a player to vote for their nomination",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Living Players:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mafiaState.alivePlayers) { player ->
                    val isMe = player.id == myPlayer?.id
                    val isNominated = player.id == nominatedPlayer?.id
                    MafiaPlayerCard(
                        player = player,
                        isSelected = player.id == selectedPlayer || isNominated,
                        onClick = {
                            if (!isMe && myPlayer?.isAlive == true && nominatedPlayer == null) {
                                // Vote for this player's nomination
                                onNominationVote(player.id)
                            }
                            selectedPlayer = player.id
                        },
                        nominationVoteCount = nominationVoteCounts[player.id] ?: 0,
                        hasMyVote = player.id == myVotedPlayerId
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Only show nominate button if no one is nominated yet
            if (myPlayer?.isAlive == true && nominatedPlayer == null) {
                Button(
                    onClick = { selectedPlayer?.let { onNominate(it) } },
                    enabled = selectedPlayer != null && selectedPlayer != myPlayer.id
                ) {
                    Text("Officially Nominate for Trial")
                }
            }

            if (isHost) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onAdvance) {
                    Text(if (nominatedPlayer != null) "Proceed to Voting" else "Skip to Voting")
                }
            }
        }

        // Show dialogue announcement when someone is nominated
        if (nominatedPlayer != null) {
            DialoguePanel(
                text = "${nominatedPlayer.name}, known as the ${nominatedPlayer.character.displayName}, has been officially nominated for trial! The flock must now decide their fate...",
                speakerName = "Talking Toucan",
                typingSpeed = 35L,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isHost) 120.dp else 16.dp)
            )
        }
    }
}
