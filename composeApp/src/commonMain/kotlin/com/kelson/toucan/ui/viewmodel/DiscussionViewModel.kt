package com.kelson.toucan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.models.Prompt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DiscussionUiState {
    data object Loading : DiscussionUiState()
    data object GetReady : DiscussionUiState()
    data class SelectingTopic(
        val topics: List<String>,
        val topicsRemaining: Int
    ) : DiscussionUiState()
    data class ViewingTopic(
        val topic: String,
        val topicsRemaining: Int
    ) : DiscussionUiState()
    data object GameOver : DiscussionUiState()
    data class Error(val message: String) : DiscussionUiState()
}

class DiscussionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<DiscussionUiState>(DiscussionUiState.Loading)
    val uiState: StateFlow<DiscussionUiState> = _uiState.asStateFlow()

    private val repository = DeckRepository()
    private var allPrompts: MutableList<Prompt> = mutableListOf()
    private var usedPrompts: MutableSet<String> = mutableSetOf()
    private var promptsPerGame = 15 // 15 rounds of 3 = 45 prompts total shown

    fun initialize(deckId: String) {
        _uiState.value = DiscussionUiState.Loading

        viewModelScope.launch {
            try {
                val deck = repository.loadDeck(GameMode.ToucanDiscuss, deckId)
                allPrompts = deck.prompts.shuffled().toMutableList()
                usedPrompts.clear()
                _uiState.value = DiscussionUiState.GetReady
            } catch (e: Exception) {
                _uiState.value = DiscussionUiState.Error("Failed to load deck: ${e.message}")
            }
        }
    }

    fun startGame() {
        showNextThreeTopics()
    }

    private fun showNextThreeTopics() {
        val availablePrompts = allPrompts.filter { it.text !in usedPrompts }

        if (availablePrompts.size < 3) {
            _uiState.value = DiscussionUiState.GameOver
            return
        }

        val nextThree = availablePrompts.shuffled().take(3).map { it.text }
        val roundsRemaining = (availablePrompts.size - 3) / 3

        _uiState.value = DiscussionUiState.SelectingTopic(
            topics = nextThree,
            topicsRemaining = roundsRemaining
        )
    }

    fun selectTopic(index: Int) {
        val currentState = _uiState.value
        if (currentState !is DiscussionUiState.SelectingTopic) return

        val selectedTopic = currentState.topics.getOrNull(index) ?: return

        // Mark all shown topics as used to prevent repeats
        currentState.topics.forEach { usedPrompts.add(it) }

        _uiState.value = DiscussionUiState.ViewingTopic(
            topic = selectedTopic,
            topicsRemaining = currentState.topicsRemaining
        )
    }

    fun nextRound() {
        showNextThreeTopics()
    }

    fun resetGame() {
        usedPrompts.clear()
        allPrompts = allPrompts.shuffled().toMutableList()
        showNextThreeTopics()
    }
}
