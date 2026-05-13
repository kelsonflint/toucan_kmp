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
 * with a playful speech bubble.
 *
 * @param message The instruction text to display
 * @param modifier Modifier for the component
 */
@Composable
fun ToucanInstructor(
    speakerName: String = "Toucan",  // Kept for backwards compatibility
    message: String,
    typingSpeed: Long = 30L,  // Kept for backwards compatibility
    onTypingComplete: (() -> Unit)? = null,  // Kept for backwards compatibility
    modifier: Modifier = Modifier
) {
    // Immediately trigger completion callback
    LaunchedEffect(Unit) {
        onTypingComplete?.invoke()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isLandscape()) {
            // Animated toucan GIF
            AsyncImage(
                model = ImageRequest.Builder(LocalPlatformContext.current)
                    .data(Res.getUri("drawable/talking_toucan.gif"))
                    .build(),
                contentDescription = "Toucan",
                modifier = Modifier.size(180.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Playful speech bubble
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(
                    width = 3.dp,
                    color = Color(0xFF52B788),  // Bright tropical green
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(24.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 26.sp
                ),
                color = Color(0xFF1B4332),  // Deep forest green for readability
                fontSize = 17.sp
            )
        }
    }
}
