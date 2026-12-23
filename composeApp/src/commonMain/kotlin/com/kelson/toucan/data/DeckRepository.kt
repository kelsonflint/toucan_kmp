package com.kelson.toucan.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ThumbUp
import com.kelson.toucan.domain.models.DeckCollection
import com.kelson.toucan.domain.models.DeckInfo
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.models.NormalPrompt
import com.kelson.toucan.domain.models.MinigamePrompt
import com.kelson.toucan.domain.models.VirusPrompt
import com.kelson.toucan.domain.models.SpotlightPrompt
import com.kelson.toucan.domain.models.ChallengePrompt
import com.kelson.toucan.domain.models.WildCardPrompt
import com.kelson.toucan.domain.models.PunishmentPrompt
import com.kelson.toucan.domain.models.SpicyPrompt
import com.kelson.toucan.domain.models.Prompt
import com.kelson.toucan.domain.models.PromptDeck
import com.kelson.toucan.domain.models.TriviaCategory
import com.kelson.toucan.domain.models.TriviaDeck
import com.kelson.toucan.domain.models.TriviaQuestion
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
    private val toucanPartyCollections = listOf(
        // Free essentials - family-friendly party fun
        DeckCollection(
            id = "party_essentials",
            name = "Party Essentials",
            description = "Family-friendly fun to get the party started",
            accentColor = Color(0xFF42A5F5),
            vectorIcon = Icons.Filled.Celebration,
            decks = listOf(
                DeckInfo("get_started", "Get Started", "Perfect for breaking the ice! Fun challenges and silly dares to get everyone laughing.", 40),
                DeckInfo("icebreakers", "Icebreakers", "Perfect for new friends or getting to know each other better!", 25),
                DeckInfo("silly_challenges", "Silly Challenges", "Ridiculous dares and hilarious challenges that'll have everyone in stitches!", 30),
                DeckInfo("minigames_madness", "Minigames Madness", "Rapid-fire minigames to keep everyone on their toes. Great for any crowd.", 31)
            ),
            isFree = true,
        ),
        // Nostalgia nights - generic "penalty" wording, no alcohol references
        DeckCollection(
            id = "party_throwback",
            name = "Throwback Nights",
            description = "Nostalgia-packed prompts for the 80s, 90s, and 2000s",
            accentColor = Color(0xFFEC407A),
            vectorIcon = Icons.Filled.History,
            decks = listOf(
                DeckInfo("80s_vibes", "80s Vibes", "Big hair, neon lights, and totally radical challenges. Great for throwback nights.", 59),
                DeckInfo("90s_kids", "90s Kids", "Dial-up internet, boy bands, and Saturday morning cartoons. Perfect for nostalgia nights.", 59),
                DeckInfo("y2k_era", "Y2K Era", "MySpace, flip phones, and the early internet. Perfect for a throwback party.", 57)
            ),
            isFree = true,
        ),
        // Occasion decks for gatherings
        DeckCollection(
            id = "party_occasions",
            name = "Holidays & Gatherings",
            description = "Perfect for holiday parties and dinners with friends",
            accentColor = Color(0xFFFFA726),
            vectorIcon = Icons.Filled.CardGiftcard,
            decks = listOf(
                DeckInfo("halloween", "Halloween", "Spooky challenges and terrifying dares. Perfect for Halloween parties.", 34),
                DeckInfo("new_years_eve", "New Year's Eve", "Countdowns, resolutions, and midnight chaos. Perfect for ringing in the new year.", 28),
                DeckInfo("st_patricks_day", "St. Patrick's Day", "Get lucky with Irish-inspired challenges. Perfect for March 17th gatherings.", 27),
                DeckInfo("dinner_party", "Dinner Party", "Conversation starters and fun challenges for an elegant evening. Perfect for holiday dinners.", 83)
            ),
            isFree = true,
        ),
        // Adults-only flirty content. Premium. Playful, never explicit, no alcohol wording.
        DeckCollection(
            id = "party_bar_games",
            name = "Bar Games",
            description = "Table tricks and quiz rounds for a night out with friends",
            accentColor = Color(0xFF8D6E63),
            vectorIcon = Icons.Filled.Adjust,
            decks = listOf(
                DeckInfo("bar_table_tricks", "Table Tricks", "Coasters, napkins and coins. Quick skill challenges using whatever is on the table.", 30),
                DeckInfo("bar_quiz_rounds", "Quiz Night", "Rapid-fire trivia, word games and category rounds for the whole table.", 30)
            ),
            isFree = true,
        ),
        DeckCollection(
            id = "party_spicy",
            name = "Spicy Party",
            description = "Flirty, daring prompts for an adults-only night",
            accentColor = Color(0xFFEF5350),
            vectorIcon = Icons.Filled.LocalFireDepartment,
            decks = listOf(
                DeckInfo("party_spicy_flirty", "Flirty Fun", "Playful flirting, compliments, and cheeky pickup lines for an adults-only night.", 28),
                DeckInfo("party_spicy_confessions", "Confessions", "Crushes, dating stories, and who-is-most-likely questions. Spill it!", 35),
                DeckInfo("party_spicy_dares", "Daring", "Bold dares, staredowns, and a little hot-seat pressure. Always playful, never explicit.", 26)
            ),
        ),
        // Advanced multiplayer features (used by multiplayer lobbies, not shown as a menu collection)
        DeckCollection(
            id = "party_advanced",
            name = "Advanced Party",
            description = "Interactive voting, competitions, and secret missions",
            accentColor = Color(0xFF5C6BC0),
            decks = listOf(
                DeckInfo("spotlight_challenge", "Spotlight & Challenge", "Hot seat moments and competitive battles with voting!", 25),
                DeckInfo("wild_card_missions", "Wild Card: Missions", "Secret missions, hidden roles, and social deduction", 25)
            ),
            visibleInMenu = false,
        )
    )

