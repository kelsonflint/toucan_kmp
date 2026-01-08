package com.kelson.toucan.data

import com.kelson.toucan.domain.models.DeckInfo
import com.kelson.toucan.domain.models.FunnyBirdsPrompt
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import toucan.composeapp.generated.resources.Res

@Serializable
data class FunnyBirdsDeckJson(
    val id: String,
    val name: String,
    val description: String,
    val prompts: List<FunnyBirdsPromptJson>
)

@Serializable
data class FunnyBirdsPromptJson(
    val text: String,
    val isBlank: Boolean = false
)

class FunnyBirdsRepository {
    private val json = Json { ignoreUnknownKeys = true }

    private val funnyBirdsDecks = listOf(
        DeckInfo("party_classics", "Party Classics", "Classic prompts for hilarious answers", 40),
        DeckInfo("would_you_rather", "Would You Rather", "Ridiculous scenarios to debate", 40),
        DeckInfo("fill_in_blank", "Fill in the Blank", "Complete the sentence creatively", 40)
    )

    fun getAvailableDecks(): List<DeckInfo> = funnyBirdsDecks

    @OptIn(ExperimentalResourceApi::class)
    suspend fun loadDeck(deckId: String): List<FunnyBirdsPrompt> {
        val jsonString = Res.readBytes("files/decks/funny_birds/$deckId.json").decodeToString()
        val deckJson = json.decodeFromString<FunnyBirdsDeckJson>(jsonString)
        return deckJson.prompts.mapIndexed { index, promptJson ->
            FunnyBirdsPrompt(
                id = "prompt_$index",
                text = promptJson.text,
                isBlank = promptJson.isBlank
            )
        }
    }
}
