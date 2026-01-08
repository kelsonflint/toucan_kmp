package com.kelson.toucan.ui.screens.multiplayer.mafia

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.kelson.toucan.domain.models.MafiaPhase

/**
 * Color definitions for the Mafia game mode.
 */
object MafiaColors {
    // Phase backgrounds
    val NightBackground = Color(0xFF1a1a2e)
    val MorningBackground = Color(0xFFf8b500)
    val DayBackground = Color(0xFF87CEEB)
    val GameOverBackground = Color(0xFF2d3436)

    // Team colors
    val PredatorColor = Color(0xFFc0392b)
    val FlockColor = Color(0xFF27ae60)
    val PredatorLight = Color(0xFFe74c3c)
    val FlockLight = Color(0xFF2ecc71)

    // UI colors
    val DebugPurple = Color(0xFF6200EE)
    val AccusedBackground = Color(0xFFe74c3c)
}

/**
 * Get the appropriate background color for a game phase.
 */
@Composable
fun getPhaseBackground(phase: MafiaPhase?): Color {
    return when (phase) {
        MafiaPhase.NIGHT -> MafiaColors.NightBackground
        MafiaPhase.MORNING_ANNOUNCEMENT -> MafiaColors.MorningBackground
        MafiaPhase.DAY_DISCUSSION, MafiaPhase.DAY_VOTING -> MafiaColors.DayBackground
        MafiaPhase.TRIAL_RESULT -> MafiaColors.DayBackground // Same as day phases
        MafiaPhase.GAME_OVER -> MafiaColors.GameOverBackground
        else -> MaterialTheme.colorScheme.background
    }
}
