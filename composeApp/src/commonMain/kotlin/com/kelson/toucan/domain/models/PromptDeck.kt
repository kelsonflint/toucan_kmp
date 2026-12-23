package com.kelson.toucan.domain.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.DrawableResource

data class PromptDeck(
    val id: String,
    val name: String,
    val description: String,
    val prompts: List<Prompt>
)

data class DeckInfo(
    val id: String,
    val name: String,
    val description: String,
    val promptCount: Int,
    val level: Int? = null  // Level number for Connection Journeys progression (1-based, null = no progression)
)

data class DeckCollection(
    val id: String,
    val name: String,
    val description: String,
    val decks: List<DeckInfo>,
    val isFree: Boolean = false,
    val icon: DrawableResource? = null,
    val accentColor: Color? = null,  // Tints the category header on the deck-select screen
    val vectorIcon: ImageVector? = null,  // Material icon shown beside the collection title (Toucan Party)
    val visibleInMenu: Boolean = true,
    val hasProgression: Boolean = false,  // True for Connection Journeys (It Takes Tou)
    val journeyDescription: String? = null  // Narrative description of the journey
) {
    /**
     * Get decks sorted by level (for Connection Journeys)
     */
    val decksByLevel: List<DeckInfo>
        get() = if (hasProgression) {
            decks.sortedBy { it.level ?: 0 }
        } else {
            decks
        }

    /**
     * Check if a deck is unlocked based on completed decks.
     * First deck always unlocked, subsequent decks require previous deck completion.
     */
    fun isDeckUnlocked(deckId: String, completedDeckIds: Set<String>): Boolean {
        if (!hasProgression) return true  // No progression = all unlocked

        val sortedDecks = decksByLevel
        val deckIndex = sortedDecks.indexOfFirst { it.id == deckId }
        if (deckIndex == -1) return false
        if (deckIndex == 0) return true  // First deck always unlocked

        // Check if previous deck is completed
        val previousDeck = sortedDecks[deckIndex - 1]
        return completedDeckIds.contains(previousDeck.id)
    }
}
