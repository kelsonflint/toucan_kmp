package com.kelson.toucan.domain.models

sealed interface Prompt {
    val type: PromptType
    val numTargets: Int
    val text: String
}

data class NormalPrompt(
    override val text: String,
    override val numTargets: Int
) : Prompt {
    override val type: PromptType = PromptType.Normal
}

data class MinigamePrompt(
    override val text: String,
    override val numTargets: Int,
    val secondary: String? = null
) : Prompt {
    override val type: PromptType = PromptType.Minigame
}

data class VirusPrompt(
    override val text: String,
    override val numTargets: Int,
    val secondary: String
) : Prompt {
    override val type: PromptType = PromptType.Virus
}

/**
 * Spotlight - One player becomes center of attention
 * Simple: no extra fields needed for Phase 1
 */
data class SpotlightPrompt(
    override val text: String,
    override val numTargets: Int = 1
) : Prompt {
    override val type: PromptType = PromptType.Spotlight
}

/**
 * Challenge - Competitive head-to-head between players
 * Simple: no extra fields needed for Phase 1
 */
data class ChallengePrompt(
    override val text: String,
    override val numTargets: Int = 2  // Default to 2 competitors
) : Prompt {
    override val type: PromptType = PromptType.Challenge
}

/**
 * Wild Card - Unpredictable surprises
 * Simple for now - complexity comes in Phase 3
 */
data class WildCardPrompt(
    override val text: String,
    override val numTargets: Int = 1
) : Prompt {
    override val type: PromptType = PromptType.WildCard
}

data class PunishmentPrompt(
    override val text: String,
    override val numTargets: Int
) : Prompt {
    override val type: PromptType = PromptType.Punishment
}

data class SpicyPrompt(
    override val text: String,
    override val numTargets: Int
) : Prompt {
    override val type: PromptType = PromptType.Spicy
}
