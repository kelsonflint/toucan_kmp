# Collection System Architecture

How Toucan manages deck collections, unlock states, and premium/free access.

---

## 📋 Overview

The collection system handles:
1. **Grouping decks** into themed collections
2. **Managing unlock states** (locked/unlocked)
3. **Premium vs free** access control
4. **Promo code** redemption
5. **IAP integration** for premium unlocks

---

## 🏗️ Architecture Components

### Key Files

```
composeApp/src/commonMain/kotlin/com/kelson/toucan/
├── data/
│   ├── DeckRepository.kt          # Defines all collections
│   └── UnlockRepository.kt        # Manages unlock state
├── domain/
│   ├── models/
│   │   ├── DeckCollection.kt      # Collection data model
│   │   └── DeckInfo.kt            # Individual deck metadata
│   └── purchase/
│       └── PurchaseManager.kt     # IAP interface (common)
└── ui/
    └── screens/
        └── menus/
            └── DeckSelectionScreen.kt  # UI for locked/unlocked
```

---

## 📦 DeckCollection Model

### Data Class

**File:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/domain/models/DeckCollection.kt`

```kotlin
data class DeckCollection(
    val id: String,
    val name: String,
    val description: String,
    val decks: List<DeckInfo>,
    val isFree: Boolean = false,
    val icon: DrawableResource,
    val visibleInMenu: Boolean = true
)
```

### Fields

**`id`** (String, required)
- Unique identifier for the collection
- Used in unlock tracking
- Naming convention: `{mode}_{theme}`
- Examples: `itt_couples`, `charades_pop_culture`

**`name`** (String, required)
- Display name shown in UI
- Should be clear and descriptive
- Title Case
- Examples: "Couples", "Pop Culture"

**`description`** (String, required)
- Brief description of collection contents
- Shown in deck selection UI
- ~50-100 characters
- Examples: "Romantic conversations for partners"

**`decks`** (List<DeckInfo>, required)
- Array of individual decks in this collection
- Each deck has: `id`, `name`, `description`, `promptCount`
- Minimum: 1 deck
- Recommended: 3-4 decks per collection

**`isFree`** (Boolean, default: false)
- `true` = Available to all users
- `false` = Requires premium or promo code
- **Default is premium** (locked)

**`icon`** (DrawableResource, required)
- Visual icon for the collection
- Available icons:
  - `Res.drawable.shield` - Free/Essentials
  - `Res.drawable.chalice` - General premium
  - `Res.drawable.beer` - Party/Social
  - `Res.drawable.cocktail` - Premium/Fancy
  - `Res.drawable.fire_water` - Spicy/Wild

**`visibleInMenu`** (Boolean, default: true)
- `true` = Shows in deck selection screen
- `false` = Hidden from UI (for development/unreleased content)
- Used to hide ToucanDrink and ToucanTrivia currently

---

## 🗂️ DeckRepository

### Purpose

Central repository defining all available collections and decks per game mode.

**File:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/data/DeckRepository.kt`

### Structure

```kotlin
class DeckRepository {

    // Collections for each mode
    private val itTakesTouCollections = listOf(...)
    private val toucanCharadesCollections = listOf(...)
    private val toucanDrinkCollections = emptyList()  // Hidden

    // Get collections for a specific mode
    fun getAvailableDeckCollections(gameMode: GameMode): List<DeckCollection>? {
        return when (gameMode) {
            GameMode.ItTakesTou -> itTakesTouCollections.filter { it.visibleInMenu }
            GameMode.ToucanCharades -> toucanCharadesCollections.filter { it.visibleInMenu }
            else -> null
        }
    }

    // Get specific collection by ID
    fun getCollectionById(collectionId: String): DeckCollection? {
        return (toucanDrinkCollections + itTakesTouCollections + toucanCharadesCollections)
            .find { it.id == collectionId }
    }
}
```

### Adding a New Collection

**Example:** Adding "Travel Dreams" collection to It Takes Tou

