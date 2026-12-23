package com.kelson.toucan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.domain.engine.ActiveVirus
import com.kelson.toucan.domain.engine.GameEngine
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.models.PromptDeck
import com.kelson.toucan.domain.models.PromptType
import com.kelson.toucan.ui.components.GameSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GameUiState {
    data object Loading : GameUiState()
    data class GetReady(val gameMode: GameMode) : GameUiState()
    data class Active(
        val promptText: String,
        val promptType: PromptType,
        val isVirusCure: Boolean = false,
        val activeViruses: List<ActiveVirus> = emptyList(),
        val playerNames: List<String> = emptyList()
    ) : GameUiState() {
        val hasActiveVirus: Boolean get() = activeViruses.isNotEmpty()
    }
    data object GameOver : GameUiState()
    data class Error(val message: String) : GameUiState()
}

/**
 * ViewModel for ToucanParty and ItTakesTou game modes.
 *
 * ## Singleton Pattern
 *
 * Uses singleton to survive app backgrounding and screen off events.
 * This prevents losing game progress when the activity is recreated.
 *
 * **Lifecycle:**
 * - Created on first access via `getInstance()`
 * - Survives activity recreation and backgrounding
 * - Reset via `resetInstance()` when user explicitly exits
 *
 * See docs/architecture/state-persistence.md for details.
 */
class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<GameUiState>(GameUiState.Loading)
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val repository = DeckRepository()
    private val settingsRepository = SettingsRepository.getInstance()
    private var gameEngine: GameEngine? = null
    private var currentDeck: PromptDeck? = null
    private var currentDeckId: String? = null
    private var currentPlayers: List<String> = emptyList()
    private var currentGameMode: GameMode = GameMode.ToucanParty
    private var enabledPromptTypes: Set<PromptType> = PromptType.entries.toSet()

    fun getPlayers(): List<String> = currentPlayers

    fun getEnabledPromptTypes(): Set<PromptType> = enabledPromptTypes

    fun getAvailablePromptTypes(): Set<PromptType> = gameEngine?.availablePromptTypes ?: emptySet()

    fun updateSettings(settings: GameSettings) {
        currentPlayers = settings.players
        enabledPromptTypes = settings.enabledPromptTypes
        val deck = currentDeck ?: return
        gameEngine = GameEngine(deck, currentPlayers, enabledPromptTypes)
        _uiState.value = GameUiState.GetReady(currentGameMode)
    }

    fun initialize(gameMode: GameMode, deckId: String, players: List<String>) {
        currentPlayers = players
        currentGameMode = gameMode
        currentDeckId = deckId
        _uiState.value = GameUiState.Loading

        viewModelScope.launch {
            try {
                val deck = repository.loadDeck(gameMode, deckId)
                currentDeck = deck
                gameEngine = GameEngine(deck, players)

                // Only show GetReady/tutorial if user hasn't played this mode before
                if (!settingsRepository.hasPlayedGameMode(gameMode)) {
                    _uiState.value = GameUiState.GetReady(gameMode)
                } else {
                    // Skip tutorial for returning players
                    startGame()
                }
            } catch (e: Exception) {
                _uiState.value = GameUiState.Error("Failed to load deck: ${e.message}")
            }
        }
    }

    fun startGame() {
        val engine = gameEngine ?: return

        try {
            val result = engine.startGame()

            // Mark this game mode as played (for first-time tutorial)
            settingsRepository.markGameModePlayed(currentGameMode)

            _uiState.value = GameUiState.Active(
                promptText = result.text,
                promptType = result.type,
                isVirusCure = result.isVirusCure,
                activeViruses = engine.getActiveViruses(),
                playerNames = result.playerNames
            )
        } catch (e: Exception) {
            _uiState.value = GameUiState.Error("Failed to start game: ${e.message}")
        }
    }

    fun nextPrompt() {
        val engine = gameEngine ?: return

        val result = engine.nextPrompt()
        if (result == null) {
            // Game is over - mark deck as completed for Connection Journeys (It Takes Tou)
            if (currentGameMode == GameMode.ItTakesTou) {
                currentDeckId?.let { deckId ->
                    settingsRepository.markDeckCompleted(deckId)
                }
            }
            _uiState.value = GameUiState.GameOver
        } else {
            _uiState.value = GameUiState.Active(
                promptText = result.text,
                promptType = result.type,
                isVirusCure = result.isVirusCure,
                activeViruses = engine.getActiveViruses(),
                playerNames = result.playerNames
            )
        }
    }

    fun resetGame() {
        val deck = currentDeck ?: return
        gameEngine = GameEngine(deck, currentPlayers)
        startGame()
    }
}
