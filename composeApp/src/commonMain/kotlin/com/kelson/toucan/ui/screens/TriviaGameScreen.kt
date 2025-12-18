package com.kelson.toucan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelson.toucan.domain.models.Team
import com.kelson.toucan.domain.models.TriviaCategory
import com.kelson.toucan.ui.viewmodel.BoardCell
import com.kelson.toucan.ui.viewmodel.TriviaUiState
import com.kelson.toucan.ui.viewmodel.TriviaViewModel

private val TriviaBlue = Color(0xFF1565C0)
private val TriviaBlueDark = Color(0xFF0D47A1)
private val TriviaGold = Color(0xFFFFD700)
private val TriviaGoldDark = Color(0xFFFFB300)
private val Team1Color = Color(0xFFE53935)
private val Team2Color = Color(0xFF1E88E5)

@Composable
fun TriviaGameScreen(
    deckId: String,
    players: List<String>,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit,
    viewModel: TriviaViewModel = viewModel { TriviaViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(deckId, players) {
        viewModel.initialize(deckId, players)
    }

    when (val state = uiState) {
        is TriviaUiState.Loading -> TriviaLoadingContent()
        is TriviaUiState.TeamSetup -> TeamSetupContent(
            players = players,
            onTeamsConfirmed = { team1Players, team2Players, team1Name, team2Name ->
                viewModel.setupTeams(team1Players, team2Players, team1Name, team2Name)
            }
        )
        is TriviaUiState.GetReady -> TriviaGetReadyContent(
            team1 = state.team1,
            team2 = state.team2,
            onStart = { viewModel.startGame() }
        )
        is TriviaUiState.SelectingQuestion -> BoardContent(
            categories = state.categories,
            board = state.board,
            team1 = state.team1,
            team2 = state.team2,
            currentTeamIndex = state.currentTeamIndex,
            questionsRemaining = state.questionsRemaining,
            onSelectQuestion = { catIndex, qIndex -> viewModel.selectQuestion(catIndex, qIndex) },
            onExit = onExit
        )
        is TriviaUiState.ShowingQuestion -> QuestionContent(
            question = state.question.question,
            categoryName = state.categoryName,
            points = state.question.points,
            team1 = state.team1,
            team2 = state.team2,
            answeringTeamIndex = state.answeringTeamIndex,
            onReveal = { viewModel.revealAnswer() }
        )
        is TriviaUiState.RevealingAnswer -> AnswerContent(
            question = state.question.question,
            answer = state.question.answer,
            points = state.question.points,
            categoryName = state.categoryName,
            team1 = state.team1,
            team2 = state.team2,
            onTeam1Correct = { viewModel.markAnswer(0) },
            onTeam2Correct = { viewModel.markAnswer(1) },
            onNobodyCorrect = { viewModel.markAnswer(null) }
        )
        is TriviaUiState.GameOver -> TriviaGameOverContent(
            team1 = state.team1,
            team2 = state.team2,
            winnerIndex = state.winnerIndex,
            onPlayAgain = onPlayAgain,
            onExit = onExit
        )
        is TriviaUiState.Error -> TriviaErrorContent(
            message = state.message,
            onExit = onExit
        )
    }
}

@Composable
private fun TriviaLoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = TriviaGold)
    }
}

