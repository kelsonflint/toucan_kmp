package com.kelson.toucan.domain.models

import kotlinx.serialization.Serializable

/**
 * Teams in Toucan Mafia
 */
@Serializable
enum class MafiaTeam {
    FLOCK,    // Good guys - the innocent townsfolk
    PREDATOR  // Bad guys - the mafia members
}

/**
 * Secret roles assigned to players
 */
@Serializable
enum class MafiaRole(
    val displayName: String,
    val team: MafiaTeam,
    val description: String,
    val hasNightAction: Boolean = false
) {
    VILLAGER(
        displayName = "Villager",
        team = MafiaTeam.FLOCK,
        description = "An innocent member of the flock. Use your wits to find the predators!"
    ),
    PREDATOR(
        displayName = "Predator",
        team = MafiaTeam.PREDATOR,
        description = "Eliminate the flock one by one. Don't get caught!",
        hasNightAction = true
    ),
    SEER(
        displayName = "Seer",
        team = MafiaTeam.FLOCK,
        description = "Each night, investigate one player to learn their true alignment.",
        hasNightAction = true
    ),
    MEDIC(
        displayName = "Medic",
        team = MafiaTeam.FLOCK,
        description = "Each night, protect one player from elimination.",
        hasNightAction = true
    )
}

/**
 * Public jungle animal characters - how players are identified during gameplay
 */
@Serializable
enum class JungleCharacter(
    val displayName: String,
    val emoji: String
) {
    JAGUAR("Jaguar", "🐆"),
    PARROT("Parrot", "🦜"),
    SLOTH("Sloth", "🦥"),
    MONKEY("Monkey", "🐒"),
    ANACONDA("Anaconda", "🐍"),
    CAPYBARA("Capybara", "🦫"),
    TAPIR("Tapir", "🐗"),
    MACAW("Macaw", "🦅"),
    TOUCAN("Toucan", "🐦"),
    FROG("Frog", "🐸"),
    IGUANA("Iguana", "🦎"),
    OCELOT("Ocelot", "🐱")
}

/**
 * A player in the Mafia game
 */
@Serializable
data class MafiaPlayer(
    val id: String,
    val name: String,                          // Real player name (private to that player)
    val character: JungleCharacter,            // Public identity shown to all
    val role: MafiaRole? = null,               // Secret role (private to that player)
    val isAlive: Boolean = true,
    val isRoleRevealed: Boolean = false,       // Role shown after elimination
    val notes: String = "",                    // "Last words" - read aloud if player dies
    val isBot: Boolean = false                 // Whether this player is a bot
)

/**
 * Game phases
 */
@Serializable
enum class MafiaPhase {
    ROLE_ASSIGNMENT,      // Players see their roles
    NIGHT,                // Predators choose victim, special roles act
    MORNING_ANNOUNCEMENT, // Talking Toucan announces what happened
    DAY_DISCUSSION,       // Players discuss and accuse
    DAY_VOTING,           // Players vote on who to eliminate
    TRIAL_RESULT,         // Shows result of voting and victim's last words
    GAME_OVER             // One team has won
}

/**
 * Night action types
 */
@Serializable
enum class NightAction {
    KILL,        // Predator action
    INVESTIGATE, // Seer action
    PROTECT      // Medic action
}

/**
 * A night action submitted by a player
 */
@Serializable
data class NightActionSubmission(
    val playerId: String,
    val action: NightAction,
    val targetId: String
)

/**
 * Result of a seer investigation (only sent to the seer)
 */
@Serializable
data class InvestigationResult(
    val targetCharacter: JungleCharacter,
    val isPredator: Boolean
)

/**
 * Complete game state for Mafia
 */
@Serializable
data class MafiaGameState(
    val phase: MafiaPhase,
    val dayNumber: Int,
    val players: List<MafiaPlayer>,
    val nightActions: List<NightActionSubmission> = emptyList(),
    val lastNightVictim: String? = null,         // Character name of victim
    val lastNightSaved: Boolean = false,         // Was victim saved by medic?
    val lastNightVictimNotes: String? = null,    // Notes left by the victim ("last words")
    val lastDayVictim: String? = null,           // Character name of day voting victim
    val lastDayVictimNotes: String? = null,      // Notes left by the day voting victim
    val nominatedPlayerId: String? = null,       // Player up for vote
    val nominationVotes: Map<String, String> = emptyMap(), // voterId -> nomineeId (who they want to nominate)
    val votes: Map<String, Boolean> = emptyMap(),// playerId -> guilty (true) or innocent (false)
    val announcement: String? = null,            // Story text for morning
    val winningTeam: MafiaTeam? = null,
    val predatorVotes: Map<String, String> = emptyMap(), // predatorId -> targetId for night kill consensus
    val phaseEndTime: Long? = null,              // Timestamp when current phase ends (for timer)
    val settings: MafiaSettings = MafiaSettings() // Game settings including timers
) {
    val alivePlayers: List<MafiaPlayer>
        get() = players.filter { it.isAlive }

    val alivePredators: List<MafiaPlayer>
        get() = alivePlayers.filter { it.role?.team == MafiaTeam.PREDATOR }

    val aliveFlock: List<MafiaPlayer>
        get() = alivePlayers.filter { it.role?.team == MafiaTeam.FLOCK }

    fun getPlayerById(id: String): MafiaPlayer? = players.find { it.id == id }

    fun getPlayerByCharacter(character: JungleCharacter): MafiaPlayer? =
        players.find { it.character == character }

    /**
     * Get the count of nomination votes for each player.
     * Returns a map of playerId -> vote count.
     */
    fun getNominationVoteCounts(): Map<String, Int> =
        nominationVotes.values.groupingBy { it }.eachCount()
}

