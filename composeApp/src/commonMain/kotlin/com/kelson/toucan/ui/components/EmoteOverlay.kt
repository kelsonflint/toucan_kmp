package com.kelson.toucan.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Data class representing an active emote being displayed
 */
data class ActiveEmote(
    val id: Long,
    val playerName: String,
    val emoji: String,
    val timestamp: Long,
    // Random trajectory parameters - generated once when emote is created
    val startAngle: Float = Random.nextFloat() * 360f,  // Entry angle in degrees
    val speed: Float = 0.8f + Random.nextFloat() * 0.4f  // Speed multiplier (0.8 - 1.2)
)

/**
 * Available emotes for players to send
 */
val AVAILABLE_EMOTES = listOf(
    "\uD83D\uDE02", // Laughing
    "\uD83D\uDD25", // Fire
    "\uD83D\uDC4D", // Thumbs up
    "\uD83D\uDC4E", // Thumbs down
    "\uD83E\uDD14", // Thinking
    "\uD83D\uDE31", // Shocked
    "\uD83C\uDF89", // Party
    "\uD83D\uDC80", // Skull
    "\u2764\uFE0F", // Heart
    "\uD83D\uDE22", // Crying
    "\uD83D\uDE0E", // Cool
    "\uD83E\uDD21"  // Clown
)

/**
 * Overlay that displays emotes from players.
 * Emotes fly across the screen like beautiful comets with random trajectories.
 *
 * IMPORTANT: This overlay must NOT block clicks or user input to content below.
 * All child composables are non-interactive to allow click-through.
 */
@Composable
fun EmoteOverlay(
    activeEmotes: List<ActiveEmote>,
    modifier: Modifier = Modifier
) {
    // Non-interactive overlay - does not consume pointer events
    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val maxWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val maxHeightPx = with(LocalDensity.current) { maxHeight.toPx() }

        activeEmotes.forEach { emote ->
            key(emote.id) {
                CometEmote(
                    emote = emote,
                    screenWidth = maxWidthPx,
                    screenHeight = maxHeightPx
                )
            }
        }
    }
}

/**
 * Emote that flies across the screen like a comet.
 * Starts from a random edge and travels across with a glowing trail effect.
 */
@Composable
private fun CometEmote(
    emote: ActiveEmote,
    screenWidth: Float,
    screenHeight: Float
) {
    // Animation duration based on speed
    val duration = (2000 / emote.speed).toInt()

    // Animate progress from 0 to 1
    val progress = remember { Animatable(0f) }

    LaunchedEffect(emote.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = duration,
                easing = LinearEasing
            )
        )
    }

    // Calculate start and end positions based on angle
    val angleRad = (emote.startAngle * PI / 180f).toFloat()

    // Start from outside the screen on one side
    val travelDistance = (screenWidth + screenHeight) * 0.8f

    // Calculate direction vector
    val dirX = cos(angleRad)
    val dirY = sin(angleRad)

    // Start position: center of screen minus half the travel distance in direction
    val startX = screenWidth / 2 - dirX * travelDistance / 2
    val startY = screenHeight / 2 - dirY * travelDistance / 2

    // Current position
    val currentX = startX + dirX * travelDistance * progress.value
    val currentY = startY + dirY * travelDistance * progress.value

    // Alpha: fade in at start, fade out at end
    val alpha = when {
        progress.value < 0.1f -> progress.value / 0.1f  // Fade in
        progress.value > 0.7f -> (1f - progress.value) / 0.3f  // Fade out
        else -> 1f
    }

    // Scale: start small, grow, then shrink slightly at end
    val scale = when {
        progress.value < 0.15f -> 0.5f + progress.value / 0.15f * 0.5f  // Grow
        progress.value > 0.8f -> 1f - (progress.value - 0.8f) / 0.2f * 0.3f  // Shrink
        else -> 1f
    }

    // Slight rotation based on travel direction
    val rotation = emote.startAngle - 90f  // Point in direction of travel

    if (alpha > 0.01f) {
        Box(
            modifier = Modifier
                .offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
                .graphicsLayer {
                    this.alpha = alpha
                    scaleX = scale
                    scaleY = scale
                    rotationZ = rotation * 0.1f  // Subtle tilt
                }
        ) {
            // Comet tail (subtle glow trail)
            Box(
                modifier = Modifier
                    .offset(x = (-20).dp, y = 0.dp)
                    .alpha(0.3f)
            ) {
                Text(
                    text = emote.emoji,
                    fontSize = 40.sp,
                    modifier = Modifier.alpha(0.5f)
                )
            }

            // Main emote with background (non-interactive Box instead of Card)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.8f),
                shadowElevation = 12.dp,
                modifier = Modifier
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = emote.emoji,
                        fontSize = 44.sp
                    )
                    Text(
                        text = emote.playerName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Emote picker button that shows a popup with available emotes
 */
@Composable
fun EmoteButton(
    onEmoteSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White.copy(alpha = 0.8f)
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(
            onClick = { showPicker = !showPicker }
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEmotions,
                contentDescription = "Send emote",
                tint = tint,
                modifier = Modifier.size(28.dp)
            )
        }

        // Emote picker dropdown
        DropdownMenu(
            expanded = showPicker,
            onDismissRequest = { showPicker = false }
        ) {
            EmoteGrid(
                onEmoteSelected = { emoji ->
                    showPicker = false
                    onEmoteSelected(emoji)
                }
            )
        }
    }
}

@Composable
private fun EmoteGrid(
    onEmoteSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.padding(8.dp)
    ) {
        // Display emotes in rows of 4
        AVAILABLE_EMOTES.chunked(4).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { emoji ->
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onEmoteSelected(emoji) },
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emoji,
                                fontSize = 28.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
