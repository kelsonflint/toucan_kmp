package com.kelson.toucan.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelson.toucan.ui.components.ToucanInstructor
import com.kelson.toucan.ui.components.WaterReminderDialog
import com.kelson.toucan.ui.utils.isLandscape
import com.kelson.toucan.ui.viewmodel.DiscussionUiState
import com.kelson.toucan.ui.viewmodel.DiscussionViewModel

private val DiscussionPurple = Color(0xFF7C4DFF)
private val DiscussionPurpleDark = Color(0xFF5E35B1)
private val DiscussionPurpleLight = Color(0xFFB388FF)

@Composable
fun DiscussionGameScreen(
    deckId: String,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit,
    viewModel: DiscussionViewModel = viewModel { DiscussionViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(deckId) {
        viewModel.initialize(deckId)
    }

    when (val state = uiState) {
        is DiscussionUiState.Loading -> DiscussionLoadingContent()
        is DiscussionUiState.GetReady -> DiscussionGetReadyContent(
            onStart = { viewModel.startGame() }
        )
        is DiscussionUiState.SelectingTopic -> SelectingTopicContent(
            topics = state.topics,
            topicsRemaining = state.topicsRemaining,
            onSelectTopic = { viewModel.selectTopic(it) },
            onExit = onExit
        )
        is DiscussionUiState.ViewingTopic -> ViewingTopicContent(
            topic = state.topic,
            topicsRemaining = state.topicsRemaining,
            onNext = { viewModel.nextRound() },
            onExit = onExit
        )
        is DiscussionUiState.GameOver -> DiscussionGameOverContent(
            onPlayAgain = onPlayAgain,
            onExit = onExit
        )
        is DiscussionUiState.Error -> DiscussionErrorContent(
            message = state.message,
            onExit = onExit
        )
    }
}

@Composable
private fun DiscussionLoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscussionPurple),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = Color.White,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
private fun DiscussionGetReadyContent(
    onStart: () -> Unit
) {
    var isReady by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1B4332), // Deep jungle green
                        Color(0xFF2D6A4F), // Forest green
                        Color(0xFF40916C), // Lighter tropical green
                        Color(0xFF52B788)  // Bright tropical accent
                    )
                )
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(0.5f))

            // Toucan with dialogue
            ToucanInstructor(
                speakerName = "Toucan",
                message = "Welcome to Toucan Talk! Three topics will appear on screen. Pick one together and discuss as a group. There are no wrong answers here, just honest conversation!",
                typingSpeed = 25L,
                onTypingComplete = { isReady = true }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isReady) Color(0xFFE0C068) else Color(0xFFE0C068).copy(alpha = 0.6f),
                    contentColor = Color(0xFF1B4332)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isReady) "LET'S TALK!" else "...",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SelectingTopicContent(
    topics: List<String>,
    topicsRemaining: Int,
    onSelectTopic: (Int) -> Unit,
    onExit: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscussionPurple)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CHOOSE A TOPIC",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 2.sp
                )

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Exit Game") },
                            onClick = {
                                showMenu = false
                                onExit()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Topics grid - row in landscape, column in portrait
            if (isLandscape()) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    topics.forEachIndexed { index, topic ->
                        TopicCard(
                            topic = topic,
                            onClick = { onSelectTopic(index) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    topics.forEachIndexed { index, topic ->
                        TopicCard(
                            topic = topic,
                            onClick = { onSelectTopic(index) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rounds remaining indicator
            Text(
                text = "$topicsRemaining rounds remaining",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun TopicCard(
    topic: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = topic,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = DiscussionPurpleDark,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
private fun ViewingTopicContent(
    topic: String,
    topicsRemaining: Int,
    onNext: () -> Unit,
    onExit: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    // Animate the topic appearing
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(topic) {
        visible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscussionPurple)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onNext
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(24.dp)
    ) {
        // Menu in top right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
        ) {
            IconButton(onClick = { showMenu = true }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = Color.White
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Exit Game") },
                    onClick = {
                        showMenu = false
                        onExit()
                    }
                )
            }
        }

        // Topic label at top left
        Text(
            text = "DISCUSS",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 4.sp,
            modifier = Modifier.align(Alignment.TopStart)
        )

        // Main topic in center with animation
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(400)) + scaleIn(
                initialScale = 0.8f,
                animationSpec = tween(400)
            ),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Text(
                text = topic,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 44.sp
            )
        }

        // Bottom instructions
        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tap anywhere for next topic",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$topicsRemaining rounds remaining",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun DiscussionGameOverContent(
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscussionPurple)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "GREAT TALK!",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = 4.sp
            )

            Text(
                text = "Hope you learned something new about each other",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onPlayAgain() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = DiscussionPurple
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Play Again",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Exit to Home")
            }
        }
    }
}

@Composable
private fun DiscussionErrorContent(
    message: String,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DiscussionPurple)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Oops!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = message,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = Color.White.copy(alpha = 0.8f)
            )

            Button(
                onClick = onExit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = DiscussionPurple
                )
            ) {
                Text("Go Back")
            }
        }
    }
}
