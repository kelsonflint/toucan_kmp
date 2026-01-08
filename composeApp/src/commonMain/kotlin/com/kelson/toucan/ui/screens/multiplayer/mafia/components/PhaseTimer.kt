package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A timer display with a book icon for notes.
 * Shows remaining time and pulses red when low.
 */
@Composable
fun PhaseTimerBar(
    secondsRemaining: Int,
    onNotesClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasNotes: Boolean = false
) {
    val isLowTime = secondsRemaining <= 10
    val isCriticalTime = secondsRemaining <= 5

    // Animate color when time is running out
    val timerColor by animateColorAsState(
        targetValue = when {
            isCriticalTime -> Color(0xFFe74c3c)
            isLowTime -> Color(0xFFf39c12)
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(300),
        label = "timer_color"
    )

    // Pulse animation for critical time
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isCriticalTime) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Timer display
        Surface(
            modifier = Modifier.clip(RoundedCornerShape(12.dp)),
            color = timerColor.copy(alpha = 0.15f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTime(secondsRemaining),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = (24 * pulseScale).sp
                    ),
                    color = timerColor
                )
            }
        }

        // Book/Notes button
        FilledTonalIconButton(
            onClick = onNotesClick,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = if (hasNotes)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            BadgedBox(
                badge = {
                    if (hasNotes) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text("!", fontSize = 10.sp)
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Notes",
                    tint = if (hasNotes)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Format seconds into MM:SS display
 */
private fun formatTime(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    val secsStr = if (secs < 10) "0$secs" else "$secs"
    return if (mins > 0) {
        "$mins:$secsStr"
    } else {
        "0:$secsStr"
    }
}

/**
 * Compact timer for space-constrained areas
 */
@Composable
fun CompactTimer(
    secondsRemaining: Int,
    modifier: Modifier = Modifier
) {
    val isLowTime = secondsRemaining <= 10

    val timerColor by animateColorAsState(
        targetValue = if (isLowTime) Color(0xFFe74c3c) else Color.White,
        animationSpec = tween(300),
        label = "compact_timer_color"
    )

    Text(
        text = formatTime(secondsRemaining),
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = timerColor
    )
}
