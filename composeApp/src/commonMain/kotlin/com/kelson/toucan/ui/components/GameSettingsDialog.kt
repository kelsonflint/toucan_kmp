package com.kelson.toucan.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.PromptType

data class GameSettings(
    val players: List<String>,
    val enabledPromptTypes: Set<PromptType>
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameSettingsDialog(
    players: List<String>,
    enabledPromptTypes: Set<PromptType>,
    availablePromptTypes: Set<PromptType>,
    minPlayers: Int = 2,
    onSettingsUpdated: (GameSettings) -> Unit,
    onDismiss: () -> Unit
) {
    var currentPlayers by remember { mutableStateOf(players) }
    var currentEnabledTypes by remember { mutableStateOf(enabledPromptTypes) }
    var newPlayerName by remember { mutableStateOf("") }
    var showAddField by remember { mutableStateOf(false) }

    val hasChanges = currentPlayers != players || currentEnabledTypes != enabledPromptTypes

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Players section
                Text(
                    text = "Players",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentPlayers.forEach { player ->
                        InputChip(
                            selected = false,
                            onClick = {},
                            label = { Text(player) },
                            trailingIcon = if (currentPlayers.size > minPlayers) {
                                {
                                    IconButton(
                                        onClick = {
                                            currentPlayers = currentPlayers - player
                                        },
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove $player",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            } else null
                        )
                    }

                    AssistChip(
                        onClick = { showAddField = true },
                        label = { Text("Add") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }

                if (showAddField) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newPlayerName,
                            onValueChange = { newPlayerName = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Name") },
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                val trimmed = newPlayerName.trim()
                                if (trimmed.isNotEmpty() && trimmed !in currentPlayers) {
                                    currentPlayers = currentPlayers + trimmed
                                    newPlayerName = ""
                                    showAddField = false
                                }
                            },
                            enabled = newPlayerName.trim().isNotEmpty() && newPlayerName.trim() !in currentPlayers
                        ) {
                            Text("Add")
                        }
                    }
                }

                // Prompt types section (only show if there are non-Normal types)
                val nonNormalTypes = availablePromptTypes - PromptType.Normal
                if (nonNormalTypes.isNotEmpty()) {
                    HorizontalDivider()

                    Text(
                        text = "Prompt Types",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    nonNormalTypes.forEach { promptType ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = promptType.displayName(),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Switch(
                                checked = promptType in currentEnabledTypes,
                                onCheckedChange = { enabled ->
                                    currentEnabledTypes = if (enabled) {
                                        currentEnabledTypes + promptType
                                    } else {
                                        currentEnabledTypes - promptType
                                    }
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSettingsUpdated(GameSettings(currentPlayers, currentEnabledTypes))
                    onDismiss()
                },
                enabled = hasChanges
            ) {
                Text("Save & Restart")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun PromptType.displayName(): String = when (this) {
    PromptType.Normal -> "Normal"
    PromptType.Minigame -> "Minigames"
    PromptType.Virus -> "Virus"
    PromptType.Spotlight -> "Spotlight"
    PromptType.Challenge -> "Challenges"
    PromptType.WildCard -> "Wild Cards"
    PromptType.Punishment -> "Punishments"
    PromptType.Spicy -> "Spicy"
}
