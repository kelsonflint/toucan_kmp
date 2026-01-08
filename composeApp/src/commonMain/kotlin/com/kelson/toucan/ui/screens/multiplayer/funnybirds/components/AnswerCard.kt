package com.kelson.toucan.ui.screens.multiplayer.funnybirds.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.FunnyBirdsAnswer
import com.kelson.toucan.ui.screens.multiplayer.funnybirds.FunnyBirdsColors

/**
 * Card displaying an answer during the voting phase.
 */
@Composable
fun AnswerCard(
    answer: FunnyBirdsAnswer,
    cardColor: Color,
    isSelected: Boolean = false,
    voteCount: Int? = null,
    showAuthor: Boolean = false,
    authorName: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) FunnyBirdsColors.SelectedAnswerColor else cardColor,
        animationSpec = tween(300),
        label = "answer_color"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor.copy(alpha = 0.15f)
        ),
        border = BorderStroke(
            width = if (isSelected) 3.dp else 2.dp,
            color = if (isSelected) FunnyBirdsColors.SelectedAnswerColor else cardColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Answer text
            Text(
                text = "\"${answer.answerText}\"",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Vote count or author name
            if (voteCount != null || showAuthor) {
                Spacer(modifier = Modifier.height(12.dp))

                if (voteCount != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$voteCount vote${if (voteCount != 1) "s" else ""}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cardColor
                        )
                    }
                }

                if (showAuthor && authorName != null) {
                    Text(
                        text = "- $authorName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Selection indicator
            if (isSelected) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = FunnyBirdsColors.SelectedAnswerColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Your vote",
                        style = MaterialTheme.typography.labelLarge,
                        color = FunnyBirdsColors.SelectedAnswerColor
                    )
                }
            }
        }
    }
}

// ==================== PREVIEWS ====================

@Preview
@Composable
private fun PreviewAnswerCardNormal() {
    MaterialTheme {
        AnswerCard(
            answer = FunnyBirdsAnswer("prompt_1", "player_0", "I'm actually your long-lost twin"),
            cardColor = FunnyBirdsColors.Answer1Color
        )
    }
}

@Preview
@Composable
private fun PreviewAnswerCardSelected() {
    MaterialTheme {
        AnswerCard(
            answer = FunnyBirdsAnswer("prompt_1", "player_0", "I'm actually your long-lost twin"),
            cardColor = FunnyBirdsColors.Answer1Color,
            isSelected = true
        )
    }
}

@Preview
@Composable
private fun PreviewAnswerCardWithVotes() {
    MaterialTheme {
        AnswerCard(
            answer = FunnyBirdsAnswer("prompt_1", "player_0", "I'm actually your long-lost twin"),
            cardColor = FunnyBirdsColors.Answer1Color,
            voteCount = 3,
            showAuthor = true,
            authorName = "Alice"
        )
    }
}
