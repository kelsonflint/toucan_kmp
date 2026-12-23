package com.kelson.toucan.ui.screens.multiplayer

import com.kelson.toucan.ui.utils.ScreenInsets
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.domain.models.*
import com.kelson.toucan.util.currentTimeMillis
import com.kelson.toucan.domain.multiplayer.GameState
import com.kelson.toucan.domain.multiplayer.handlers.MafiaActions
import com.kelson.toucan.domain.multiplayer.handlers.MafiaModeHandler
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.MafiaDebugPanel
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.NotesDialog
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.PhaseTimerBar
import com.kelson.toucan.ui.screens.multiplayer.mafia.getPhaseBackground
import com.kelson.toucan.ui.screens.multiplayer.mafia.phases.*
import kotlinx.coroutines.delay

/**
 * Main game screen for Toucan Mafia multiplayer mode.
 *
 * Displays different content based on game phase:
 * - Role assignment: Show player's secret role
 * - Night: Predators vote, special roles act
 * - Morning: Talking Toucan narrates events
 * - Day: Discussion and voting
 * - Game Over: Show winner and all roles
 */
@Composable
fun MafiaGameScreen(
    gameState: GameState?,
    myPlayerId: String,
    isHost: Boolean,
    onAction: (action: String, data: String?) -> Unit,
    onExit: () -> Unit,
    onPlayAgain: () -> Unit = {}
) {
    val mafiaState = gameState?.let { MafiaModeHandler.parseState(it) }
    val myPlayer = mafiaState?.getPlayerById(myPlayerId)

    // Check if dev mode is enabled
    val settingsRepository = remember { SettingsRepository.getInstance() }
    val devModeEnabled by settingsRepository.devModeEnabled.collectAsState()
    var showDebugPanel by remember { mutableStateOf(false) }
    var simulateAsPlayerId by remember { mutableStateOf<String?>(null) }
    var showNotesDialog by remember { mutableStateOf(false) }

    // Effective player (either real player or simulated)
    val effectivePlayer = if (devModeEnabled && simulateAsPlayerId != null) {
        mafiaState?.getPlayerById(simulateAsPlayerId!!)
    } else {
        myPlayer
    }

    // Timer state
    var secondsRemaining by remember { mutableStateOf(0) }
    val phaseEndTime = mafiaState?.phaseEndTime

    // Update timer every second
    LaunchedEffect(phaseEndTime) {
        if (phaseEndTime != null) {
            while (true) {
                val remaining = ((phaseEndTime - currentTimeMillis()) / 1000).toInt()
                secondsRemaining = remaining.coerceAtLeast(0)

                // Auto-advance when timer reaches 0 (host only)
                if (remaining <= 0 && isHost && mafiaState?.settings?.autoAdvance == true) {
                    if (mafiaState.phase != MafiaPhase.GAME_OVER) {
                        onAction(MafiaActions.ADVANCE_PHASE, null)
                    }
                    break
                }

                delay(1000)
            }
        }
    }

    // Notes dialog
    if (showNotesDialog && effectivePlayer != null) {
        NotesDialog(
            currentNotes = effectivePlayer.notes,
            onNotesChanged = { newNotes ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.UPDATE_NOTES, "$actingPlayerId:$newNotes")
            },
            onDismiss = { showNotesDialog = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(getPhaseBackground(mafiaState?.phase))
            .padding(ScreenInsets.asPaddingValues())
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Timer bar with notes button (hidden during game over and gathering)
            if (mafiaState != null &&
                mafiaState.phase != MafiaPhase.GAME_OVER &&
                mafiaState.phase != MafiaPhase.GATHERING
            ) {
                PhaseTimerBar(
                    secondsRemaining = secondsRemaining,
                    onNotesClick = { showNotesDialog = true },
                    hasNotes = effectivePlayer?.notes?.isNotBlank() == true
                )
            }

            // Main content
            Box(modifier = Modifier.weight(1f)) {
                when {
                    mafiaState == null -> LoadingContent()
                    else -> {
                        MafiaPhaseContent(
                            mafiaState = mafiaState,
                            effectivePlayer = effectivePlayer,
                            myPlayerId = myPlayerId,
                            simulateAsPlayerId = simulateAsPlayerId,
                            isHost = isHost,
                            onAction = onAction,
                            onExit = onExit,
                            onPlayAgain = onPlayAgain
                        )
                    }
                }
            }
        }

        // Debug FAB (only shown when dev mode is enabled and host)
        if (devModeEnabled && isHost && mafiaState != null) {
            FloatingActionButton(
                onClick = { showDebugPanel = !showDebugPanel },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 56.dp, end = 16.dp),
                containerColor = MafiaColors.DebugPurple
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "Debug Panel",
                    tint = Color.White
                )
            }

            // Debug panel
            AnimatedVisibility(
                visible = showDebugPanel,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp),
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                MafiaDebugPanel(
                    mafiaState = mafiaState,
                    currentSimulatedPlayer = simulateAsPlayerId,
                    onSimulateAs = { playerId -> simulateAsPlayerId = playerId },
                    onClearSimulation = { simulateAsPlayerId = null },
                    onClose = { showDebugPanel = false }
                )
            }
        }
    }
}

