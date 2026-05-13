package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.mafia_splash
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * An animated background with level progression for Getting Started collection
 * Level 1: Sunrise - Dawn breaking on the horizon
 * Level 2: Partly Cloudy Day - Bright blue sky with drifting clouds
 * Level 3: Nighttime Campfire - Dark night with stars and warm campfire
 */
@Composable
fun SunriseBackground(
    level: Int = 1,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Animate the sunrise progress from 0 (pre-dawn) to 1 (dawn) for level 1
    val sunriseProgress = remember { Animatable(0f) }

    LaunchedEffect(level) {
        if (level == 1) {
            sunriseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 3000,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "background")

    // Subtle pulsing glow animation for the sun (level 1) and campfire (level 3)
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    // Continuous time for cloud and fire animations
    val timeSeconds by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000000000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (level) {
                1 -> {
                    // LEVEL 1: SUNRISE
                    val width = size.width
                    val height = size.height
                    val horizonY = height * 0.35f

                    val sunStartY = horizonY + 100f
                    val sunEndY = horizonY - 50f
                    val sunY = sunStartY + (sunEndY - sunStartY) * sunriseProgress.value
                    val sunX = width / 2

                    // Dark lower portion
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MafiaColors.DawnSky.copy(alpha = 0.7f),
                                MafiaColors.DawnDark,
                                Color(0xFF0D1421)
                            ),
                            startY = horizonY,
                            endY = height
                        ),
                        topLeft = Offset(0f, horizonY),
                        size = size.copy(height = height - horizonY)
                    )

                    // Sky gradient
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

                    // Sun glow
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

                    // Sun core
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
                2 -> {
                    // LEVEL 2: MOUNTAIN RANGE AT EVENING
                    val width = size.width
                    val height = size.height

                    // Evening sky gradient (purple to orange/pink)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF4A3B8F), // Deep purple at top
                                Color(0xFF7B5FB5), // Medium purple
                                Color(0xFFB87BA3), // Purple-pink
                                Color(0xFFE89B7E), // Peachy orange
                                Color(0xFFFFC08A)  // Light orange at horizon
                            ),
                            startY = 0f,
                            endY = height * .6f
                        ),
                        topLeft = Offset.Zero,
                        size = size.copy(height = height),
                    )

                    // Draw layered mountains with triangular peaks
                    // Layer 5 (farthest) - very light and hazy
                    val mountain5Path = Path().apply {
                        moveTo(0f, height)
                        lineTo(0f, height * 0.45f)
                        lineTo(width * 0.15f, height * 0.38f)
                        lineTo(width * 0.3f, height * 0.42f)
                        lineTo(width * 0.5f, height * 0.35f)
                        lineTo(width * 0.7f, height * 0.4f)
                        lineTo(width * 0.85f, height * 0.37f)
                        lineTo(width, height * 0.42f)
                        lineTo(width, height)
                        close()
                    }
                    drawPath(
                        path = mountain5Path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFB8C5D6).copy(alpha = 0.5f),
                                Color(0xFF9CAABF).copy(alpha = 0.6f)
                            ),
                            startY = height * 0.35f,
                            endY = height
                        )
                    )

                    // Layer 4 - light blue-gray
                    val mountain4Path = Path().apply {
                        moveTo(0f, height)
                        lineTo(0f, height * 0.5f)
                        lineTo(width * 0.2f, height * 0.44f)
                        lineTo(width * 0.4f, height * 0.42f)
                        lineTo(width * 0.6f, height * 0.48f)
                        lineTo(width * 0.8f, height * 0.45f)
                        lineTo(width, height * 0.5f)
                        lineTo(width, height)
                        close()
                    }
                    drawPath(
                        path = mountain4Path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF8899B3).copy(alpha = 0.7f),
                                Color(0xFF6D7E95).copy(alpha = 0.8f)
                            ),
                            startY = height * 0.42f,
                            endY = height
                        )
                    )

                    // Layer 3 - medium blue
                    val mountain3Path = Path().apply {
                        moveTo(0f, height)
                        lineTo(0f, height * 0.6f)
                        lineTo(width * 0.25f, height * 0.52f)
                        lineTo(width * 0.5f, height * 0.57f)
                        lineTo(width * 0.75f, height * 0.54f)
                        lineTo(width, height * 0.58f)
                        lineTo(width, height)
                        close()
                    }
                    drawPath(
                        path = mountain3Path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF5B6E8A),
                                Color(0xFF475570)
                            ),
                            startY = height * 0.52f,
                            endY = height
                        )
                    )

                    // Layer 2 - darker blue (text sits in this layer)
                    val mountain2Path = Path().apply {
                        moveTo(0f, height)
                        lineTo(0f, height * 0.7f)
                        lineTo(width * 0.3f, height * 0.64f)
                        lineTo(width * 0.6f, height * 0.68f)
                        lineTo(width, height * 0.66f)
                        lineTo(width, height)
                        close()
                    }
                    drawPath(
                        path = mountain2Path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF3D4A5E),
                                Color(0xFF2B3645)
                            ),
                            startY = height * 0.64f,
                            endY = height
                        )
                    )

                    // Layer 1 (foreground) - darkest
                    val mountain1Path = Path().apply {
                        moveTo(0f, height)
                        lineTo(0f, height * 0.82f)
                        lineTo(width * 0.35f, height * 0.78f)
                        lineTo(width * 0.65f, height * 0.8f)
                        lineTo(width, height * 0.79f)
                        lineTo(width, height)
                        close()
                    }
                    drawPath(
                        path = mountain1Path,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E2830),
                                Color(0xFF0F1820)
                            ),
                            startY = height * 0.78f,
                            endY = height
                        )
                    )
                }
                else -> {
                    // LEVEL 3: NIGHTTIME CAMPFIRE - Simple, clean design
                    val width = size.width
                    val height = size.height
                    val horizonY = height * 0.70f // More sky than land - text in sky is fine

                    // Dark night sky (top 70%)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A0E27), // Deep night blue
                                Color(0xFF1A1F3A), // Lighter night
                                Color(0xFF2A2F4A)  // Horizon glow from fire
                            ),
                            startY = 0f,
                            endY = horizonY
                        ),
                        topLeft = Offset.Zero,
                        size = size.copy(height = horizonY)
                    )

                    // Simple dark ground (bottom 30% - minimal details)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF2A1F1A), // Lighter brown at horizon
                                Color(0xFF1C0F0A)  // Dark brown at bottom
                            ),
                            startY = horizonY,
                            endY = height
                        ),
                        topLeft = Offset(0f, horizonY),
                        size = size.copy(height = height - horizonY)
                    )

                    // Stars (twinkling) - only in sky portion
                    val stars = (0..50).map { i ->
                        Triple(
                            kotlin.random.Random(i).nextFloat(),
                            kotlin.random.Random(i * 2).nextFloat() * 0.65f, // Keep stars above horizon
                            kotlin.random.Random(i * 3).nextFloat()
                        )
                    }

                    stars.forEach { (x, y, phase) ->
                        val twinkle = (kotlin.math.sin(timeSeconds * 2f + phase * 6.28f) + 1f) / 2f
                        val alpha = 0.3f + twinkle * 0.7f
                        val starY = y * horizonY // Scale to sky portion only
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = 2f,
                            center = Offset(x * width, starY)
                        )
                    }

                    // Shooting stars
                    val shootingStars = listOf(
                        Triple(0.3f, 0.2f, 5f),  // x, y, offset in time
                        Triple(0.7f, 0.35f, 12f)
                    )

                    shootingStars.forEach { (startX, startY, timeOffset) ->
                        val shootingProgress = ((timeSeconds * 0.1f + timeOffset) % 15f) / 15f

                        if (shootingProgress < 0.3f) { // Only visible for part of the cycle
                            val fadeAlpha = if (shootingProgress < 0.05f) {
                                shootingProgress / 0.05f
                            } else if (shootingProgress > 0.25f) {
                                (0.3f - shootingProgress) / 0.05f
                            } else {
                                1f
                            }

                            val shootingX = (startX + shootingProgress * 0.4f) * width
                            val shootingY = (startY + shootingProgress * 0.3f) * horizonY

                            // Shooting star trail
                            for (i in 0..6) {
                                val trailAlpha = (1f - i / 6f) * 0.5f * fadeAlpha
                                val trailOffset = i * 15f
                                drawCircle(
                                    color = Color.White.copy(alpha = trailAlpha),
                                    radius = 3f - i * 0.3f,
                                    center = Offset(shootingX - trailOffset, shootingY - trailOffset * 0.7f)
                                )
                            }

                            // Shooting star head
                            drawCircle(
                                color = Color.White.copy(alpha = 0.9f * fadeAlpha),
                                radius = 4f,
                                center = Offset(shootingX, shootingY)
                            )
                        }
                    }

                    // Campfire positioned on ground
                    val fireX = width * 0.5f
                    val fireY = horizonY + (height - horizonY) * 0.6f // 60% down the ground section

                    // Fire glow (warm orange)
                    val fireGlowRadius = 300f * glowPulse
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF6B35).copy(alpha = 0.4f),
                                Color(0xFFFF8C42).copy(alpha = 0.3f),
                                Color(0xFFFFA552).copy(alpha = 0.2f),
                                Color.Transparent
                            ),
                            center = Offset(fireX, fireY),
                            radius = fireGlowRadius
                        ),
                        center = Offset(fireX, fireY),
                        radius = fireGlowRadius
                    )

                    // Flickering flames
                    val flameFlicker = kotlin.math.sin(timeSeconds * 3f) * 0.15f + 1f
                    for (i in 0..3) {
                        val flameOffset = (i - 1.5f) * 20f
                        val flameHeight = 60f * flameFlicker * (0.8f + i * 0.1f)
                        val flameY = fireY - flameHeight / 2

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFF9E3).copy(alpha = 0.9f),
                                    Color(0xFFFFD93D).copy(alpha = 0.7f),
                                    Color(0xFFFF6B35).copy(alpha = 0.5f),
                                    Color.Transparent
                                ),
                                center = Offset(fireX + flameOffset, flameY),
                                radius = 25f
                            ),
                            center = Offset(fireX + flameOffset, flameY),
                            radius = 25f
                        )
                    }

                    // Fire core
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF),
                                Color(0xFFFFF9E3),
                                Color(0xFFFFD93D),
                                Color(0xFFFF6B35)
                            ),
                            center = Offset(fireX, fireY),
                            radius = 30f
                        ),
                        center = Offset(fireX, fireY),
                        radius = 30f
                    )
                }
            }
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
            painter = painterResource(Res.drawable.mafia_splash),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        content()
    }
}