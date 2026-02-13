package com.kelson.toucan.domain.models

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
    val promptCount: Int
)

data class DeckCollection(
    val id: String,
    val name: String,
    val description: String,
    val decks: List<DeckInfo>,
    val isFree: Boolean = false,
    val icon: DrawableResource,
    val visibleInMenu: Boolean = true,
)
