package com.kelson.toucan.ui.screens.multiplayer.funnybirds.phases

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * "Get Ready" countdown screen shown before the writing phase begins.
 * Shows a pulsing countdown and round number.
 */
@Composable
fun GetReadyContent(
    secondsRemaining: Int,
    roundNumber: Int
) {
    // Pulse animation for countdown
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "countdown_scale"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Round indicator
            Text(
                text = "ROUND $roundNumber",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                letterSpacing = 4.sp
            )

            // "Get Ready" title
            Text(
                text = "GET READY!",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1A1A1A),
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Countdown number with pulse animation
            Text(
                text = if (secondsRemaining > 0) "$secondsRemaining" else "GO!",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFF6D00), // Toucan orange for emphasis
                fontSize = 120.sp,
                modifier = Modifier.scale(scale)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Hint text
            Text(
                text = "Think fast, be funny!",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF2D2D2D)
            )
        }
    }
}
