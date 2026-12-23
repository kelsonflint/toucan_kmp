package com.kelson.toucan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.domain.models.CharadesPrompt
import com.kelson.toucan.domain.models.CharadesRoundResult
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.sensor.TiltDirection
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CharadesUiState {
    data object Loading : CharadesUiState()
    data object GetReady : CharadesUiState()
    data class GetReadyCountdown(val secondsRemaining: Int) : CharadesUiState()
    data class Playing(
        val currentPrompt: String,
        val timeRemaining: Int,
        val promptIndex: Int
    ) : CharadesUiState()
    data class Correct(val prompt: String) : CharadesUiState()
    data class Skipped(val prompt: String) : CharadesUiState()
    data class RoundOver(val result: CharadesRoundResult) : CharadesUiState()
    data class Error(val message: String) : CharadesUiState()
}

/**
 * ViewModel for ToucanCharades (Act Tou) game mode.
 *
 * ## Singleton Pattern
 *
 * Uses singleton to survive app backgrounding and screen off events.
 * Preserves active game round, timer state, and scores.
 *
 * **Lifecycle:**
 * - Created on first access via `getInstance()`
 * - Survives activity recreation and backgrounding
 * - Reset via `resetInstance()` when user explicitly exits
 *
 * See docs/architecture/state-persistence.md for details.
 */
class CharadesViewModel : ViewModel() {

    companion object {
        const val ROUND_DURATION_SECONDS = 90
        const val FEEDBACK_DELAY_MS = 800L
        const val GET_READY_COUNTDOWN_SECONDS = 3
    }

    private val _uiState = MutableStateFlow<CharadesUiState>(CharadesUiState.Loading)
    val uiState: StateFlow<CharadesUiState> = _uiState.asStateFlow()

    private val repository = DeckRepository()
    private val settingsRepository = SettingsRepository.getInstance()
    private var allPrompts: List<String> = emptyList()
    private var prompts: MutableList<String> = mutableListOf()
    private var currentPromptIndex = 0
    private var roundResults: MutableList<CharadesPrompt> = mutableListOf()
    private var usedPromptsThisSession: MutableSet<String> = mutableSetOf()
    private var timerJob: Job? = null
    private var timeRemaining = ROUND_DURATION_SECONDS
    private var isProcessingTilt = false
    private var hasMarkedAsPlayed = false
    private var initializedDeckId: String? = null
    private var countdownJob: Job? = null

    fun initialize(deckId: String) {
        // The screen calls this from a LaunchedEffect, which re-runs after configuration or
        // lifecycle changes. Don't restart a game that is already loaded for this deck.
        if (initializedDeckId == deckId && _uiState.value !is CharadesUiState.Loading &&
            _uiState.value !is CharadesUiState.Error
        ) return
        initializedDeckId = deckId

        countdownJob?.cancel()
        timerJob?.cancel()
        isProcessingTilt = false
        _uiState.value = CharadesUiState.Loading
        currentPromptIndex = 0
        roundResults.clear()
        usedPromptsThisSession.clear()
        timeRemaining = ROUND_DURATION_SECONDS

        viewModelScope.launch {
            try {
                val deck = repository.loadDeck(GameMode.ToucanCharades, deckId)
                allPrompts = deck.prompts.map { it.text }
                prompts = allPrompts.shuffled().toMutableList()

                // Show "Get Ready" screen only if they haven't played before
                val hasPlayedBefore = settingsRepository.hasPlayedGameMode(GameMode.ToucanCharades)
                _uiState.value = if (hasPlayedBefore) {
                    // Skip instructions for returning players
                    CharadesUiState.GetReadyCountdown(GET_READY_COUNTDOWN_SECONDS)
                } else {
                    CharadesUiState.GetReady
                }

                // If skipping instructions, auto-start the countdown
                if (hasPlayedBefore) {
                    startCountdownAndRound()
                }
            } catch (e: Exception) {
                _uiState.value = CharadesUiState.Error("Failed to load deck: ${e.message}")
            }
        }
    }

