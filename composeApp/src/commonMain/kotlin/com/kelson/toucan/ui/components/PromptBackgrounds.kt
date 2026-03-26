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
            effectiveType == PromptType.BottomsUp -> BottomsUpBackground(modifier = Modifier.fillMaxSize())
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
private fun NormalBackground(modifier: Modifier = Modifier) {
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
 */
@Composable
fun VirusBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "virus")

    val blobTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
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

    val blobs = remember { generateLavaBlobs(6) }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {

            // --- Soft toxic gradient background ---
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2E2A), // Deep teal
                        Color(0xFF134E4A), // Muted green-blue
                        Color(0xFF0F3D36)  // Dark algae
                    )
                )
            )

            blobs.forEach { blob ->
                val xOffset =
                    sin(blobTime * blob.speedX + blob.phaseX) * size.width * 0.12f
                val yOffset =
                    cos(blobTime * blob.speedY + blob.phaseY) * size.height * 0.15f

                val center = Offset(
                    blob.baseX * size.width + xOffset,
                    blob.baseY * size.height + yOffset
                )

                val radius =
                    blob.radius * size.minDimension * pulse *
                            (0.85f + sin(blobTime + blob.phaseY) * 0.15f)

                // --- Outer jelly glow ---
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4ADE80).copy(alpha = 0.18f),
                            Color(0xFF22D3EE).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 2f
                    ),
                    center = center,
                    radius = radius * 2f
                )

                // --- Middle blob ---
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

                // --- Core ---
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

            // --- Soft vignette to frame content ---
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.25f)
                    ),
                    center = center,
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
 * Bottoms Up - Rising bubbles animation (champagne bubbles)
 */
@Composable
fun BottomsUpBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "bottomsUp")

    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubbleTime"
    )

    val bubbles = remember { generateBubbles(20) }

    Box(modifier = modifier) {
        // Gradient background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF1C1), // Soft golden foam (top highlight)
                        Color(0xFFFFD54F), // Champagne gold
                        Color(0xFFFFB300), // Rich amber
                        Color(0xFFFFA000)  // Deep honey base
                    )
                )
            )
        }

        // Rising bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            bubbles.forEach { bubble ->
                val progress = (time + bubble.startOffset) % 1f
                val y = size.height * (1f - progress) // Rise from bottom to top
                val x = bubble.x * size.width + sin(progress * PI * 2 + bubble.wobblePhase).toFloat() * 20f

                // Bubble gets slightly smaller as it rises
                val scale = 1f - (progress * 0.3f)
                val alpha = if (progress < 0.1f) progress * 10f
                else if (progress > 0.9f) (1f - progress) * 10f
                else 1f

                drawCircle(
                    color = Color.White.copy(alpha = 0.15f * alpha),
                    radius = bubble.radius * scale * size.minDimension * 0.05f,
                    center = Offset(x, y)
                )

                // Inner highlight
                drawCircle(
                    color = Color.White.copy(alpha = 0.25f * alpha),
                    radius = bubble.radius * scale * size.minDimension * 0.02f,
                    center = Offset(x - bubble.radius * 2, y - bubble.radius * 2)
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

private data class Bubble(
    val x: Float,
    val radius: Float,
    val startOffset: Float,
    val wobblePhase: Float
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

private fun generateBubbles(count: Int): List<Bubble> {
    return List(count) {
        Bubble(
            x = Random.nextFloat(),
            radius = Random.nextFloat() * 1.5f + 0.5f,
            startOffset = Random.nextFloat(),
            wobblePhase = Random.nextFloat() * PI.toFloat() * 2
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
