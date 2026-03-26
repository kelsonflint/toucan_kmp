package com.kelson.toucan.ui.screens.multiplayer.mafia.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.*
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.GatheringCircle
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.MafiaDebugPanel
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.MafiaPlayerCard
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.PlayerGatheringRow
import com.kelson.toucan.ui.screens.multiplayer.mafia.phases.*
import org.jetbrains.compose.ui.tooling.preview.Preview

// NightAction and NightActionResult are already in domain.models via the wildcard import

/**
 * Sample data for Mafia game previews.
 */
object MafiaPreviewData {
    val samplePlayers = listOf(
        MafiaPlayer("p0", "Alice", JungleCharacter.JAGUAR, MafiaRole.PREDATOR, true),
        MafiaPlayer("p1", "Bob", JungleCharacter.PARROT, MafiaRole.PREDATOR, true),
        MafiaPlayer("p2", "Charlie", JungleCharacter.SLOTH, MafiaRole.SEER, true),
        MafiaPlayer("p3", "Diana", JungleCharacter.MONKEY, MafiaRole.MEDIC, true),
        MafiaPlayer("p4", "Eve", JungleCharacter.ANACONDA, MafiaRole.VILLAGER, true),
        MafiaPlayer("p5", "Frank", JungleCharacter.CAPYBARA, MafiaRole.VILLAGER, false, true),
        MafiaPlayer("p6", "Grace", JungleCharacter.TOUCAN, MafiaRole.VILLAGER, true)
    )

    val roleAssignmentState = MafiaGameState(
        phase = MafiaPhase.ROLE_ASSIGNMENT,
        dayNumber = 0,
        players = samplePlayers
    )

    val nightState = MafiaGameState(
        phase = MafiaPhase.NIGHT,
        dayNumber = 1,
        players = samplePlayers
    )

    val morningState = MafiaGameState(
        phase = MafiaPhase.MORNING_ANNOUNCEMENT,
        dayNumber = 1,
        players = samplePlayers,
        announcement = "The jungle awakens to terrible news... The Capybara was found lifeless by the river!"
    )

    val discussionState = MafiaGameState(
        phase = MafiaPhase.DAY_DISCUSSION,
        dayNumber = 1,
        players = samplePlayers
    )

    val votingState = MafiaGameState(
        phase = MafiaPhase.DAY_VOTING,
        dayNumber = 1,
        players = samplePlayers,
        nominatedPlayerId = "p0",
        votes = mapOf("p2" to true, "p3" to true, "p4" to false)
    )

    val gameOverFlockWins = MafiaGameState(
        phase = MafiaPhase.GAME_OVER,
        dayNumber = 3,
        players = samplePlayers.map {
            if (it.role?.team == MafiaTeam.PREDATOR) it.copy(isAlive = false, isRoleRevealed = true)
            else it.copy(isRoleRevealed = true)
        },
        winningTeam = MafiaTeam.FLOCK,
        announcement = "The flock has triumphed! All predators have been eliminated. Peace returns to the jungle!"
    )

    val gameOverPredatorsWin = MafiaGameState(
        phase = MafiaPhase.GAME_OVER,
        dayNumber = 4,
        players = samplePlayers.mapIndexed { i, p ->
            if (i > 3) p.copy(isAlive = false, isRoleRevealed = true)
            else p.copy(isRoleRevealed = true)
        },
        winningTeam = MafiaTeam.PREDATOR,
        announcement = "The predators have won! The flock has fallen. The jungle belongs to them now..."
    )

    val sampleBackstory = VillageBackstory(
        villageName = "Canopy Haven",
        introduction = "Deep in the emerald heart of the Amazon, where ancient trees touch the clouds, lies Canopy Haven — a sanctuary where the creatures of the jungle have lived in harmony for generations.",
        history = "For a hundred seasons, the flock has gathered here by the sacred campfire, sharing stories and watching the stars dance through the leaves above. But lately, strange shadows have been seen moving through the night...",
        threat = "Whispers spread of predators who walk among you, wearing the faces of friends. They have infiltrated your peaceful home, and each night, another voice falls silent forever.",
        callToAction = "Tonight, the flock gathers once more. Trust no one completely. Watch carefully. For among your friends... lurk those who would devour you all."
    )

