package com.kelson.toucan.ui.screens.multiplayer.funnybirds

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.kelson.toucan.domain.models.FunnyBirdsPhase

/**
 * Color definitions for the Funny Birds game mode.
 */
object FunnyBirdsColors {
    // Phase backgrounds
    val GetReadyBackground = Color(0xFF8B5CF6)     // Purple - anticipation
    val WritingBackground = Color(0xFF6366F1)      // Indigo - creative writing
    val VotingBackground = Color(0xFFEC4899)       // Pink - voting fun
    val ResultsBackground = Color(0xFFF59E0B)      // Amber - celebration
    val GameOverBackground = Color(0xFF10B981)     // Emerald - victory

    // Card colors
    val Answer1Color = Color(0xFF3B82F6)           // Blue
    val Answer2Color = Color(0xFFF97316)           // Orange
    val SelectedAnswerColor = Color(0xFF22C55E)    // Green

    // UI colors
    val TimerWarning = Color(0xFFF59E0B)           // Amber
    val TimerCritical = Color(0xFFEF4444)          // Red
    val ScoreGold = Color(0xFFFFD700)              // Gold
    val ScoreSilver = Color(0xFFC0C0C0)            // Silver
    val ScoreBronze = Color(0xFFCD7F32)            // Bronze
}

/**
 * Get the appropriate background color for a game phase.
 */
@Composable
fun getPhaseBackground(phase: FunnyBirdsPhase?): Color {
    return when (phase) {
        FunnyBirdsPhase.GET_READY -> FunnyBirdsColors.GetReadyBackground
        FunnyBirdsPhase.WRITING -> FunnyBirdsColors.WritingBackground
        FunnyBirdsPhase.VOTING -> FunnyBirdsColors.VotingBackground
        FunnyBirdsPhase.ROUND_RESULTS -> FunnyBirdsColors.ResultsBackground
        FunnyBirdsPhase.GAME_OVER -> FunnyBirdsColors.GameOverBackground
        else -> MaterialTheme.colorScheme.background
    }
}
