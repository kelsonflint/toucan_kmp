package com.kelson.toucan.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Confetti piece data
 */
private data class ConfettiPiece(
    val startX: Float,
    val startY: Float,
    val color: Color,
    val size: Float,
    val velocityX: Float,
    val velocityY: Float,
    val rotation: Float,
    val rotationSpeed: Float
)

/**
 * Celebratory confetti animation
 */
@Composable
fun ConfettiAnimation(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    val confettiColors = listOf(
        Color(0xFFFFC700), // Gold
        Color(0xFFFF5252), // Red
        Color(0xFF00E676), // Green
        Color(0xFF2979FF), // Blue
        Color(0xFFD500F9), // Purple
        Color(0xFFFF6D00), // Orange
    )

    val confettiPieces = remember {
        List(60) {
            val startX = Random.nextFloat()
            ConfettiPiece(
                startX = startX,
                startY = -0.1f,
                color = confettiColors.random(),
                size = Random.nextFloat() * 8f + 4f,
                velocityX = (Random.nextFloat() - 0.5f) * 0.3f,
                velocityY = Random.nextFloat() * 0.4f + 0.3f,
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 10f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    // Auto-complete after animation duration
    LaunchedEffect(Unit) {
        delay(3000)
        onComplete()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        confettiPieces.forEach { piece ->
            val x = width * (piece.startX + piece.velocityX * progress)
            val y = height * (piece.startY + piece.velocityY * progress)
            val currentRotation = piece.rotation + piece.rotationSpeed * progress * 360f

            // Draw confetti piece as a small rectangle
            rotate(currentRotation, Offset(x, y)) {
                drawRect(
                    color = piece.color.copy(alpha = 1f - progress * 0.5f),
                    topLeft = Offset(x - piece.size / 2, y - piece.size),
                    size = androidx.compose.ui.geometry.Size(piece.size, piece.size * 2)
                )
            }
        }
    }
}

/**
 * Star burst animation
 */
@Composable
fun StarBurstAnimation(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    val starColors = listOf(
        Color(0xFFFFC700), // Gold
        Color(0xFFFFD700), // Light gold
        Color(0xFFFFE082), // Pale gold
    )

    val infiniteTransition = rememberInfiniteTransition(label = "starburst")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    LaunchedEffect(Unit) {
        delay(2000)
        onComplete()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val maxRadius = minOf(size.width, size.height) / 2

        // Draw multiple star rays
        for (i in 0 until 12) {
            val angle = (i * 30f) * (kotlin.math.PI / 180f).toFloat()
            val startRadius = maxRadius * 0.2f * progress
            val endRadius = maxRadius * progress

            val startX = centerX + cos(angle) * startRadius
            val startY = centerY + sin(angle) * startRadius
            val endX = centerX + cos(angle) * endRadius
            val endY = centerY + sin(angle) * endRadius

            val path = Path().apply {
                moveTo(startX, startY)
                lineTo(endX, endY)
            }

            drawPath(
                path = path,
                color = starColors[i % starColors.size].copy(alpha = 1f - progress),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f * (1f - progress))
            )
        }

        // Center glow
        drawCircle(
            color = Color(0xFFFFC700).copy(alpha = (1f - progress) * 0.5f),
            radius = maxRadius * 0.3f * (1f - progress),
            center = Offset(centerX, centerY)
        )
    }
}

/**
 * Success checkmark animation
 */
@Composable
fun SuccessCheckmarkAnimation(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    var progress by remember { mutableStateOf(0f) }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "checkmark"
    )

    LaunchedEffect(Unit) {
        progress = 1f
        delay(1000)
        onComplete()
    }

    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val circleRadius = minOf(size.width, size.height) / 3

        // Background circle
        drawCircle(
            color = Color(0xFF4CAF50),
            radius = circleRadius * animatedProgress,
            center = Offset(centerX, centerY)
        )

        if (animatedProgress > 0.5f) {
            val checkProgress = (animatedProgress - 0.5f) * 2f

            val checkPath = Path().apply {
                val checkSize = circleRadius * 0.6f
                val checkStartX = centerX - checkSize * 0.4f
                val checkStartY = centerY
                val checkMidX = centerX - checkSize * 0.1f
                val checkMidY = centerY + checkSize * 0.3f
                val checkEndX = centerX + checkSize * 0.4f
                val checkEndY = centerY - checkSize * 0.3f

                moveTo(checkStartX, checkStartY)

                if (checkProgress > 0.5f) {
                    lineTo(checkMidX, checkMidY)
                    val secondProgress = (checkProgress - 0.5f) * 2f
                    val currentX = checkMidX + (checkEndX - checkMidX) * secondProgress
                    val currentY = checkMidY + (checkEndY - checkMidY) * secondProgress
                    lineTo(currentX, currentY)
                } else {
                    val firstProgress = checkProgress * 2f
                    val currentX = checkStartX + (checkMidX - checkStartX) * firstProgress
                    val currentY = checkStartY + (checkMidY - checkStartY) * firstProgress
                    lineTo(currentX, currentY)
                }
            }

            drawPath(
                path = checkPath,
                color = Color.White,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 8f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }
    }
}
