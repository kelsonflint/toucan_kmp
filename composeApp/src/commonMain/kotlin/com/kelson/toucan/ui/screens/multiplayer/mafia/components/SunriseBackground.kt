package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.jungle_1

/**
 * An animated sunrise background that shows dawn breaking on the horizon.
 * The sun rises from the top of the screen, illuminating only the upper portion
 * while the bottom remains in pre-dawn darkness.
 */
@Composable
fun SunriseBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Animate the sunrise progress from 0 (pre-dawn) to 1 (dawn)
    val sunriseProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        sunriseProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 3000,
                easing = FastOutSlowInEasing
            )
        )
    }

    // Subtle pulsing glow animation for the sun
    val infiniteTransition = rememberInfiniteTransition(label = "sunGlow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Background gradient canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // The horizon line - sunrise illuminates from here upward
            // Position it at about 35% from the top
            val horizonY = height * 0.35f

            // Sun position (starts below horizon, rises to just above it)
            val sunStartY = horizonY + 100f
            val sunEndY = horizonY - 50f
            val sunY = sunStartY + (sunEndY - sunStartY) * sunriseProgress.value
            val sunX = width / 2

            // Draw the dark lower portion (ground/jungle in darkness)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MafiaColors.DawnSky.copy(alpha = 0.7f),
                        MafiaColors.DawnDark,
                        Color(0xFF0D1421) // Very dark bottom
                    ),
                    startY = horizonY,
                    endY = height
                ),
                topLeft = Offset(0f, horizonY),
                size = size.copy(height = height - horizonY)
            )

            // Draw the sky gradient (upper portion)
            val skyAlpha = sunriseProgress.value
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MafiaColors.DawnSky.copy(alpha = 0.3f + 0.4f * skyAlpha),
                        MafiaColors.SunrisePurple.copy(alpha = 0.3f * skyAlpha),
                        MafiaColors.SunrisePink.copy(alpha = 0.4f * skyAlpha),
                        MafiaColors.SunriseOrange.copy(alpha = 0.6f * skyAlpha),
                        MafiaColors.SunriseGold.copy(alpha = 0.7f * skyAlpha),
                    ),
                    startY = 0f,
                    endY = horizonY + 50f
                ),
                topLeft = Offset.Zero,
                size = size.copy(height = horizonY + 50f)
            )

            // Draw the sun glow (radial gradient from sun position)
            val glowRadius = (200f + 100f * sunriseProgress.value) * glowPulse
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MafiaColors.SunriseGold.copy(alpha = 0.8f * sunriseProgress.value),
                        MafiaColors.SunriseOrange.copy(alpha = 0.5f * sunriseProgress.value),
                        MafiaColors.SunrisePink.copy(alpha = 0.2f * sunriseProgress.value),
                        Color.Transparent
                    ),
                    center = Offset(sunX, sunY),
                    radius = glowRadius
                ),
                center = Offset(sunX, sunY),
                radius = glowRadius
            )

            // Draw the sun core (smaller, brighter)
            val sunRadius = 30f + 20f * sunriseProgress.value
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f * sunriseProgress.value),
                        MafiaColors.SunriseGold.copy(alpha = 0.8f * sunriseProgress.value),
                        MafiaColors.SunriseOrange.copy(alpha = 0.4f * sunriseProgress.value),
                        Color.Transparent
                    ),
                    center = Offset(sunX, sunY),
                    radius = sunRadius * 2
                ),
                center = Offset(sunX, sunY),
                radius = sunRadius * 2
            )

            // Horizon glow line
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MafiaColors.SunriseOrange.copy(alpha = 0.6f * sunriseProgress.value),
                        MafiaColors.SunrisePink.copy(alpha = 0.3f * sunriseProgress.value),
                        Color.Transparent
                    ),
                    startY = horizonY - 30f,
                    endY = horizonY + 60f
                ),
                topLeft = Offset(0f, horizonY - 30f),
                size = size.copy(height = 90f)
            )
        }

        // Content on top
        content()
    }
}

@Composable
fun JungleBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier.fillMaxSize()) {
        Image(
            painter = painterResource(Res.drawable.jungle_1),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        content()
    }
}