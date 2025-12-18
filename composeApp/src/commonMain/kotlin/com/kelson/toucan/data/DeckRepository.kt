package com.kelson.toucan.data

import com.kelson.toucan.domain.models.*
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import toucan.composeapp.generated.resources.Res

class TriviaRepository {
    private val json = Json { ignoreUnknownKeys = true }

    private val triviaDecks = listOf(
        DeckInfo("general_knowledge", "General Knowledge", "A mix of topics for everyone", 150),
        DeckInfo("pop_culture", "Pop Culture", "Movies, music, celebrities, and trends", 150),
        DeckInfo("science_nature", "Science & Nature", "Test your knowledge of the world around us", 150)
    )

    fun getAvailableDecks(): List<DeckInfo> = triviaDecks

    @OptIn(ExperimentalResourceApi::class)
    suspend fun loadTriviaDeck(deckId: String): TriviaDeck {
        val jsonString = Res.readBytes("files/decks/toucan_trivia/$deckId.json").decodeToString()
        val deckJson = json.decodeFromString<TriviaDeckJson>(jsonString)
        return deckJson.toDomain()
    }

    private fun TriviaDeckJson.toDomain(): TriviaDeck {
        return TriviaDeck(
            id = id,
            name = name,
            description = description,
            categories = categories.map { it.toDomain() }
        )
    }

    private fun TriviaCategoryJson.toDomain(): TriviaCategory {
        return TriviaCategory(
            name = name,
            questions = questions.map { it.toDomain() }
        )
    }

    private fun TriviaQuestionJson.toDomain(): TriviaQuestion {
        return TriviaQuestion(
            question = question,
            answer = answer,
            points = points
        )
    }
}

class DeckRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private val decksByMode = mapOf(
        GameMode.ToucanDrink to listOf(
            DeckInfo("getting_started", "Getting Started", "A well-rounded set of party prompts to get the fun going", 100),
            DeckInfo("bar_night", "Bar Night", "Perfect for a casual night out with friends at the bar", 97),
            DeckInfo("getting_crazy", "Getting Crazy", "Turn up the heat with daring challenges", 67),
            DeckInfo("dinner_party", "Dinner Party", "Sophisticated prompts for an elegant evening with friends", 90),
            DeckInfo("spicy", "Spicy", "Challenges for the bold", 97),
            DeckInfo("bro_down", "Bro Down", "Epic challenges for the boys. No holds barred.", 30),
            DeckInfo("minigames_madness", "Minigames Madness", "Rapid-fire minigames to keep everyone on their toes!", 25)
        ),
        GameMode.ItTakesTou to listOf(
            DeckInfo("getting_closer", "Getting Closer", "Light questions to warm up and get to know each other", 50),
            DeckInfo("deep_dive", "Deep Dive", "Thought-provoking questions for meaningful connection", 50),
            DeckInfo("heart_to_heart", "Heart to Heart", "Intimate questions for couples or close friends", 50)
        ),
        GameMode.ToucanDiscuss to listOf(
            DeckInfo("philosophy", "Philosophy", "Deep questions about life, existence, and meaning", 50),
            DeckInfo("would_you_rather", "Would You Rather", "Tough choices that spark debate", 50),
            DeckInfo("hot_takes", "Hot Takes", "Controversial opinions to discuss respectfully", 50)
        ),
        GameMode.ToucanCharades to listOf(
            DeckInfo("movies", "Movies", "Popular films to act out", 100),
            DeckInfo("celebrities", "Celebrities", "Famous people to impersonate", 100),
            DeckInfo("actions", "Actions", "Fun activities and scenarios", 100),
            DeckInfo("animals", "Animals", "Creatures big and small to act out", 100),
            DeckInfo("food", "Food", "Delicious dishes and ingredients to act out", 100),
            DeckInfo("girls_night", "Girls Night", "Perfect for a fun night with the besties", 100)
        ),
        GameMode.ToucanTrivia to listOf(
            DeckInfo("general_knowledge", "General Knowledge", "A mix of topics for everyone", 30),
            DeckInfo("pop_culture", "Pop Culture", "Movies, music, celebrities, and trends", 30),
            DeckInfo("science_nature", "Science & Nature", "Test your knowledge of the world around us", 30)
        )
    )

    fun getAvailableDecks(gameMode: GameMode): List<DeckInfo> =
        decksByMode[gameMode] ?: emptyList()

    @Deprecated("Use getAvailableDecks(gameMode) instead")
    fun getAvailableDecks(): List<DeckInfo> = getAvailableDecks(GameMode.ToucanDrink)

    @OptIn(ExperimentalResourceApi::class)
    suspend fun loadDeck(gameMode: GameMode, deckId: String): PromptDeck {
        val jsonString = Res.readBytes("files/decks/${gameMode.id}/$deckId.json").decodeToString()
        val deckJson = json.decodeFromString<DeckJson>(jsonString)
        return deckJson.toDomain()
    }

    @Deprecated("Use loadDeck(gameMode, deckId) instead")
    @OptIn(ExperimentalResourceApi::class)
    suspend fun loadDeck(deckId: String): PromptDeck {
        return loadDeck(GameMode.ToucanDrink, deckId)
    }

    private fun DeckJson.toDomain(): PromptDeck {
        return PromptDeck(
            id = id,
            name = name,
            description = description,
            prompts = prompts.map { it.toDomain() }
        )
    }

    private fun PromptJson.toDomain(): Prompt {
        return when (type.lowercase()) {
            "normal" -> NormalPrompt(text = text, numTargets = numTargets)
            "minigame", "game" -> MinigamePrompt(text = text, numTargets = numTargets, secondary = secondary)
            "virus" -> VirusPrompt(text = text, numTargets = numTargets, secondary = secondary ?: "The effect has ended!")
            "bottoms up" -> BottomsUpPrompt(text = text, numTargets = numTargets)
            "punishment" -> PunishmentPrompt(text = text, numTargets = numTargets)
            "spicy" -> SpicyPrompt(text = text, numTargets = numTargets)
            else -> NormalPrompt(text = text, numTargets = numTargets)
        }
    }
}
