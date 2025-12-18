package com.kelson.toucan.domain.models

data class PromptResult(
    val text: String,
    val type: PromptType,
    val isVirusCure: Boolean = false,
    val activeVirusCount: Int = 0,
    val hasMinigameSecondary: Boolean = false,
    val isMinigameSecondary: Boolean = false,
    val playerNames: List<String> = emptyList()
) {
    val hasActiveVirus: Boolean get() = activeVirusCount > 0
}
