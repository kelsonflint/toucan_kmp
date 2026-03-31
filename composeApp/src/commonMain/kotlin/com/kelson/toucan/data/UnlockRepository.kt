package com.kelson.toucan.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository for managing collection unlock states.
 * Handles persistence and promo code validation.
 */
class UnlockRepository(
    private val settings: Settings = Settings()
) {
    private val _unlockedCollections = MutableStateFlow<Set<String>>(emptySet())
    val unlockedCollections: StateFlow<Set<String>> = _unlockedCollections.asStateFlow()

    private val _hasPremium = MutableStateFlow(false)
    val hasPremium: StateFlow<Boolean> = _hasPremium.asStateFlow()

    init {
        loadUnlockedCollections()
        migratePromoCodeUsers()
    }

    private fun loadUnlockedCollections() {
        val saved = settings.getStringOrNull(UNLOCKED_KEY)
        if (saved != null && saved.isNotEmpty()) {
            _unlockedCollections.value = saved.split(DELIMITER).toSet()
        }

        // Load premium status
        _hasPremium.value = settings.getBoolean(PREMIUM_KEY, false)
    }

    private fun persistUnlockedCollections() {
        settings.putString(UNLOCKED_KEY, _unlockedCollections.value.joinToString(DELIMITER))
    }

    fun isUnlocked(collectionId: String): Boolean {
        // Premium users get everything
        if (_hasPremium.value) return true

        // Otherwise check individual unlocks
        return _unlockedCollections.value.contains(collectionId)
    }

    fun unlockCollection(collectionId: String) {
        _unlockedCollections.value = _unlockedCollections.value + collectionId
        persistUnlockedCollections()
    }

    fun unlockAllCollections() {
        _unlockedCollections.value = ALL_COLLECTION_IDS
        persistUnlockedCollections()
    }

    fun lockCollection(collectionId: String) {
        _unlockedCollections.value = _unlockedCollections.value - collectionId
        persistUnlockedCollections()
    }

    fun resetAllUnlocks() {
        _unlockedCollections.value = emptySet()
        persistUnlockedCollections()
    }

    /**
     * Unlock premium access (called after successful IAP purchase)
     */
    fun unlockPremium() {
        _hasPremium.value = true
        settings.putBoolean(PREMIUM_KEY, true)
    }

    /**
     * Lock premium access (for testing in dev mode)
     */
    fun lockPremium() {
        _hasPremium.value = false
        settings.putBoolean(PREMIUM_KEY, false)
    }

    /**
     * Check if user has premium access
     */
    fun hasPremiumAccess(): Boolean = _hasPremium.value

    /**
     * Migrate existing promo code users to premium if they unlocked all premium collections
     */
    private fun migratePromoCodeUsers() {
        // If already premium, no need to check
        if (_hasPremium.value) return

        val allPremiumCollections = setOf(
            "itt_couples", "itt_growth",
            "charades_pop_culture", "charades_themed"
        )

        val hasAllPremium = allPremiumCollections.all {
            _unlockedCollections.value.contains(it)
        }

        if (hasAllPremium) {
            unlockPremium()
        }
    }

    /**
     * Attempts to redeem a promo code.
     * Returns true if the code was valid and applied.
     */
    fun redeemPromoCode(code: String): PromoCodeResult {
        val normalizedCode = code.trim().uppercase()

        return when {
            normalizedCode == MASTER_CODE -> {
                unlockAllCollections()
                PromoCodeResult.Success("All collections unlocked!")
            }
            COLLECTION_CODES.containsKey(normalizedCode) -> {
                val collectionId = COLLECTION_CODES[normalizedCode]!!
                if (isUnlocked(collectionId)) {
                    PromoCodeResult.AlreadyUnlocked
                } else {
                    unlockCollection(collectionId)
                    PromoCodeResult.Success("Collection unlocked!")
                }
            }
            else -> PromoCodeResult.Invalid
        }
    }

    companion object {
        private const val UNLOCKED_KEY = "unlocked_collections"
        private const val PREMIUM_KEY = "has_premium"
        private const val DELIMITER = ","

        // Master code unlocks everything
        private const val MASTER_CODE = "KELSON"

        // Collection-specific codes
        private val COLLECTION_CODES = mapOf(
            // It Takes Tou collections
            "GODEEPER" to "itt_going_deeper",
            "FRIEND" to "itt_friends_groups",
            "COUPLES" to "itt_couples",
            "GROWTH" to "itt_couples",
            // Toucan Charades collections
            "POPCULTURE" to "charades_pop_culture",
            "THEMED" to "charades_themed"
        )

        private val ALL_COLLECTION_IDS = setOf(
            // It Takes Tou
            "itt_getting_started", "itt_friends_groups","itt_couples","itt_growth",
            // Toucan Charades
            "charades_essentials", "charades_pop_culture", "charades_themed"
        )

        private var instance: UnlockRepository? = null

        fun getInstance(): UnlockRepository {
            return instance ?: UnlockRepository().also { instance = it }
        }
    }
}

sealed class PromoCodeResult {
    data class Success(val message: String) : PromoCodeResult()
    data object Invalid : PromoCodeResult()
    data object AlreadyUnlocked : PromoCodeResult()
}