```kotlin
private val itTakesTouCollections = listOf(
    // ... existing collections ...

    DeckCollection(
        id = "itt_travel",
        name = "Travel Dreams",
        description = "Explore the world through conversation",
        decks = listOf(
            DeckInfo("bucket_list", "Bucket List", "Places you must visit", 50),
            DeckInfo("travel_stories", "Travel Stories", "Adventures you've had", 50),
            DeckInfo("dream_destinations", "Dream Destinations", "Where you'd go next", 50)
        ),
        isFree = false,  // Premium collection
        icon = Res.drawable.chalice,
        visibleInMenu = true
    )
)
```

### Hiding Collections

To hide a collection from the menu (e.g., during development):

```kotlin
DeckCollection(
    id = "itt_experimental",
    name = "Experimental",
    description = "Testing new prompts",
    decks = listOf(...),
    isFree = false,
    icon = Res.drawable.chalice,
    visibleInMenu = false  // ← Hides from deck selection
)
```

---

## 🔐 UnlockRepository

### Purpose

Manages unlock state for collections and premium status.

**File:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/data/UnlockRepository.kt`

### Singleton Pattern

```kotlin
class UnlockRepository private constructor(
    private val settings: Settings = Settings()
) {
    companion object {
        @Volatile
        private var INSTANCE: UnlockRepository? = null

        fun getInstance(settings: Settings = Settings()): UnlockRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UnlockRepository(settings).also { INSTANCE = it }
            }
        }
    }

    // State
    private val _unlockedCollections = MutableStateFlow<Set<String>>(emptySet())
    val unlockedCollections: StateFlow<Set<String>> = _unlockedCollections.asStateFlow()

    private val _hasPremium = MutableStateFlow(false)
    val hasPremium: StateFlow<Boolean> = _hasPremium.asStateFlow()
}
```

### Core State

**`unlockedCollections`** (StateFlow<Set<String>>)
- Set of collection IDs that user has unlocked
- Persisted to device storage
- Observable via Flow

**`hasPremium`** (StateFlow<Boolean>)
- Whether user has premium access
- `true` = All content unlocked
- `false` = Only free + individually unlocked content
- Persisted to device storage

### Key Methods

#### `isUnlocked(collectionId: String): Boolean`

Checks if a specific collection is unlocked.

```kotlin
fun isUnlocked(collectionId: String): Boolean {
    // Premium users get everything
    if (_hasPremium.value) return true

    // Otherwise check individual unlock status
    return _unlockedCollections.value.contains(collectionId)
}
```

**Logic:**
1. If user has premium → unlocked
2. Else if collection ID in unlocked set → unlocked
3. Else → locked

#### `unlockPremium()`

Grants premium status (from IAP or migration).

```kotlin
fun unlockPremium() {
    _hasPremium.value = true
    settings.putBoolean(PREMIUM_KEY, true)
}
```

**Called when:**
- User completes IAP purchase
- User restores purchases
- Migration from promo code (auto-grant if all premium unlocked)

#### `lockPremium()`

Removes premium status (dev mode testing only).

```kotlin
fun lockPremium() {
    _hasPremium.value = false
    settings.putBoolean(PREMIUM_KEY, false)
}
```

**Used for:**
- Testing free user experience
- Dev mode controls

#### `redeemPromoCode(code: String): PromoCodeResult`

Unlocks content via promo code.

```kotlin
sealed class PromoCodeResult {
    data class Success(val message: String) : PromoCodeResult()
    data class AlreadyUnlocked(val message: String) : PromoCodeResult()
    data object InvalidCode : PromoCodeResult()
}

fun redeemPromoCode(code: String): PromoCodeResult {
    val upperCode = code.uppercase().trim()

    // Master code unlocks premium
    if (upperCode == MASTER_CODE) {
        unlockPremium()
        return PromoCodeResult.Success("Premium unlocked! All collections available.")
    }

    // Individual collection codes
    val collectionId = COLLECTION_CODES[upperCode]
    if (collectionId != null) {
        if (isUnlocked(collectionId)) {
            return PromoCodeResult.AlreadyUnlocked("You already have access to this content!")
        }
        unlockCollection(collectionId)
        return PromoCodeResult.Success("Collection unlocked!")
    }

    return PromoCodeResult.InvalidCode
}
```

**Promo Codes:**
```kotlin
private const val MASTER_CODE = "KELSON"