    fun startRound() {
        if (prompts.isEmpty()) return

        // Don't reset currentPromptIndex - continue from where we left off
        roundResults.clear()
        timeRemaining = ROUND_DURATION_SECONDS
        isProcessingTilt = false

        // Start countdown before showing first prompt
        startCountdownAndRound()
    }

    private fun startCountdownAndRound() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (i in GET_READY_COUNTDOWN_SECONDS downTo 1) {
                _uiState.value = CharadesUiState.GetReadyCountdown(i)
                delay(1000)
            }
            showCurrentPrompt()
            startTimer()
        }
    }

    fun markAsPlayed() {
        if (!hasMarkedAsPlayed) {
            settingsRepository.markGameModePlayed(GameMode.ToucanCharades)
            hasMarkedAsPlayed = true
        }
    }

    private fun showCurrentPrompt() {
        if (currentPromptIndex < prompts.size && timeRemaining > 0) {
            _uiState.value = CharadesUiState.Playing(
                currentPrompt = prompts[currentPromptIndex],
                timeRemaining = timeRemaining,
                promptIndex = currentPromptIndex
            )
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timeRemaining > 0) {
                delay(1000)
                timeRemaining--

                val currentState = _uiState.value
                if (currentState is CharadesUiState.Playing) {
                    _uiState.value = currentState.copy(timeRemaining = timeRemaining)
                }
            }
            endRound()
        }
    }

    fun onTiltDetected(direction: TiltDirection) {
        // Ignore if not in playing state or already processing
        val currentState = _uiState.value
        if (currentState !is CharadesUiState.Playing || isProcessingTilt) return

        when (direction) {
            TiltDirection.TILTED_DOWN -> markCorrect()
            TiltDirection.TILTED_UP -> markSkipped()
            TiltDirection.NEUTRAL -> { /* Do nothing */ }
        }
    }

    private fun markCorrect() {
        if (isProcessingTilt) return
        val prompt = prompts.getOrNull(currentPromptIndex) ?: return
        isProcessingTilt = true
        roundResults.add(CharadesPrompt(prompt, wasCorrect = true))
        usedPromptsThisSession.add(prompt)

        _uiState.value = CharadesUiState.Correct(prompt)

        viewModelScope.launch {
            delay(FEEDBACK_DELAY_MS)
            moveToNextPrompt()
        }
    }

    private fun markSkipped() {
        if (isProcessingTilt) return
        val prompt = prompts.getOrNull(currentPromptIndex) ?: return
        isProcessingTilt = true
        roundResults.add(CharadesPrompt(prompt, wasCorrect = false))
        usedPromptsThisSession.add(prompt)

        _uiState.value = CharadesUiState.Skipped(prompt)

        viewModelScope.launch {
            delay(FEEDBACK_DELAY_MS)
            moveToNextPrompt()
        }
    }

    private fun moveToNextPrompt() {
        isProcessingTilt = false
        currentPromptIndex++

        if (currentPromptIndex >= prompts.size || timeRemaining <= 0) {
            endRound()
        } else {
            showCurrentPrompt()
        }
    }

    private fun endRound() {
        timerJob?.cancel()

        val result = CharadesRoundResult(
            prompts = roundResults.toList(),
            correctCount = roundResults.count { it.wasCorrect == true },
            skippedCount = roundResults.count { it.wasCorrect == false },
            totalAttempted = roundResults.size
        )

        _uiState.value = CharadesUiState.RoundOver(result)
    }

    fun playAgain() {
        // Check if we need more prompts for the next round
        val promptsNeeded = 30 // Estimated prompts per round (90 seconds)
        val remainingPrompts = prompts.size - currentPromptIndex

        if (remainingPrompts < promptsNeeded) {
            // Reshuffle entire deck and start fresh
            prompts = allPrompts.shuffled().toMutableList()
            currentPromptIndex = 0
            usedPromptsThisSession.clear()
        }
        // If we have enough remaining prompts, continue from where we left off

        startRound()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