//
//    private val toucanDrinkCollections = listOf(
//        DeckCollection(
//            id = "classics",
//            name = "Classics",
//            description = "The essential party starters - perfect for any occasion",
//            decks = listOf(
//                DeckInfo("get_started", "Get Started", "A well-rounded set of party prompts to get the fun going", 100),
//                DeckInfo("bar_night", "Bar Night", "Perfect for a casual night out with friends at the bar", 97),
//                DeckInfo("dinner_party", "Dinner Party", "Sophisticated prompts for an elegant evening with friends", 90),
//                DeckInfo("minigames_madness", "Minigames Madness", "Rapid-fire minigames to keep everyone on their toes!", 25)
//            ),
//            isFree = true,
//            icon = Res.drawable.shield
//        ),
//        DeckCollection(
//            id = "wild",
//            name = "Get Wild",
//            description = "Turn up the heat with daring challenges and bold dares",
//            decks = listOf(
//                DeckInfo("heating_up", "Heating Up", "Turn up the heat with daring challenges", 67),
//                DeckInfo("spicy", "Spicy", "Challenges for the bold", 97),
//                DeckInfo("bro_down", "Bro Down", "Epic challenges for the boys. No holds barred.", 30),
//            ),
//            icon = Res.drawable.fire_water,
//            visibleInMenu = false
//        ),
//        DeckCollection(
//            id = "throwback",
//            name = "Throwback",
//            description = "Journey through the decades with nostalgic challenges and retro references",
//            decks = listOf(
//                DeckInfo("80s_vibes", "80s Vibes", "Big hair, neon lights, and totally radical challenges", 60),
//                DeckInfo("90s_kids", "90s Kids", "Dial-up internet, boy bands, and Saturday morning cartoons", 60),
//                DeckInfo("y2k_era", "Y2K Era", "MySpace, flip phones, and the golden age of early internet", 60)
//            ),
//            icon = Res.drawable.chalice
//        ),
//        DeckCollection(
//            id = "holidays",
//            name = "Holidays",
//            description = "Seasonal fun for your favorite celebrations",
//            decks = listOf(
//                DeckInfo("new_years_eve", "New Year's Eve", "Ring in the new year with champagne-fueled chaos", 40),
//                DeckInfo("halloween", "Halloween", "Spooky drinks and terrifying dares await", 40),
//                DeckInfo("st_patricks_day", "St. Patrick's Day", "Get lucky with these Irish-inspired drinking challenges", 40)
//            ),
//            icon = Res.drawable.chalice
//        )
//    )

    private val itTakesTouCollections = listOf(
        // Free starter collection - Connection Journey with progression
        DeckCollection(
            id = "itt_getting_started",
            name = "Getting Started",
            description = "Perfect for new friendships or reconnecting with old friends",
            decks = listOf(
                DeckInfo("the_basics", "The Basics", "Simple questions to learn the fundamentals about each other", 40, level = 1),
                DeckInfo("getting_closer", "Getting Closer", "Light questions to warm up and get to know each other", 50, level = 2),
                DeckInfo("deep_dive", "Deep Dive", "Thought-provoking questions for meaningful connection", 50, level = 3)
            ),
            isFree = true,
            hasProgression = true,
            journeyDescription = "Perfect for new friendships or reconnecting with old friends"
        ),
        // Perspective collection - Expanding worldviews (space-themed backgrounds)
        DeckCollection(
            id = "itt_perspective",
            name = "Perspective",
            description = "Expand your worldview from everyday moments to infinite possibilities",
            decks = listOf(
                DeckInfo("stardust", "Stardust", "Find wonder in the small moments and everyday beauty", 50, level = 1),
                DeckInfo("new_horizons", "New Horizons", "Discover different perspectives and explore new ideas", 50, level = 2),
                DeckInfo("infinite", "Infinite", "Contemplate the big picture and vast possibilities of life", 50, level = 3)
            ),
            isFree = true,
            hasProgression = true,
            journeyDescription = "Expand your worldview from everyday moments to infinite possibilities"
        ),
        // Couples collection - Connection Journey (4 levels, with intimacy finale)
        DeckCollection(
            id = "itt_couples",
            name = "Couples",
            description = "For date nights and quality time with your partner",
            decks = listOf(
                DeckInfo("date_night", "Date Night", "Playful and flirty questions for a fun date", 50, level = 1),
                DeckInfo("heart_to_heart", "Heart to Heart", "Intimate questions for couples growing closer", 50, level = 2),
                DeckInfo("relationship_check_in", "Relationship Check-In", "Healthy communication prompts for couples", 50, level = 3),
                DeckInfo("spicy", "Intimacy", "Deep intimate questions for adventurous couples", 50, level = 4)
            ),
            hasProgression = true,
            journeyDescription = "For date nights and quality time with your partner"
        ),
        // Growth & Reflection collection - Connection Journey with progression
        DeckCollection(
            id = "itt_growth",
            name = "Self-Discovery",
            description = "Perfect for deep conversations about life, growth, and what matters most",
            journeyDescription = "Perfect for deep conversations about life, growth, and what matters most",
            decks = listOf(
                DeckInfo("life_lessons", "Life Lessons", "Share wisdom and experiences that shaped you", 50, level = 1),
                DeckInfo("dreams_goals", "Dreams & Goals", "Explore ambitions and visions for the future", 50, level = 2),
                DeckInfo("gratitude", "Gratitude & Presence", "Appreciate the present and find joy in the little things", 50, level = 3)
            ),
            hasProgression = true
        ),
        // Friends & Groups collection - Connection Journey
        DeckCollection(
            id = "itt_friends_groups",
            name = "Friends & Groups",
            description = "Great for game nights and group hangouts with your crew",
            decks = listOf(
                DeckInfo("hot_takes", "Hot Takes", "Spicy opinions that spark friendly debates", 50, level = 1),
                DeckInfo("never_have_i_ever", "Never Have I Ever", "Share stories and discover surprises about each other", 50, level = 2),
                DeckInfo("friendship_check_in", "Friendship Check-In", "Strengthen bonds by talking about the friendship itself", 50, level = 3)
            ),
            hasProgression = true,
            journeyDescription = "Great for game nights and group hangouts with your crew"
        ),

    )

    private val toucanCharadesCollections = listOf(
        DeckCollection(
            id = "charades_essentials",
            name = "Essentials",
            description = "The classic charades experience with universally fun categories",
            accentColor = Color(0xFF26A69A),
            vectorIcon = Icons.Filled.ThumbUp,
            decks = listOf(
                DeckInfo("movies", "Movies", "Popular films to act out", 200),
                DeckInfo("actions", "Actions", "Fun activities and scenarios", 196),
                DeckInfo("animals", "Animals", "Creatures big and small to act out", 232)
            ),
            isFree = true,
        ),
        DeckCollection(
            id = "charades_pop_culture",
            name = "Pop Culture",
            description = "Celebrity impressions and trendy references",
            accentColor = Color(0xFFAB47BC),
            vectorIcon = Icons.Filled.LiveTv,
            decks = listOf(
                DeckInfo("celebrities", "Celebrities", "Famous people to impersonate", 200),
                DeckInfo("tv_shows", "TV Shows", "Binge-worthy shows to act out", 243),
                DeckInfo("music_artists", "Music Artists", "Singers and bands to perform", 233)
            ),
        ),
        DeckCollection(
            id = "charades_fandom",
            name = "Fandom",
            description = "Superheroes, video games, and cartoon favorites for the superfans",
            accentColor = Color(0xFF7986CB),
            vectorIcon = Icons.Filled.Shield,
            decks = listOf(
                DeckInfo("superheroes_villains", "Superheroes & Villains", "Heroes and villains to strike a pose as", 145),
                DeckInfo("video_games", "Video Games", "Game characters and titles to act out", 182),
                DeckInfo("cartoon_characters", "Cartoon Characters", "Beloved animated characters to bring to life", 229)
            ),
            isFree = true,
        ),
        DeckCollection(
            id = "charades_themed",
            name = "Themed Nights",
            description = "Perfect packs for specific occasions and groups",
            accentColor = Color(0xFFFFB300),
            vectorIcon = Icons.Filled.Palette,
            decks = listOf(
                DeckInfo("food", "Food", "Delicious dishes and ingredients to act out", 224),
                DeckInfo("girls_night", "Girls Night", "Perfect for a fun night with the besties", 246),
            ),
        )
    )

    private val decksByMode = mapOf(
        // Premium collections are excluded here so a flat list can never bypass gating
        GameMode.ToucanParty to toucanPartyCollections.filter { it.visibleInMenu && it.isFree }.flatMap { it.decks },
        GameMode.ItTakesTou to itTakesTouCollections.flatMap { it.decks },
        GameMode.ToucanDiscuss to listOf(
            DeckInfo("philosophy", "Philosophy", "Deep questions about life, existence, and meaning", 50),
            DeckInfo("would_you_rather", "Would You Rather", "Tough choices that spark debate", 50),
            DeckInfo("hot_takes", "Hot Takes", "Controversial opinions to discuss respectfully", 50)
        ),
        GameMode.ToucanCharades to toucanCharadesCollections.flatMap { it.decks },
        GameMode.ToucanTrivia to listOf(
            DeckInfo("general_knowledge", "General Knowledge", "A mix of topics for everyone", 30),
            DeckInfo("pop_culture", "Pop Culture", "Movies, music, celebrities, and trends", 30),
            DeckInfo("science_nature", "Science & Nature", "Test your knowledge of the world around us", 30)
        ),
        GameMode.FunnyBirds to listOf(
            DeckInfo("party_classics", "Party Classics", "Classic prompts for hilarious answers", 40),
            DeckInfo("would_you_rather", "Would You Rather", "Ridiculous scenarios to debate", 40),
            DeckInfo("fill_in_blank", "Fill in the Blank", "Complete the sentence creatively", 40)
        )
    )

    fun getAvailableDecks(gameMode: GameMode): List<DeckInfo> =
        decksByMode[gameMode] ?: emptyList()

    fun getAvailableDeckCollections(gameMode: GameMode): List<DeckCollection>? =
        when (gameMode) {
            GameMode.ToucanParty -> toucanPartyCollections.filter { it.visibleInMenu }
            GameMode.ItTakesTou -> itTakesTouCollections.filter { it.visibleInMenu }
            GameMode.ToucanCharades -> toucanCharadesCollections.filter { it.visibleInMenu }
            else -> null
        }

    fun getAllCollections(): List<DeckCollection> =
        itTakesTouCollections + toucanCharadesCollections + toucanPartyCollections.filter { it.visibleInMenu }

    fun getCollectionById(collectionId: String): DeckCollection? =
        getAllCollections().find { it.id == collectionId }

    @Deprecated("Use getAvailableDecks(gameMode) instead")
    fun getAvailableDecks(): List<DeckInfo> = getAvailableDecks(GameMode.ToucanParty)

    @OptIn(ExperimentalResourceApi::class)
    suspend fun loadDeck(gameMode: GameMode, deckId: String): PromptDeck {
        val jsonString = Res.readBytes("files/decks/${gameMode.id}/$deckId.json").decodeToString()
        val deckJson = json.decodeFromString<DeckJson>(jsonString)
        return deckJson.toDomain()
    }

    @Deprecated("Use loadDeck(gameMode, deckId) instead")
    @OptIn(ExperimentalResourceApi::class)
    suspend fun loadDeck(deckId: String): PromptDeck {
        return loadDeck(GameMode.ToucanParty, deckId)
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
            "spotlight" -> SpotlightPrompt(text = text, numTargets = numTargets)
            "challenge" -> ChallengePrompt(text = text, numTargets = numTargets)
            "wild card", "wildcard" -> WildCardPrompt(text = text, numTargets = numTargets)
            "punishment" -> PunishmentPrompt(text = text, numTargets = numTargets)
            "spicy" -> SpicyPrompt(text = text, numTargets = numTargets)
            else -> NormalPrompt(text = text, numTargets = numTargets)
        }
    }
}
