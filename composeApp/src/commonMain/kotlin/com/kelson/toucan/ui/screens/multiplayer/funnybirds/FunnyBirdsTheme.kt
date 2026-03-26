package com.kelson.toucan.ui.screens.multiplayer.funnybirds

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.kelson.toucan.domain.models.FunnyBirdsPhase

/**
 * Color definitions for the Funny Birds game mode.
 * Simplified to use Toucan's base theme colors for better contrast and consistency.
 */
object FunnyBirdsColors {
    // Use standard Toucan green background for all phases
    val GameBackground = Color(0xFF2D2D2D)         // Toucan green

    // Simplified card colors with high contrast
    val Answer1Color = Color(0xFFFF6D00)           // Toucan orange
    val Answer2Color = Color(0xFF00BFA5)           // Toucan teal
    val SelectedAnswerColor = Color(0xFFFFAB00)    // Toucan yellow

    // UI colors - using Toucan palette
    val TimerWarning = Color(0xFFFFAB00)           // Toucan yellow
    val TimerCritical = Color(0xFFE53935)          // Toucan red
    val ScoreGold = Color(0xFFFFD700)              // Gold
    val ScoreSilver = Color(0xFFC0C0C0)            // Silver
    val ScoreBronze = Color(0xFFCD7F32)            // Bronze

    // Game over uses emerald for celebration
    val GameOverBackground = Color(0xFF10B981)     // Emerald - victory
}

/**
 * Get the appropriate background color for a game phase.
 * Simplified to use consistent background with only Game Over getting special treatment.
 */
@Composable
fun getPhaseBackground(phase: FunnyBirdsPhase?): Color {
    return when (phase) {
        FunnyBirdsPhase.GAME_OVER -> FunnyBirdsColors.GameOverBackground
        else -> FunnyBirdsColors.GameBackground
    }
}
