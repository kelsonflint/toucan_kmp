package com.kelson.toucan.ui.screens.menus

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Small identity for an Act Tou deck on the deck-select screen: one accent color plus one icon.
 * Cards stay neutral; the accent only tints the icon badge and edge stripe so decks are easy to
 * tell apart without a full-color gradient per deck. (The in-game forehead screen still uses the
 * high-contrast gradients from `getCharadesTheme`.)
 *
 * Every deck in `DeckRepository`'s Act Tou collections should have an entry here. Unknown ids
 * fall back to a blue "Style" icon.
 */
data class CharadesDeckStyle(
    val accent: Color,
    val icon: ImageVector
)

fun charadesDeckStyle(deckId: String): CharadesDeckStyle = when (deckId) {
    // Essentials
    "movies" -> CharadesDeckStyle(Color(0xFFE53935), Icons.Filled.Movie)
    "actions" -> CharadesDeckStyle(Color(0xFFFB8C00), Icons.Filled.TheaterComedy)
    "animals" -> CharadesDeckStyle(Color(0xFF43A047), Icons.Filled.Pets)
    // Pop Culture
    "celebrities" -> CharadesDeckStyle(Color(0xFFAB47BC), Icons.Filled.Star)
    "tv_shows" -> CharadesDeckStyle(Color(0xFF1E88E5), Icons.Filled.Tv)
    "music_artists" -> CharadesDeckStyle(Color(0xFF26A69A), Icons.Filled.MusicNote)
    // Fandom
    "superheroes_villains" -> CharadesDeckStyle(Color(0xFF5C6BC0), Icons.Filled.Bolt)
    "video_games" -> CharadesDeckStyle(Color(0xFFC0CA33), Icons.Filled.SportsEsports)
    "cartoon_characters" -> CharadesDeckStyle(Color(0xFF29B6F6), Icons.Filled.EmojiEmotions)
    // Themed Nights
    "food" -> CharadesDeckStyle(Color(0xFFFFB300), Icons.Filled.Restaurant)
    "girls_night" -> CharadesDeckStyle(Color(0xFFEC407A), Icons.Filled.Favorite)
    else -> CharadesDeckStyle(Color(0xFF42A5F5), Icons.Filled.Style)
}
