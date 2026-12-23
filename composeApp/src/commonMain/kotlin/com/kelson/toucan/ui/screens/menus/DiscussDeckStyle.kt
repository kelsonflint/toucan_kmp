package com.kelson.toucan.ui.screens.menus

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Accent color and icon for a "Toucan Talk About It" deck on the deck-select screen.
 * Unknown deck ids fall back to a neutral forum icon.
 */
data class DiscussDeckStyle(
    val accent: Color,
    val icon: ImageVector
)

fun discussDeckStyle(deckId: String): DiscussDeckStyle = when (deckId) {
    "philosophy" -> DiscussDeckStyle(Color(0xFF7986CB), Icons.Filled.Psychology)
    "would_you_rather" -> DiscussDeckStyle(Color(0xFF4DB6AC), Icons.Filled.QuestionAnswer)
    "hot_takes" -> DiscussDeckStyle(Color(0xFFFF7043), Icons.Filled.LocalFireDepartment)
    else -> DiscussDeckStyle(Color(0xFF90A4AE), Icons.Filled.Forum)
}
