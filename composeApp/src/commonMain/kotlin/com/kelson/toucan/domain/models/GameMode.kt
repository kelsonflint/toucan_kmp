package com.kelson.toucan.domain.models

import org.jetbrains.compose.resources.DrawableResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.it_takes_tou
import toucan.composeapp.generated.resources.toucan_party_splash
import toucan.composeapp.generated.resources.charades_splash
import toucan.composeapp.generated.resources.toucan_talk_splash
import toucan.composeapp.generated.resources.mafia_splash
import toucan.composeapp.generated.resources.funny_splash

enum class GameMode(
    val id: String,
    val displayName: String,
    val description: String,
    val minPlayers: Int,
    val maxPlayers: Int? = null, // null means unlimited
    val requiresPlayerSetup: Boolean = false,
    val requiresDeckSelection: Boolean = true, // Whether this mode needs deck selection
    val visibleInMenu: Boolean = true,
    val supportsMultiplayer: Boolean = false,
    val multiplayerOnly: Boolean = false,
    val splashArt: DrawableResource? = null

) {
    ItTakesTou(
        id = "it_takes_tou",
        displayName = "It Takes Tou",
        description = "Intimate questions for couples or close friends. Each player sees prompts on their own device.",
        minPlayers = 2,
        maxPlayers = 8,
        supportsMultiplayer = true,
        splashArt = Res.drawable.it_takes_tou
    ),
    ToucanCharades(
        id = "toucan_charades",
        displayName = "Act Tou",
        description = "Place the phone on your forehead, group helps you guess who or what you are!",
        minPlayers = 0,
        splashArt = Res.drawable.charades_splash
    ),
    ToucanParty(
        id = "toucan_party",
        displayName = "Toucan Party",
        description = "Fun challenges, dares, and group activities to get everyone laughing!",
        minPlayers = 2,
        requiresPlayerSetup = true,
        supportsMultiplayer = false, // Single-device only
        visibleInMenu = true, // Re-enabled with family-friendly content
        splashArt = Res.drawable.toucan_party_splash
    ),

    ToucanDiscuss(
        id = "toucan_discuss",
        displayName = "Toucan Talk About It",
        description = "Deep discussion prompts to foster reflection among the group",
        minPlayers = 0,
        visibleInMenu = true,
        splashArt = Res.drawable.toucan_talk_splash
    ),
    ToucanTrivia(
        id = "toucan_trivia",
        displayName = "Toucan Trivia",
        description = "Jeopardy-style team trivia battle! Split into teams and compete for points.",
        minPlayers = 0,
        requiresPlayerSetup = true,
        visibleInMenu = false
    ),
    ToucanMafia(
        id = "toucan_mafia",
        displayName = "Toucan Mafia",
        description = "Social deduction game. Find the predators before they eliminate the flock!",
        minPlayers = 5,
        maxPlayers = 12,
        requiresDeckSelection = false, // Mafia doesn't use decks
        supportsMultiplayer = true,
        visibleInMenu = false,
        multiplayerOnly = true,
        splashArt = Res.drawable.mafia_splash
    ),
    FunnyBirds(
        id = "funny_birds",
        displayName = "Funny Birds",
        description = "Write hilarious answers to prompts and vote for your favorites!",
        minPlayers = 3,
        maxPlayers = 12,
        requiresDeckSelection = true,
        supportsMultiplayer = true,
        visibleInMenu = true,
        multiplayerOnly = true,
        splashArt = Res.drawable.funny_splash
    );

    fun isValidPlayerCount(count: Int): Boolean {
        return count >= minPlayers && (maxPlayers == null || count <= maxPlayers)
    }

    fun playerCountDescription(): String {
        return when {
            minPlayers == 0 && maxPlayers == null -> "Any players"
            minPlayers == 0 && maxPlayers != null -> "Up to $maxPlayers players"
            maxPlayers == null -> "$minPlayers+ players"
            minPlayers == maxPlayers -> "$minPlayers players"
            else -> "$minPlayers-$maxPlayers players"
        }
    }
}
