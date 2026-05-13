package com.kelson.toucan.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.kelson.toucan.domain.models.PromptType
import com.kelson.toucan.ui.theme.PromptColors
import kotlin.math.*
import kotlin.random.Random

/**
 * Animated background container for prompt types.
 * Smoothly transitions between different prompt type backgrounds.
 */
@Composable
fun AnimatedPromptBackground(
    promptType: PromptType,
    isVirusCure: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Determine the effective type for background selection
    val effectiveType = if (isVirusCure) PromptType.Normal else promptType

    Box(modifier = modifier.fillMaxSize()) {
        // Animated background based on type
        when {
            isVirusCure -> VirusCureBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.Normal -> NormalBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.Minigame -> MinigameBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.Virus -> VirusBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.Spotlight -> SpotlightBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.Challenge -> ChallengeBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.WildCard -> WildCardBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.Punishment -> PunishmentBackground(modifier = Modifier.fillMaxSize())
            effectiveType == PromptType.Spicy -> SpicyBackground(modifier = Modifier.fillMaxSize())
            else -> NormalBackground(modifier = Modifier.fillMaxSize())
        }

        // Content on top
        content()
    }
}
/**
 * Normal prompt background
 * Ambient flowing waves with subtle shimmer and depth
 */
@Composable
fun NormalBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "normal")

    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {

            // --- Base ambient gradient ---
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F1B2A), // Deep midnight blue (top)
                        Color(0xFF1C2A47), // Slate blue-teal mix (middle)
                        Color(0xFF2A3C5C), // Muted steel blue (bottom)
                        Color(0xFF3A506F)  // Soft indigo-gray (lowest)
                    )
                )
            )

            // --- Flowing wave layers ---
            val waveCount = 8

            repeat(waveCount) { i ->
                val drift = sin(waveOffset * 0.5f + i) * 12f
                val waveY = size.height * (0.15f + i * 0.09f) + drift

                val path = Path()
                val amplitude = 18f + i * 3.5f
                val frequency = 0.014f - i * 0.0009f

                path.moveTo(0f, waveY)

                var x = 0f
                while (x <= size.width) {
                    val y =
                        waveY + sin(x * frequency + waveOffset + i * 0.7f) * amplitude
                    path.lineTo(x, y)
                    x += 4f
                }

                val depthAlpha = 0.05f + (i / waveCount.toFloat()) * 0.06f

                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = depthAlpha + shimmer * 0.03f),
                    style = Stroke(
                        width = 1.2f + i * 0.35f,
                        cap = StrokeCap.Round
                    )
                )
            }

            // --- Subtle glass shimmer overlay ---
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.03f * shimmer),
                        Color.Transparent
                    )
                )
            )
        }
    }
}


/**
 * Minigame - Retro neon grid with perspective (synthwave style)
 */
@Composable
private fun MinigameBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "minigame")

    // Grid scrolling animation - slow and subtle
    val gridScroll by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing), // Much slower: 12 seconds
            repeatMode = RepeatMode.Restart
        ),
        label = "gridScroll"
    )

    // Neon glow pulse - slower and subtler
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.9f, // Less variation
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing), // Slower pulse
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Dark gradient background (dark at top, slightly lighter at horizon)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D0D0D),
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E)
                    )
                )
            )

            val neonGreen = Color(0xFF39FF14) // Classic neon green
            val horizonY = size.height * 0.45f
            val gridLineCount = 15
            val verticalLineCount = 20

            // Draw horizontal grid lines with perspective
            for (i in 0..gridLineCount) {
                // Add scroll offset for animation
                val baseProgress = (i.toFloat() / gridLineCount + gridScroll) % 1f
                // Exponential spacing for perspective effect
                val perspectiveProgress = baseProgress * baseProgress
                val y = horizonY + (size.height - horizonY) * perspectiveProgress

                // Lines get thicker and more opaque as they get closer
                val thickness = 1f + perspectiveProgress * 3f
                val alpha = (0.2f + perspectiveProgress * 0.5f) * glowPulse

                // Glow effect (draw wider line behind)
                drawLine(
                    color = neonGreen.copy(alpha = alpha * 0.3f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = thickness * 4f
                )
                // Main line
                drawLine(
                    color = neonGreen.copy(alpha = alpha),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = thickness
                )
            }

            // Draw vertical grid lines converging to horizon
            val vanishingPointX = size.width / 2f
            for (i in -verticalLineCount / 2..verticalLineCount / 2) {
                val bottomX = vanishingPointX + (i * size.width / verticalLineCount) * 1.5f
                val alpha = (0.4f - abs(i) * 0.02f).coerceAtLeast(0.1f) * glowPulse

                // Glow effect
                drawLine(
                    color = neonGreen.copy(alpha = alpha * 0.3f),
                    start = Offset(vanishingPointX, horizonY),
                    end = Offset(bottomX, size.height),
                    strokeWidth = 6f
                )
                // Main line
                drawLine(
                    color = neonGreen.copy(alpha = alpha),
                    start = Offset(vanishingPointX, horizonY),
                    end = Offset(bottomX, size.height),
                    strokeWidth = 1.5f
                )
            }

            // Horizon glow line
            drawLine(
                color = neonGreen.copy(alpha = 0.4f * glowPulse),
                start = Offset(0f, horizonY),
                end = Offset(size.width, horizonY),
                strokeWidth = 3f
            )

            // Sun/moon glow at horizon
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF6B00).copy(alpha = 0.6f * glowPulse),
                        Color(0xFFFF6B00).copy(alpha = 0.2f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(vanishingPointX, horizonY),
                    radius = size.width * 0.25f
                ),
                center = Offset(vanishingPointX, horizonY),
                radius = size.width * 0.25f
            )
        }
    }
}
/**
 * Virus prompt background - Playful jelly blobs with infectious motion
 * Also used for Growth & Reflection collection in It Takes Tou
 * Level 1: Simple calming blobs
 * Level 2: More blobs with connecting tendrils
 * Level 3: Dense nebula with flowing particles
 */