/**
 * Game settings configurable by the host
 */
@Serializable
data class MafiaSettings(
    val nightDuration: Int = 45,           // seconds
    val discussionDuration: Int = 60,      // seconds
    val votingDuration: Int = 20,          // seconds
    val trialDuration: Int = 30,           // seconds (not currently used, voting is combined)
    val morningDuration: Int = 10,         // seconds for reading announcement
    val roleRevealDuration: Int = 30,      // seconds for viewing role
    val enableSeer: Boolean = true,
    val enableMedic: Boolean = true,
    val revealRolesOnDeath: Boolean = true,
    val autoAdvance: Boolean = true        // Auto-advance when timer expires
)

/**
 * Role distribution based on player count
 */
object MafiaRoleDistribution {
    fun getRoleDistribution(playerCount: Int, settings: MafiaSettings): Map<MafiaRole, Int> {
        val predatorCount = when {
            playerCount <= 6 -> 1
            playerCount <= 8 -> 2
            playerCount <= 10 -> 2
            playerCount <= 12 -> 3
            else -> 3
        }

        val seerCount = if (settings.enableSeer) 1 else 0
        val medicCount = if (settings.enableMedic && playerCount >= 7) 1 else 0

        val villagerCount = playerCount - predatorCount - seerCount - medicCount

        return buildMap {
            put(MafiaRole.PREDATOR, predatorCount)
            if (seerCount > 0) put(MafiaRole.SEER, seerCount)
            if (medicCount > 0) put(MafiaRole.MEDIC, medicCount)
            put(MafiaRole.VILLAGER, villagerCount)
        }
    }
}

/**
 * Story templates for the Talking Toucan narrator
 */
object MafiaStoryGenerator {
    private val morningDeathStories = listOf(
        "The jungle awakens to terrible news... The VICTIM was found lifeless by the river!",
        "As dawn breaks, a grim discovery awaits. The VICTIM will never see another sunrise.",
        "The morning mist reveals tragedy. The VICTIM has been eliminated!",
        "Silence falls over the jungle. The VICTIM is no more.",
        "The flock gathers in shock. The VICTIM was taken in the night!"
    )

    private val morningSavedStories = listOf(
        "The jungle stirs with relief! Someone was attacked, but the Medic saved them!",
        "A peaceful night in the jungle. The predators struck, but their prey escaped!",
        "The flock breathes easy this morning. The Medic's protection held strong!"
    )

    private val morningNoDeathStories = listOf(
        "A peaceful night in the jungle. All members of the flock are safe... for now.",
        "The sun rises on an eerily quiet morning. No one was harmed last night.",
        "The predators must have been cautious. Everyone survived the night!"
    )

    private val eliminationStories = listOf(
        "The flock has spoken! The VICTIM has been banished from the jungle!",
        "Justice is served! The VICTIM must leave the sanctuary!",
        "By vote of the flock, the VICTIM is eliminated!"
    )

    fun generateMorningStory(victim: JungleCharacter?, wasSaved: Boolean): String {
        return when {
            victim != null && !wasSaved -> morningDeathStories.random().replace("VICTIM", victim.displayName)
            wasSaved -> morningSavedStories.random()
            else -> morningNoDeathStories.random()
        }
    }

    fun generateEliminationStory(character: JungleCharacter): String {
        return eliminationStories.random().replace("VICTIM", character.displayName)
    }

    fun generateVictoryStory(winningTeam: MafiaTeam): String {
        return when (winningTeam) {
            MafiaTeam.FLOCK -> "The flock has triumphed! All predators have been eliminated. Peace returns to the jungle!"
            MafiaTeam.PREDATOR -> "The predators have won! The flock has fallen. The jungle belongs to them now..."
        }
    }
}
