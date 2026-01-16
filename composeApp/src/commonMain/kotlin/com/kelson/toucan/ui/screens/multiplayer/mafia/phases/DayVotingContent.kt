package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.MafiaGameState
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors

/**
 * Content shown during the day voting phase.
 * Players vote guilty or innocent for the nominated player.
 * All votes are shown publicly.
 */
@Composable
fun DayVotingContent(
    mafiaState: MafiaGameState,
    myPlayer: MafiaPlayer?,
    isHost: Boolean,
    onVoteGuilty: () -> Unit,
    onVoteInnocent: () -> Unit,
    onAdvance: () -> Unit
) {
    val nominatedPlayer = mafiaState.nominatedPlayerId?.let { mafiaState.getPlayerById(it) }
    val myVote = myPlayer?.id?.let { mafiaState.votes[it] }
    val guiltyCount = mafiaState.votes.count { it.value }
    val innocentCount = mafiaState.votes.count { !it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "\u2696\uFE0F The Trial",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (nominatedPlayer != null) {
            AccusedPlayerCard(nominatedPlayer)

            Spacer(modifier = Modifier.height(16.dp))

            VoteCounts(guiltyCount, innocentCount)

            Spacer(modifier = Modifier.height(16.dp))

            VotingButtons(
                myPlayer = myPlayer,
                nominatedPlayer = nominatedPlayer,
                myVote = myVote,
                onVoteGuilty = onVoteGuilty,
                onVoteInnocent = onVoteInnocent
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Show public votes
            if (mafiaState.votes.isNotEmpty()) {
                PublicVotesList(mafiaState)
            }
        } else {
            Text(
                text = "No one is on trial",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (isHost) {
            Button(onClick = onAdvance) {
                Text("End Voting")
            }
        }
    }
}

/**
 * Shows who voted what - votes are public
 */
@Composable
private fun PublicVotesList(mafiaState: MafiaGameState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.HowToVote,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Public Votes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Group votes by guilty/innocent
            val guiltyVoters = mafiaState.votes.filter { it.value }
                .mapNotNull { (voterId, _) -> mafiaState.getPlayerById(voterId) }
            val innocentVoters = mafiaState.votes.filter { !it.value }
                .mapNotNull { (voterId, _) -> mafiaState.getPlayerById(voterId) }

            if (guiltyVoters.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = MafiaColors.PredatorColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Guilty: ${guiltyVoters.joinToString(", ") { "${it.character.emoji} ${it.name}" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MafiaColors.PredatorColor
                    )
                }
            }

            if (innocentVoters.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MafiaColors.FlockColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Innocent: ${innocentVoters.joinToString(", ") { "${it.character.emoji} ${it.name}" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MafiaColors.FlockColor
                    )
                }
            }
        }
    }
}

@Composable
private fun AccusedPlayerCard(player: MafiaPlayer) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MafiaColors.AccusedBackground.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = player.character.emoji,
                fontSize = 64.sp
            )
            Text(
                text = player.character.displayName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "(${player.name})",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic
            )
            Text(
                text = "stands accused!",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun VoteCounts(guiltyCount: Int, innocentCount: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Guilty",
                style = MaterialTheme.typography.titleMedium,
                color = MafiaColors.PredatorColor
            )
            Text(
                text = guiltyCount.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Innocent",
                style = MaterialTheme.typography.titleMedium,
                color = MafiaColors.FlockColor
            )
            Text(
                text = innocentCount.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun VotingButtons(
    myPlayer: MafiaPlayer?,
    nominatedPlayer: MafiaPlayer,
    myVote: Boolean?,
    onVoteGuilty: () -> Unit,
    onVoteInnocent: () -> Unit
) {
    if (myPlayer?.isAlive == true && myPlayer.id != nominatedPlayer.id && myVote == null) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onVoteGuilty,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MafiaColors.PredatorColor
                )
            ) {
                Icon(Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guilty")
            }
            Button(
                onClick = onVoteInnocent,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MafiaColors.FlockColor
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Innocent")
            }
        }
    } else if (myVote != null) {
        Text(
            text = "You voted: ${if (myVote) "Guilty" else "Innocent"}",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
