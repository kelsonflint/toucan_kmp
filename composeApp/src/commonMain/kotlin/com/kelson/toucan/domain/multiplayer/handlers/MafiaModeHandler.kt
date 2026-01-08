package com.kelson.toucan.domain.multiplayer.handlers

import com.kelson.toucan.domain.models.*
import com.kelson.toucan.domain.multiplayer.GameModeHandler
import com.kelson.toucan.domain.multiplayer.GameState
import com.kelson.toucan.util.currentTimeMillis
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Multiplayer handler for ToucanMafia game mode.
 *
 * This is a social deduction game where:
 * - Players are secretly assigned roles (Villager, Predator, Seer, Medic)
 * - Each player gets a public jungle animal character identity
 * - Night phase: Predators choose a victim, special roles act
 * - Day phase: Discussion, voting to eliminate suspects
 * - Game ends when all predators are eliminated (Flock wins) or
 *   predators equal/outnumber the flock (Predators win)
 */
class MafiaModeHandler(
    private val playerNames: List<String>,
    private val settings: MafiaSettings = MafiaSettings()
) : GameModeHandler {

    private var gameState: MafiaGameState
    private val json = Json { ignoreUnknownKeys = true }

    init {
        // Initialize with empty state, will be populated in onStart
        gameState = MafiaGameState(
            phase = MafiaPhase.ROLE_ASSIGNMENT,
            dayNumber = 0,
            players = emptyList()
        )
    }

    override fun onStart(): GameState {
        // Assign characters and roles
        val characters = JungleCharacter.entries.shuffled().take(playerNames.size)
        val roleDistribution = MafiaRoleDistribution.getRoleDistribution(playerNames.size, settings)

        // Create role list and shuffle
        val roles = mutableListOf<MafiaRole>()
        roleDistribution.forEach { (role, count) ->
            repeat(count) { roles.add(role) }
        }
        roles.shuffle()

        // Create players with assigned characters and roles
        val players = playerNames.mapIndexed { index, name ->
            MafiaPlayer(
                id = "player_$index",
                name = name,
                character = characters[index],
                role = roles[index],
                isAlive = true,
                isRoleRevealed = false
            )
        }

        // Calculate initial phase end time
        val phaseEndTime = currentTimeMillis() + (settings.roleRevealDuration * 1000L)

        gameState = MafiaGameState(
            phase = MafiaPhase.ROLE_ASSIGNMENT,
            dayNumber = 0,
            players = players,
            phaseEndTime = phaseEndTime,
            settings = settings
        )

        return toNetworkState()
    }

    override fun onAction(playerId: String, action: String, data: String?): GameState? {
        // Parse data that may contain "actingPlayerId:targetId" format for simulation
        val (effectivePlayerId, targetData) = parseActionData(playerId, data)

        return when (action) {
            MafiaActions.READY -> handleReady(effectivePlayerId)
            MafiaActions.ADVANCE_PHASE -> handleAdvancePhase()
            MafiaActions.PREDATOR_VOTE -> handlePredatorVote(effectivePlayerId, targetData)
            MafiaActions.SEER_INVESTIGATE -> handleSeerInvestigate(effectivePlayerId, targetData)
            MafiaActions.MEDIC_PROTECT -> handleMedicProtect(effectivePlayerId, targetData)
            MafiaActions.NOMINATE -> handleNominate(effectivePlayerId, targetData)
            MafiaActions.VOTE_GUILTY -> handleVote(data ?: effectivePlayerId, true)
            MafiaActions.VOTE_INNOCENT -> handleVote(data ?: effectivePlayerId, false)
            MafiaActions.UPDATE_NOTES -> handleUpdateNotes(effectivePlayerId, targetData)
            else -> null
        }
    }

    /**
     * Parse action data that may contain "actingPlayerId:targetId" format.
     * Used for debug simulation mode where host can act as any player.
     */
    private fun parseActionData(defaultPlayerId: String, data: String?): Pair<String, String?> {
        if (data == null) return defaultPlayerId to null

        val parts = data.split(":", limit = 2)
        return if (parts.size == 2) {
            // Format: "actingPlayerId:targetId"
            parts[0] to parts[1]
        } else {
            // Just target data, use default player
            defaultPlayerId to data
        }
    }

    override fun isGameOver(): Boolean {
        return gameState.phase == MafiaPhase.GAME_OVER
    }

    override fun getCurrentState(): GameState {
        return toNetworkState()
    }

    // --- Action Handlers ---

    private fun handleReady(playerId: String): GameState? {
        // For role reveal phase, players signal they've seen their role
        // When all ready, advance to night phase
        if (gameState.phase == MafiaPhase.ROLE_ASSIGNMENT) {
            // For simplicity, advance immediately when host says ready
            return handleAdvancePhase()
        }
        return null
    }

    private fun handleAdvancePhase(): GameState? {
        val newPhase = when (gameState.phase) {
            MafiaPhase.ROLE_ASSIGNMENT -> MafiaPhase.NIGHT
            MafiaPhase.NIGHT -> {
                // Process night actions and create announcement
                processNightActions()
                MafiaPhase.MORNING_ANNOUNCEMENT
            }
            MafiaPhase.MORNING_ANNOUNCEMENT -> {
                // Check for win condition after night
                if (checkWinCondition()) {
                    MafiaPhase.GAME_OVER
                } else {
                    MafiaPhase.DAY_DISCUSSION
                }
            }
            MafiaPhase.DAY_DISCUSSION -> MafiaPhase.DAY_VOTING
            MafiaPhase.DAY_VOTING -> {
                // Process votes
                processVotes()
                // Show trial result (announcement + victim's last words if eliminated)
                MafiaPhase.TRIAL_RESULT
            }
            MafiaPhase.TRIAL_RESULT -> {
                // Check for win condition after trial
                if (checkWinCondition()) {
                    MafiaPhase.GAME_OVER
                } else {
                    MafiaPhase.NIGHT
                }
            }
            MafiaPhase.GAME_OVER -> MafiaPhase.GAME_OVER
        }

        val newDayNumber = if (newPhase == MafiaPhase.NIGHT && gameState.phase != MafiaPhase.ROLE_ASSIGNMENT) {
            gameState.dayNumber + 1
        } else if (newPhase == MafiaPhase.MORNING_ANNOUNCEMENT) {
            gameState.dayNumber + 1
        } else {
            gameState.dayNumber
        }

        // Only clear nomination when going back to night (after voting)
        val shouldClearNomination = newPhase == MafiaPhase.NIGHT || newPhase == MafiaPhase.DAY_DISCUSSION

        // Calculate phase end time based on settings
        val phaseDuration = getPhaseDuration(newPhase)
        val phaseEndTime = if (phaseDuration > 0 && newPhase != MafiaPhase.GAME_OVER) {
            currentTimeMillis() + (phaseDuration * 1000L)
        } else null

        gameState = gameState.copy(
            phase = newPhase,
            dayNumber = newDayNumber,
            nominatedPlayerId = if (shouldClearNomination) null else gameState.nominatedPlayerId,
            votes = if (newPhase == MafiaPhase.NIGHT) emptyMap() else gameState.votes,
            predatorVotes = if (newPhase == MafiaPhase.NIGHT) emptyMap() else gameState.predatorVotes,
            nightActions = if (newPhase == MafiaPhase.NIGHT) emptyList() else gameState.nightActions,
            phaseEndTime = phaseEndTime,
            // Clear victim notes when leaving morning announcement
            lastNightVictimNotes = if (newPhase == MafiaPhase.DAY_DISCUSSION) null else gameState.lastNightVictimNotes
        )

        return toNetworkState()
    }

    private fun getPhaseDuration(phase: MafiaPhase): Int {
        return when (phase) {
            MafiaPhase.ROLE_ASSIGNMENT -> settings.roleRevealDuration
            MafiaPhase.NIGHT -> settings.nightDuration
            MafiaPhase.MORNING_ANNOUNCEMENT -> settings.morningDuration
            MafiaPhase.DAY_DISCUSSION -> settings.discussionDuration
            MafiaPhase.DAY_VOTING -> settings.votingDuration
            MafiaPhase.TRIAL_RESULT -> settings.morningDuration // Same as morning announcement
            MafiaPhase.GAME_OVER -> 0
        }
    }

    private fun handlePredatorVote(playerId: String, targetId: String?): GameState? {
        if (gameState.phase != MafiaPhase.NIGHT || targetId == null) return null

        val player = gameState.getPlayerById(playerId) ?: return null
        if (player.role?.team != MafiaTeam.PREDATOR || !player.isAlive) return null

        // Record the predator's vote for who to kill
        val newPredatorVotes = gameState.predatorVotes.toMutableMap()
        newPredatorVotes[playerId] = targetId

        gameState = gameState.copy(predatorVotes = newPredatorVotes)
        return toNetworkState()
    }

    private fun handleSeerInvestigate(playerId: String, targetId: String?): GameState? {
        if (gameState.phase != MafiaPhase.NIGHT || targetId == null) return null

        val player = gameState.getPlayerById(playerId) ?: return null
        if (player.role != MafiaRole.SEER || !player.isAlive) return null

        val action = NightActionSubmission(
            playerId = playerId,
            action = NightAction.INVESTIGATE,
            targetId = targetId
        )

        gameState = gameState.copy(
            nightActions = gameState.nightActions + action
        )
        return toNetworkState()
    }

    private fun handleMedicProtect(playerId: String, targetId: String?): GameState? {
        if (gameState.phase != MafiaPhase.NIGHT || targetId == null) return null

        val player = gameState.getPlayerById(playerId) ?: return null
        if (player.role != MafiaRole.MEDIC || !player.isAlive) return null

        val action = NightActionSubmission(
            playerId = playerId,
            action = NightAction.PROTECT,
            targetId = targetId
        )

        gameState = gameState.copy(
            nightActions = gameState.nightActions + action
        )
        return toNetworkState()
    }

    private fun handleNominate(playerId: String, targetId: String?): GameState? {
        if (gameState.phase != MafiaPhase.DAY_DISCUSSION || targetId == null) return null

        val nominator = gameState.getPlayerById(playerId) ?: return null
        if (!nominator.isAlive) return null

        val target = gameState.getPlayerById(targetId) ?: return null
        if (!target.isAlive) return null

        gameState = gameState.copy(
            nominatedPlayerId = targetId,
            votes = emptyMap()
        )
        return toNetworkState()
    }

    private fun handleVote(playerId: String, isGuilty: Boolean): GameState? {
        if (gameState.phase != MafiaPhase.DAY_VOTING) return null

        val player = gameState.getPlayerById(playerId) ?: return null
        if (!player.isAlive) return null

        // Can't vote if no one is nominated
        if (gameState.nominatedPlayerId == null) return null

        val newVotes = gameState.votes.toMutableMap()
        newVotes[playerId] = isGuilty

        gameState = gameState.copy(votes = newVotes)
        return toNetworkState()
    }

    private fun handleUpdateNotes(playerId: String, notes: String?): GameState? {
        val player = gameState.getPlayerById(playerId) ?: return null
        if (!player.isAlive) return null

        val updatedPlayers = gameState.players.map { p ->
            if (p.id == playerId) {
                p.copy(notes = notes ?: "")
            } else p
        }

        gameState = gameState.copy(players = updatedPlayers)
        return toNetworkState()
    }

    // --- Game Logic ---

    private fun processNightActions() {
        // Determine predator kill target (majority vote among predators)
        val killTarget = determinePredatorTarget()

        // Check if medic protected the target
        val protectedId = gameState.nightActions
            .find { it.action == NightAction.PROTECT }
            ?.targetId

        val wasSaved = killTarget != null && killTarget == protectedId
        val victim = if (wasSaved) null else killTarget?.let { gameState.getPlayerById(it) }

        // Capture victim's notes before they die
        val victimNotes = victim?.notes?.takeIf { it.isNotBlank() }

        // Kill the victim if not saved
        val updatedPlayers = if (victim != null) {
            gameState.players.map { player ->
                if (player.id == victim.id) {
                    player.copy(
                        isAlive = false,
                        isRoleRevealed = settings.revealRolesOnDeath
                    )
                } else player
            }
        } else {
            gameState.players
        }

        // Generate morning story
        val story = MafiaStoryGenerator.generateMorningStory(
            victim = victim?.character,
            wasSaved = wasSaved
        )

        gameState = gameState.copy(
            players = updatedPlayers,
            lastNightVictim = victim?.character?.displayName,
            lastNightSaved = wasSaved,
            lastNightVictimNotes = victimNotes,
            announcement = story
        )
    }

    private fun determinePredatorTarget(): String? {
        if (gameState.predatorVotes.isEmpty()) return null

        // Count votes
        val voteCounts = gameState.predatorVotes.values
            .groupingBy { it }
            .eachCount()

        // Get the target with most votes
        val maxVotes = voteCounts.values.maxOrNull() ?: return null
        val topTargets = voteCounts.filterValues { it == maxVotes }.keys.toList()

        // If tie, pick randomly. If no consensus, still pick one (first)
        return topTargets.randomOrNull()
    }

    private fun processVotes() {
        val nominatedId = gameState.nominatedPlayerId ?: return

        val guiltyVotes = gameState.votes.count { it.value }
        val innocentVotes = gameState.votes.count { !it.value }
        val totalVoters = gameState.alivePlayers.filter { it.id != nominatedId }.size

        val isGuilty = guiltyVotes > innocentVotes

        if (isGuilty) {
            val eliminatedPlayer = gameState.getPlayerById(nominatedId)
            val updatedPlayers = gameState.players.map { player ->
                if (player.id == nominatedId) {
                    player.copy(
                        isAlive = false,
                        isRoleRevealed = settings.revealRolesOnDeath
                    )
                } else player
            }

            val story = eliminatedPlayer?.let {
                MafiaStoryGenerator.generateEliminationStory(it.character)
            } ?: ""

            // Capture the eliminated player's notes for display
            val victimNotes = eliminatedPlayer?.notes?.takeIf { it.isNotBlank() }
            val victimName = eliminatedPlayer?.character?.displayName

            gameState = gameState.copy(
                players = updatedPlayers,
                announcement = story,
                lastDayVictim = victimName,
                lastDayVictimNotes = victimNotes
            )
        } else {
            gameState = gameState.copy(
                announcement = "The ${gameState.getPlayerById(nominatedId)?.character?.displayName} has been spared! The vote did not reach a majority.",
                lastDayVictim = null,
                lastDayVictimNotes = null
            )
        }
    }

    private fun checkWinCondition(): Boolean {
        val alivePredators = gameState.alivePredators.size
        val aliveFlock = gameState.aliveFlock.size

        return when {
            alivePredators == 0 -> {
                // Flock wins!
                gameState = gameState.copy(
                    winningTeam = MafiaTeam.FLOCK,
                    announcement = MafiaStoryGenerator.generateVictoryStory(MafiaTeam.FLOCK)
                )
                true
            }
            alivePredators >= aliveFlock -> {
                // Predators win!
                gameState = gameState.copy(
                    winningTeam = MafiaTeam.PREDATOR,
                    announcement = MafiaStoryGenerator.generateVictoryStory(MafiaTeam.PREDATOR)
                )
                true
            }
            else -> false
        }
    }

    // --- State Conversion ---

    /**
     * Convert internal MafiaGameState to network GameState.
     * The full game state is serialized into metadata for the client to parse.
     */
    private fun toNetworkState(): GameState {
        val metadata = buildMap {
            put("gameType", "mafia")
            put("phase", gameState.phase.name)
            put("dayNumber", gameState.dayNumber.toString())
            put("mafiaState", json.encodeToString(gameState))
        }

        return GameState(
            promptText = gameState.announcement ?: getPhasePrompt(),
            promptType = gameState.phase.name,
            playerNames = gameState.players.map { it.character.displayName },
            isGameOver = gameState.phase == MafiaPhase.GAME_OVER,
            gameOverReason = gameState.winningTeam?.name,
            metadata = metadata
        )
    }

    private fun getPhasePrompt(): String {
        return when (gameState.phase) {
            MafiaPhase.ROLE_ASSIGNMENT -> "Check your phone to see your secret role!"
            MafiaPhase.NIGHT -> "Night falls on the jungle... The predators are hunting."
            MafiaPhase.MORNING_ANNOUNCEMENT -> gameState.announcement ?: "The sun rises..."
            MafiaPhase.DAY_DISCUSSION -> "Discuss among yourselves. Who is the predator?"
            MafiaPhase.DAY_VOTING -> "Vote! Is ${gameState.getPlayerById(gameState.nominatedPlayerId ?: "")?.character?.displayName ?: "the accused"} guilty or innocent?"
            MafiaPhase.TRIAL_RESULT -> gameState.announcement ?: "The verdict is in..."
            MafiaPhase.GAME_OVER -> gameState.announcement ?: "Game Over!"
        }
    }

    companion object {
        /**
         * Parse MafiaGameState from network GameState metadata
         */
        fun parseState(state: GameState): MafiaGameState? {
            val mafiaStateJson = state.metadata["mafiaState"] ?: return null
            return try {
                Json.decodeFromString<MafiaGameState>(mafiaStateJson)
            } catch (e: Exception) {
                null
            }
        }
    }
}

/**
 * Action constants for Mafia game mode
 */
object MafiaActions {
    const val READY = "mafia_ready"
    const val ADVANCE_PHASE = "mafia_advance"
    const val PREDATOR_VOTE = "mafia_predator_vote"
    const val SEER_INVESTIGATE = "mafia_seer_investigate"
    const val MEDIC_PROTECT = "mafia_medic_protect"
    const val NOMINATE = "mafia_nominate"
    const val VOTE_GUILTY = "mafia_vote_guilty"
    const val VOTE_INNOCENT = "mafia_vote_innocent"
    const val UPDATE_NOTES = "mafia_update_notes"
}
