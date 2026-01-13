package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.MafiaGameState
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.domain.models.MafiaRole
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.PlayerSelectionList
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.StatusDialoguePanel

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
    onSheriffInterrogate: (String) -> Unit,
    onLookoutWatch: (String) -> Unit,
    onJesterHaunt: (String) -> Unit,
    onAdvance: () -> Unit
) {
    val alivePlayers = mafiaState.alivePlayers.filter { it.id != myPlayer?.id }
    var selectedTarget by remember { mutableStateOf<String?>(null) }
    var hasActed by remember { mutableStateOf(false) }

    // Check if this player is the dead jester haunting
    val isJesterHaunting = myPlayer?.id == mafiaState.jesterHauntingFrom

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "\uD83C\uDF19 Night ${mafiaState.dayNumber}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                // Dead Jester haunting phase
                isJesterHaunting -> {
                    val validTargets = mafiaState.jesterValidTargets.mapNotNull { id ->
                        mafiaState.getPlayerById(id)
                    }.filter { it.isAlive }

                    JesterHauntAction(
                        validTargets = validTargets,
                        selectedTarget = selectedTarget,
                        hasActed = hasActed,
                        onSelect = { selectedTarget = it },
                        onConfirm = {
                            selectedTarget?.let {
                                onJesterHaunt(it)
                                hasActed = true
                            }
                        }
                    )
                }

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

                myPlayer?.role == MafiaRole.SHERIFF && myPlayer.isAlive -> {
                    SheriffNightAction(
                        alivePlayers = alivePlayers,
                        selectedTarget = selectedTarget,
                        hasActed = hasActed,
                        onSelect = { selectedTarget = it },
                        onConfirm = {
                            selectedTarget?.let {
                                onSheriffInterrogate(it)
                                hasActed = true
                            }
                        }
                    )
                }

                myPlayer?.role == MafiaRole.LOOKOUT && myPlayer.isAlive -> {
                    LookoutNightAction(
                        alivePlayers = alivePlayers,
                        selectedTarget = selectedTarget,
                        hasActed = hasActed,
                        onSelect = { selectedTarget = it },
                        onConfirm = {
                            selectedTarget?.let {
                                onLookoutWatch(it)
                                hasActed = true
                            }
                        }
                    )
                }

                else -> {
                    // Villager, Jester (alive), or dead player - show nothing in main area
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (isHost) {
                Button(onClick = onAdvance) {
                    Text("End Night")
                }
            }
        }

        // Status dialogue for players without active night actions
        val showPassiveMessage = myPlayer?.isAlive == true && (
            myPlayer.role == MafiaRole.VILLAGER ||
            myPlayer.role == MafiaRole.JESTER
        )
        val showDeadMessage = myPlayer?.isAlive == false && !isJesterHaunting

        if (showPassiveMessage || showDeadMessage) {
            val statusText = when {
                showDeadMessage -> "You watch from beyond the veil... waiting for dawn."
                myPlayer?.role == MafiaRole.JESTER -> "You scheme in the shadows... plotting your suspicious behavior."
                else -> "Close your eyes... the night is dark and full of terrors."
            }

            StatusDialoguePanel(
                text = statusText,
                typingSpeed = 45L,
                textColor = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isHost) 80.dp else 16.dp)
            )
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

@Composable
private fun SheriffNightAction(
    alivePlayers: List<MafiaPlayer>,
    selectedTarget: String?,
    hasActed: Boolean,
    onSelect: (String) -> Unit,
    onConfirm: () -> Unit
) {
    Text(
        text = "Interrogate a player...",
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
        Text(if (hasActed) "Interrogation Complete" else "Interrogate")
    }
}

@Composable
private fun LookoutNightAction(
    alivePlayers: List<MafiaPlayer>,
    selectedTarget: String?,
    hasActed: Boolean,
    onSelect: (String) -> Unit,
    onConfirm: () -> Unit
) {
    Text(
        text = "Watch a player tonight...",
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
        Text(if (hasActed) "Watching..." else "Watch")
    }
}

@Composable
private fun JesterHauntAction(
    validTargets: List<MafiaPlayer>,
    selectedTarget: String?,
    hasActed: Boolean,
    onSelect: (String) -> Unit,
    onConfirm: () -> Unit
) {
    Text(
        text = "\uD83D\uDC7B From Beyond the Grave...",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "Choose a guilty voter to haunt!",
        style = MaterialTheme.typography.titleMedium,
        color = Color.White
    )

    Spacer(modifier = Modifier.height(16.dp))

    if (validTargets.isEmpty()) {
        Text(
            text = "No valid targets remain...",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.7f)
        )
    } else {
        PlayerSelectionList(
            players = validTargets,
            selectedId = selectedTarget,
            onSelect = onSelect,
            textColor = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onConfirm,
            enabled = selectedTarget != null && !hasActed
        ) {
            Text(if (hasActed) "Curse Cast!" else "Haunt Them!")
        }
    }
}
