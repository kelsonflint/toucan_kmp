package com.kelson.toucan.domain.models

enum class PromptType {
    Normal,
    Minigame,
    Virus,
    Spotlight,     // Hot seat, theatrical attention
    Challenge,     // Competitive head-to-head
    WildCard,      // Unpredictable surprises
    Punishment,    // TODO: Migrate to Challenge
    Spicy          // TODO: Migrate to Spotlight
}
