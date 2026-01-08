package com.kelson.toucan.ui.screens.multiplayer.funnybirds.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors

/**
 * Timer display for Funny Birds game phases.
 * Shows remaining time with color warnings.
 */
@Composable
fun FunnyBirdsTimer(
    secondsRemaining: Int,
    modifier: Modifier = Modifier
) {
    val isLowTime = secondsRemaining <= 15
    val isCriticalTime = secondsRemaining <= 5

    // Animate color when time is running out
    val timerColor by animateColorAsState(
        targetValue = when {
            isCriticalTime -> FunnyBirdsColors.TimerCritical
            isLowTime -> FunnyBirdsColors.TimerWarning
            else -> Color.White
        },
        animationSpec = tween(300),
        label = "timer_color"
    )

    // Pulse animation for critical time
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isCriticalTime) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Surface(
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        color = timerColor.copy(alpha = 0.2f)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = formatTime(secondsRemaining),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (32 * pulseScale).sp
                ),
                color = timerColor
            )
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

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewTimerNormal() {
    MaterialTheme {
        FunnyBirdsTimer(secondsRemaining = 45)
    }
}

@Preview
@Composable
private fun PreviewTimerLow() {
    MaterialTheme {
        FunnyBirdsTimer(secondsRemaining = 10)
    }
}

@Preview
@Composable
private fun PreviewTimerCritical() {
    MaterialTheme {
        FunnyBirdsTimer(secondsRemaining = 3)
    }
}
