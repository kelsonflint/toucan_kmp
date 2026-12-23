package com.kelson.toucan.ui.screens.multiplayer

import com.kelson.toucan.ui.utils.ScreenInsets
import com.kelson.toucan.ui.utils.KeepScreenOn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.FunnyBirdsPhase
import com.kelson.toucan.domain.multiplayer.EmoteEvent
import com.kelson.toucan.domain.multiplayer.GameState
import com.kelson.toucan.domain.multiplayer.handlers.FunnyBirdsActions
import com.kelson.toucan.domain.multiplayer.handlers.FunnyBirdsModeHandler
import com.kelson.toucan.network.ConnectionState
import com.kelson.toucan.ui.components.ActiveEmote
import com.kelson.toucan.ui.components.ConnectionStatusOverlay
import com.kelson.toucan.ui.components.EmoteButton
import com.kelson.toucan.ui.components.EmoteOverlay
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.getPhaseBackground
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.phases.*
import com.kelson.toucan.util.currentTimeMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

/**
 * Main game screen for Funny Birds multiplayer mode.
 *
 * Displays different content based on game phase:
 * - Writing: Players write answers to prompts
 * - Voting: Players vote on pairs of answers
 * - Round Results: Show rankings after a round
 * - Game Over: Final results
 */
@Composable
fun FunnyBirdsGameScreen(
    gameState: GameState?,
    myPlayerId: String,
    isHost: Boolean,
    onAction: (action: String, data: String?) -> Unit,
    onExit: () -> Unit,
    onPlayAgain: () -> Unit = {},
    emoteFlow: SharedFlow<EmoteEvent>? = null,
    onSendEmote: ((String) -> Unit)? = null,
    connectionState: ConnectionState = ConnectionState.CONNECTED,
    onConnectionCancel: () -> Unit = onExit
) {
    KeepScreenOn()

    val funnyBirdsState = gameState?.let { FunnyBirdsModeHandler.parseState(it) }
    val myPlayer = funnyBirdsState?.getPlayerById(myPlayerId)

    // Timer state
    var secondsRemaining by remember { mutableStateOf(0) }
    val phaseEndTime = funnyBirdsState?.phaseEndTime

    // Emote state
    var activeEmotes by remember { mutableStateOf(listOf<ActiveEmote>()) }
    var emoteIdCounter by remember { mutableStateOf(0L) }

    // Listen for incoming emotes
    LaunchedEffect(emoteFlow) {
        emoteFlow?.collect { event ->
            val newEmote = ActiveEmote(
                id = emoteIdCounter++,
                playerName = event.playerName,
                emoji = event.emoji,
                timestamp = currentTimeMillis()
            )
            activeEmotes = activeEmotes + newEmote

            // Remove emote after 2 seconds
            delay(2000)
            activeEmotes = activeEmotes.filter { it.id != newEmote.id }
        }
    }

    // Update timer every second
    LaunchedEffect(phaseEndTime) {
        if (phaseEndTime != null) {
            while (true) {
                val remaining = ((phaseEndTime - currentTimeMillis()) / 1000).toInt()
                secondsRemaining = remaining.coerceAtLeast(0)

                // Auto-advance when timer reaches 0 (host only)
                if (remaining <= 0 && isHost && funnyBirdsState?.settings?.autoAdvance == true) {
                    when (funnyBirdsState.phase) {
                        FunnyBirdsPhase.GET_READY,
                        FunnyBirdsPhase.WRITING,
                        FunnyBirdsPhase.VOTING,
                        FunnyBirdsPhase.MATCHUP_RESULTS -> {
                            onAction(FunnyBirdsActions.ADVANCE_PHASE, null)
                        }
                        FunnyBirdsPhase.ROUND_RESULTS -> {
                            if (funnyBirdsState.isLastRound) {
                                onAction(FunnyBirdsActions.ADVANCE_PHASE, null)
                            } else {
                                onAction(FunnyBirdsActions.START_NEW_ROUND, null)
                            }
                        }
                        else -> {}
                    }
                    break
                }

                delay(1000)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(getPhaseBackground(funnyBirdsState?.phase))
            .padding(ScreenInsets.asPaddingValues())
    ) {
        when {
            funnyBirdsState == null -> LoadingContent()
            else -> {
                FunnyBirdsPhaseContent(
                    funnyBirdsState = funnyBirdsState,
                    myPlayer = myPlayer,
                    myPlayerId = myPlayerId,
                    secondsRemaining = secondsRemaining,
                    isHost = isHost,
                    onAction = onAction,
                    onExit = onExit,
                    onPlayAgain = onPlayAgain,
                    onSendEmote = onSendEmote
                )
            }
        }

        // Emote overlay on top of everything
        EmoteOverlay(
            activeEmotes = activeEmotes,
            modifier = Modifier.fillMaxSize()
        )

        // Connection status overlay (shown when disconnected/reconnecting)
        if (!isHost) {
            ConnectionStatusOverlay(
                connectionState = connectionState,
                onCancel = onConnectionCancel
            )
        }
    }
}

@Composable
private fun FunnyBirdsPhaseContent(
    funnyBirdsState: com.kelson.toucan.domain.models.FunnyBirdsGameState,
    myPlayer: com.kelson.toucan.domain.models.FunnyBirdsPlayer?,
    myPlayerId: String,
    secondsRemaining: Int,
    isHost: Boolean,
    onAction: (action: String, data: String?) -> Unit,
    onExit: () -> Unit,
    onPlayAgain: () -> Unit = {},
    onSendEmote: ((String) -> Unit)? = null
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (funnyBirdsState.phase) {
            FunnyBirdsPhase.WAITING_TO_START -> {
                // This shouldn't happen in normal flow
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Waiting for game to start...")
                }
            }

            FunnyBirdsPhase.GET_READY -> GetReadyContent(
                secondsRemaining = secondsRemaining,
                roundNumber = funnyBirdsState.roundNumber
            )

            FunnyBirdsPhase.WRITING -> WritingPhaseContent(
                gameState = funnyBirdsState,
                myPlayer = myPlayer,
                secondsRemaining = secondsRemaining,
                onSubmitAnswer = { promptId, answer ->
                    onAction(FunnyBirdsActions.SUBMIT_ANSWER, "$promptId:$answer")
                },
                isHost = isHost,
                onAdvance = { onAction(FunnyBirdsActions.ADVANCE_PHASE, null) }
            )

            FunnyBirdsPhase.VOTING -> VotingPhaseContent(
                gameState = funnyBirdsState,
                myPlayer = myPlayer,
                secondsRemaining = secondsRemaining,
                onVote = { answerPlayerId ->
                    onAction(FunnyBirdsActions.VOTE, answerPlayerId)
                },
                isHost = isHost,
                onAdvance = { onAction(FunnyBirdsActions.ADVANCE_PHASE, null) }
            )

            FunnyBirdsPhase.MATCHUP_RESULTS -> MatchupResultsContent(
                gameState = funnyBirdsState,
                secondsRemaining = secondsRemaining,
                isHost = isHost,
                onAdvance = { onAction(FunnyBirdsActions.ADVANCE_PHASE, null) }
            )

            FunnyBirdsPhase.ROUND_RESULTS -> RoundResultsContent(
                gameState = funnyBirdsState,
                secondsRemaining = secondsRemaining,
                isHost = isHost,
                onStartNextRound = { onAction(FunnyBirdsActions.START_NEW_ROUND, null) }
            )

            FunnyBirdsPhase.GAME_OVER -> GameOverContent(
                gameState = funnyBirdsState,
                isHost = isHost,
                onPlayAgain = onPlayAgain,
                onExit = onExit
            )
        }

        // Emote button in bottom-right corner (except on game over)
        if (onSendEmote != null && funnyBirdsState.phase != FunnyBirdsPhase.GAME_OVER) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                EmoteButton(
                    onEmoteSelected = onSendEmote
                )
            }
        }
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
