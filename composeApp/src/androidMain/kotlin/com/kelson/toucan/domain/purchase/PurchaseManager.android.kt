package com.kelson.toucan.domain.purchase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume

private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

/**
 * Google Play Billing implementation of [PurchaseManager] for the one-time "premium_unlock" product.
 *
 * Written against Play Billing Library 8+/9 (see gradle/libs.versions.toml). Notes:
 * - The product id must exist in Play Console (Monetize > Products > One-time products) and be active.
 * - Purchases MUST be acknowledged within 3 days or Google refunds them. We acknowledge right after a
 *   purchase and again whenever purchases are queried (initialize / restore), in case the app was
 *   killed before the first acknowledgement finished.
 * - Billing only works for builds installed from a Play track (internal testing is fine), not from a
 *   plain debug install.
 */
class AndroidPurchaseManager(
    private val activity: Activity?
) : PurchaseManager, PurchasesUpdatedListener {

    private val _productState = MutableStateFlow<ProductState>(ProductState.Loading)
    override val productState: StateFlow<ProductState> = _productState

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val connectMutex = Mutex()

    private var billingClient: BillingClient? = null
    private var productDetails: ProductDetails? = null

    // Pending result of an in-flight launchBillingFlow(); resolved from onPurchasesUpdated.
    private var purchaseContinuation: ((PurchaseResult) -> Unit)? = null

    override suspend fun initialize() {
        val host = activity
        if (host == null) {
            _productState.value = ProductState.Unavailable
            return
        }

        connectMutex.withLock {
            try {
                if (billingClient?.isReady != true) {
                    billingClient?.endConnection()
                    val client = BillingClient.newBuilder(host.applicationContext)
                        .setListener(this)
                        // Required since Billing Library 8: opt in to pending purchases explicitly.
                        .enablePendingPurchases(
                            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
                        )
                        // Reconnect automatically if the Play service connection drops.
                        .enableAutoServiceReconnection()
                        .build()
                    billingClient = client

                    if (!connect(client)) {
                        _productState.value = ProductState.Unavailable
                        return
                    }
                }

                queryProductDetails()
                refreshPurchases()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_productState.value !is ProductState.Purchased) {
                    _productState.value = ProductState.Unavailable
                }
            }
        }
    }

    /** Opens the connection. Resolves exactly once, even if callbacks fire again later. */
    private suspend fun connect(client: BillingClient): Boolean =
        suspendCancellableCoroutine { continuation ->
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (continuation.isActive) {
                        continuation.resume(
                            billingResult.responseCode == BillingClient.BillingResponseCode.OK
                        )
                    }
                }

                override fun onBillingServiceDisconnected() {
                    if (continuation.isActive) continuation.resume(false)
                }
            })
        }

    private suspend fun queryProductDetails() {
        val client = billingClient ?: return
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()

        val details: ProductDetails? = suspendCancellableCoroutine { continuation ->
            // Billing Library 8+: the listener receives a QueryProductDetailsResult.
            client.queryProductDetailsAsync(params) { billingResult, queryResult ->
                val found = if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryResult.productDetailsList.firstOrNull()
                } else {
                    null
                }
                if (continuation.isActive) continuation.resume(found)
            }
        }

        productDetails = details
        // Never downgrade a known purchase back to "available".
        if (_productState.value !is ProductState.Purchased) {
            // Only show a price Play actually gave us. Store policy requires any price shown in the
            // app to match the Play purchase sheet, so there is deliberately no hardcoded fallback.
            val price = details?.oneTimePurchaseOfferDetails?.formattedPrice
            _productState.value = if (price != null) {
                ProductState.Available(price)
            } else {
                ProductState.Unavailable
            }
        }
    }

    /**
     * Queries owned purchases, acknowledges any that are still unacknowledged, and updates
     * [productState]. Returns true if the premium product is owned and fully purchased.
     */
    private suspend fun refreshPurchases(): Boolean {
        val client = billingClient ?: return false
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val purchases: List<Purchase>? = suspendCancellableCoroutine { continuation ->
            client.queryPurchasesAsync(params) { billingResult, list ->
                val result = if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) list else null
                if (continuation.isActive) continuation.resume(result)
            }
        }
        if (purchases == null) return false

        val owned = purchases.firstOrNull {
            it.products.contains(PRODUCT_ID) && it.purchaseState == Purchase.PurchaseState.PURCHASED
        } ?: return false

        acknowledgeIfNeeded(owned)
        _productState.value = ProductState.Purchased
        return true
    }

    /** Returns true if the purchase is (now) acknowledged. A failure is retried on the next query. */
    private suspend fun acknowledgeIfNeeded(purchase: Purchase): Boolean {
        if (purchase.isAcknowledged) return true
        val client = billingClient ?: return false
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        return suspendCancellableCoroutine { continuation ->
            client.acknowledgePurchase(params) { billingResult ->
                val ok = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                if (continuation.isActive) continuation.resume(ok)
            }
        }
    }

    override suspend fun purchasePremium(): PurchaseResult {
        val host = activity ?: return PurchaseResult.Error("Purchases aren't available right now")
        if (purchaseContinuation != null) {
            return PurchaseResult.Error("A purchase is already in progress")
        }
        if (billingClient?.isReady != true || productDetails == null) {
            initialize()
        }
        if (_productState.value is ProductState.Purchased) return PurchaseResult.Success
        val client = billingClient
        val details = productDetails
        if (client == null || details == null) {
            return PurchaseResult.Error("Premium isn't available in the Play Store right now")
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .build()
                )
            )
            .build()

        return suspendCancellableCoroutine { continuation ->
            purchaseContinuation = { result ->
                if (continuation.isActive) continuation.resume(result)
            }
            continuation.invokeOnCancellation { purchaseContinuation = null }

            val launchResult = client.launchBillingFlow(host, flowParams)
            if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
                purchaseContinuation = null
                if (launchResult.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                    // Bought earlier (another device, or before a reinstall): confirm and unlock.
                    scope.launch {
                        val restored = refreshPurchases()
                        if (continuation.isActive) {
                            continuation.resume(
                                if (restored) PurchaseResult.Success
                                else PurchaseResult.Error("Couldn't confirm your existing purchase")
                            )
                        }
                    }
                } else if (continuation.isActive) {
                    continuation.resume(errorFor(launchResult))
                }
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val purchase = purchases?.firstOrNull { it.products.contains(PRODUCT_ID) }
                if (purchase == null) {
                    finishPurchase(PurchaseResult.Error("Purchase could not be verified"))
                } else {
                    scope.launch { handlePurchase(purchase) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> finishPurchase(PurchaseResult.Cancelled)
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                // Already bought (for example on another device or before a reinstall).
                scope.launch {
                    val restored = refreshPurchases()
                    finishPurchase(
                        if (restored) PurchaseResult.Success
                        else PurchaseResult.Error("Couldn't confirm your existing purchase")
                    )
                }
            }
            else -> finishPurchase(errorFor(billingResult))
        }
    }

    private suspend fun handlePurchase(purchase: Purchase) {
        when (purchase.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                // The customer has paid. Grant access even if acknowledgement fails; it is retried
                // from refreshPurchases() on the next initialize() or restore.
                acknowledgeIfNeeded(purchase)
                _productState.value = ProductState.Purchased
                finishPurchase(PurchaseResult.Success)
            }
            Purchase.PurchaseState.PENDING -> finishPurchase(PurchaseResult.PendingApproval)
            else -> finishPurchase(PurchaseResult.Error("Purchase status unknown"))
        }
    }

    private fun finishPurchase(result: PurchaseResult) {
        val callback = purchaseContinuation
        purchaseContinuation = null
        callback?.invoke(result)
    }

    private fun errorFor(billingResult: BillingResult): PurchaseResult.Error {
        val message = when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
            BillingClient.BillingResponseCode.NETWORK_ERROR ->
                "Google Play couldn't be reached. Check your connection and try again."
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE ->
                "Premium isn't available for purchase right now."
            BillingClient.BillingResponseCode.DEVELOPER_ERROR ->
                "Purchase setup error. Please update the app and try again."
            else -> "Purchase failed. Please try again."
        }
        return PurchaseResult.Error(message, billingResult.responseCode.toString())
    }

    override suspend fun restorePurchases(): Boolean {
        return try {
            if (billingClient?.isReady != true) initialize()
            refreshPurchases()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    override fun dispose() {
        scope.cancel()
        billingClient?.endConnection()
        billingClient = null
        purchaseContinuation = null
    }

    private companion object {
        const val PRODUCT_ID = "premium_unlock"
    }
}

@Composable
actual fun rememberPurchaseManager(): PurchaseManager {
    val context = LocalContext.current
    val manager = remember { AndroidPurchaseManager(context.findActivity()) }
    // Close the Play connection when the screen leaves composition.
    DisposableEffect(manager) {
        onDispose { manager.dispose() }
    }
    return manager
}
