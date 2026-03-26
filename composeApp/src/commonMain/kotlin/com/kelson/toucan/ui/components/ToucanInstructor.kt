package com.kelson.toucan.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.kelson.toucan.ui.utils.isLandscape
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.big_toucan

/**
 * A fun instruction screen component featuring the Toucan mascot
 * with a dialogue box that uses a typewriter effect.
 *
 * Tap the dialogue to instantly complete the typing animation.
 *
 * @param speakerName The name shown above the dialogue box (e.g., "Toucan")
 * @param message The instruction text to display with typing animation
 * @param typingSpeed Milliseconds per character (lower = faster)
 * @param onTypingComplete Callback when typing animation finishes
 * @param modifier Modifier for the component
 */
@Composable
fun ToucanInstructor(
    speakerName: String = "Toucan",
    message: String,
    typingSpeed: Long = 30L,
    onTypingComplete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var displayedText by remember(message) { mutableStateOf("") }
    var isTypingComplete by remember(message) { mutableStateOf(false) }
    var skipRequested by remember(message) { mutableStateOf(false) }

    // Blinking cursor animation
    val infiniteTransition = rememberInfiniteTransition(label = "cursor")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorBlink"
    )

    // Typing effect with skip support
    LaunchedEffect(message, skipRequested) {
        if (skipRequested && !isTypingComplete) {
            // Instantly show full message
            displayedText = message
            isTypingComplete = true
            onTypingComplete?.invoke()
            return@LaunchedEffect
        }

        if (displayedText.isEmpty()) {
            for (i in message.indices) {
                if (skipRequested) {
                    displayedText = message
                    break
                }
                displayedText = message.substring(0, i + 1)
                delay(typingSpeed)
            }

            isTypingComplete = true
            onTypingComplete?.invoke()
        }
    }

    // Handle tap to skip
    fun onTapToSkip() {
        if (!isTypingComplete) {
            skipRequested = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isLandscape()) {
            // Animated pixel toucan GIF
            if (isTypingComplete) {
                Image(
                    painterResource(Res.drawable.big_toucan),
                    contentDescription = "Toucan",
                    modifier = Modifier.size(180.dp)
                )
            } else {
                AsyncImage(
                    model = ImageRequest.Builder(LocalPlatformContext.current)
                        .data(Res.getUri("drawable/talking_toucan.gif"))
                        .build(),
                    contentDescription = "Toucan",
                    modifier = Modifier.size(180.dp)
                )
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        // Dialogue box - tap to skip typing animation
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null, // No ripple effect
                    onClick = { onTapToSkip() }
                )
        ) {
            // Speaker name tag
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF2C3E50),
                                Color(0xFF34495E)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = Color(0xFFE0C068),
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = speakerName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE0C068),
                    letterSpacing = 1.sp
                )
            }

            // Main dialogue box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 12.dp,
                            bottomStart = 12.dp,
                            bottomEnd = 12.dp
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1C2833),
                                Color(0xFF17202A)
                            )
                        )
                    )
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFE0C068),
                                Color(0xFFC9A227),
                                Color(0xFFE0C068)
                            )
                        ),
                        shape = RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 12.dp,
                            bottomStart = 12.dp,
                            bottomEnd = 12.dp
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Text with cursor
                    Text(
                        text = buildString {
                            append(displayedText)
                            if (!isTypingComplete) {
                                append("▌")
                            }
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 28.sp
                        ),
                        color = if (!isTypingComplete) {
                            Color.White.copy(alpha = 0.95f)
                        } else {
                            Color.White
                        },
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )

                    // Continue indicator when typing is complete
                    if (isTypingComplete) {
                        Text(
                            text = "▼",
                            color = Color(0xFFE0C068).copy(alpha = cursorAlpha),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
