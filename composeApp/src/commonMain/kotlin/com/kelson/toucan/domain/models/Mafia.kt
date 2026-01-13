package com.kelson.toucan.domain.models

import kotlinx.serialization.Serializable

/**
 * Teams in Toucan Mafia
 */
@Serializable
enum class MafiaTeam {
    FLOCK,    // Good guys - the innocent townsfolk
    PREDATOR, // Bad guys - the mafia members
    NEUTRAL   // Independent players with their own win conditions
}

/**
 * Secret roles assigned to players
 */
@Serializable
enum class MafiaRole(
    val displayName: String,
    val team: MafiaTeam,
    val description: String,
    val nightActionDescription: String? = null
) {
    // === FLOCK ROLES ===
    VILLAGER(
        displayName = "Villager",
        team = MafiaTeam.FLOCK,
        description = "An innocent member of the flock. Use your wits to find the predators!",
        nightActionDescription = "Watch the night sky and hope for the best."
    ),
    SEER(
        displayName = "Seer",
        team = MafiaTeam.FLOCK,
        description = "Each night, investigate one player to learn their true alignment.",
        nightActionDescription = "Choose a player to investigate."
    ),
    MEDIC(
        displayName = "Medic",
        team = MafiaTeam.FLOCK,
        description = "Each night, protect one player from elimination.",
        nightActionDescription = "Choose a player to protect tonight."
    ),
    SHERIFF(
        displayName = "Sheriff",
        team = MafiaTeam.FLOCK,
        description = "Each night, interrogate one player to learn if they are suspicious.",
        nightActionDescription = "Choose a player to interrogate."
    ),
    LOOKOUT(
        displayName = "Lookout",
        team = MafiaTeam.FLOCK,
        description = "Each night, watch one player to see who visits them.",
        nightActionDescription = "Choose a player to watch tonight."
    ),

    // === PREDATOR ROLES ===
    PREDATOR(
        displayName = "Predator",
        team = MafiaTeam.PREDATOR,
        description = "Eliminate the flock one by one. Don't get caught!",
        nightActionDescription = "Choose a victim to eliminate."
    ),

    // === NEUTRAL ROLES ===
    JESTER(
        displayName = "Jester",
        team = MafiaTeam.NEUTRAL,
        description = "Trick the town into lynching you! If voted out, you win and haunt one of your voters.",
        nightActionDescription = "Wait and scheme... try to look suspicious!"
    );

    val hasNightAction: Boolean
        get() = nightActionDescription != null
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
    GATHERING,            // Players gather at campfire, backstory is told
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
    INVESTIGATE, // Seer action - learns alignment (Flock/Predator)
    PROTECT,     // Medic action
    INTERROGATE, // Sheriff action - learns if suspicious (Predator/Jester appear suspicious)
    WATCH,       // Lookout action - sees who visits the target
    HAUNT,       // Jester revenge - kills a voter from the grave
    WAIT         // Villager/Jester - no active night action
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
 * Result of a night action, shown privately to the acting player
 */
@Serializable
data class NightActionResult(
    val playerId: String,             // Who receives this result
    val action: NightAction,          // What action was taken
    val targetCharacter: JungleCharacter?, // Who was targeted (if applicable)
    val resultMessage: String         // The result message to show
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
    val nightResults: List<NightActionResult> = emptyList(), // Results to show players in morning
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
    val winningPlayerId: String? = null,         // For individual winners like Jester
    val predatorVotes: Map<String, String> = emptyMap(), // predatorId -> targetId for night kill consensus
    val jesterHauntTarget: String? = null,       // Player ID the Jester will haunt (chosen after being lynched)
    val jesterHauntingFrom: String? = null,      // Player ID of dead Jester who is haunting
    val jesterValidTargets: List<String> = emptyList(), // Players who voted guilty on jester (valid haunt targets)
    val phaseEndTime: Long? = null,              // Timestamp when current phase ends (for timer)
    val settings: MafiaSettings = MafiaSettings(), // Game settings including timers
    val villageBackstory: VillageBackstory? = null // Story told at gathering
) {
    val alivePlayers: List<MafiaPlayer>
        get() = players.filter { it.isAlive }

    val alivePredators: List<MafiaPlayer>
        get() = alivePlayers.filter { it.role?.team == MafiaTeam.PREDATOR }

    val aliveFlock: List<MafiaPlayer>
        get() = alivePlayers.filter { it.role?.team == MafiaTeam.FLOCK }

    val aliveNeutrals: List<MafiaPlayer>
        get() = alivePlayers.filter { it.role?.team == MafiaTeam.NEUTRAL }

    fun getPlayerById(id: String): MafiaPlayer? = players.find { it.id == id }

    fun getPlayerByCharacter(character: JungleCharacter): MafiaPlayer? =
        players.find { it.character == character }

    /**
     * Get night action result for a specific player.
     */
    fun getNightResultForPlayer(playerId: String): NightActionResult? =
        nightResults.find { it.playerId == playerId }

    /**
     * Get the count of nomination votes for each player.
     * Returns a map of playerId -> vote count.
     */
    fun getNominationVoteCounts(): Map<String, Int> =
        nominationVotes.values.groupingBy { it }.eachCount()

    /**
     * Get guilty voters for a player (used for Jester revenge).
     */
    fun getGuiltyVoters(): List<String> =
        votes.filter { it.value }.keys.toList()
}

/**
 * Game settings configurable by the host
 */
@Serializable
data class MafiaSettings(
    val nightDuration: Int = 30,           // seconds
    val discussionDuration: Int = 30,      // seconds
    val votingDuration: Int = 10,          // seconds
    val trialDuration: Int = 30,           // seconds (not currently used, voting is combined)
    val morningDuration: Int = 20,         // seconds for reading announcement
    val roleRevealDuration: Int = 20,      // seconds for viewing role
    val enableSeer: Boolean = true,
    val enableMedic: Boolean = true,
    val enableSheriff: Boolean = true,    // Sheriff interrogates to find suspicious players
    val enableLookout: Boolean = true,    // Lookout watches who visits a player
    val enableJester: Boolean = true,     // Jester wins by getting lynched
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

        // Special roles (each takes one slot from villagers)
        val seerCount = if (settings.enableSeer) 1 else 0
        val medicCount = if (settings.enableMedic && playerCount >= 5) 1 else 0
        val sheriffCount = if (settings.enableSheriff && playerCount >= 5) 1 else 0
        val lookoutCount = if (settings.enableLookout && playerCount >= 4) 1 else 0
        val jesterCount = if (settings.enableJester && playerCount >= 6) 1 else 0

        val specialRolesCount = seerCount + medicCount + sheriffCount + lookoutCount + jesterCount
        val villagerCount = (playerCount - predatorCount - specialRolesCount).coerceAtLeast(0)

        return buildMap {
            put(MafiaRole.PREDATOR, predatorCount)
            if (seerCount > 0) put(MafiaRole.SEER, seerCount)
            if (medicCount > 0) put(MafiaRole.MEDIC, medicCount)
            if (sheriffCount > 0) put(MafiaRole.SHERIFF, sheriffCount)
            if (lookoutCount > 0) put(MafiaRole.LOOKOUT, lookoutCount)
            if (jesterCount > 0) put(MafiaRole.JESTER, jesterCount)
            if (villagerCount > 0) put(MafiaRole.VILLAGER, villagerCount)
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
            MafiaTeam.NEUTRAL -> "A mysterious force has won..." // Generic, typically overridden for specific neutral roles
        }
    }

    fun generateJesterVictoryStory(jesterCharacter: JungleCharacter): String {
        return "The ${jesterCharacter.displayName} cackles with glee! The fool has tricked you all into executing them! The Jester wins!"
    }

    fun generateJesterHauntStory(hauntedCharacter: JungleCharacter): String {
        return "From beyond the grave, the Jester's curse takes hold... The ${hauntedCharacter.displayName} has been haunted to death!"
    }
}