@Composable
fun VirusBackground(
    level: Int = 1,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "virus")

    // Continuous time value that never resets visibly
    val blobTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000000000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blobTime"
    )

    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val blobCount = when (level) {
        1 -> 6
        2 -> 10
        else -> 15
    }
    val blobs = remember(level) { generateLavaBlobs(blobCount) }
    val particles = remember(level) { if (level >= 3) generateFloatingParticles(40) else emptyList() }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {

            // --- Soft gradient background (deeper for higher levels) ---
            val bgColors = when (level) {
                1 -> listOf(
                    Color(0xFF0F2E2A), // Deep teal
                    Color(0xFF134E4A), // Muted green-blue
                    Color(0xFF0F3D36)  // Dark algae
                )
                2 -> listOf(
                    Color(0xFF0A2420), // Deeper teal
                    Color(0xFF0F3D36), // Darker green
                    Color(0xFF0D2E28)  // Deep forest
                )
                else -> listOf(
                    Color(0xFF051510), // Very deep
                    Color(0xFF0A2420), // Dark teal
                    Color(0xFF061A16)  // Almost black-green
                )
            }

            drawRect(
                brush = Brush.verticalGradient(colors = bgColors)
            )

            // Level 2 & 3: Draw connecting tendrils between blobs
            if (level >= 2) {
                for (i in blobs.indices) {
                    for (j in (i + 1) until blobs.size) {
                        val blob1 = blobs[i]
                        val blob2 = blobs[j]

                        val x1Offset = sin(blobTime * blob1.speedX + blob1.phaseX) * size.width * 0.12f
                        val y1Offset = cos(blobTime * blob1.speedY + blob1.phaseY) * size.height * 0.15f
                        val center1 = Offset(
                            blob1.baseX * size.width + x1Offset,
                            blob1.baseY * size.height + y1Offset
                        )

                        val x2Offset = sin(blobTime * blob2.speedX + blob2.phaseX) * size.width * 0.12f
                        val y2Offset = cos(blobTime * blob2.speedY + blob2.phaseY) * size.height * 0.15f
                        val center2 = Offset(
                            blob2.baseX * size.width + x2Offset,
                            blob2.baseY * size.height + y2Offset
                        )

                        val distance = sqrt((center2.x - center1.x).pow(2) + (center2.y - center1.y).pow(2))
                        val maxDistance = size.width * 0.3f

                        if (distance < maxDistance) {
                            val alpha = (1f - distance / maxDistance) * 0.15f
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF34D399).copy(alpha = alpha),
                                        Color(0xFF10B981).copy(alpha = alpha * 0.5f),
                                        Color(0xFF34D399).copy(alpha = alpha)
                                    ),
                                    start = center1,
                                    end = center2
                                ),
                                start = center1,
                                end = center2,
                                strokeWidth = if (level >= 3) 3f else 2f
                            )
                        }
                    }
                }
            }

            // Draw blobs
            blobs.forEach { blob ->
                val xOffset =
                    sin(blobTime * blob.speedX + blob.phaseX) * size.width * 0.12f
                val yOffset =
                    cos(blobTime * blob.speedY + blob.phaseY) * size.height * 0.15f

                val center = Offset(
                    blob.baseX * size.width + xOffset,
                    blob.baseY * size.height + yOffset
                )

                val baseRadius = blob.radius * size.minDimension
                val radius = baseRadius * pulse *
                        (0.85f + sin(blobTime * 0.5f + blob.phaseY) * 0.15f)

                // Outer glow (larger for higher levels)
                val glowMultiplier = when (level) {
                    1 -> 2f
                    2 -> 2.3f
                    else -> 2.8f
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4ADE80).copy(alpha = 0.18f),
                            Color(0xFF22D3EE).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * glowMultiplier
                    ),
                    center = center,
                    radius = radius * glowMultiplier
                )

                // Middle blob
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF34D399).copy(alpha = 0.45f),
                            Color(0xFF10B981).copy(alpha = 0.25f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 1.3f
                    ),
                    center = center,
                    radius = radius * 1.3f
                )

                // Core
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFA7F3D0).copy(alpha = 0.7f),
                            Color(0xFF34D399).copy(alpha = 0.4f),
                            Color(0xFF059669).copy(alpha = 0.25f)
                        ),
                        center = center,
                        radius = radius
                    ),
                    center = center,
                    radius = radius
                )
            }

            // Level 3: Floating particles for nebula effect
            if (level >= 3) {
                particles.forEach { particle ->
                    val particleAlpha = (sin(blobTime * particle.speed + particle.phase) + 1f) / 2f
                    val alpha = 0.3f * particleAlpha

                    val xDrift = sin(blobTime * particle.speed * 0.3f + particle.phase) * 20f
                    val yDrift = cos(blobTime * particle.speed * 0.2f + particle.phase) * 30f

                    drawCircle(
                        color = Color(0xFF6EE7B7).copy(alpha = alpha),
                        radius = particle.radius * size.minDimension,
                        center = Offset(
                            particle.x * size.width + xDrift,
                            particle.y * size.height + yDrift
                        )
                    )
                }
            }

            // Soft vignette to frame content
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.25f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.maxDimension * 0.75f
                )
            )
        }
    }
}

