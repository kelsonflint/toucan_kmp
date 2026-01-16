package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.ui.screens.multiplayer.mafia.MafiaColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * A circular gathering of player emojis around a campfire.
 * Players sit in a circle, and dead players fade away.
 *
 * @param players List of all players (alive and dead)
 * @param showCampfire Whether to show the campfire in the center
 * @param circleRadius The radius of the player circle
 * @param animateIn Whether to animate players approaching from outside the circle
 * @param showNames Whether to show player names below their characters
 * @param highlightedPlayerIndex Index of player being introduced (glows brighter)
 * @param modifier Modifier for the component
 */
@Composable
fun GatheringCircle(
    players: List<MafiaPlayer>,
    showCampfire: Boolean = true,
    circleRadius: Dp = 120.dp,
    animateIn: Boolean = false,
    showNames: Boolean = false,
    highlightedPlayerIndex: Int? = null,
    modifier: Modifier = Modifier
) {
    // Campfire flicker animation
    val infiniteTransition = rememberInfiniteTransition(label = "campfire")
    val flickerScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flickerScale"
    )
    val flickerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flickerAlpha"
    )

    Box(
        modifier = modifier.size(circleRadius * 2 + 80.dp),
        contentAlignment = Alignment.Center
    ) {
        // Campfire in center
        if (showCampfire) {
            Campfire(
                scale = flickerScale,
                alpha = flickerAlpha,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Players arranged in circle
        players.forEachIndexed { index, player ->
            val angle = (2 * PI * index / players.size) - PI / 2 // Start from top
            val isHighlighted = highlightedPlayerIndex == index

            if (animateIn) {
                AnimatedPlayerEmoji(
                    player = player,
                    angle = angle,
                    targetRadius = circleRadius,
                    animationDelay = index * 100, // Stagger the animations
                    showName = showNames,
                    isHighlighted = isHighlighted,
                    modifier = Modifier
                )
            } else {
                val x = (cos(angle) * circleRadius.value).dp
                val y = (sin(angle) * circleRadius.value).dp
                PlayerEmoji(
                    player = player,
                    showName = showNames,
                    isHighlighted = isHighlighted,
                    modifier = Modifier.offset(x = x, y = y)
                )
            }
        }
    }
}

/**
 * A player emoji that animates from outside the circle to its final position.
 */
@Composable
private fun AnimatedPlayerEmoji(
    player: MafiaPlayer,
    angle: Double,
    targetRadius: Dp,
    animationDelay: Int,
    showName: Boolean = false,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Animation progress from 0 (far outside) to 1 (at target position)
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(animationDelay.toLong())
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            )
        )
    }

    // Start from 2.5x the target radius (outside the visible area)
    val startRadius = targetRadius.value * 2.5f
    val currentRadius = startRadius + (targetRadius.value - startRadius) * animationProgress.value

    val x = (cos(angle) * currentRadius).dp
    val y = (sin(angle) * currentRadius).dp

    // Also fade in as they approach
    val alpha = animationProgress.value

    PlayerEmoji(
        player = player,
        showName = showName,
        isHighlighted = isHighlighted,
        modifier = modifier
            .offset(x = x, y = y)
            .alpha(if (player.isAlive) alpha else alpha * 0.3f),
        applyDeathAlpha = false // We handle alpha ourselves
    )
}

/**
 * A single player emoji with their character displayed.
 * Fades out and shows X if dead.
 *
 * @param player The player to display
 * @param showName Whether to show the player's name below their character
 * @param isHighlighted Whether this player is currently being introduced
 * @param modifier Modifier (may include alpha from parent animation)
 * @param applyDeathAlpha Whether to apply automatic death alpha (false when parent handles it)
 */
@Composable
private fun PlayerEmoji(
    player: MafiaPlayer,
    showName: Boolean = false,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier,
    applyDeathAlpha: Boolean = true
) {
    val alpha by animateFloatAsState(
        targetValue = if (player.isAlive || !applyDeathAlpha) 1f else 0.3f,
        animationSpec = tween(500),
        label = "playerAlpha"
    )

    // Highlight animation for the currently introduced player
    val highlightScale by animateFloatAsState(
        targetValue = if (isHighlighted) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "highlightScale"
    )

    Column(
        modifier = modifier
            .alpha(alpha)
            .scale(highlightScale),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            // Highlight glow effect
            if (isHighlighted) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFE0C068).copy(alpha = 0.6f),
                                    Color(0xFFE0C068).copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )
            }

            // Character emoji
            Text(
                text = player.character.emoji,
                fontSize = 36.sp,
                textAlign = TextAlign.Center
            )

            // Death indicator
            if (!player.isAlive) {
                Text(
                    text = "\u274C", // Red X
                    fontSize = 24.sp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-4).dp)
                )
            }
        }

        // Player name
        if (showName) {
            Text(
                text = player.name,
                fontSize = 10.sp,
                color = if (isHighlighted) Color(0xFFE0C068) else Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .widthIn(max = 60.dp)
                    .padding(top = 2.dp)
            )
        }
    }
}

/**
 * Animated campfire emoji with glow effect.
 */
@Composable
private fun Campfire(
    scale: Float,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer glow
        Box(
            modifier = Modifier
                .size(70.dp)
                .scale(scale * 1.2f)
                .alpha(alpha * 0.4f)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MafiaColors.CampfireGlow,
                            MafiaColors.CampfireGlow.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Inner glow
        Box(
            modifier = Modifier
                .size(50.dp)
                .scale(scale)
                .alpha(alpha * 0.6f)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            MafiaColors.CampfireCore,
                            MafiaColors.CampfireGlow,
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Fire emoji
        Text(
            text = "\uD83D\uDD25", // Fire emoji
            fontSize = 40.sp,
            modifier = Modifier.scale(scale)
        )
    }
}

/**
 * A compact horizontal row of player emojis for use during day phases.
 * Shows all players with dead ones faded.
 */
@Composable
fun PlayerGatheringRow(
    players: List<MafiaPlayer>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        players.forEach { player ->
            PlayerEmojiSmall(
                player = player,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

/**
 * A smaller player emoji for the row display.
 */
@Composable
private fun PlayerEmojiSmall(
    player: MafiaPlayer,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue = if (player.isAlive) 1f else 0.25f,
        animationSpec = tween(500),
        label = "playerAlphaSmall"
    )

    Box(
        modifier = modifier
            .size(36.dp)
            .alpha(alpha)
            .then(
                if (!player.isAlive) {
                    Modifier.border(1.dp, Color.Red.copy(alpha = 0.5f), CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = player.character.emoji,
            fontSize = 24.sp,
            textAlign = TextAlign.Center
        )

        if (!player.isAlive) {
            Text(
                text = "\u274C",
                fontSize = 12.sp,
                modifier = Modifier.offset(y = (-2).dp)
            )
        }
    }
}
