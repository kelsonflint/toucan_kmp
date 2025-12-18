package com.kelson.toucan.domain.models

data class TriviaQuestion(
    val question: String,
    val answer: String,
    val points: Int
)

data class TriviaCategory(
    val name: String,
    val questions: List<TriviaQuestion> // Should be 5 questions: 100, 200, 300, 400, 500 points
)

data class TriviaDeck(
    val id: String,
    val name: String,
    val description: String,
    val categories: List<TriviaCategory> // Should be 5-6 categories
)

data class Team(
    val name: String,
    val players: List<String>,
    val score: Int = 0
)