/**
 * Virus Cure - Cleansing light rays emanating from center
 */
@Composable
private fun VirusCureBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "cure")

    // Light rays rotation
    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rayRotation"
    )

    // Pulse intensity
    val pulseIntensity by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Center glow expansion
    val glowExpand by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowExpand"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f

            // Base gradient background
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4FC3F7), // Light blue center
                        PromptColors.VirusCureBackground,
                        Color(0xFF0277BD) // Darker blue edge
                    ),
                    center = Offset(centerX, centerY),
                    radius = size.maxDimension * 0.8f
                )
            )

            // Draw light rays
            val rayCount = 12
            for (i in 0 until rayCount) {
                val angle = (i * 360f / rayCount + rayRotation) * (PI / 180f)
                val rayLength = size.maxDimension * 0.8f

                val endX = centerX + cos(angle).toFloat() * rayLength
                val endY = centerY + sin(angle).toFloat() * rayLength

                // Each ray is a gradient from center
                val rayAlpha = (0.15f + (i % 3) * 0.05f) * pulseIntensity

                // Draw ray with gradient effect using multiple lines
                for (w in 0..3) {
                    val widthOffset = (w - 1.5f) * 8f
                    val perpAngle = angle + PI / 2
                    val offsetX = cos(perpAngle).toFloat() * widthOffset
                    val offsetY = sin(perpAngle).toFloat() * widthOffset

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = rayAlpha * (1f - abs(w - 1.5f) / 2f)),
                                Color.White.copy(alpha = 0f)
                            ),
                            start = Offset(centerX + offsetX, centerY + offsetY),
                            end = Offset(endX + offsetX, endY + offsetY)
                        ),
                        start = Offset(centerX + offsetX, centerY + offsetY),
                        end = Offset(endX + offsetX, endY + offsetY),
                        strokeWidth = 3f
                    )
                }
            }

            // Center glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.8f * pulseIntensity),
                        Color.White.copy(alpha = 0.3f * pulseIntensity),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = size.minDimension * glowExpand
                ),
                center = Offset(centerX, centerY),
                radius = size.minDimension * glowExpand
            )

            // Inner bright core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f),
                        Color(0xFF81D4FA).copy(alpha = 0.5f),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = size.minDimension * 0.15f
                ),
                center = Offset(centerX, centerY),
                radius = size.minDimension * 0.15f
            )
        }
    }
}

/**
 * Spotlight - DRAMATIC stage spotlight
 * Bright, theatrical, spectacular - like a true Broadway moment!
 */
@Composable
private fun SpotlightBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "spotlight")

    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val beamRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Deep theatrical black background (true theater darkness)
            drawRect(Color(0xFF000000))

            val centerX = size.width / 2f
            val centerY = size.height / 2f

            // Draw dramatic spotlight beams radiating from center
            val beamCount = 8
            for (i in 0 until beamCount) {
                val angle = (i * 360f / beamCount + beamRotation) * (PI / 180f)
                val beamLength = size.maxDimension * 0.7f

                val endX = centerX + cos(angle).toFloat() * beamLength
                val endY = centerY + sin(angle).toFloat() * beamLength

                // Wide beam base
                for (w in 0..6) {
                    val widthOffset = (w - 3f) * 15f
                    val perpAngle = angle + PI / 2
                    val offsetX = cos(perpAngle).toFloat() * widthOffset
                    val offsetY = sin(perpAngle).toFloat() * widthOffset

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFEB3B).copy(alpha = 0.15f * glowPulse * (1f - abs(w - 3f) / 4f)),
                                Color(0xFFFFC107).copy(alpha = 0.08f * glowPulse * (1f - abs(w - 3f) / 4f)),
                                Color.Transparent
                            ),
                            start = Offset(centerX + offsetX, centerY + offsetY),
                            end = Offset(endX + offsetX, endY + offsetY)
                        ),
                        start = Offset(centerX + offsetX, centerY + offsetY),
                        end = Offset(endX + offsetX, endY + offsetY),
                        strokeWidth = 4f
                    )
                }
            }

            // Outer golden glow - MUCH BRIGHTER
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFEB3B).copy(alpha = 0.9f * glowPulse), // Bright yellow
                        Color(0xFFFFC107).copy(alpha = 0.7f * glowPulse), // Golden
                        Color(0xFFFFB300).copy(alpha = 0.4f * glowPulse), // Amber
                        Color(0xFFFFA000).copy(alpha = 0.15f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = size.maxDimension * 0.5f
                ),
                center = Offset(centerX, centerY),
                radius = size.maxDimension * 0.5f
            )

            // Middle bright core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f * glowPulse),        // Nearly white center
                        Color(0xFFFFF59D).copy(alpha = 0.85f * glowPulse),  // Light yellow
                        Color(0xFFFFEB3B).copy(alpha = 0.6f * glowPulse),   // Bright yellow
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = size.maxDimension * 0.35f
                ),
                center = Offset(centerX, centerY),
                radius = size.maxDimension * 0.35f
            )

            // Blazing white hot center - the TRUE spotlight!
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 1f),                      // Pure white
                        Color(0xFFFFFDE7).copy(alpha = 0.95f * glowPulse), // Cream white
                        Color(0xFFFFEB3B).copy(alpha = 0.7f * glowPulse),  // Bright yellow
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = size.minDimension * 0.25f
                ),
                center = Offset(centerX, centerY),
                radius = size.minDimension * 0.25f
            )

            // Sparkle effect in center
            drawCircle(
                color = Color.White.copy(alpha = 0.8f * glowPulse),
                radius = size.minDimension * 0.05f,
                center = Offset(centerX, centerY)
            )
        }
    }
}