/**
 * A village backstory told during the gathering phase
 */
@Serializable
data class VillageBackstory(
    val villageName: String,
    val introduction: String,    // Setting the scene
    val history: String,         // What happened before
    val threat: String,          // The danger among them
    val callToAction: String     // What must be done
)

/**
 * Generator for immersive village backstories
 */
object VillageBackstoryGenerator {
    private val backstories = listOf(
        VillageBackstory(
            villageName = "Canopy Haven",
            introduction = "Deep in the emerald heart of the Amazon, where ancient trees touch the clouds, lies Canopy Haven — a sanctuary where the creatures of the jungle have lived in harmony for generations.",
            history = "For a hundred seasons, the flock has gathered here by the sacred campfire, sharing stories and watching the stars dance through the leaves above. But lately, strange shadows have been seen moving through the night...",
            threat = "Whispers spread of predators who walk among you, wearing the faces of friends. They have infiltrated your peaceful home, and each night, another voice falls silent forever.",
            callToAction = "Tonight, the flock gathers once more. Trust no one completely. Watch carefully. For among your friends... lurk those who would devour you all."
        ),
        VillageBackstory(
            villageName = "Misty Hollow",
            introduction = "In the fog-shrouded valley known as Misty Hollow, the jungle creatures have built something remarkable — a community of trust, where every creature has a voice and every voice matters.",
            history = "Your ancestors fled here long ago, escaping hunters and finding refuge in the eternal mist. The hollow has protected you, hidden you, kept you safe. Until now.",
            threat = "Something has found its way through the mist. Something hungry. By day, they smile and nod. By night, they hunt. Your numbers dwindle, and suspicion grows like thorns.",
            callToAction = "Gather close to the fire, friends. The mist cannot protect you from what lurks within. You must find the predators before they consume you all."
        ),
        VillageBackstory(
            villageName = "Riverside Roost",
            introduction = "Where the great river bends and the water sings over ancient stones, Riverside Roost has flourished. Fish are plentiful, fruit hangs heavy, and laughter echoes through the branches.",
            history = "This paradise was discovered by the wise old Toucan, who invited all peaceful creatures to share in its bounty. For years, this invitation brought only joy. But the last newcomers brought something else...",
            threat = "Death came to the roost three moons ago. The first was thought to be an accident. The second, a tragedy. Now you know the truth — killers feast among you, hidden in plain sight.",
            callToAction = "The river still flows, but soon it may carry only silence. Unmask the predators! The fate of Riverside Roost rests in your voices."
        ),
        VillageBackstory(
            villageName = "The Sunlit Clearing",
            introduction = "In the heart of the darkness, one place remains bathed in golden light. The Sunlit Clearing, where no shadows can hide, where truth was supposed to reign supreme.",
            history = "Your village was founded on a single principle: transparency. No lies, no secrets, no deception. Every creature was equal under the sun. That dream is dying.",
            threat = "They came speaking of peace, praising your values, earning your trust. Now they strike when the sun sets, and your principles mean nothing to their hunger.",
            callToAction = "The light cannot protect you at night. You must become the light yourselves. Find the deceivers before darkness claims your clearing forever."
        ),
        VillageBackstory(
            villageName = "Thornwood Village",
            introduction = "Protected by walls of living thorns, Thornwood Village has stood for generations. Nothing could get in... or so you thought.",
            history = "The thorns were grown by ancient magic, enchanted to keep predators out. For centuries, they held. Your grandparents' grandparents never knew fear. You were never taught to suspect.",
            threat = "The magic was not broken. The killers did not climb the thorns. They were already inside, waiting. Perhaps they were born here. Perhaps they have always been among you.",
            callToAction = "The thorns cannot help you now. The enemy is within. Open your eyes, trust your instincts, and root out the evil before your village becomes a tomb."
        ),
        VillageBackstory(
            villageName = "Moonfall Grove",
            introduction = "They say when the moon falls through the canopy into Moonfall Grove, wishes come true. Creatures traveled from far lands to make their dreams reality here.",
            history = "Once, this was a place of hope. Broken wings healed here. Lost souls found family here. The moonlight blessed all who gathered in peace.",
            threat = "Something came to the Grove seeking power, not peace. Now the moonlight reveals only terror — empty nests, bloodstained leaves, and unanswered screams in the night.",
            callToAction = "Make a wish tonight, but wish wisely. Only by working together can you save Moonfall Grove from the monsters wearing friendly faces."
        ),
        VillageBackstory(
            villageName = "Echoing Falls",
            introduction = "Behind the thundering waterfall, in caves that sparkle with crystals, the creatures of Echoing Falls have built their home where no outsider could find them.",
            history = "The falls have guarded your secrets for a hundred generations. The caves hold treasures beyond imagination — not gold, but memories, traditions, and unbreakable bonds.",
            threat = "But bonds can be broken by betrayal. Someone among you covets what cannot be owned. They eliminate rivals one by one, and the echoes carry screams instead of songs.",
            callToAction = "Let your voices echo through these halls once more — not in terror, but in justice. Find the traitors before the falls run red."
        ),
        VillageBackstory(
            villageName = "The Hanging Gardens",
            introduction = "Suspended between earth and sky, The Hanging Gardens grow on vines so thick they hold entire villages. Here, the creatures of the jungle found paradise.",
            history = "Your ancestors wove these gardens from dreams and determination. Every flower was planted with love. Every bridge was built with trust. This was heaven.",
            threat = "Now serpents slither through paradise. They cut the bridges behind their victims. They poison the flowers. One by one, your friends fall from the sky, and no one sees who pushed them.",
            callToAction = "Paradise is burning. Stand together on solid branches, watch each other's backs, and cast the serpents out before they send you all plummeting into oblivion."
        )
    )

    fun getRandomBackstory(): VillageBackstory = backstories.random()
}
