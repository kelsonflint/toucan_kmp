package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.DialoguePanel

/**
 * Content shown during the morning announcement phase.
 * The "Talking Toucan" narrates what happened during the night.
 * If a victim was found, their notes ("last words") are read aloud.
 */
@Composable
fun MorningAnnouncementContent(
    announcement: String,
    dayNumber: Int,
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
                text = "\uD83C\uDF05 Day $dayNumber",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isHost) {
                Button(onClick = onContinue) {
                    Text("Continue to Discussion")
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
            // Main announcement dialogue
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