/**
 * Challenge - Competitive split-screen feel
 * Red vs Blue energy
 */
@Composable
private fun ChallengeBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "challenge")

    val energyPulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "energy"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Dark base
            drawRect(Color(0xFF0A0A0A))

            val centerX = size.width / 2f

            // Left side - Red energy
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFD32F2F).copy(alpha = 0.25f * energyPulse),
                        Color(0xFFD32F2F).copy(alpha = 0.15f * energyPulse),
                        Color.Transparent
                    ),
                    startX = 0f,
                    endX = centerX
                ),
                topLeft = Offset(0f, 0f),
                size = androidx.compose.ui.geometry.Size(centerX, size.height)
            )

            // Right side - Blue energy
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF1976D2).copy(alpha = 0.15f * energyPulse),
                        Color(0xFF1976D2).copy(alpha = 0.25f * energyPulse)
                    ),
                    startX = centerX,
                    endX = size.width
                ),
                topLeft = Offset(centerX, 0f),
                size = androidx.compose.ui.geometry.Size(centerX, size.height)
            )

            // Center dividing line
            drawLine(
                color = Color.White.copy(alpha = 0.3f * energyPulse),
                start = Offset(centerX, 0f),
                end = Offset(centerX, size.height),
                strokeWidth = 2f
            )

            // Energy bolts from center
            val boltAlpha = 0.15f * energyPulse
            drawLine(
                color = Color(0xFFFF5252).copy(alpha = boltAlpha),
                start = Offset(centerX - 50f, size.height * 0.3f),
                end = Offset(centerX - 150f, size.height * 0.2f),
                strokeWidth = 3f
            )
            drawLine(
                color = Color(0xFF448AFF).copy(alpha = boltAlpha),
                start = Offset(centerX + 50f, size.height * 0.7f),
                end = Offset(centerX + 150f, size.height * 0.8f),
                strokeWidth = 3f
            )
        }
    }
}

/**
 * Wild Card - Mysterious shifting colors
 * Unpredictable, exciting
 */
@Composable
private fun WildCardBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "wildcard")

    val colorShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shift"
    )

    val sparkle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Shifting gradient background
            val color1 = when {
                colorShift < 0.33f -> Color(0xFF6A1B9A) // Purple
                colorShift < 0.66f -> Color(0xFFD84315) // Orange
                else -> Color(0xFF00838F) // Teal
            }
            val color2 = when {
                colorShift < 0.33f -> Color(0xFF4A148C) // Darker purple
                colorShift < 0.66f -> Color(0xFFBF360C) // Darker orange
                else -> Color(0xFF006064) // Darker teal
            }

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(color1, color2, Color(0xFF0A0A0A))
                )
            )

            // Mystery sparkles
            val sparkles = listOf(
                Offset(size.width * 0.2f, size.height * 0.3f),
                Offset(size.width * 0.7f, size.height * 0.2f),
                Offset(size.width * 0.5f, size.height * 0.6f),
                Offset(size.width * 0.8f, size.height * 0.7f)
            )

            sparkles.forEachIndexed { index, position ->
                val phase = (sparkle + index * 0.25f) % 1f
                val alpha = if (phase < 0.5f) phase * 2f else (1f - phase) * 2f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.8f * alpha),
                            Color.White.copy(alpha = 0.3f * alpha),
                            Color.Transparent
                        ),
                        center = position,
                        radius = 40f
                    ),
                    center = position,
                    radius = 40f
                )
            }
        }
    }
}

/**
 * Punishment - VHS glitch effect with scanlines
 */
@Composable
private fun PunishmentBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "punishment")

    // Scanline scroll
    val scanlineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline"
    )

    // Slow color shift for CRT feel
    val colorShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "colorShift"
    )

    // Glitch trigger - changes rapidly to create random glitch moments
    val glitchTrigger by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glitchTrigger"
    )

    // Determine if we're in a glitch moment (roughly 10% of the time)
    val isGlitching = remember(glitchTrigger.toInt()) {
        Random.nextFloat() > 0.9f
    }
    val glitchOffset = remember(glitchTrigger.toInt()) {
        if (isGlitching) Random.nextFloat() * 20f - 10f else 0f
    }
    val glitchHeight = remember(glitchTrigger.toInt()) {
        if (isGlitching) Random.nextFloat() * 0.3f else 0f
    }
    val glitchY = remember(glitchTrigger.toInt()) {
        Random.nextFloat()
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Dark base with subtle color variation
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0a0a12),
                        lerp(Color(0xFF12121f), Color(0xFF1a1225), colorShift),
                        Color(0xFF0a0a12)
                    )
                )
            )

            // CRT screen glow in center
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1a1a2e).copy(alpha = 0.6f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.maxDimension * 0.6f
                )
            )

            // Scanlines
            val scanlineSpacing = 4f
            var y = (scanlineOffset * scanlineSpacing) % scanlineSpacing
            while (y < size.height) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.3f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += scanlineSpacing
            }

            // Horizontal glitch bar
            if (isGlitching) {
                val glitchBarY = glitchY * size.height
                val glitchBarHeight = glitchHeight * size.height

                // Color separation glitch
                drawRect(
                    color = Color(0xFFFF0000).copy(alpha = 0.3f),
                    topLeft = Offset(glitchOffset - 5f, glitchBarY),
                    size = androidx.compose.ui.geometry.Size(size.width, glitchBarHeight)
                )
                drawRect(
                    color = Color(0xFF00FFFF).copy(alpha = 0.3f),
                    topLeft = Offset(glitchOffset + 5f, glitchBarY),
                    size = androidx.compose.ui.geometry.Size(size.width, glitchBarHeight)
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.15f),
                    topLeft = Offset(0f, glitchBarY),
                    size = androidx.compose.ui.geometry.Size(size.width, glitchBarHeight)
                )
            }

            // Occasional static noise bars
            if (Random.nextFloat() > 0.95f) {
                val noiseY = Random.nextFloat() * size.height
                drawRect(
                    color = Color.White.copy(alpha = Random.nextFloat() * 0.1f),
                    topLeft = Offset(0f, noiseY),
                    size = androidx.compose.ui.geometry.Size(size.width, 2f)
                )
            }

            // Vignette (CRT monitor edge darkening)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.7f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.maxDimension * 0.65f
                )
            )

            // Subtle RGB fringing at edges
            val fringeAlpha = 0.05f
            drawRect(
                color = Color.Red.copy(alpha = fringeAlpha),
                topLeft = Offset(-2f, 0f),
                size = androidx.compose.ui.geometry.Size(4f, size.height)
            )
            drawRect(
                color = Color.Cyan.copy(alpha = fringeAlpha),
                topLeft = Offset(size.width - 2f, 0f),
                size = androidx.compose.ui.geometry.Size(4f, size.height)
            )
        }
    }
}

