package com.kelson.toucan.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.kelson.toucan.domain.models.DeckCollection
import com.kelson.toucan.domain.purchase.rememberPurchaseManager
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.data.PromoCodeResult
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.data.UnlockRepository
import toucan.composeapp.generated.resources.ddsc_icon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit
) {
    val settingsRepository = remember { SettingsRepository.getInstance() }
    val unlockRepository = remember { UnlockRepository.getInstance() }
    val deckRepository = remember { DeckRepository() }
    val devModeEnabled by settingsRepository.devModeEnabled.collectAsState()
    val playerUsername by settingsRepository.playerUsername.collectAsState()
    val unlockedCollections by unlockRepository.unlockedCollections.collectAsState()
    val allCollections = remember { deckRepository.getAllCollections() }
    val devModeUnlocked by settingsRepository.devModeUnlocked.collectAsState()
    var logoTapCount by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Section
            SettingsSection(title = "Profile") {
                PlayerUsernameCard(
                    currentUsername = playerUsername,
                    onUsernameChanged = { settingsRepository.setPlayerUsername(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Purchases Section
            SettingsSection(title = "Purchases") {
                PurchasesCard(
                    allCollections = allCollections,
                    unlockedCollections = unlockedCollections,
                    onRedeemCode = { code -> unlockRepository.redeemPromoCode(code) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Developer Section (hidden until logo tapped 7 times)
            if (devModeUnlocked) {
                SettingsSection(title = "Developer") {
                    DevModeToggle(
                        isEnabled = devModeEnabled,
                        onToggle = { settingsRepository.setDevModeEnabled(it) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Premium Testing Section
                if (devModeEnabled) {
                    SettingsSection(title = "Premium Testing") {
                        PremiumTestingControls(unlockRepository = remember { com.kelson.toucan.data.UnlockRepository.getInstance() })
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // About Section
            SettingsSection(title = "About") {
                SettingsInfoCard(
                    label = "Version",
                    value = "1.0.2"
                )
                SettingsInfoCard(
                    label = "Made with",
                    value = "Kotlin Multiplatform"
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Company Logo
            CompanyLogo(
                onTap = {
                    if (!devModeUnlocked) {
                        logoTapCount++
                        if (logoTapCount >= 7) {
                            settingsRepository.setDevModeUnlocked(true)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CompanyLogo(
    onTap: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_animation")

    // Subtle pulse animation
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Breathing glow effect
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val primaryColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onTap,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            // Glow layer (slightly larger, blurred effect via alpha)
            Image(
                painter = painterResource(Res.drawable.ddsc_icon),
                contentDescription = null,
                modifier = Modifier
                    .size(128.dp)
                    .scale(scale * 1.2f)
                    .alpha(glowAlpha * 0.5f),
                colorFilter = ColorFilter.tint(
                    color = primaryColor,
                    blendMode = BlendMode.SrcIn
                )
            )

            // Main logo
            Image(
                painter = painterResource(Res.drawable.ddsc_icon),
                contentDescription = "Company Logo",
                modifier = Modifier
                    .size(128.dp)
                    .scale(scale),
                colorFilter = ColorFilter.tint(
                    color = primaryColor.copy(alpha = 0.8f + (glowAlpha * 0.2f)),
                    blendMode = BlendMode.SrcIn
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Diamond Dawg Games",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SettingsInfoCard(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PurchasesCard(
    allCollections: List<DeckCollection>,
    unlockedCollections: Set<String>,
    onRedeemCode: (String) -> PromoCodeResult
) {
    val unlockRepository = remember { com.kelson.toucan.data.UnlockRepository.getInstance() }
    val hasPremium by unlockRepository.hasPremium.collectAsState()
    val purchaseManager = rememberPurchaseManager()
    val scope = rememberCoroutineScope()

    var promoCode by remember { mutableStateOf("") }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    var isRestoring by remember { mutableStateOf(false) }
    var restoreMessage by remember { mutableStateOf<String?>(null) }

    Column {
        // Premium status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Premium Status",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (hasPremium) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Active",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Restore purchases button
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedButton(
                onClick = {
                    isRestoring = true
                    restoreMessage = null
                    scope.launch {
                        purchaseManager.initialize()
                        val restored = purchaseManager.restorePurchases()
                        if (restored) {
                            unlockRepository.unlockPremium()
                            restoreMessage = "Premium restored successfully!"
                        } else {
                            restoreMessage = "No purchases found to restore"
                        }
                        isRestoring = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isRestoring
            ) {
                if (isRestoring) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isRestoring) "Restoring..." else "Restore Purchases")
            }

            // Restore feedback message
            restoreMessage?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (message.contains("successfully"))
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

//        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
//
//        // Collection status list
//        allCollections.forEach { collection ->
//            val isUnlocked = collection.isFree || unlockedCollections.contains(collection.id)
//            CollectionStatusRow(
//                collection = collection,
//                isUnlocked = isUnlocked
//            )
//            if (collection != allCollections.last()) {
//                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
//            }
//        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // Promo code input
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Have a promo code?",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = {
                        promoCode = it.uppercase()
                        feedbackMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (promoCode.isNotBlank()) {
                                when (val result = onRedeemCode(promoCode)) {
                                    is PromoCodeResult.Success -> {
                                        feedbackMessage = result.message
                                        isError = false
                                        promoCode = ""
                                    }
                                    is PromoCodeResult.AlreadyUnlocked -> {
                                        feedbackMessage = "Already unlocked!"
                                        isError = true
                                    }
                                    is PromoCodeResult.Invalid -> {
                                        feedbackMessage = "Invalid code"
                                        isError = true
                                    }
                                }
                            }
                        }
                    ),
                    isError = isError && feedbackMessage != null,
                    supportingText = if (feedbackMessage != null) {
                        {
                            Text(
                                text = feedbackMessage!!,
                                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    } else null
                )

                Button(
                    onClick = {
                        if (promoCode.isNotBlank()) {
                            when (val result = onRedeemCode(promoCode)) {
                                is PromoCodeResult.Success -> {
                                    feedbackMessage = result.message
                                    isError = false
                                    promoCode = ""
                                }
                                is PromoCodeResult.AlreadyUnlocked -> {
                                    feedbackMessage = "Already unlocked!"
                                    isError = true
                                }
                                is PromoCodeResult.Invalid -> {
                                    feedbackMessage = "Invalid code"
                                    isError = true
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = promoCode.isNotBlank()
                ) {
                    Text("Redeem Code")
                }
            }
        }
    }
}

@Composable
private fun CollectionStatusRow(
    collection: DeckCollection,
    isUnlocked: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = collection.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${collection.decks.size} decks",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isUnlocked) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Unlocked",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (collection.isFree) "Free" else "Unlocked",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Locked",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DevModeToggle(
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!isEnabled) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Developer Mode",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isEnabled) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Enable debug controls for testing games",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = isEnabled,
            onCheckedChange = onToggle
        )
    }
}

@Composable
private fun PlayerUsernameCard(
    currentUsername: String?,
    onUsernameChanged: (String) -> Unit
) {
    var editingUsername by remember { mutableStateOf(currentUsername ?: "") }
    var isEditing by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Multiplayer Username",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Used when hosting or joining multiplayer games",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isEditing) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = editingUsername,
                    onValueChange = { editingUsername = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Enter username") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (editingUsername.isNotBlank()) {
                                onUsernameChanged(editingUsername.trim())
                                isEditing = false
                            }
                        }
                    )
                )

                Button(
                    onClick = {
                        if (editingUsername.isNotBlank()) {
                            onUsernameChanged(editingUsername.trim())
                            isEditing = false
                        }
                    },
                    enabled = editingUsername.isNotBlank()
                ) {
                    Text("Save")
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentUsername ?: "Not set",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (currentUsername != null) FontWeight.Medium else FontWeight.Normal,
                    color = if (currentUsername != null)
                        MaterialTheme.colorScheme.onSurface
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = {
                        editingUsername = currentUsername ?: ""
                        isEditing = true
                    }
                ) {
                    Text(if (currentUsername != null) "Edit" else "Set Username")
                }
            }
        }
    }
}

@Composable
private fun PremiumTestingControls(
    unlockRepository: com.kelson.toucan.data.UnlockRepository
) {
    val hasPremium by unlockRepository.hasPremium.collectAsState()

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Current Status: ${if (hasPremium) "Premium Active" else "Free"}",
            style = MaterialTheme.typography.bodyMedium,
            color = if (hasPremium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedButton(
            onClick = { unlockRepository.unlockPremium() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Force Unlock Premium")
        }

        OutlinedButton(
            onClick = { unlockRepository.lockPremium() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Force Lock Premium")
        }

        OutlinedButton(
            onClick = { unlockRepository.unlockAllCollections() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Unlock All Collections")
        }

        OutlinedButton(
            onClick = { unlockRepository.resetAllUnlocks() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Reset All Unlocks")
        }
    }
}
