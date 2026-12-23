package com.kelson.toucan.domain.purchase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.StateFlow

/**
 * Result of a purchase operation
 */
sealed class PurchaseResult {
    data object Success : PurchaseResult()
    data object Cancelled : PurchaseResult()
    data class Error(val message: String, val errorCode: String? = null) : PurchaseResult()
    data object PendingApproval : PurchaseResult() // For parental controls
}

/**
 * State of a product's availability
 */
sealed class ProductState {
    data object Loading : ProductState()
    data class Available(val localizedPrice: String) : ProductState()
    data object Purchased : ProductState()
    data object Unavailable : ProductState()
}

/**
 * Cross-platform purchase manager interface
 */
interface PurchaseManager {
    /**
     * Observable state of premium product availability and pricing
     */
    val productState: StateFlow<ProductState>

    /**
     * Initialize connection to platform billing service
     */
    suspend fun initialize()

    /**
     * Initiate purchase flow for premium unlock
     */
    suspend fun purchasePremium(): PurchaseResult

    /**
     * Restore previously purchased content
     * Returns true if premium was restored, false if no purchase found
     */
    suspend fun restorePurchases(): Boolean

    /**
     * Clean up resources
     */
    fun dispose()
}

/**
 * Composable to remember platform-specific purchase manager
 */
@Composable
expect fun rememberPurchaseManager(): PurchaseManager


/**
 * App-wide purchase manager, provided by `App()` on platforms that share one (Android). Sharing a
 * single manager means one Play Billing connection whose product/price state is already loaded
 * when any screen opens, instead of every screen starting its own connection.
 */
val LocalPurchaseManager = staticCompositionLocalOf<PurchaseManager?> { null }

/** The shared manager when `App()` provides one, otherwise a screen-scoped manager. */
@Composable
fun rememberSharedPurchaseManager(): PurchaseManager =
    LocalPurchaseManager.current ?: rememberPurchaseManager()
