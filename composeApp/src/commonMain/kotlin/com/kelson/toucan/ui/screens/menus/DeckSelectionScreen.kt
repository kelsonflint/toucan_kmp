package com.kelson.toucan.ui.screens.menus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.data.UnlockRepository
import com.kelson.toucan.domain.models.DeckCollection
import com.kelson.toucan.domain.models.DeckInfo
import com.kelson.toucan.domain.models.GameMode
import com.kelson.toucan.domain.purchase.ProductState
import com.kelson.toucan.domain.purchase.PurchaseResult
import com.kelson.toucan.domain.purchase.rememberPurchaseManager
import com.kelson.toucan.ui.components.ConfettiAnimation
import com.kelson.toucan.ui.components.ConnectionJourneyTimeline
import com.kelson.toucan.ui.utils.HapticFeedbackType
import com.kelson.toucan.ui.utils.performHapticFeedback
import kotlinx.coroutines.launch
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
    currentDeckId: String? = null,
    onSelectDeck: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val repository = remember { DeckRepository() }
    val unlockRepository = remember { UnlockRepository.getInstance() }
    val settingsRepository = remember { SettingsRepository.getInstance() }
    val collections = remember(gameMode) { repository.getAvailableDeckCollections(gameMode) }
    val decks = remember(gameMode) { repository.getAvailableDecks(gameMode) }
    val unlockedCollections by unlockRepository.unlockedCollections.collectAsState()
    val hasPremium by unlockRepository.hasPremium.collectAsState()
    val completedDecks by settingsRepository.completedDecks.collectAsState()

    // Track expanded state for each collection
    // Expand the collection containing currentDeckId, or first one by default
    val expandedState = remember(collections, currentDeckId) {
        mutableStateMapOf<String, Boolean>().apply {
            collections?.forEachIndexed { index, collection ->
                // Find which collection contains the current deck
                val shouldExpand = if (currentDeckId != null) {
                    collection.decks.any { it.id == currentDeckId }
                } else if (gameMode == GameMode.ToucanParty) {
                    false // Party: every category starts collapsed
                } else {
                    index == 0 // Default to first collection
                }
                put(collection.id, shouldExpand)
            }
        }
    }

    // State for locked collection modal
    var selectedLockedCollection by remember { mutableStateOf<DeckCollection?>(null) }

    // State for instructions dialog
    var showInstructions by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val isLandscapeMode = isLandscape()

    val title = when (gameMode) {
        GameMode.ItTakesTou -> "Journey Select"
        GameMode.ToucanCharades -> "Choose a Topic"
        GameMode.ToucanDiscuss -> "Pick a Conversation"
        else -> "Choose a Deck"
    }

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
                            text = title,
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
                    // Check if unlocked: free collections, premium users get all, or individually unlocked
                    val isUnlocked = collection.isFree || hasPremium || unlockedCollections.contains(collection.id)

                    Collection(
                        collection = collection,
                        isExpanded = isExpanded,
                        isLocked = !isUnlocked,
                        completedDeckIds = completedDecks,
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
    completedDeckIds: Set<String>,
    onToggle: () -> Unit,
    onSelectDeck: (String) -> Unit,
    gameMode: GameMode? = null
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "chevron_rotation"
    )

    val accent = collection.accentColor
    val surfaceColor = MaterialTheme.colorScheme.surface
    val containerColor = accent?.copy(alpha = 0.10f)?.compositeOver(surfaceColor) ?: surfaceColor

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onToggle,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
            .alpha(if (isLocked) 0.7f else 1f),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = accent?.let { BorderStroke(1.dp, it.copy(alpha = 0.45f)) }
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
                    collection.vectorIcon?.let { vector ->
                        if (accent != null) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(accent.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = vector,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = vector,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = collection.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent ?: MaterialTheme.colorScheme.primary,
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
                // Journey description (It Takes Tou), or the short description for accented categories (Party, Act Tou)
                val headerDescription = collection.journeyDescription
                    ?: collection.description.takeIf { collection.accentColor != null && it.isNotBlank() }
                headerDescription?.let { description ->
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Left,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                }
                // Deck count and Free/Premium tags for accented categories (Party and Act Tou)
                if (accent != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CollectionChip(text = "${collection.decks.size} decks", color = accent)
                        CollectionChip(
                            text = when {
                                collection.isFree -> "Free"
                                isLocked -> "Premium"
                                else -> "Unlocked"
                            },
                            color = accent
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = isExpanded && !isLocked,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                if (collection.hasProgression) {
                    // Show Connection Journey timeline for progressive collections
                    ConnectionJourneyTimeline(
                        collection = collection,
                        completedDeckIds = completedDeckIds,
                        onDeckSelected = { deck -> onSelectDeck(deck.id) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                } else {
                    // Show regular deck list for non-progressive collections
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

    }

    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun CollectionChip(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.2f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DeckCard(
    deck: DeckInfo,
    onClick: () -> Unit,
    gameMode: GameMode? = null
) {
    // Act Tou uses a compact neutral card with an icon badge instead of the per-deck gradients
    if (gameMode == GameMode.ToucanCharades) {
        CharadesDeckCard(deck = deck, onClick = onClick)
        return
    }
    // Toucan Talk About It: conversation-style card with a topic badge
    if (gameMode == GameMode.ToucanDiscuss) {
        DiscussDeckCard(deck = deck, onClick = onClick)
        return
    }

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
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (gameMode == GameMode.ToucanParty) {
                    val partyStyle = remember(deck.id) { partyDeckStyle(deck.id) }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(partyStyle.accent.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = partyStyle.icon,
                            contentDescription = null,
                            tint = partyStyle.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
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

/**
 * Act Tou deck row: neutral surface, a colored icon badge and a thin accent stripe identify the
 * deck. See [charadesDeckStyle] for the per-deck accent and icon.
 */
@Composable
private fun CharadesDeckCard(
    deck: DeckInfo,
    onClick: () -> Unit
) {
    val style = remember(deck.id) { charadesDeckStyle(deck.id) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Accent stripe along the leading edge
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(style.accent)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(style.accent.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.accent,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deck.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = deck.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Select ${deck.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
/**
 * Toucan Talk About It deck: a tinted topic card. The accent colors the card background, a
 * rounded-square icon badge and a prompt-count chip. Different from Act Tou's stripe-and-circle
 * rows so each mode feels like its own thing. See [discussDeckStyle].
 */
@Composable
private fun DiscussDeckCard(
    deck: DeckInfo,
    onClick: () -> Unit
) {
    val style = remember(deck.id) { discussDeckStyle(deck.id) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = style.accent.copy(alpha = 0.12f)
                .compositeOver(MaterialTheme.colorScheme.surface)
        ),
        border = BorderStroke(1.dp, style.accent.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(style.accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.accent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = deck.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Select ${deck.name}",
                    tint = style.accent
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = deck.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = style.accent.copy(alpha = 0.2f)
            ) {
                Text(
                    text = "${deck.promptCount} conversation starters",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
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
    val purchaseManager = rememberPurchaseManager()
    val productState by purchaseManager.productState.collectAsState()
    val scope = rememberCoroutineScope()

    var isPurchasing by remember { mutableStateOf(false) }
    var purchaseError by remember { mutableStateOf<String?>(null) }
    var showCelebration by remember { mutableStateOf(false) }

    // Initialize purchase manager
    androidx.compose.runtime.LaunchedEffect(Unit) {
        purchaseManager.initialize()
    }

    Box {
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
                    text = "Unlock Premium",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Collection details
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

                // Premium benefits
                Text(
                    text = "Get unlimited access to:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PremiumFeature("All ${collection.name} decks")
                    PremiumFeature("All current premium collections")
                    PremiumFeature("All future premium content")
                    PremiumFeature("One-time payment, no subscription")
                }

                // Pricing
                when (val state = productState) {
                    is ProductState.Available -> {
                        Text(
                            text = state.localizedPrice,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                    is ProductState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                    else -> {}
                }

                // Error message
                purchaseError?.let { error ->
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                // Purchase button
                Button(
                    onClick = {
                        isPurchasing = true
                        purchaseError = null
                        scope.launch {
                            when (val result = purchaseManager.purchasePremium()) {
                                is PurchaseResult.Success -> {
                                    unlockRepository.unlockPremium()
                                    showCelebration = true
                                    performHapticFeedback(HapticFeedbackType.SUCCESS)
                                    // Delay closing dialog to show celebration
                                    kotlinx.coroutines.delay(2000)
                                    onUnlocked()
                                }
                                is PurchaseResult.Error -> {
                                    purchaseError = result.message
                                    isPurchasing = false
                                }
                                is PurchaseResult.Cancelled -> {
                                    isPurchasing = false
                                }
                                is PurchaseResult.PendingApproval -> {
                                    purchaseError = "Purchase pending approval"
                                    isPurchasing = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = productState is ProductState.Available && !isPurchasing
                ) {
                    if (isPurchasing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Purchase Premium")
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

        // Celebration overlay
        if (showCelebration) {
            ConfettiAnimation(
                modifier = Modifier.fillMaxSize(),
                onComplete = { showCelebration = false }
            )
        }
    }
}

@Composable
private fun PremiumFeature(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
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
        GameMode.ToucanParty -> "How to Play Toucan Party" to listOf(
            "1. Pass the phone around the group",
            "2. Read the prompt on screen and follow it",
            "3. Complete the challenge or dare",
            "4. Prompts may hand out penalties - your group decides what a penalty is (a silly forfeit, a dare, a point)",
            "5. Tap the screen to get the next prompt",
            "6. Have fun and keep the energy high!"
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
