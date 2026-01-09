package com.kelson.toucan.ui.screens.menus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.kelson.toucan.ui.utils.isLandscape
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import toucan.composeapp.generated.resources.deck_art
import toucan.composeapp.generated.resources.toucan_flipped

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(WindowInsets.systemBars.asPaddingValues())
    ) {
        // Top bar with back and settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isLandscape()) {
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
            }

            Text(
                text = "Choose a Deck",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${gameMode.displayName} • ${players.size} players",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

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
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            } else {
                // Display flat list for modes without collections
                decks.forEach { deck ->
                    DeckCard(
                        deck = deck,
                        onClick = { onSelectDeck(deck.id) }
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
}

@Composable
private fun Collection(
    collection: DeckCollection,
    isExpanded: Boolean,
    isLocked: Boolean,
    onToggle: () -> Unit,
    onSelectDeck: (String) -> Unit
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp)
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
            AnimatedVisibility(
                visible = isExpanded && !isLocked,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    collection.decks.forEach { deck ->
                        DeckCard(
                            deck = deck,
                            onClick = { onSelectDeck(deck.id) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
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
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = deck.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select Deck")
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
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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

                HorizontalDivider()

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
