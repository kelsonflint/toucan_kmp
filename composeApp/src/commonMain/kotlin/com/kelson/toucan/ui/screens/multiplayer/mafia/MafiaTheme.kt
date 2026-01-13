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
    val GatheringBackground = Color(0xFF2C3E50) // Deep twilight blue for gathering
    val NightBackground = Color(0xFF1a1a2e)
    val MorningBackground = Color(0xFF2D3748)   // Dark base for sunrise gradient
    val DayBackground = Color(0xFF87CEEB)
    val GameOverBackground = Color(0xFF2d3436)

    // Sunrise gradient colors (top to bottom)
    val SunriseGold = Color(0xFFFFB347)         // Warm golden sun
    val SunriseOrange = Color(0xFFFF8C42)       // Orange horizon
    val SunrisePink = Color(0xFFE57373)         // Pink clouds
    val SunrisePurple = Color(0xFF7E57C2)       // Purple transition
    val DawnSky = Color(0xFF3D5A80)             // Dark blue dawn sky
    val DawnDark = Color(0xFF1A237E)            // Deep pre-dawn blue

    // Gathering/campfire colors
    val CampfireGlow = Color(0xFFFF6B35)       // Warm orange campfire
    val CampfireCore = Color(0xFFFFD93D)       // Yellow fire center
    val EveningGlow = Color(0xFF4A5568)        // Muted evening atmosphere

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
 * Note: MORNING_ANNOUNCEMENT uses SunriseBackground component, so we return a dark base color
 * that will be covered by the animated sunrise gradient.
 */
@Composable
fun getPhaseBackground(phase: MafiaPhase?): Color {
    return when (phase) {
        MafiaPhase.GATHERING -> MafiaColors.GatheringBackground
        MafiaPhase.NIGHT -> MafiaColors.NightBackground
        MafiaPhase.MORNING_ANNOUNCEMENT -> MafiaColors.MorningBackground // Dark base for sunrise
        MafiaPhase.DAY_DISCUSSION, MafiaPhase.DAY_VOTING -> MafiaColors.DayBackground
        MafiaPhase.TRIAL_RESULT -> MafiaColors.DayBackground // Same as day phases
        MafiaPhase.GAME_OVER -> MafiaColors.GameOverBackground
        else -> MaterialTheme.colorScheme.background
    }
}
