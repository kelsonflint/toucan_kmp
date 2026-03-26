package com.kelson.toucan.ui.screens.menus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.data.PromoCodeResult
import com.kelson.toucan.data.UnlockRepository
import com.kelson.toucan.domain.models.DeckCollection
import com.kelson.toucan.domain.models.DeckInfo
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.ui.theme.getCharadesTheme
import com.kelson.toucan.ui.utils.isLandscape
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.deck_art
import toucan.composeapp.generated.resources.toucan_flipped

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckSelectionScreen(
    gameMode: GameMode,
    players: List<String>,
    onSelectDeck: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val repository = remember { DeckRepository() }
    val unlockRepository = remember { UnlockRepository.getInstance() }
    val collections = remember(gameMode) { repository.getAvailableDeckCollections(gameMode) }
    val decks = remember(gameMode) { repository.getAvailableDecks(gameMode) }
    val unlockedCollections by unlockRepository.unlockedCollections.collectAsState()

    // Track expanded state for each collection (first one expanded by default)
    val expandedState = remember(collections) {
        mutableStateMapOf<String, Boolean>().apply {
            collections?.forEachIndexed { index, collection ->
                put(collection.id, index == 0)
            }
        }
    }

    // State for locked collection modal
    var selectedLockedCollection by remember { mutableStateOf<DeckCollection?>(null) }

    // State for instructions dialog
    var showInstructions by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val isLandscapeMode = isLandscape()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MediumTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Choose a Deck",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = gameMode.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showInstructions = true }) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Game Instructions"
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Decorative images (only in portrait mode)
            if (!isLandscapeMode) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painterResource(Res.drawable.deck_art),
                        null,
                        modifier = Modifier.size(128.dp)
                    )
                    Image(
                        painterResource(Res.drawable.toucan_flipped),
                        null,
                        modifier = Modifier.size(128.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (collections != null) {
                // Display decks grouped by collection with expandable headers
                collections.forEach { collection ->
                    val isExpanded = expandedState[collection.id] ?: false
                    val isUnlocked = collection.isFree || unlockedCollections.contains(collection.id)

                    Collection(
                        collection = collection,
                        isExpanded = isExpanded,
                        isLocked = !isUnlocked,
                        onToggle = {
                            if (isUnlocked) {
                                expandedState[collection.id] = !isExpanded
                            } else {
                                selectedLockedCollection = collection
                            }
                        },
                        onSelectDeck = onSelectDeck,
                        gameMode = gameMode
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            } else if (isLandscapeMode && decks.size > 1) {
                // Grid layout for landscape with multiple decks
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.heightIn(max = 600.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(decks) { deck ->
                        DeckCard(
                            deck = deck,
                            onClick = { onSelectDeck(deck.id) },
                            gameMode = gameMode
                        )
                    }
                }
            } else {
                // Vertical list for portrait or single deck
                decks.forEach { deck ->
                    DeckCard(
                        deck = deck,
                        onClick = { onSelectDeck(deck.id) },
                        gameMode = gameMode
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Locked collection modal
    selectedLockedCollection?.let { collection ->
        LockedCollectionDialog(
            collection = collection,
            unlockRepository = unlockRepository,
            onDismiss = { selectedLockedCollection = null },
            onUnlocked = { selectedLockedCollection = null }
        )
    }

    // Instructions dialog
    if (showInstructions) {
        GameInstructionsDialog(
            gameMode = gameMode,
            onDismiss = { showInstructions = false }
        )
    }
}

@Composable
private fun Collection(
    collection: DeckCollection,
    isExpanded: Boolean,
    isLocked: Boolean,
    onToggle: () -> Unit,
    onSelectDeck: (String) -> Unit,
    gameMode: GameMode? = null
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "chevron_rotation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .alpha(if (isLocked) 0.7f else 1f),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = collection.name,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLocked) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.rotate(rotationAngle)
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "${collection.decks.size} decks",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            AnimatedVisibility(
                visible = isExpanded && !isLocked,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                val isLandscapeMode = isLandscape()

                if (isLandscapeMode && collection.decks.size > 1) {
                    // Grid layout for landscape with multiple decks
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .heightIn(max = 600.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(collection.decks) { deck ->
                            DeckCard(
                                deck = deck,
                                onClick = { onSelectDeck(deck.id) },
                                gameMode = gameMode
                            )
                        }
                    }
                } else {
                    // Vertical list for portrait or single deck
                    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                        collection.decks.forEach { deck ->
                            DeckCard(
                                deck = deck,
                                onClick = { onSelectDeck(deck.id) },
                                gameMode = gameMode
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }

    }

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun DeckCard(
    deck: DeckInfo,
    onClick: () -> Unit,
    gameMode: GameMode? = null
) {
    // Apply charades theme if this is a charades deck
    val charadesTheme = if (gameMode == GameMode.ToucanCharades) {
        getCharadesTheme(deck.id)
    } else null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (charadesTheme != null) {
                charadesTheme.gradientColors.first()
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = if (charadesTheme != null) {
                Modifier.background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = charadesTheme.gradientColors
                    )
                )
            } else {
                Modifier
            }
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = deck.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = charadesTheme?.textColor ?: MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = deck.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = charadesTheme?.textColor?.copy(alpha = 0.8f)
                        ?: MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (charadesTheme != null) {
                        ButtonDefaults.buttonColors(
                            containerColor = charadesTheme.textColor,
                            contentColor = charadesTheme.gradientColors.first()
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    }
                ) {
                    Text("Select Deck")
                }
            }
        }
    }
}

@Composable
private fun LockedCollectionDialog(
    collection: DeckCollection,
    unlockRepository: UnlockRepository,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var promoCode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = collection.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Promo code form first
                Text(
                    text = "Have a promo code?",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = promoCode,
                    onValueChange = {
                        promoCode = it.uppercase()
                        errorMessage = null
                        successMessage = null
                    },
                    label = { Text("Enter code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (promoCode.isNotBlank()) {
                                when (val result = unlockRepository.redeemPromoCode(promoCode)) {
                                    is PromoCodeResult.Success -> {
                                        successMessage = result.message
                                        onUnlocked()
                                    }
                                    is PromoCodeResult.AlreadyUnlocked -> {
                                        errorMessage = "Already unlocked!"
                                    }
                                    is PromoCodeResult.Invalid -> {
                                        errorMessage = "Invalid code"
                                    }
                                }
                            }
                        }
                    ),
                    isError = errorMessage != null,
                    supportingText = {
                        when {
                            errorMessage != null -> Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error
                            )
                            successMessage != null -> Text(
                                text = successMessage!!,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )

                Button(
                    onClick = {
                        if (promoCode.isNotBlank()) {
                            when (val result = unlockRepository.redeemPromoCode(promoCode)) {
                                is PromoCodeResult.Success -> {
                                    successMessage = result.message
                                    onUnlocked()
                                }
                                is PromoCodeResult.AlreadyUnlocked -> {
                                    errorMessage = "Already unlocked!"
                                }
                                is PromoCodeResult.Invalid -> {
                                    errorMessage = "Invalid code"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = promoCode.isNotBlank()
                ) {
                    Text("Redeem Code")
                }

                Text(
                    text = "In-app purchase coming soon!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()

                // Description and deck list below
                Text(
                    text = collection.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Includes ${collection.decks.size} decks:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    collection.decks.forEach { deck ->
                        Text(
                            text = "• ${deck.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun GameInstructionsDialog(
    gameMode: GameMode,
    onDismiss: () -> Unit
) {
    val (title, instructions) = when (gameMode) {
        GameMode.ToucanCharades -> "How to Play Act Tou" to listOf(
            "1. Hold the phone to your forehead",
            "2. Your friends give you hints to guess what's on screen",
            "3. Tilt the phone DOWN when you guess correctly",
            "4. Tilt the phone UP to skip",
            "5. You have 90 seconds to guess as many as possible!"
        )
        GameMode.ToucanDrink -> "How to Play Toucan Party" to listOf(
            "1. Pass the phone around the group",
            "2. Read the prompt on screen and follow it",
            "3. Tap the screen to get the next prompt",
            "4. Have fun and drink responsibly!"
        )
        GameMode.ItTakesTou -> "How to Play It Takes Tou" to listOf(
            "1. This is a 2-player game for couples or close friends",
            "2. Pass the phone back and forth",
            "3. Answer thoughtful questions together",
            "4. Get to know each other better!"
        )
        GameMode.ToucanDiscuss -> "How to Play Toucan Talk" to listOf(
            "1. Choose from 3 discussion topics",
            "2. Everyone shares their thoughts",
            "3. Tap to reveal the next set of topics",
            "4. Great for getting conversations started!"
        )
        GameMode.ToucanTrivia -> "How to Play Toucan Trivia" to listOf(
            "1. Split into two teams",
            "2. One person acts as the HOST",
            "3. Anyone can shout out the answer",
            "4. HOST marks which team answered correctly",
            "5. First team to answer picks the next question!"
        )
        else -> "Instructions" to listOf("Select a deck to start playing!")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                instructions.forEach { instruction ->
                    Text(
                        text = instruction,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Got it!")
            }
        }
    )
}
