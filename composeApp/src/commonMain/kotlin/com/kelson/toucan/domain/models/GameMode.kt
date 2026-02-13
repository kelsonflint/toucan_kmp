package com.kelson.toucan.domain.models

import org.jetbrains.compose.resources.DrawableResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.it_takes_tou
import toucan.composeapp.generated.resources.toucan_drink_splash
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
    ToucanDrink(
        id = "toucan_drink",
        displayName = "Toucan Party",
        description = "Classic drinking game with prompts and minigames",
        minPlayers = 2,
        requiresPlayerSetup = true,
        supportsMultiplayer = true,
        splashArt = Res.drawable.toucan_drink_splash
    ),
    ItTakesTou(
        id = "it_takes_tou",
        displayName = "It Takes Tou",
        description = "2-player game with progressively intimate questions to get to know each other",
        minPlayers = 2,
        maxPlayers = 2,
        supportsMultiplayer = true,
        splashArt = Res.drawable.it_takes_tou
    ),
    ToucanCharades(
        id = "toucan_charades",
        displayName = "Act Tou",
        description = "Place the phone on your forehead, group helps you guess who or what you are!",
        minPlayers = 2,
        splashArt = Res.drawable.charades_splash
    ),
    ToucanDiscuss(
        id = "toucan_discuss",
        displayName = "Toucan Talk",
        description = "Deep discussion prompts to foster reflection among the group",
        minPlayers = 2,
        visibleInMenu = false,
        splashArt = Res.drawable.toucan_talk_splash
    ),
    ToucanTrivia(
        id = "toucan_trivia",
        displayName = "Toucan Trivia",
        description = "Jeopardy-style team trivia battle! Split into teams and compete for points.",
        minPlayers = 4,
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
        visibleInMenu = false,
        multiplayerOnly = true,
        splashArt = Res.drawable.funny_splash
    );

    fun isValidPlayerCount(count: Int): Boolean {
        return count >= minPlayers && (maxPlayers == null || count <= maxPlayers)
    }

    fun playerCountDescription(): String {
        return when {
            maxPlayers == null -> "$minPlayers+ players"
            minPlayers == maxPlayers -> "$minPlayers players"
            else -> "$minPlayers-$maxPlayers players"
        }
    }
}