/**
 * Spicy - Flame particles and heat shimmer effect
 */
@Composable
fun SpicyBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "spicy")

    val flameTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flame"
    )

    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = PI.toFloat() * 2,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val flames = remember { generateFlameParticles(25) }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Hot gradient background
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFAD1457), // Darker pink top
                        PromptColors.SpicyBackground,
                        Color(0xFFF06292) // Lighter pink/orange bottom
                    )
                )
            )

            // Heat shimmer distortion lines
            for (i in 0..20) {
                val y = size.height * (i / 20f)
                val shimmerX = sin(shimmerOffset + i * 0.3f) * 3f

                drawLine(
                    color = Color.White.copy(alpha = 0.03f),
                    start = Offset(shimmerX, y),
                    end = Offset(size.width + shimmerX, y),
                    strokeWidth = 1f
                )
            }

            // Rising flame particles
            flames.forEach { flame ->
                val progress = (flameTime + flame.startOffset) % 1f
                val y = size.height * (1f - progress * 0.6f) // Rise from bottom
                val x = flame.x * size.width + sin(progress * PI * 3 + flame.wobblePhase).toFloat() * 15f

                val alpha = if (progress < 0.2f) progress * 5f
                else if (progress > 0.7f) (1f - progress) * 3.33f
                else 1f

                val flameColor = when {
                    progress < 0.3f -> Color(0xFFFFEB3B) // Yellow at bottom
                    progress < 0.6f -> Color(0xFFFF9800) // Orange in middle
                    else -> Color(0xFFE53935) // Red at top
                }

                drawCircle(
                    color = flameColor.copy(alpha = 0.4f * alpha * flame.alpha),
                    radius = flame.radius * (1f - progress * 0.5f) * size.minDimension * 0.03f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

// ============ Helper Data Classes and Functions ============

private data class FloatingParticle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

private data class GameShape(
    val x: Float,
    val y: Float,
    val size: Float,
    val type: Int, // 0 = circle, 1 = square, 2 = triangle
    val phase: Float,
    val rotationSpeed: Float
)

private data class VirusSpot(
    val x: Float,
    val y: Float,
    val radius: Float,
    val pulseOffset: Float,
    val alpha: Float
)

private data class FlameParticle(
    val x: Float,
    val radius: Float,
    val startOffset: Float,
    val wobblePhase: Float,
    val alpha: Float
)

private data class LavaBlob(
    val baseX: Float,
    val baseY: Float,
    val radius: Float,
    val speedX: Float,
    val speedY: Float,
    val phaseX: Float,
    val phaseY: Float
)

private fun generateFloatingParticles(count: Int): List<FloatingParticle> {
    return List(count) {
        FloatingParticle(
            x = Random.nextFloat(),
            y = Random.nextFloat(),
            radius = Random.nextFloat() * 0.02f + 0.005f,
            speed = Random.nextFloat() * 0.5f + 0.5f,
            phase = Random.nextFloat() * PI.toFloat() * 2
        )
    }
}

private fun generateGameShapes(count: Int): List<GameShape> {
    return List(count) {
        GameShape(
            x = Random.nextFloat(),
            y = Random.nextFloat(),
            size = Random.nextFloat() * 0.08f + 0.03f,
            type = Random.nextInt(3),
            phase = Random.nextFloat() * PI.toFloat() * 2,
            rotationSpeed = Random.nextFloat() * 0.5f + 0.2f
        )
    }
}

private fun generateVirusSpots(count: Int): List<VirusSpot> {
    return List(count) {
        VirusSpot(
            x = Random.nextFloat(),
            y = Random.nextFloat(),
            radius = Random.nextFloat() * 0.15f + 0.05f,
            pulseOffset = Random.nextFloat() * 0.4f + 0.8f,
            alpha = Random.nextFloat() * 0.5f + 0.5f
        )
    }
}

private fun generateFlameParticles(count: Int): List<FlameParticle> {
    return List(count) {
        FlameParticle(
            x = Random.nextFloat() * 0.6f + 0.2f, // Concentrate in center
            radius = Random.nextFloat() * 1.5f + 0.5f,
            startOffset = Random.nextFloat(),
            wobblePhase = Random.nextFloat() * PI.toFloat() * 2,
            alpha = Random.nextFloat() * 0.5f + 0.5f
        )
    }
}

private fun generateLavaBlobs(count: Int): List<LavaBlob> {
    return List(count) {
        LavaBlob(
            baseX = Random.nextFloat() * 0.6f + 0.2f, // Keep away from edges
            baseY = Random.nextFloat() * 0.6f + 0.2f,
            radius = Random.nextFloat() * 0.1f + 0.08f,
            speedX = Random.nextFloat() * 0.5f + 0.3f,
            speedY = Random.nextFloat() * 0.4f + 0.2f,
            phaseX = Random.nextFloat() * PI.toFloat() * 2,
            phaseY = Random.nextFloat() * PI.toFloat() * 2
        )
    }
}

@Composable
private fun FloatingParticles(
    particles: List<FloatingParticle>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "particles")

    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleTime"
    )

    Canvas(modifier = modifier) {
        particles.forEach { particle ->
            val xOffset = sin(time * particle.speed + particle.phase) * 30f
            val yOffset = cos(time * particle.speed * 0.7f + particle.phase) * 20f

            drawCircle(
                color = color,
                radius = particle.radius * size.minDimension,
                center = Offset(
                    particle.x * size.width + xOffset,
                    particle.y * size.height + yOffset
                )
            )
        }
    }
}