@Composable
private fun MafiaPhaseContent(
    mafiaState: MafiaGameState,
    effectivePlayer: MafiaPlayer?,
    myPlayerId: String,
    simulateAsPlayerId: String?,
    isHost: Boolean,
    onAction: (action: String, data: String?) -> Unit,
    onExit: () -> Unit,
    onPlayAgain: () -> Unit = {}
) {
    when (mafiaState.phase) {
        MafiaPhase.GATHERING -> {
            val backstory = mafiaState.villageBackstory
            if (backstory != null) {
                GatheringPhaseContent(
                    players = mafiaState.players,
                    backstory = backstory,
                    isHost = isHost,
                    onContinue = { onAction(MafiaActions.ADVANCE_PHASE, null) }
                )
            } else {
                // Fallback if no backstory (shouldn't happen)
                LoadingContent()
            }
        }
        MafiaPhase.ROLE_ASSIGNMENT -> RoleRevealContent(
            myPlayer = effectivePlayer,
            allPlayers = mafiaState.players,
            isHost = isHost,
            onReady = { onAction(MafiaActions.READY, null) }
        )
        MafiaPhase.NIGHT -> NightPhaseContent(
            mafiaState = mafiaState,
            myPlayer = effectivePlayer,
            isHost = isHost,
            onPredatorVote = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.PREDATOR_VOTE, "$actingPlayerId:$targetId")
            },
            onSeerInvestigate = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.SEER_INVESTIGATE, "$actingPlayerId:$targetId")
            },
            onMedicProtect = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.MEDIC_PROTECT, "$actingPlayerId:$targetId")
            },
            onSheriffInterrogate = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.SHERIFF_INTERROGATE, "$actingPlayerId:$targetId")
            },
            onLookoutWatch = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.LOOKOUT_WATCH, "$actingPlayerId:$targetId")
            },
            onJesterHaunt = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.JESTER_HAUNT, "$actingPlayerId:$targetId")
            },
            onAdvance = { onAction(MafiaActions.ADVANCE_PHASE, null) }
        )
        MafiaPhase.MORNING_ANNOUNCEMENT -> MorningAnnouncementContent(
            announcement = mafiaState.announcement ?: "",
            dayNumber = mafiaState.dayNumber,
            players = mafiaState.players,
            victimNotes = mafiaState.lastNightVictimNotes,
            victimName = mafiaState.lastNightVictim,
            nightResult = effectivePlayer?.id?.let { mafiaState.getNightResultForPlayer(it) },
            isHost = isHost,
            onContinue = { onAction(MafiaActions.ADVANCE_PHASE, null) }
        )
        MafiaPhase.DAY_DISCUSSION -> DayDiscussionContent(
            mafiaState = mafiaState,
            myPlayer = effectivePlayer,
            isHost = isHost,
            onNominationVote = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.NOMINATION_VOTE, "$actingPlayerId:$targetId")
            },
            onNominate = { targetId ->
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.NOMINATE, "$actingPlayerId:$targetId")
            },
            onAdvance = { onAction(MafiaActions.ADVANCE_PHASE, null) }
        )
        MafiaPhase.DAY_VOTING -> DayVotingContent(
            mafiaState = mafiaState,
            myPlayer = effectivePlayer,
            isHost = isHost,
            onVoteGuilty = {
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.VOTE_GUILTY, actingPlayerId)
            },
            onVoteInnocent = {
                val actingPlayerId = simulateAsPlayerId ?: myPlayerId
                onAction(MafiaActions.VOTE_INNOCENT, actingPlayerId)
            },
            onAdvance = { onAction(MafiaActions.ADVANCE_PHASE, null) }
        )
        MafiaPhase.TRIAL_RESULT -> TrialResultContent(
            announcement = mafiaState.announcement ?: "",
            victimNotes = mafiaState.lastDayVictimNotes,
            victimName = mafiaState.lastDayVictim,
            isHost = isHost,
            onContinue = { onAction(MafiaActions.ADVANCE_PHASE, null) }
        )
        MafiaPhase.GAME_OVER -> GameOverContent(
            mafiaState = mafiaState,
            isHost = isHost,
            onPlayAgain = onPlayAgain,
            onExit = onExit
        )
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text("Loading game...")
        }
    }
}
