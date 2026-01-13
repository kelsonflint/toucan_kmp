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
import org.jetbrains.compose.resources.painterResource
import toucan.composeapp.generated.resources.Res
import com.kelson.toucan.data.DeckRepository
import com.kelson.toucan.data.PromoCodeResult
import com.kelson.toucan.data.SettingsRepository
import com.kelson.toucan.data.ThemeMode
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
    val currentTheme by settingsRepository.themeMode.collectAsState()
    val devModeEnabled by settingsRepository.devModeEnabled.collectAsState()
    val playerUsername by settingsRepository.playerUsername.collectAsState()
    val unlockedCollections by unlockRepository.unlockedCollections.collectAsState()
    val allCollections = remember { deckRepository.getAllCollections() }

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

            // Appearance Section
            SettingsSection(title = "Appearance") {
                ThemeSelectorCard(
                    currentTheme = currentTheme,
                    onThemeSelected = { settingsRepository.setThemeMode(it) }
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

            // Developer Section
            SettingsSection(title = "Developer") {
                DevModeToggle(
                    isEnabled = devModeEnabled,
                    onToggle = { settingsRepository.setDevModeEnabled(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // About Section
            SettingsSection(title = "About") {
                SettingsInfoCard(
                    label = "Version",
                    value = "1.0.0"
                )
                SettingsInfoCard(
                    label = "Made with",
                    value = "Kotlin Multiplatform"
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Company Logo
            CompanyLogo()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CompanyLogo() {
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
        modifier = Modifier.fillMaxWidth(),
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
            text = "Diamond Dogs Supply Co.",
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
private fun ThemeSelectorCard(
    currentTheme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit
) {
    Column {
        ThemeOption(
            label = "System Default",
            description = "Follow your device settings",
            isSelected = currentTheme == ThemeMode.System,
            onClick = { onThemeSelected(ThemeMode.System) }
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        ThemeOption(
            label = "Light",
            description = "Always use light theme",
            isSelected = currentTheme == ThemeMode.Light,
            onClick = { onThemeSelected(ThemeMode.Light) }
        )
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        ThemeOption(
            label = "Dark",
            description = "Always use dark theme",
            isSelected = currentTheme == ThemeMode.Dark,
            onClick = { onThemeSelected(ThemeMode.Dark) }
        )
    }
}

@Composable
private fun ThemeOption(
    label: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.primary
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
    var promoCode by remember { mutableStateOf("") }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column {
        // Collection status list
        allCollections.forEach { collection ->
            val isUnlocked = collection.isFree || unlockedCollections.contains(collection.id)
            CollectionStatusRow(
                collection = collection,
                isUnlocked = isUnlocked
            )
            if (collection != allCollections.last()) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = {
                        promoCode = it.uppercase()
                        feedbackMessage = null
                    },
                    modifier = Modifier.weight(1f),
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
                    isError = isError && feedbackMessage != null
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
                    enabled = promoCode.isNotBlank()
                ) {
                    Text("Redeem")
                }
            }

            if (feedbackMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = feedbackMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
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