private fun DrawScope.drawGameShape(
    shape: GameShape,
    yOffset: Float,
    rotation: Float,
    color: Color
) {
    val centerX = shape.x * size.width
    val centerY = shape.y * size.height + yOffset
    val shapeSize = shape.size * size.minDimension

    rotate(rotation, pivot = Offset(centerX, centerY)) {
        when (shape.type) {
            0 -> drawCircle(color, shapeSize / 2, Offset(centerX, centerY))
            1 -> drawRect(
                color,
                topLeft = Offset(centerX - shapeSize / 2, centerY - shapeSize / 2),
                size = androidx.compose.ui.geometry.Size(shapeSize, shapeSize)
            )
            2 -> {
                val path = Path().apply {
                    moveTo(centerX, centerY - shapeSize / 2)
                    lineTo(centerX + shapeSize / 2, centerY + shapeSize / 2)
                    lineTo(centerX - shapeSize / 2, centerY + shapeSize / 2)
                    close()
                }
                drawPath(path, color)
            }
        }
    }
}

private fun lerp(start: Color, end: Color, fraction: Float): Color {
    return Color(
        red = start.red + (end.red - start.red) * fraction,
        green = start.green + (end.green - start.green) * fraction,
        blue = start.blue + (end.blue - start.blue) * fraction,
        alpha = start.alpha + (end.alpha - start.alpha) * fraction
    )
}

/**
 * Space-themed background with three variations for level progression
 * Level 1: Single planet (close-up view)
 * Level 2: Solar system with orbiting planets and small comets
 * Level 3: Massive galaxy with dual-axis rotation
 */