@Composable
private fun TeamSetupContent(
    players: List<String>,
    onTeamsConfirmed: (List<String>, List<String>, String, String) -> Unit
) {
    var team1Players by remember { mutableStateOf(players.take(players.size / 2)) }
    var team2Players by remember { mutableStateOf(players.drop(players.size / 2)) }
    var team1Name by remember { mutableStateOf("Team 1") }
    var team2Name by remember { mutableStateOf("Team 2") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SETUP TEAMS",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = TriviaGold,
                letterSpacing = 2.sp
            )

            Text(
                text = "Tap a player to switch teams",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Team 1
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = team1Name,
                        onValueChange = { team1Name = it },
                        label = { Text("Team Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Team1Color,
                            unfocusedBorderColor = Team1Color.copy(alpha = 0.5f),
                            focusedLabelColor = Team1Color,
                            unfocusedLabelColor = Team1Color.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Team1Color.copy(alpha = 0.2f))
                    ) {
                        LazyColumn(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(team1Players) { player ->
                                PlayerChip(
                                    name = player,
                                    color = Team1Color,
                                    onClick = {
                                        team1Players = team1Players - player
                                        team2Players = team2Players + player
                                    }
                                )
                            }
                        }
                    }
                }

                // Team 2
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = team2Name,
                        onValueChange = { team2Name = it },
                        label = { Text("Team Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Team2Color,
                            unfocusedBorderColor = Team2Color.copy(alpha = 0.5f),
                            focusedLabelColor = Team2Color,
                            unfocusedLabelColor = Team2Color.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Team2Color.copy(alpha = 0.2f))
                    ) {
                        LazyColumn(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(team2Players) { player ->
                                PlayerChip(
                                    name = player,
                                    color = Team2Color,
                                    onClick = {
                                        team2Players = team2Players - player
                                        team1Players = team1Players + player
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onTeamsConfirmed(team1Players, team2Players, team1Name, team2Name) },
                enabled = team1Players.isNotEmpty() && team2Players.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TriviaGold,
                    contentColor = TriviaBlueDark
                )
            ) {
                Text(
                    text = "CONFIRM TEAMS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PlayerChip(
    name: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Text(
            text = name,
            modifier = Modifier.padding(12.dp),
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TriviaGetReadyContent(
    team1: Team,
    team2: Team,
    onStart: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "TOUCAN TRIVIA",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                color = TriviaGold,
                letterSpacing = 2.sp
            )

            Text(
                text = "One person should be the HOST.\n\nHost reads questions aloud. Anyone can shout out answers!\n\nAfter revealing the answer, mark which team got it right.\nThat team picks the next question.\n\nIf nobody gets it, the other team picks.",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Team preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = team1.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Team1Color
                    )
                    Text(
                        text = "${team1.players.size} players",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                Text(
                    text = "VS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = TriviaGold
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = team2.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Team2Color
                    )
                    Text(
                        text = "${team2.players.size} players",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TriviaGold,
                    contentColor = TriviaBlueDark
                )
            ) {
                Text(
                    text = "START GAME",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun BoardContent(
    categories: List<TriviaCategory>,
    board: List<List<BoardCell>>,
    team1: Team,
    team2: Team,
    currentTeamIndex: Int,
    questionsRemaining: Int,
    onSelectQuestion: (Int, Int) -> Unit,
    onExit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(8.dp)
    ) {
        // Score header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Team 1 score
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = team1.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (currentTeamIndex == 0) Team1Color else Team1Color.copy(alpha = 0.5f)
                )
                Text(
                    text = "${team1.score}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = if (currentTeamIndex == 0) Team1Color else Team1Color.copy(alpha = 0.5f)
                )
                if (currentTeamIndex == 0) {
                    Text(
                        text = "PICKING",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TriviaGold
                    )
                }
            }

            // VS / Questions remaining
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "VS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = TriviaGold
                )
                Text(
                    text = "$questionsRemaining left",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            // Team 2 score
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = team2.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (currentTeamIndex == 1) Team2Color else Team2Color.copy(alpha = 0.5f)
                )
                Text(
                    text = "${team2.score}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = if (currentTeamIndex == 1) Team2Color else Team2Color.copy(alpha = 0.5f)
                )
                if (currentTeamIndex == 1) {
                    Text(
                        text = "PICKING",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TriviaGold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Category headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            categories.forEach { category ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(TriviaBlueDark, RoundedCornerShape(4.dp))
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.name.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Board grid
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 5 rows for point values (100, 200, 300, 400, 500)
            for (rowIndex in 0 until 5) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEachIndexed { catIndex, _ ->
                        val cell = board.getOrNull(catIndex)?.getOrNull(rowIndex)
                        if (cell != null) {
                            BoardCellView(
                                cell = cell,
                                onClick = {
                                    if (!cell.isAnswered) {
                                        onSelectQuestion(catIndex, rowIndex)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardCellView(
    cell: BoardCell,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (cell.isAnswered) Color.Transparent
                else TriviaGold
            )
            .then(
                if (cell.isAnswered) Modifier.border(1.dp, TriviaGold.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                else Modifier
            )
            .clickable(enabled = !cell.isAnswered, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (!cell.isAnswered) {
            Text(
                text = "$${cell.points}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = TriviaBlueDark
            )
        }
    }
}

@Composable
private fun QuestionContent(
    question: String,
    categoryName: String,
    points: Int,
    team1: Team,
    team2: Team,
    answeringTeamIndex: Int,
    onReveal: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category and points
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = categoryName.uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = "•",
                    color = TriviaGold
                )
                Text(
                    text = "$$points",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = TriviaGold
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Question
            Text(
                text = question,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Score display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = "${team1.name}: ${team1.score}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Team1Color
                )
                Text(
                    text = "${team2.name}: ${team2.score}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Team2Color
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onReveal,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TriviaGold,
                    contentColor = TriviaBlueDark
                )
            ) {
                Text(
                    text = "REVEAL ANSWER",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AnswerContent(
    question: String,
    answer: String,
    points: Int,
    categoryName: String,
    team1: Team,
    team2: Team,
    onTeam1Correct: () -> Unit,
    onTeam2Correct: () -> Unit,
    onNobodyCorrect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category and points
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = categoryName.uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = "•",
                    color = TriviaGold
                )
                Text(
                    text = "$$points",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = TriviaGold
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Answer reveal
            Text(
                text = "ANSWER",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TriviaGold,
                letterSpacing = 2.sp
            )

            Text(
                text = answer,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Who got it right?
            Text(
                text = "Who got it right?",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Team buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Team 1 button
                Button(
                    onClick = onTeam1Correct,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Team1Color,
                        contentColor = Color.White
                    )
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = team1.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "+$points",
                            fontSize = 12.sp
                        )
                    }
                }

                // Team 2 button
                Button(
                    onClick = onTeam2Correct,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Team2Color,
                        contentColor = Color.White
                    )
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = team2.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "+$points",
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Nobody got it right button
            OutlinedButton(
                onClick = onNobodyCorrect,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White.copy(alpha = 0.7f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nobody got it right")
            }
        }
    }
}

@Composable
private fun TriviaGameOverContent(
    team1: Team,
    team2: Team,
    winnerIndex: Int?,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit
) {
    val winnerName = when (winnerIndex) {
        0 -> team1.name
        1 -> team2.name
        else -> null
    }
    val winnerColor = when (winnerIndex) {
        0 -> Team1Color
        1 -> Team2Color
        else -> TriviaGold
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue)
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = if (winnerIndex != null) "WINNER!" else "IT'S A TIE!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TriviaGold,
                letterSpacing = 2.sp
            )

            if (winnerName != null) {
                Text(
                    text = winnerName,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    color = winnerColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Final scores
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = team1.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Team1Color
                    )
                    Text(
                        text = "${team1.score}",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = Team1Color
                    )
                    Text(
                        text = "points",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = team2.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Team2Color
                    )
                    Text(
                        text = "${team2.score}",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = Team2Color
                    )
                    Text(
                        text = "points",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TriviaGold,
                    contentColor = TriviaBlueDark
                )
            ) {
                Text(
                    text = "PLAY AGAIN",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text("Exit to Home")
            }
        }
    }
}

@Composable
private fun TriviaErrorContent(
    message: String,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TriviaBlue)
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
                color = TriviaGold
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
                    containerColor = TriviaGold,
                    contentColor = TriviaBlueDark
                )
            ) {
                Text("Go Back")
            }
        }
    }
}