    val gatheringState = MafiaGameState(
        phase = MafiaPhase.GATHERING,
        dayNumber = 0,
        players = samplePlayers,
        villageBackstory = sampleBackstory
    )
}

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewRoleRevealVillager() {
    MaterialTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            RoleRevealContent(
                myPlayer = MafiaPreviewData.samplePlayers[4], // Villager
                allPlayers = MafiaPreviewData.samplePlayers,
                isHost = true,
                onReady = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRoleRevealPredator() {
    MaterialTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            RoleRevealContent(
                myPlayer = MafiaPreviewData.samplePlayers[0], // Predator
                allPlayers = MafiaPreviewData.samplePlayers,
                isHost = false,
                onReady = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewRoleRevealSeer() {
    MaterialTheme {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            RoleRevealContent(
                myPlayer = MafiaPreviewData.samplePlayers[2], // Seer
                allPlayers = MafiaPreviewData.samplePlayers,
                isHost = false,
                onReady = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewNightPhasePredator() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.NightBackground)) {
            NightPhaseContent(
                mafiaState = MafiaPreviewData.nightState,
                myPlayer = MafiaPreviewData.samplePlayers[0], // Predator
                isHost = true,
                onPredatorVote = {},
                onSeerInvestigate = {},
                onMedicProtect = {},
                onSheriffInterrogate = {},
                onLookoutWatch = {},
                onJesterHaunt = {},
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewNightPhaseSeer() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.NightBackground)) {
            NightPhaseContent(
                mafiaState = MafiaPreviewData.nightState,
                myPlayer = MafiaPreviewData.samplePlayers[2], // Seer
                isHost = false,
                onPredatorVote = {},
                onSeerInvestigate = {},
                onMedicProtect = {},
                onSheriffInterrogate = {},
                onLookoutWatch = {},
                onJesterHaunt = {},
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewNightPhaseMedic() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.NightBackground)) {
            NightPhaseContent(
                mafiaState = MafiaPreviewData.nightState,
                myPlayer = MafiaPreviewData.samplePlayers[3], // Medic
                isHost = false,
                onPredatorVote = {},
                onSeerInvestigate = {},
                onMedicProtect = {},
                onSheriffInterrogate = {},
                onLookoutWatch = {},
                onJesterHaunt = {},
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewNightPhaseVillager() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.NightBackground)) {
            NightPhaseContent(
                mafiaState = MafiaPreviewData.nightState,
                myPlayer = MafiaPreviewData.samplePlayers[4], // Villager
                isHost = false,
                onPredatorVote = {},
                onSeerInvestigate = {},
                onMedicProtect = {},
                onSheriffInterrogate = {},
                onLookoutWatch = {},
                onJesterHaunt = {},
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewMorningAnnouncement() {
    MaterialTheme {
        // MorningAnnouncementContent now includes its own SunriseBackground
        MorningAnnouncementContent(
            announcement = MafiaPreviewData.morningState.announcement ?: "",
            dayNumber = MafiaPreviewData.morningState.dayNumber,
            players = MafiaPreviewData.samplePlayers,
            victimNotes = "I think the Parrot is suspicious...",
            victimName = "Sloth",
            nightResult = NightActionResult(
                playerId = "p2",
                action = NightAction.INVESTIGATE,
                targetCharacter = JungleCharacter.PARROT,
                resultMessage = "You sense darkness... The Parrot is a PREDATOR!"
            ),
            isHost = true,
            onContinue = {}
        )
    }
}

@Preview
@Composable
private fun PreviewDayDiscussion() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.DayBackground)) {
            DayDiscussionContent(
                mafiaState = MafiaPreviewData.discussionState,
                myPlayer = MafiaPreviewData.samplePlayers[4],
                isHost = true,
                onNominationVote = {},
                onNominate = {},
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewDayVoting() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.DayBackground)) {
            DayVotingContent(
                mafiaState = MafiaPreviewData.votingState,
                myPlayer = MafiaPreviewData.samplePlayers[4],
                isHost = true,
                onVoteGuilty = {},
                onVoteInnocent = {},
                onAdvance = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewGameOverFlockWins() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.GameOverBackground)) {
            GameOverContent(
                mafiaState = MafiaPreviewData.gameOverFlockWins,
                isHost = true,
                onPlayAgain = {},
                onExit = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewGameOverPredatorsWin() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.GameOverBackground)) {
            GameOverContent(
                mafiaState = MafiaPreviewData.gameOverPredatorsWin,
                isHost = false,
                onPlayAgain = {},
                onExit = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewDebugPanel() {
    MaterialTheme {
        Box(modifier = Modifier.background(MafiaColors.NightBackground)) {
            MafiaDebugPanel(
                mafiaState = MafiaPreviewData.nightState,
                currentSimulatedPlayer = "p2",
                onSimulateAs = {},
                onClearSimulation = {},
                onClose = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewPlayerCard() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MafiaColors.DayBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MafiaPlayerCard(
                player = MafiaPreviewData.samplePlayers[0],
                isSelected = false,
                onClick = {}
            )
            MafiaPlayerCard(
                player = MafiaPreviewData.samplePlayers[2],
                isSelected = true,
                onClick = {}
            )
            MafiaPlayerCard(
                player = MafiaPreviewData.samplePlayers[5].copy(isRoleRevealed = true),
                isSelected = false,
                onClick = {}
            )
        }
    }
}

@Preview
@Composable
private fun PreviewGatheringCircle() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .background(MafiaColors.GatheringBackground)
                .padding(16.dp)
        ) {
            GatheringCircle(
                players = MafiaPreviewData.samplePlayers,
                showCampfire = true
            )
        }
    }
}

@Preview
@Composable
private fun PreviewPlayerGatheringRow() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .background(MafiaColors.MorningBackground)
                .padding(16.dp)
        ) {
            PlayerGatheringRow(players = MafiaPreviewData.samplePlayers)
        }
    }
}

@Preview
@Composable
private fun PreviewAnimatedGatheringCircle() {
    MaterialTheme {
        Box(
            modifier = Modifier
                .background(MafiaColors.MorningBackground)
                .padding(16.dp)
        ) {
            GatheringCircle(
                players = MafiaPreviewData.samplePlayers,
                showCampfire = true,
                circleRadius = 90.dp,
                animateIn = true
            )
        }
    }
}

@Preview
@Composable
private fun PreviewGatheringPhase() {
    MaterialTheme {
        GatheringPhaseContent(
            players = MafiaPreviewData.samplePlayers,
            backstory = MafiaPreviewData.sampleBackstory,
            isHost = true,
            onContinue = {}
        )
    }
}
