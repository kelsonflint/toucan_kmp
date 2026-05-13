package com.kelson.toucan.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.DeckCollection
import com.kelson.toucan.domain.models.DeckInfo

/**
 * Vertical timeline showing Connection Journey progression.
 * Displays levels in order with lock/unlock/complete states.
 */
@Composable
fun ConnectionJourneyTimeline(
    collection: DeckCollection,
    completedDeckIds: Set<String>,
    onDeckSelected: (DeckInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!collection.hasProgression) {
        // Not a journey - show regular grid
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        // Timeline
        val sortedDecks = collection.decksByLevel

        sortedDecks.forEachIndexed { index, deck ->
            val isCompleted = completedDeckIds.contains(deck.id)
            val isUnlocked = collection.isDeckUnlocked(deck.id, completedDeckIds)
            val isLast = index == sortedDecks.lastIndex

            JourneyLevelItem(
                deck = deck,
                levelNumber = deck.level ?: (index + 1),
                isCompleted = isCompleted,
                isUnlocked = isUnlocked,
                showConnector = !isLast,
                onClick = { if (isUnlocked) onDeckSelected(deck) }
            )
        }
    }
}

/**
 * Single level item in the journey timeline.
 */
@Composable
private fun JourneyLevelItem(
    deck: DeckInfo,
    levelNumber: Int,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    showConnector: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Connector line (rendered behind the content)
        if (showConnector) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(140.dp)  // Extends to next item
                    .offset(x = 22.5.dp, y = 56.dp)  // Positioned below icon center
                    .background(
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    )
            )
        }

        // Content row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = isUnlocked, onClick = onClick)
                .padding(vertical = 8.dp)
                .alpha(if (isUnlocked) 1f else 0.5f),
            verticalAlignment = Alignment.Top
        ) {
            // Level indicator icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (isUnlocked) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = CircleShape
                    )
                    .border(
                        width = 2.dp,
                        color = if (isUnlocked) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isCompleted -> Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    !isUnlocked -> Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    else -> Text(
                        text = levelNumber.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Deck info card
            Card(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 80.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isUnlocked) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isUnlocked) 4.dp else 1.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Level label
                Text(
                    text = "LEVEL $levelNumber",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Deck name
                Text(
                    text = deck.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Description
                Text(
                    text = deck.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    }
                )

                // Status badge
                if (!isUnlocked) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Complete Level ${levelNumber - 1} to unlock",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        }  // Close Row
    }  // Close Box
}
