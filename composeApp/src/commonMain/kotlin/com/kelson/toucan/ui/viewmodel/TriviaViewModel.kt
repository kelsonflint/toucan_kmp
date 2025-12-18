package com.kelson.toucan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelson.toucan.data.TriviaRepository
import com.kelson.toucan.domain.models.Team
import com.kelson.toucan.domain.models.TriviaCategory
import com.kelson.toucan.domain.models.TriviaDeck
import com.kelson.toucan.domain.models.TriviaQuestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BoardCell(
    val categoryIndex: Int,
    val questionIndex: Int,
    val points: Int,
    val isAnswered: Boolean = false
)

sealed class TriviaUiState {
    data object Loading : TriviaUiState()
    data object TeamSetup : TriviaUiState()
    data class GetReady(
        val team1: Team,
        val team2: Team
    ) : TriviaUiState()
    data class SelectingQuestion(
        val categories: List<TriviaCategory>,
        val board: List<List<BoardCell>>,
        val team1: Team,
        val team2: Team,
        val currentTeamIndex: Int, // 0 or 1
        val questionsRemaining: Int
    ) : TriviaUiState()
    data class ShowingQuestion(
        val question: TriviaQuestion,
        val categoryName: String,
        val team1: Team,
        val team2: Team,
        val answeringTeamIndex: Int
    ) : TriviaUiState()
    data class RevealingAnswer(
        val question: TriviaQuestion,
        val categoryName: String,
        val team1: Team,
        val team2: Team,
        val answeringTeamIndex: Int
    ) : TriviaUiState()
    data class GameOver(
        val team1: Team,
        val team2: Team,
        val winnerIndex: Int? // null if tie, 0 or 1 otherwise
    ) : TriviaUiState()
    data class Error(val message: String) : TriviaUiState()
}

class TriviaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<TriviaUiState>(TriviaUiState.Loading)
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    private val repository = TriviaRepository()
    private var deck: TriviaDeck? = null
    private var allPlayers: List<String> = emptyList()
    private var team1: Team = Team("Team 1", emptyList())
    private var team2: Team = Team("Team 2", emptyList())
    private var currentTeamIndex: Int = 0
    private var board: MutableList<MutableList<BoardCell>> = mutableListOf()
    private var currentQuestion: TriviaQuestion? = null
    private var currentCategoryName: String = ""
    private var currentCategoryIndex: Int = 0
    private var currentQuestionIndex: Int = 0

    fun initialize(deckId: String, players: List<String>) {
        allPlayers = players
        _uiState.value = TriviaUiState.Loading

        viewModelScope.launch {
            try {
                deck = repository.loadTriviaDeck(deckId)
                _uiState.value = TriviaUiState.TeamSetup
            } catch (e: Exception) {
                _uiState.value = TriviaUiState.Error("Failed to load trivia deck: ${e.message}")
            }
        }
    }

    fun setupTeams(team1Players: List<String>, team2Players: List<String>, team1Name: String = "Team 1", team2Name: String = "Team 2") {
        team1 = Team(team1Name, team1Players)
        team2 = Team(team2Name, team2Players)

        // Initialize the board
        val categories = deck?.categories ?: return
        board = categories.mapIndexed { catIndex, category ->
            category.questions.mapIndexed { qIndex, question ->
                BoardCell(
                    categoryIndex = catIndex,
                    questionIndex = qIndex,
                    points = question.points
                )
            }.toMutableList()
        }.toMutableList()

        currentTeamIndex = 0 // Team 1 starts

        _uiState.value = TriviaUiState.GetReady(team1, team2)
    }

    fun startGame() {
        showBoard()
    }

    private fun showBoard() {
        val categories = deck?.categories ?: return
        val questionsRemaining = board.flatten().count { !it.isAnswered }

        _uiState.value = TriviaUiState.SelectingQuestion(
            categories = categories,
            board = board,
            team1 = team1,
            team2 = team2,
            currentTeamIndex = currentTeamIndex,
            questionsRemaining = questionsRemaining
        )
    }

    fun selectQuestion(categoryIndex: Int, questionIndex: Int) {
        val categories = deck?.categories ?: return
        val category = categories.getOrNull(categoryIndex) ?: return
        val question = category.questions.getOrNull(questionIndex) ?: return

        // Mark as answered
        board[categoryIndex][questionIndex] = board[categoryIndex][questionIndex].copy(isAnswered = true)

        currentQuestion = question
        currentCategoryName = category.name
        currentCategoryIndex = categoryIndex
        currentQuestionIndex = questionIndex

        _uiState.value = TriviaUiState.ShowingQuestion(
            question = question,
            categoryName = category.name,
            team1 = team1,
            team2 = team2,
            answeringTeamIndex = currentTeamIndex
        )
    }

    fun revealAnswer() {
        val question = currentQuestion ?: return

        _uiState.value = TriviaUiState.RevealingAnswer(
            question = question,
            categoryName = currentCategoryName,
            team1 = team1,
            team2 = team2,
            answeringTeamIndex = currentTeamIndex
        )
    }

    /**
     * Mark which team answered correctly, or null if nobody got it right.
     * @param winningTeamIndex 0 for team1, 1 for team2, null if nobody got it right
     */
    fun markAnswer(winningTeamIndex: Int?) {
        val question = currentQuestion ?: return

        when (winningTeamIndex) {
            0 -> {
                team1 = team1.copy(score = team1.score + question.points)
                currentTeamIndex = 0 // Team 1 picks next
            }
            1 -> {
                team2 = team2.copy(score = team2.score + question.points)
                currentTeamIndex = 1 // Team 2 picks next
            }
            null -> {
                // Nobody got it right, switch to the other team
                currentTeamIndex = if (currentTeamIndex == 0) 1 else 0
            }
        }

        // Check if game is over
        val questionsRemaining = board.flatten().count { !it.isAnswered }
        if (questionsRemaining == 0) {
            val winnerIndex = when {
                team1.score > team2.score -> 0
                team2.score > team1.score -> 1
                else -> null // Tie
            }
            _uiState.value = TriviaUiState.GameOver(team1, team2, winnerIndex)
        } else {
            showBoard()
        }
    }

    fun resetGame() {
        // Reset board
        val categories = deck?.categories ?: return
        board = categories.mapIndexed { catIndex, category ->
            category.questions.mapIndexed { qIndex, question ->
                BoardCell(
                    categoryIndex = catIndex,
                    questionIndex = qIndex,
                    points = question.points
                )
            }.toMutableList()
        }.toMutableList()

        // Reset scores
        team1 = team1.copy(score = 0)
        team2 = team2.copy(score = 0)
        currentTeamIndex = 0

        _uiState.value = TriviaUiState.GetReady(team1, team2)
    }
}
