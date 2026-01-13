package com.kelson.toucan.ui.screens.multiplayer.mafia.phases

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.MafiaPlayer
import com.kelson.toucan.domain.models.NightActionResult
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.DialoguePanel
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.GatheringCircle
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.JungleBackground
import com.kelson.toucan.ui.screens.multiplayer.mafia.components.SunriseBackground

/**
 * Content shown during the morning announcement phase.
 * The "Talking Toucan" narrates what happened during the night.
 * Players also see their personal night action results.
 * If a victim was found, their notes ("last words") are read aloud.
 */
@Composable
fun MorningAnnouncementContent(
    announcement: String,
    dayNumber: Int,
    players: List<MafiaPlayer>,
    victimNotes: String?,
    victimName: String?,
    nightResult: NightActionResult?,
    isHost: Boolean,
    onContinue: () -> Unit
) {
    var showLastWords by remember(announcement) { mutableStateOf(false) }
    var showNightResult by remember(announcement) { mutableStateOf(false) }

    JungleBackground() {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "\uD83C\uDF05 Day $dayNumber",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )


                // Show personal night result in a card if available
                if (nightResult != null && showNightResult) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "\uD83D\uDD2E Your Night Vision",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = nightResult.resultMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(150.dp))

                // Players gather around the campfire, animating in from outside
                GatheringCircle(
                    players = players,
                    showCampfire = true,
                    circleRadius = 90.dp,
                    animateIn = true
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
                        // Show night result after announcement
                        if (nightResult != null) {
                            showNightResult = true
                        }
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
}
