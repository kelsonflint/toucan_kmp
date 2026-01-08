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
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.MafiaPlayerCard

/**
 * Content shown during the day discussion phase.
 * Players discuss and can nominate someone for trial.
 */
@Composable
fun DayDiscussionContent(
    mafiaState: MafiaGameState,
    myPlayer: MafiaPlayer?,
    isHost: Boolean,
    onNominate: (String) -> Unit,
    onAdvance: () -> Unit
) {
    var selectedPlayer by remember { mutableStateOf<String?>(null) }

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
            text = "Discuss! Who is the predator?",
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
                MafiaPlayerCard(
                    player = player,
                    isSelected = player.id == selectedPlayer,
                    onClick = { selectedPlayer = player.id }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (myPlayer?.isAlive == true) {
            Button(
                onClick = { selectedPlayer?.let { onNominate(it) } },
                enabled = selectedPlayer != null && selectedPlayer != myPlayer.id
            ) {
                Text("Nominate for Trial")
            }
        }

        if (isHost) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onAdvance) {
                Text("Skip to Voting")
            }
        }
    }
}