@Composable
fun SpaceBackground(
    level: Int = 1,
    modifier: Modifier = Modifier
) {
    val stars = remember { generateStars(150) }
    val comets = remember { generateComets(3) } // Fewer, smaller comets for level 2

    val infiniteTransition = rememberInfiniteTransition(label = "space")

    // Continuous time value that never resets visibly
    val timeSeconds by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000000000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    val planetRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "planetRotation"
    )

    // Galaxy rotation (spin)
    val galaxyRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(80000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "galaxyRotation"
    )

    // Galaxy tilt (second axis for 3D effect)
    val galaxyTilt by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(120000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "galaxyTilt"
    )

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Deep space gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0A0E1F), // Deep space blue
                        Color(0xFF050810), // Almost black
                        Color(0xFF000000)  // Pure black
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.3f),
                    radius = size.maxDimension * 1.2f
                )
            )

            // Draw stars with continuous twinkling effect
            stars.forEach { star ->
                // Use timeSeconds for continuous animation - no visible resets
                val twinkleAlpha = (sin(timeSeconds * star.twinkleSpeed + star.phase) + 1f) / 2f
                val alpha = star.baseAlpha * (0.4f + twinkleAlpha * 0.6f)

                drawCircle(
                    color = star.color.copy(alpha = alpha),
                    radius = star.size * size.minDimension,
                    center = Offset(
                        star.x * size.width,
                        star.y * size.height
                    )
                )
            }

            // Level-specific features
            when (level) {
                1 -> {
                    // LEVEL 1: SINGLE PLANET (close-up view)
                    val planetX = size.width * 0.5f
                    val planetY = size.height * 0.45f
                    val planetRadius = size.minDimension * 0.35f // Large, fills much of screen

                    rotate(planetRotation, pivot = Offset(planetX, planetY)) {
                        // Back half of ring (drawn first, appears behind planet)
                        drawArc(
                            color = Color(0xFF8B7FBB).copy(alpha = 0.3f), // Slightly darker/transparent for back
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(planetX - planetRadius * 1.8f, planetY - planetRadius * 0.4f),
                            size = androidx.compose.ui.geometry.Size(planetRadius * 3.6f, planetRadius * 0.8f),
                            style = Stroke(width = 10f)
                        )

                        // Planet body - purple/blue
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF6B4FBB), // Light purple
                                    Color(0xFF4A3499), // Medium purple
                                    Color(0xFF2D1F5C)  // Dark purple
                                ),
                                center = Offset(planetX - planetRadius * 0.3f, planetY - planetRadius * 0.3f),
                                radius = planetRadius * 1.5f
                            ),
                            radius = planetRadius,
                            center = Offset(planetX, planetY)
                        )

                        // Front half of ring (drawn after planet, appears in front)
                        drawArc(
                            color = Color(0xFF8B7FBB).copy(alpha = 0.5f),
                            startAngle = 0f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(planetX - planetRadius * 1.8f, planetY - planetRadius * 0.4f),
                            size = androidx.compose.ui.geometry.Size(planetRadius * 3.6f, planetRadius * 0.8f),
                            style = Stroke(width = 12f)
                        )

                        // Atmospheric glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF6B4FBB).copy(alpha = 0.3f),
                                    Color.Transparent
                                ),
                                center = Offset(planetX, planetY),
                                radius = planetRadius * 1.4f
                            ),
                            radius = planetRadius * 1.4f,
                            center = Offset(planetX, planetY)
                        )
                    }
                }
                2 -> {
                    // LEVEL 2: SOLAR SYSTEM with orbiting planets and small comets
                    // Move sun to upper left to avoid text conflict
                    val sunX = size.width * 0.5f
                    val sunY = size.height * 0.25f

                    // Sun positioned off-center
                    val sunRadius = size.minDimension * 0.08f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFFACD).copy(alpha = 0.9f),
                                Color(0xFFFFD700).copy(alpha = 0.7f),
                                Color(0xFFFF8C00).copy(alpha = 0.4f),
                                Color.Transparent
                            ),
                            center = Offset(sunX, sunY),
                            radius = sunRadius * 3f
                        ),
                        radius = sunRadius * 3f,
                        center = Offset(sunX, sunY)
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF),
                                Color(0xFFFFFACD),
                                Color(0xFFFFD700)
                            ),
                            center = Offset(sunX, sunY),
                            radius = sunRadius
                        ),
                        radius = sunRadius,
                        center = Offset(sunX, sunY)
                    )

                    // Orbiting planets in ellipses (4 planets at different distances)
                    val planets = listOf(
                        Triple(0.15f, 25f, Color(0xFFE27B58)), // Mercury-like (orange)
                        Triple(0.22f, 35f, Color(0xFF4A90E2)), // Earth-like (blue)
                        Triple(0.32f, 50f, Color(0xFFD4A76A)), // Mars-like (tan)
                        Triple(0.42f, 40f, Color(0xFF6B4FBB))  // Jupiter-like (purple)
                    )

                    planets.forEachIndexed { index, (orbitRadius, planetSize, color) ->
                        val speed = 1f - (index * 0.15f) // Inner planets move faster
                        // Slow but visible orbits: ~20-40 seconds per orbit depending on distance
                        val angle = (timeSeconds * 9f * speed + index * 90f) % 360f

                        // Elliptical orbit: wider horizontally, narrower vertically
                        val orbitRadiusX = orbitRadius * size.minDimension
                        val orbitRadiusY = orbitRadius * size.minDimension * 0.6f // More elliptical

                        val angleRad = angle * PI.toFloat() / 180f
                        val orbitX = sunX + orbitRadiusX * cos(angleRad)
                        val orbitY = sunY + orbitRadiusY * sin(angleRad)

                        // Planet with subtle glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    color.copy(alpha = 0.3f),
                                    Color.Transparent
                                ),
                                center = Offset(orbitX, orbitY),
                                radius = planetSize * 2f
                            ),
                            radius = planetSize * 2f,
                            center = Offset(orbitX, orbitY)
                        )

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    color.copy(alpha = 0.9f),
                                    color.copy(alpha = 0.7f),
                                    color.copy(alpha = 0.4f)
                                ),
                                center = Offset(orbitX, orbitY),
                                radius = planetSize
                            ),
                            radius = planetSize,
                            center = Offset(orbitX, orbitY)
                        )
                    }

