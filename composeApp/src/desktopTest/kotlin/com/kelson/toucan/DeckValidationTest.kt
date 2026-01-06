package com.kelson.toucan

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

@Serializable
data class TestDeckJson(
    val id: String,
    val name: String,
    val description: String,
    val prompts: List<TestPromptJson>
)

@Serializable
data class TestPromptJson(
    val type: String,
    val text: String,
    val numTargets: Int = 0,
    val secondary: String? = null
)

@Serializable
data class TestTriviaDeckJson(
    val id: String,
    val name: String,
    val description: String,
    val categories: List<TestTriviaCategoryJson>
)

@Serializable
data class TestTriviaCategoryJson(
    val name: String,
    val questions: List<TestTriviaQuestionJson>
)

@Serializable
data class TestTriviaQuestionJson(
    val question: String,
    val answer: String,
    val points: Int
)

class DeckValidationTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val decksBasePath = "src/commonMain/composeResources/files/decks"

    private val validPromptTypes = setOf(
        "normal", "minigame", "game", "virus", "bottoms up", "punishment", "spicy"
    )

    private val validTriviaPointValues = setOf(100, 200, 300, 400, 500)

    // ==================== PROMPT DECK TESTS ====================

    @Test
    fun `all toucan_drink decks parse successfully`() {
        validatePromptDecksInFolder("toucan_drink")
    }

    @Test
    fun `all it_takes_tou decks parse successfully`() {
        validatePromptDecksInFolder("it_takes_tou")
    }

    @Test
    fun `all toucan_discuss decks parse successfully`() {
        validatePromptDecksInFolder("toucan_discuss")
    }

    @Test
    fun `all toucan_charades decks parse successfully`() {
        validatePromptDecksInFolder("toucan_charades")
    }

    @Test
    fun `all toucan_trivia decks parse successfully`() {
        validateTriviaDecksInFolder("toucan_trivia")
    }

    // ==================== PROMPT VALIDATION TESTS ====================

    @Test
    fun `all prompts have valid types`() {
        val errors = mutableListOf<String>()

        listOf("toucan_drink", "it_takes_tou", "toucan_discuss", "toucan_charades").forEach { folder ->
            getJsonFilesInFolder(folder).forEach { file ->
                try {
                    val deck = json.decodeFromString<TestDeckJson>(file.readText())
                    deck.prompts.forEachIndexed { index, prompt ->
                        if (prompt.type.lowercase() !in validPromptTypes) {
                            errors.add("${file.name}: prompt[$index] has invalid type '${prompt.type}'")
                        }
                    }
                } catch (e: Exception) {
                    errors.add("${file.name}: failed to parse - ${e.message}")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Invalid prompt types found:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `all prompts have non-empty text`() {
        val errors = mutableListOf<String>()

        listOf("toucan_drink", "it_takes_tou", "toucan_discuss", "toucan_charades").forEach { folder ->
            getJsonFilesInFolder(folder).forEach { file ->
                try {
                    val deck = json.decodeFromString<TestDeckJson>(file.readText())
                    deck.prompts.forEachIndexed { index, prompt ->
                        if (prompt.text.isBlank()) {
                            errors.add("${file.name}: prompt[$index] has empty text")
                        }
                    }
                } catch (e: Exception) {
                    errors.add("${file.name}: failed to parse - ${e.message}")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Empty prompt texts found:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `prompts with numTargets have correct placeholder count`() {
        val errors = mutableListOf<String>()

        listOf("toucan_drink", "it_takes_tou", "toucan_discuss").forEach { folder ->
            getJsonFilesInFolder(folder).forEach { file ->
                try {
                    val deck = json.decodeFromString<TestDeckJson>(file.readText())
                    deck.prompts.forEachIndexed { index, prompt ->
                        val placeholderCount = "%s".toRegex().findAll(prompt.text).count()
                        if (placeholderCount != prompt.numTargets) {
                            errors.add("${file.name}: prompt[$index] has numTargets=${prompt.numTargets} but $placeholderCount placeholders: \"${prompt.text.take(50)}...\"")
                        }
                    }
                } catch (e: Exception) {
                    errors.add("${file.name}: failed to parse - ${e.message}")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Placeholder count mismatches found:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `virus prompts have secondary text`() {
        val errors = mutableListOf<String>()

        listOf("toucan_drink", "it_takes_tou", "toucan_discuss").forEach { folder ->
            getJsonFilesInFolder(folder).forEach { file ->
                try {
                    val deck = json.decodeFromString<TestDeckJson>(file.readText())
                    deck.prompts.forEachIndexed { index, prompt ->
                        if (prompt.type.lowercase() == "virus" && prompt.secondary.isNullOrBlank()) {
                            errors.add("${file.name}: virus prompt[$index] missing secondary text: \"${prompt.text.take(50)}...\"")
                        }
                    }
                } catch (e: Exception) {
                    errors.add("${file.name}: failed to parse - ${e.message}")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Virus prompts missing secondary text:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `deck ids match filenames`() {
        val errors = mutableListOf<String>()

        listOf("toucan_drink", "it_takes_tou", "toucan_discuss", "toucan_charades").forEach { folder ->
            getJsonFilesInFolder(folder).forEach { file ->
                try {
                    val deck = json.decodeFromString<TestDeckJson>(file.readText())
                    val expectedId = file.nameWithoutExtension
                    if (deck.id != expectedId) {
                        errors.add("${file.name}: deck id '${deck.id}' doesn't match filename '$expectedId'")
                    }
                } catch (e: Exception) {
                    errors.add("${file.name}: failed to parse - ${e.message}")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Deck ID mismatches found:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `decks have non-empty names and descriptions`() {
        val errors = mutableListOf<String>()

        listOf("toucan_drink", "it_takes_tou", "toucan_discuss", "toucan_charades").forEach { folder ->
            getJsonFilesInFolder(folder).forEach { file ->
                try {
                    val deck = json.decodeFromString<TestDeckJson>(file.readText())
                    if (deck.name.isBlank()) {
                        errors.add("${file.name}: deck has empty name")
                    }
                    if (deck.description.isBlank()) {
                        errors.add("${file.name}: deck has empty description")
                    }
                } catch (e: Exception) {
                    errors.add("${file.name}: failed to parse - ${e.message}")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Decks with empty names/descriptions:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `decks have at least 10 prompts`() {
        val errors = mutableListOf<String>()

        listOf("toucan_drink", "it_takes_tou", "toucan_discuss", "toucan_charades").forEach { folder ->
            getJsonFilesInFolder(folder).forEach { file ->
                try {
                    val deck = json.decodeFromString<TestDeckJson>(file.readText())
                    if (deck.prompts.size < 10) {
                        errors.add("${file.name}: deck has only ${deck.prompts.size} prompts (minimum 10)")
                    }
                } catch (e: Exception) {
                    errors.add("${file.name}: failed to parse - ${e.message}")
                }
            }
        }

        if (errors.isNotEmpty()) {
            fail("Decks with too few prompts:\n${errors.joinToString("\n")}")
        }
    }

    // ==================== TRIVIA VALIDATION TESTS ====================

    @Test
    fun `trivia decks have exactly 6 categories`() {
        val errors = mutableListOf<String>()

        getJsonFilesInFolder("toucan_trivia").forEach { file ->
            try {
                val deck = json.decodeFromString<TestTriviaDeckJson>(file.readText())
                if (deck.categories.size != 6) {
                    errors.add("${file.name}: has ${deck.categories.size} categories (expected 6)")
                }
            } catch (e: Exception) {
                errors.add("${file.name}: failed to parse - ${e.message}")
            }
        }

        if (errors.isNotEmpty()) {
            fail("Trivia decks with wrong category count:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `trivia categories have exactly 5 questions`() {
        val errors = mutableListOf<String>()

        getJsonFilesInFolder("toucan_trivia").forEach { file ->
            try {
                val deck = json.decodeFromString<TestTriviaDeckJson>(file.readText())
                deck.categories.forEach { category ->
                    if (category.questions.size != 5) {
                        errors.add("${file.name}: category '${category.name}' has ${category.questions.size} questions (expected 5)")
                    }
                }
            } catch (e: Exception) {
                errors.add("${file.name}: failed to parse - ${e.message}")
            }
        }

        if (errors.isNotEmpty()) {
            fail("Trivia categories with wrong question count:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `trivia questions have valid point values`() {
        val errors = mutableListOf<String>()

        getJsonFilesInFolder("toucan_trivia").forEach { file ->
            try {
                val deck = json.decodeFromString<TestTriviaDeckJson>(file.readText())
                deck.categories.forEach { category ->
                    category.questions.forEach { question ->
                        if (question.points !in validTriviaPointValues) {
                            errors.add("${file.name}: category '${category.name}' has question with invalid points ${question.points}")
                        }
                    }
                }
            } catch (e: Exception) {
                errors.add("${file.name}: failed to parse - ${e.message}")
            }
        }

        if (errors.isNotEmpty()) {
            fail("Trivia questions with invalid points:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `trivia questions have all point values 100-500`() {
        val errors = mutableListOf<String>()

        getJsonFilesInFolder("toucan_trivia").forEach { file ->
            try {
                val deck = json.decodeFromString<TestTriviaDeckJson>(file.readText())
                deck.categories.forEach { category ->
                    val pointsInCategory = category.questions.map { it.points }.toSet()
                    val missingPoints = validTriviaPointValues - pointsInCategory
                    if (missingPoints.isNotEmpty()) {
                        errors.add("${file.name}: category '${category.name}' missing point values: $missingPoints")
                    }
                }
            } catch (e: Exception) {
                errors.add("${file.name}: failed to parse - ${e.message}")
            }
        }

        if (errors.isNotEmpty()) {
            fail("Trivia categories missing point values:\n${errors.joinToString("\n")}")
        }
    }

    @Test
    fun `trivia questions and answers are non-empty`() {
        val errors = mutableListOf<String>()

        getJsonFilesInFolder("toucan_trivia").forEach { file ->
            try {
                val deck = json.decodeFromString<TestTriviaDeckJson>(file.readText())
                deck.categories.forEach { category ->
                    category.questions.forEach { question ->
                        if (question.question.isBlank()) {
                            errors.add("${file.name}: category '${category.name}' has empty question")
                        }
                        if (question.answer.isBlank()) {
                            errors.add("${file.name}: category '${category.name}' has empty answer for '${question.question.take(30)}...'")
                        }
                    }
                }
            } catch (e: Exception) {
                errors.add("${file.name}: failed to parse - ${e.message}")
            }
        }

        if (errors.isNotEmpty()) {
            fail("Trivia questions with empty content:\n${errors.joinToString("\n")}")
        }
    }

    // ==================== HELPER METHODS ====================

    private fun getJsonFilesInFolder(folder: String): List<File> {
        val dir = File(decksBasePath, folder)
        if (!dir.exists()) {
            fail("Deck folder not found: ${dir.absolutePath}")
        }
        return dir.listFiles { file -> file.extension == "json" }?.toList() ?: emptyList()
    }

    private fun validatePromptDecksInFolder(folder: String) {
        val files = getJsonFilesInFolder(folder)
        assertTrue(files.isNotEmpty(), "No JSON files found in $folder")

        val errors = mutableListOf<String>()
        files.forEach { file ->
            try {
                val deck = json.decodeFromString<TestDeckJson>(file.readText())
                assertTrue(deck.prompts.isNotEmpty(), "${file.name}: deck has no prompts")
            } catch (e: Exception) {
                errors.add("${file.name}: ${e.message}")
            }
        }

        if (errors.isNotEmpty()) {
            fail("Failed to parse decks:\n${errors.joinToString("\n")}")
        }
    }

    private fun validateTriviaDecksInFolder(folder: String) {
        val files = getJsonFilesInFolder(folder)
        assertTrue(files.isNotEmpty(), "No JSON files found in $folder")

        val errors = mutableListOf<String>()
        files.forEach { file ->
            try {
                val deck = json.decodeFromString<TestTriviaDeckJson>(file.readText())
                assertTrue(deck.categories.isNotEmpty(), "${file.name}: deck has no categories")
            } catch (e: Exception) {
                errors.add("${file.name}: ${e.message}")
            }
        }

        if (errors.isNotEmpty()) {
            fail("Failed to parse trivia decks:\n${errors.joinToString("\n")}")
        }
    }
}