private val COLLECTION_CODES = mapOf(
    "GODEEPER" to "itt_going_deeper",
    "FRIEND" to "itt_friends_groups",
    "COUPLES" to "itt_couples",
    "GROWTH" to "itt_growth",
    "POPCULTURE" to "charades_pop_culture",
    "THEMED" to "charades_themed"
)
```

#### Migration Logic

Automatically grants premium to users who unlocked all premium collections via promo codes:

```kotlin
private fun migratePromoCodeUsers() {
    if (_hasPremium.value) return  // Already premium

    val allPremiumCollections = setOf(
        "itt_couples",
        "itt_growth",
        "charades_pop_culture",
        "charades_themed"
    )

    val hasAllPremium = allPremiumCollections.all {
        _unlockedCollections.value.contains(it)
    }

    if (hasAllPremium) {
        unlockPremium()
    }
}
```

**Runs:** During `init` on app startup

---

## 💎 Free vs Premium Strategy

### Free Content

**Purpose:**
- Showcase each game mode
- Let users try before buying
- Provide value to free users

**Characteristics:**
- `isFree = true`
- ~40% of total content per mode
- High quality (first impression)
- Broad appeal topics

**Example:**
```kotlin
DeckCollection(
    id = "itt_getting_started",
    name = "Getting Started",
    description: "Perfect for any conversation",
    decks = listOf(...),
    isFree = true,  // ← Free
    icon = Res.drawable.shield
)
```

### Premium Content

**Purpose:**
- Generate revenue
- Provide specialized/niche content
- Reward paying users

**Characteristics:**
- `isFree = false` (or omit, default is premium)
- ~60% of total content per mode
- High quality
- Specialized themes

**Example:**
```kotlin
DeckCollection(
    id = "itt_couples",
    name = "Couples",
    description: "Romantic conversations for partners",
    decks = listOf(...),
    isFree = false,  // ← Premium (can omit, this is default)
    icon = Res.drawable.chalice
)
```

### Current Distribution

| Game Mode | Free Collections | Premium Collections | Total |
|-----------|------------------|---------------------|-------|
| It Takes Tou | 2 | 2 | 4 |
| Charades | 1 | 2 | 3 |
| Discussion | All individual decks | - | 3 |
| Trivia | All decks | - | 3 |
| Drink | - | - | 0 (hidden) |

---

## 🎨 UI Integration

### DeckSelectionScreen

Shows collections with lock icons for premium content.

**File:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/ui/screens/menus/DeckSelectionScreen.kt`

#### Unlock State Check

```kotlin
val unlockRepository = remember { UnlockRepository.getInstance() }
val hasPremium by unlockRepository.hasPremium.collectAsState()

collections.forEach { collection ->
    val isUnlocked = collection.isFree || hasPremium ||
                     unlockRepository.isUnlocked(collection.id)

    CollectionCard(
        collection = collection,
        isUnlocked = isUnlocked,
        onTap = {
            if (isUnlocked) {
                // Expand to show decks
            } else {
                // Show purchase/promo code dialog
            }
        }
    )
}
```

#### Purchase Dialog

When user taps locked collection:

```kotlin
if (!isUnlocked) {
    LockedCollectionDialog(
        collection = collection,
        onDismiss = { selectedLockedCollection = null },
        onUnlocked = {
            selectedLockedCollection = null
            // Collection now accessible
        }
    )
}
```

**Dialog shows two tabs:**
1. **Purchase Tab** (default):
   - Premium benefits list
   - Localized price
   - "Purchase Premium" button

2. **Promo Code Tab**:
   - Text input
   - "Redeem" button
   - Validation messages

### HomeScreen Banner

Shows premium banner if user doesn't have premium:

```kotlin
val unlockRepository = remember { UnlockRepository.getInstance() }
val hasPremium by unlockRepository.hasPremium.collectAsState()

if (!hasPremium) {
    PremiumBanner(onClick = { navController.navigate(SettingsRoute) })
}
```

### Settings Screen

Shows premium status and unlock options:

