package com.kelson.toucan.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository for managing collection unlock states.
 * Handles persistence and in-app purchase status.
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
        // Note: Android used to auto-grant premium to everyone ("temporary for launch"). That is
        // removed. Installs that already saved has_premium = true keep it (grandfathered); new
        // installs get premium by purchasing or restoring through Google Play.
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

    companion object {
        private const val UNLOCKED_KEY = "unlocked_collections"
        private const val PREMIUM_KEY = "has_premium"
        private const val DELIMITER = ","

        private val ALL_COLLECTION_IDS = setOf(
            // It Takes Tou
            "itt_getting_started", "itt_friends_groups","itt_couples","itt_growth",
            // Toucan Charades
            "charades_essentials", "charades_pop_culture", "charades_fandom", "charades_themed",
            // Toucan Party (premium only)
            "party_spicy"
        )

        private var instance: UnlockRepository? = null

        fun getInstance(): UnlockRepository {
            return instance ?: UnlockRepository().also { instance = it }
        }
    }
}
