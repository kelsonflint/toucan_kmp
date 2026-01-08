package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.MafiaGameState
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.domain.models.MafiaRole
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.PlayerSelectionList

/**
 * Content shown during the night phase.
 * Different players see different interfaces based on their role.
 */
@Composable
fun NightPhaseContent(
    mafiaState: MafiaGameState,
    myPlayer: MafiaPlayer?,
    isHost: Boolean,
    onPredatorVote: (String) -> Unit,
    onSeerInvestigate: (String) -> Unit,
    onMedicProtect: (String) -> Unit,
    onAdvance: () -> Unit
) {
    val alivePlayers = mafiaState.alivePlayers.filter { it.id != myPlayer?.id }
    var selectedTarget by remember { mutableStateOf<String?>(null) }
    var hasActed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "\uD83C\uDF19 Night ${mafiaState.dayNumber}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            myPlayer?.role == MafiaRole.PREDATOR && myPlayer.isAlive -> {
                PredatorNightAction(
                    alivePlayers = alivePlayers,
                    selectedTarget = selectedTarget,
                    hasActed = hasActed,
                    onSelect = { selectedTarget = it },
                    onConfirm = {
                        selectedTarget?.let {
                            onPredatorVote(it)
                            hasActed = true
                        }
                    }
                )
            }

            myPlayer?.role == MafiaRole.SEER && myPlayer.isAlive -> {
                SeerNightAction(
                    alivePlayers = alivePlayers,
                    selectedTarget = selectedTarget,
                    hasActed = hasActed,
                    onSelect = { selectedTarget = it },
                    onConfirm = {
                        selectedTarget?.let {
                            onSeerInvestigate(it)
                            hasActed = true
                        }
                    }
                )
            }

            myPlayer?.role == MafiaRole.MEDIC && myPlayer.isAlive -> {
                MedicNightAction(
                    alivePlayers = mafiaState.alivePlayers,
                    selectedTarget = selectedTarget,
                    hasActed = hasActed,
                    onSelect = { selectedTarget = it },
                    onConfirm = {
                        selectedTarget?.let {
                            onMedicProtect(it)
                            hasActed = true
                        }
                    }
                )
            }

            else -> {
                // Villager or dead player
                Text(
                    text = if (myPlayer?.isAlive == true)
                        "Close your eyes... the night is dark."
                    else
                        "You watch from beyond... waiting.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (isHost) {
            Button(onClick = onAdvance) {
                Text("End Night")
            }
        }
    }
}

@Composable
private fun PredatorNightAction(
    alivePlayers: List<MafiaPlayer>,
    selectedTarget: String?,
    hasActed: Boolean,
    onSelect: (String) -> Unit,
    onConfirm: () -> Unit
) {
    Text(
        text = "Choose your victim...",
        style = MaterialTheme.typography.titleMedium,
        color = Color.White
    )

    Spacer(modifier = Modifier.height(16.dp))

    PlayerSelectionList(
        players = alivePlayers,
        selectedId = selectedTarget,
        onSelect = onSelect,
        textColor = Color.White
    )

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = onConfirm,
        enabled = selectedTarget != null && !hasActed
    ) {
        Text(if (hasActed) "Vote Submitted" else "Confirm Kill")
    }
}

@Composable
private fun SeerNightAction(
    alivePlayers: List<MafiaPlayer>,
    selectedTarget: String?,
    hasActed: Boolean,
    onSelect: (String) -> Unit,
    onConfirm: () -> Unit
) {
    Text(
        text = "Investigate a player...",
        style = MaterialTheme.typography.titleMedium,
        color = Color.White
    )

    Spacer(modifier = Modifier.height(16.dp))

    PlayerSelectionList(
        players = alivePlayers,
        selectedId = selectedTarget,
        onSelect = onSelect,
        textColor = Color.White
    )

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = onConfirm,
        enabled = selectedTarget != null && !hasActed
    ) {
        Text(if (hasActed) "Investigation Submitted" else "Investigate")
    }
}

@Composable
private fun MedicNightAction(
    alivePlayers: List<MafiaPlayer>,
    selectedTarget: String?,
    hasActed: Boolean,
    onSelect: (String) -> Unit,
    onConfirm: () -> Unit
) {
    Text(
        text = "Protect a player tonight...",
        style = MaterialTheme.typography.titleMedium,
        color = Color.White
    )

    Spacer(modifier = Modifier.height(16.dp))

    PlayerSelectionList(
        players = alivePlayers,
        selectedId = selectedTarget,
        onSelect = onSelect,
        textColor = Color.White
    )

    Spacer(modifier = Modifier.height(16.dp))

    Button(
        onClick = onConfirm,
        enabled = selectedTarget != null && !hasActed
    ) {
        Text(if (hasActed) "Protection Set" else "Protect")
    }
}