```kotlin
val hasPremium by unlockRepository.hasPremium.collectAsState()

// Premium status
Row {
    Text("Premium Status")
    if (hasPremium) {
        Icon(Icons.Filled.Check)
        Text("Active", color = primary)
    } else {
        Text("Free")
    }
}

// Restore purchases button
OutlinedButton(onClick = {
    scope.launch {
        val restored = purchaseManager.restorePurchases()
        if (restored) {
            unlockRepository.unlockPremium()
        }
    }
}) {
    Text("Restore Purchases")
}

// Promo code input
OutlinedTextField(
    value = promoCode,
    onValueChange = { promoCode = it },
    label = { Text("Promo Code") }
)

Button(onClick = {
    when (unlockRepository.redeemPromoCode(promoCode)) {
        is PromoCodeResult.Success -> message = "Unlocked!"
        is PromoCodeResult.AlreadyUnlocked -> message = "Already unlocked"
        is PromoCodeResult.InvalidCode -> message = "Invalid code"
    }
}) {
    Text("Redeem")
}
```

---

## 🔄 Unlock Flow

### Purchase Flow

1. User taps locked collection
2. Purchase dialog appears
3. User taps "Purchase Premium" (default tab)
4. `PurchaseManager.purchasePremium()` called
5. Platform IAP flow (Google Play / App Store)
6. On success: `unlockRepository.unlockPremium()`
7. StateFlow updates → UI reacts
8. Collection becomes accessible

```kotlin
scope.launch {
    when (val result = purchaseManager.purchasePremium()) {
        is PurchaseResult.Success -> {
            unlockRepository.unlockPremium()
            // UI automatically updates via StateFlow
        }
        is PurchaseResult.Error -> {
            showError(result.message)
        }
        is PurchaseResult.Cancelled -> {
            // User cancelled, no action
        }
    }
}
```

### Promo Code Flow

1. User taps locked collection
2. Purchase dialog appears
3. User switches to "Have a Code?" tab
4. User enters promo code
5. Taps "Redeem"
6. `unlockRepository.redeemPromoCode(code)` called
7. If master code → `unlockPremium()`
8. If collection code → `unlockCollection(collectionId)`
9. StateFlow updates → UI reacts
10. Collection becomes accessible

### Restore Purchases Flow

1. User opens Settings
2. User taps "Restore Purchases"
3. `purchaseManager.restorePurchases()` called
4. Platform checks purchase history
5. If premium found: `unlockRepository.unlockPremium()`
6. StateFlow updates → UI reacts
7. All premium content unlocks

---

## 🧪 Dev Mode Testing

Enable dev mode by tapping the Toucan logo 7 times in Settings.

### Dev Controls

```kotlin
if (isDevMode) {
    // Force unlock premium
    OutlinedButton(onClick = { unlockRepository.unlockPremium() }) {
        Text("Force Unlock Premium")
    }

    // Force lock premium
    OutlinedButton(onClick = { unlockRepository.lockPremium() }) {
        Text("Force Lock Premium")
    }

    // Unlock all collections individually
    OutlinedButton(onClick = { unlockRepository.unlockAllCollections() }) {
        Text("Unlock All Collections")
    }

    // Reset to fresh state
    OutlinedButton(onClick = { unlockRepository.resetAllUnlocks() }) {
        Text("Reset All Unlocks")
    }
}
```

### Testing Scenarios

**Test Free User:**
1. Reset all unlocks
2. Lock premium
3. Verify only free collections accessible
4. Verify locked collections show lock icon

**Test Premium User:**
1. Unlock premium
2. Verify all collections accessible
3. Verify no lock icons
4. Verify banner disappears

**Test Promo Code:**
1. Lock premium
2. Enter promo code
3. Verify specific collection unlocks
4. Verify premium doesn't unlock (unless master code)

---

## 📊 Data Persistence

### Storage Keys

```kotlin
private const val UNLOCKED_KEY = "unlocked_collections"
private const val PREMIUM_KEY = "has_premium"
private const val DELIMITER = ","
```

### Format

**Unlocked Collections:**
```
"itt_couples,itt_growth,charades_pop_culture"
```
- Comma-separated collection IDs
- Saved to device via multiplatform-settings

**Premium Status:**
```
true / false
```
- Boolean value
- Saved to device via multiplatform-settings

### Loading

