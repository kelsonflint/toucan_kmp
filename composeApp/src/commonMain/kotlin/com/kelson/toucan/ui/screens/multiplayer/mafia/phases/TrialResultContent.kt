package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.DialoguePanel

/**
 * Content shown after the trial voting phase.
 * Displays the result of the vote and shows victim's "last words" if eliminated.
 */
@Composable
fun TrialResultContent(
    announcement: String,
    victimNotes: String?,
    victimName: String?,
    isHost: Boolean,
    onContinue: () -> Unit
) {
    var showLastWords by remember(announcement) { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "⚖️ The Verdict",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isHost) {
                Button(onClick = onContinue) {
                    Text("Continue to Night")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Dialogue panel at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (isHost) 80.dp else 16.dp)
        ) {
            // Main verdict announcement
            DialoguePanel(
                text = announcement,
                speakerName = "Talking Toucan",
                typingSpeed = 40L,
                onTypingComplete = {
                    if (!victimNotes.isNullOrBlank() && victimName != null) {
                        showLastWords = true
                    }
                }
            )

            // Victim's notes (last words) - shown after main announcement
            if (showLastWords && !victimNotes.isNullOrBlank() && victimName != null) {
                Spacer(modifier = Modifier.height(8.dp))

                DialoguePanel(
                    text = "\"$victimNotes\"",
                    speakerName = "$victimName's Last Words",
                    typingSpeed = 35L
                )
            }
        }
    }
}