//                    // Small comets passing through
//                    comets.forEach { comet ->
//                        val cometTime = (timeSeconds * comet.speed + comet.startOffset) % comet.duration
//                        val progress = cometTime / comet.duration
//                        val cometX = (comet.startX + progress * comet.distance * cos(comet.angle)) * size.width
//                        val cometY = (comet.startY + progress * comet.distance * sin(comet.angle)) * size.height
//
//                        if (cometX > -100 && cometX < size.width + 100 &&
//                            cometY > -100 && cometY < size.height + 100) {
//
//                            val fadeAlpha = if (progress < 0.1f) progress / 0.1f
//                            else if (progress > 0.9f) (1f - progress) / 0.1f
//                            else 1f
//
//                            // Smaller tail for level 2
//                            for (i in 0..6) {
//                                val tailAlpha = (1f - i / 6f) * 0.3f * fadeAlpha
//                                val tailOffset = i * 12f
//                                drawCircle(
//                                    color = comet.tailColor.copy(alpha = tailAlpha),
//                                    radius = (comet.size * 0.6f) * size.minDimension,
//                                    center = Offset(
//                                        cometX - tailOffset * cos(comet.angle),
//                                        cometY - tailOffset * sin(comet.angle)
//                                    )
//                                )
//                            }
//
//                            // Comet head (smaller)
//                            drawCircle(
//                                color = Color(0xFFFFFFFF).copy(alpha = 0.8f * fadeAlpha),
//                                radius = comet.size * 0.6f * size.minDimension,
//                                center = Offset(cometX, cometY)
//                            )
//                        }
//                    }
                }
                3 -> {
                    // LEVEL 3: MASSIVE GALAXY with dual-axis rotation
                    val galaxyX = size.width * 0.5f
                    val galaxyY = size.height * 0.45f
                    val galaxyRadius = size.minDimension * 0.45f

                    // Create 3D tilt effect with second rotation axis
                    val tiltFactor = sin(galaxyTilt * PI.toFloat() / 180f)
                    val scaleY = 0.7f + tiltFactor * 0.3f // Vertical compression for perspective

                    // Apply both rotations for epic 3D effect
                    rotate(galaxyRotation, pivot = Offset(galaxyX, galaxyY)) {
                        // Galaxy core - bright center
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFFFFF).copy(alpha = 0.95f),
                                    Color(0xFFFFEEDD).copy(alpha = 0.8f),
                                    Color(0xFFCCAAFF).copy(alpha = 0.6f),
                                    Color(0xFF8866FF).copy(alpha = 0.3f),
                                    Color.Transparent
                                ),
                                center = Offset(galaxyX, galaxyY),
                                radius = galaxyRadius * 0.25f
                            ),
                            radius = galaxyRadius * 0.25f,
                            center = Offset(galaxyX, galaxyY)
                        )

                        // Spiral arms with perspective
                        for (arm in 0..2) {
                            val armRotation = arm * 120f
                            for (i in 0..50) {
                                val spiralAngle = armRotation + i * 10f
                                val spiralRadius = galaxyRadius * (i / 50f) * 0.9f

                                // Apply tilt perspective
                                val spiralAngleRad = spiralAngle * PI.toFloat() / 180f
                                val baseX = cos(spiralAngleRad) * spiralRadius
                                val baseY = sin(spiralAngleRad) * spiralRadius

                                val spiralX = galaxyX + baseX
                                val spiralY = galaxyY + baseY * scaleY // Apply vertical compression

                                val opacity = 0.5f * (1f - i / 50f) * (0.7f + tiltFactor * 0.3f)
                                val particleSize = (8f - i * 0.12f).coerceAtLeast(2f)

                                drawCircle(
                                    color = Color(0xFF9977FF).copy(alpha = opacity),
                                    radius = particleSize,
                                    center = Offset(spiralX, spiralY)
                                )
                            }
                        }

                        // Nebula clouds with perspective
                        for (i in 0..12) {
                            val cloudAngle = i * 30f
                            val cloudRadius = galaxyRadius * 0.65f

                            val cloudAngleRad = cloudAngle * PI.toFloat() / 180f
                            val baseX = cos(cloudAngleRad) * cloudRadius
                            val baseY = sin(cloudAngleRad) * cloudRadius

                            val cloudX = galaxyX + baseX
                            val cloudY = galaxyY + baseY * scaleY

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFF88CC).copy(alpha = 0.2f),
                                        Color(0xFF8866FF).copy(alpha = 0.1f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cloudX, cloudY),
                                    radius = galaxyRadius * 0.2f
                                ),
                                radius = galaxyRadius * 0.2f,
                                center = Offset(cloudX, cloudY)
                            )
                        }

                        // Outer glow (elliptical with tilt)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF9977FF).copy(alpha = 0.15f),
                                    Color.Transparent
                                ),
                                center = Offset(galaxyX, galaxyY),
                                radius = galaxyRadius * 1.1f
                            ),
                            radius = galaxyRadius * 1.1f,
                            center = Offset(galaxyX, galaxyY)
                        )
                    }
                }
            }
        }
    }
}

private data class Star(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color,
    val baseAlpha: Float,
    val twinkleSpeed: Float,
    val phase: Float
)

private data class Comet(
    val startX: Float,
    val startY: Float,
    val angle: Float,
    val size: Float,
    val speed: Float,
    val distance: Float,
    val duration: Float,
    val startOffset: Float,
    val tailColor: Color
)

private fun generateStars(count: Int): List<Star> {
    val colors = listOf(
        Color(0xFFFFFFFF), // White
        Color(0xFFCCDDFF), // Blue-white
        Color(0xFFFFEECC), // Yellow-white
        Color(0xFFFFCCDD)  // Red-white
    )

    return List(count) {
        Star(
            x = Random.nextFloat(),
            y = Random.nextFloat(),
            size = Random.nextFloat() * 0.002f + 0.0005f,
            color = colors.random(),
            baseAlpha = Random.nextFloat() * 0.5f + 0.5f,
            twinkleSpeed = Random.nextFloat() * 0.5f + 0.5f,
            phase = Random.nextFloat() * PI.toFloat() * 2
        )
    }
}

private fun generateComets(count: Int): List<Comet> {
    val cometColors = listOf(
        Color(0xFF88C0FF), // Ice blue
        Color(0xFFAAFFFF), // Cyan
        Color(0xFFFFFFFF), // White
        Color(0xFFCCEEFF), // Light blue
        Color(0xFFAADDFF), // Sky blue
        Color(0xFFFFCCFF)  // Pink
    )

    return List(count) {
        // Random starting edges - top, left, or right
        val edge = Random.nextInt(3)
        val (startX, startY, baseAngle) = when (edge) {
            0 -> Triple(-0.1f, Random.nextFloat() * 0.4f, Random.nextFloat() * 60f + 30f) // Left edge
            1 -> Triple(Random.nextFloat() * 0.6f + 0.2f, -0.1f, Random.nextFloat() * 60f + 60f) // Top edge
            else -> Triple(1.1f, Random.nextFloat() * 0.4f, Random.nextFloat() * 60f + 120f) // Right edge
        }

        Comet(
            startX = startX,
            startY = startY,
            angle = baseAngle * PI.toFloat() / 180f,
            size = Random.nextFloat() * 0.005f + 0.004f,
            speed = Random.nextFloat() * 0.3f + 0.2f,
            distance = Random.nextFloat() * 0.8f + 1.0f,
            duration = Random.nextFloat() * 4f + 3f, // 3-7 seconds per comet
            startOffset = Random.nextFloat() * 20f,
            tailColor = cometColors.random()
        )
    }
}
