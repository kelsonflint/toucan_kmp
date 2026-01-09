package com.kelson.toucan.ui.screens.multiplayer.mafia.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import kotlinx.coroutines.delay

/**
 * A dialogue panel that displays text with a typewriter effect.
 * Styled to look like a classic RPG/visual novel dialogue box.
 *
 * @param text The full text to display with typing animation
 * @param speakerName Optional name of the speaker to show above the dialogue
 * @param typingSpeed Milliseconds per character (lower = faster)
 * @param onTypingComplete Callback when typing animation finishes
 * @param modifier Modifier for the panel
 */
@Composable
fun DialoguePanel(
    text: String,
    speakerName: String? = null,
    typingSpeed: Long = 35L,
    onTypingComplete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var displayedText by remember(text) { mutableStateOf("") }
    var isTypingComplete by remember(text) { mutableStateOf(false) }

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

    // Typing effect
    LaunchedEffect(text) {
        displayedText = ""
        isTypingComplete = false

        for (i in text.indices) {
            displayedText = text.substring(0, i + 1)
            delay(typingSpeed)
        }

        isTypingComplete = true
        onTypingComplete?.invoke()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Speaker name tag
        if (speakerName != null) {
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
        }

        // Main dialogue box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        topStart = if (speakerName != null) 0.dp else 12.dp,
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
                        topStart = if (speakerName != null) 0.dp else 12.dp,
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

/**
 * A simpler dialogue panel variant for status messages.
 * No speaker name, more compact styling.
 */
@Composable
fun StatusDialoguePanel(
    text: String,
    typingSpeed: Long = 30L,
    textColor: Color = Color.White,
    onTypingComplete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var displayedText by remember(text) { mutableStateOf("") }
    var isTypingComplete by remember(text) { mutableStateOf(false) }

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

    // Typing effect
    LaunchedEffect(text) {
        displayedText = ""
        isTypingComplete = false

        for (i in text.indices) {
            displayedText = text.substring(0, i + 1)
            delay(typingSpeed)
        }

        isTypingComplete = true
        onTypingComplete?.invoke()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.6f))
            .border(
                width = 2.dp,
                color = Color.White.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = buildString {
                append(displayedText)
                if (!isTypingComplete) {
                    append("▌")
                }
            },
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 26.sp
            ),
            color = textColor.copy(alpha = if (!isTypingComplete) 0.95f else 1f),
            fontSize = 16.sp
        )
    }
}
