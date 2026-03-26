package com.kelson.toucan.ui.screens.multiplayer.funnybirds.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.FunnyBirdsPrompt
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.preview.FunnyBirdsPreviewData

/**
 * Card displaying a prompt that players answer.
 */
@Composable
fun PromptCard(
    prompt: FunnyBirdsPrompt,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (prompt.isBlank) {
                Text(
                    text = "Fill in the blank:",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF666666)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = prompt.text,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = Color(0xFF1A1A1A),
                fontStyle = if (prompt.isBlank) FontStyle.Italic else FontStyle.Normal
            )
        }
    }
}

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewPromptCardQuestion() {
    MaterialTheme {
        PromptCard(
            prompt = FunnyBirdsPreviewData.samplePrompts[0]
        )
    }
}

@Preview
@Composable
private fun PreviewPromptCardBlank() {
    MaterialTheme {
        PromptCard(
            prompt = FunnyBirdsPreviewData.samplePrompts[1]
        )
    }
}
