package com.kelson.toucan.ui.screens.menus

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Accent color and icon for a Toucan Party deck on the deck-select screen.
 * Keep icons free of alcohol imagery (App Store policy, see CLAUDE.md content rules).
 * Unknown deck ids fall back to a party-popper style default.
 */
data class PartyDeckStyle(
    val accent: Color,
    val icon: ImageVector
)

fun partyDeckStyle(deckId: String): PartyDeckStyle = when (deckId) {
    // Party Essentials
    "get_started" -> PartyDeckStyle(Color(0xFF42A5F5), Icons.Filled.PlayCircle)
    "icebreakers" -> PartyDeckStyle(Color(0xFF4DD0E1), Icons.Filled.AcUnit)
    "silly_challenges" -> PartyDeckStyle(Color(0xFFFFCA28), Icons.Filled.Mood)
    "minigames_madness" -> PartyDeckStyle(Color(0xFF66BB6A), Icons.Filled.Extension)
    // Throwback Nights
    "80s_vibes" -> PartyDeckStyle(Color(0xFFEC407A), Icons.Filled.Album)
    "90s_kids" -> PartyDeckStyle(Color(0xFFAB47BC), Icons.Filled.Tv)
    "y2k_era" -> PartyDeckStyle(Color(0xFF7E57C2), Icons.Filled.Language)
    // Holidays & Gatherings
    "halloween" -> PartyDeckStyle(Color(0xFFFF7043), Icons.Filled.NightsStay)
    "new_years_eve" -> PartyDeckStyle(Color(0xFFFFD54F), Icons.Filled.AutoAwesome)
    "st_patricks_day" -> PartyDeckStyle(Color(0xFF43A047), Icons.Filled.Eco)
    "dinner_party" -> PartyDeckStyle(Color(0xFFFFA726), Icons.Filled.Restaurant)
    // Bar Games
    "bar_table_tricks" -> PartyDeckStyle(Color(0xFF8D6E63), Icons.Filled.TouchApp)
    "bar_quiz_rounds" -> PartyDeckStyle(Color(0xFF26A69A), Icons.Filled.Quiz)
    // Spicy Party
    "party_spicy_flirty" -> PartyDeckStyle(Color(0xFFF06292), Icons.Filled.Favorite)
    "party_spicy_confessions" -> PartyDeckStyle(Color(0xFFBA68C8), Icons.Filled.Forum)
    "party_spicy_dares" -> PartyDeckStyle(Color(0xFFEF5350), Icons.Filled.Whatshot)
    // Advanced Party (hidden)
    "spotlight_challenge" -> PartyDeckStyle(Color(0xFFFFB300), Icons.Filled.EmojiEvents)
    "wild_card_missions" -> PartyDeckStyle(Color(0xFF5C6BC0), Icons.Filled.Flag)
    else -> PartyDeckStyle(Color(0xFF42A5F5), Icons.Filled.AutoAwesome)
}