```kotlin
init {
    loadUnlockedCollections()
    migratePromoCodeUsers()
}

private fun loadUnlockedCollections() {
    val saved = settings.getStringOrNull(UNLOCKED_KEY)
    if (saved != null && saved.isNotEmpty()) {
        _unlockedCollections.value = saved.split(DELIMITER).toSet()
    }
    _hasPremium.value = settings.getBoolean(PREMIUM_KEY, false)
}
```

### Saving

```kotlin
private fun saveUnlockedCollections() {
    val serialized = _unlockedCollections.value.joinToString(DELIMITER)
    settings.putString(UNLOCKED_KEY, serialized)
}
```

---

## 🔗 IAP Integration

### PurchaseManager Interface

**File:** `composeApp/src/commonMain/kotlin/com/kelson/toucan/domain/purchase/PurchaseManager.kt`

```kotlin
interface PurchaseManager {
    val productState: StateFlow<ProductState>
    suspend fun initialize()
    suspend fun purchasePremium(): PurchaseResult
    suspend fun restorePurchases(): Boolean
    fun dispose()
}

sealed class ProductState {
    data object Loading : ProductState()
    data class Available(val localizedPrice: String) : ProductState()
    data object Purchased : ProductState()
    data object Unavailable : ProductState()
}

sealed class PurchaseResult {
    data object Success : PurchaseResult()
    data object Cancelled : PurchaseResult()
    data class Error(val message: String, val errorCode: String? = null) : PurchaseResult()
    data object PendingApproval : PurchaseResult()
}
```

### Platform Implementations

**Android:** `PurchaseManager.android.kt` - Google Play Billing
**iOS:** `PurchaseManager.ios.kt` - StoreKit

### Product IDs

- **iOS:** `com.kelson.toucan.premium_unlock`
- **Android:** `premium_unlock`

### Integration with UnlockRepository

```kotlin
// In UI (DeckSelectionScreen, Settings, etc.)
val purchaseManager = rememberPurchaseManager()

scope.launch {
    purchaseManager.initialize()

    val result = purchaseManager.purchasePremium()
    if (result is PurchaseResult.Success) {
        unlockRepository.unlockPremium()
    }
}
```

---

## 🎯 Best Practices

### Adding New Collections

1. ✅ Create JSON files first
2. ✅ Test decks load correctly
3. ✅ Add to DeckRepository
4. ✅ Set appropriate `isFree` value
5. ✅ Choose meaningful `id` (mode_theme format)
6. ✅ Test in both locked and unlocked states
7. ✅ Add to promo codes if needed

### Naming Conventions

**Collection IDs:**
- Format: `{mode}_{theme}`
- Examples: `itt_couples`, `charades_pop_culture`
- Lowercase, underscores only

**Promo Codes:**
- All caps
- Short and memorable
- Unique per collection
- Master code: `KELSON`

### Free vs Premium Balance

**Target:**
- ~40% free content (onboarding)
- ~60% premium content (monetization)

**Quality:**
- Free content should be excellent (first impression)
- Premium content should provide clear value
- No "bait and switch" - free quality = premium quality

---

## 🐛 Troubleshooting

### Collection Not Appearing

**Check:**
1. `visibleInMenu = true`?
2. Added to correct mode's collection list?
3. Game mode filter working?
4. Deck JSON files exist?

### Always Locked

**Check:**
1. `isFree = false`?
2. Premium not unlocked?
3. Collection ID correct in unlock logic?
4. Migration ran?

### Promo Code Not Working

**Check:**
1. Code in `COLLECTION_CODES` map?
2. Collection ID matches DeckRepository?
3. Case sensitivity (code converted to uppercase)?
4. Already unlocked?

### Purchase Not Unlocking

**Check:**
1. `unlockRepository.unlockPremium()` called?
2. StateFlow updating?
3. UI observing StateFlow?
4. Dev mode interfering?

---

## 📚 Related Documentation

- **Deck Development Guide** - How to create decks
- **Content Guidelines** - Writing quality content
- **JSON Schemas** - Deck format specifications
- **IAP Setup** - App Store Connect configuration
- **Testing Guide** - How to test unlocks

---

*The collection system is the foundation of Toucan's freemium model - handle it with care!*
