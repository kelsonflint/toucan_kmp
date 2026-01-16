package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.MafiaPlayer

/**
 * A scrollable list for selecting a player target.
 * Used in night phase actions (predator kill, seer investigate, medic protect).
 * Shows both character name and player username for identification.
 */
@Composable
fun PlayerSelectionList(
    players: List<MafiaPlayer>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color.Unspecified
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(players) { player ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(player.id) },
                colors = CardDefaults.cardColors(
                    containerColor = if (player.id == selectedId)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = player.character.emoji,
                        fontSize = 32.sp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = player.character.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (textColor != Color.Unspecified)
                                textColor.copy(alpha = 0.7f)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
