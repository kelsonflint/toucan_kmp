package com.kelson.toucan.data

import kotlinx.serialization.Serializable

@Serializable
data class TriviaDeckJson(
    val id: String,
    val name: String,
    val description: String,
    val categories: List<TriviaCategoryJson>
)

@Serializable
data class TriviaCategoryJson(
    val name: String,
    val questions: List<TriviaQuestionJson>
)

@Serializable
data class TriviaQuestionJson(
    val question: String,
    val answer: String,
    val points: Int
)
