package com.kelson.toucan.domain.purchase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.android.billingclient.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

class AndroidPurchaseManager(
    private val activity: Activity?
) : PurchaseManager, PurchasesUpdatedListener {

    private val _productState = MutableStateFlow<ProductState>(ProductState.Loading)
    override val productState: StateFlow<ProductState> = _productState

    private var billingClient: BillingClient? = null
    private val productId = "premium_unlock"
    private var productDetails: ProductDetails? = null

    // Continuation for waiting on purchase result
    private var purchaseContinuation: ((PurchaseResult) -> Unit)? = null

    override suspend fun initialize() {
        if (activity == null) {
            _productState.value = ProductState.Unavailable
            return
        }

        try {
            // Initialize BillingClient
            billingClient = BillingClient.newBuilder(activity)
                .setListener(this)
                .enablePendingPurchases()
                .build()

            // Connect to Google Play Billing
            suspendCancellableCoroutine { continuation ->
                billingClient?.startConnection(object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            continuation.resume(Unit)
                        } else {
                            _productState.value = ProductState.Unavailable
                            continuation.resume(Unit)
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _productState.value = ProductState.Unavailable
                        continuation.resume(Unit)
                    }
                })
            }

            // Query product details
            queryProductDetails()

            // Check if already purchased
            checkExistingPurchase()

        } catch (e: Exception) {
            _productState.value = ProductState.Unavailable
        }
    }

    private suspend fun queryProductDetails() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        suspendCancellableCoroutine { continuation ->
            billingClient?.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    productDetails = productDetailsList.firstOrNull()
                    productDetails?.let { details ->
                        val price = details.oneTimePurchaseOfferDetails?.formattedPrice ?: "$4.99"
                        _productState.value = ProductState.Available(price)
                    } ?: run {
                        _productState.value = ProductState.Unavailable
                    }
                } else {
                    _productState.value = ProductState.Unavailable
                }
                continuation.resume(Unit)
            }
        }
    }

    private suspend fun checkExistingPurchase() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        suspendCancellableCoroutine { continuation ->
            billingClient?.queryPurchasesAsync(params) { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val hasPremium = purchases.any { it.products.contains(productId) && it.purchaseState == Purchase.PurchaseState.PURCHASED }
                    if (hasPremium) {
                        _productState.value = ProductState.Purchased
                    }
                }
                continuation.resume(Unit)
            }
        }
    }

    override suspend fun purchasePremium(): PurchaseResult {
        if (activity == null) return PurchaseResult.Error("Activity not available")
        val details = productDetails ?: return PurchaseResult.Error("Product not available")

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        return suspendCancellableCoroutine { continuation ->
            purchaseContinuation = { result ->
                continuation.resume(result)
            }

            val billingResult = billingClient?.launchBillingFlow(activity, billingFlowParams)

            if (billingResult?.responseCode != BillingClient.BillingResponseCode.OK) {
                purchaseContinuation = null
                continuation.resume(
                    PurchaseResult.Error(
                        "Failed to launch billing flow",
                        billingResult?.responseCode?.toString()
                    )
                )
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    if (purchase.products.contains(productId)) {
                        handlePurchase(purchase)
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                purchaseContinuation?.invoke(PurchaseResult.Cancelled)
                purchaseContinuation = null
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                purchaseContinuation?.invoke(PurchaseResult.Success)
                purchaseContinuation = null
                _productState.value = ProductState.Purchased
            }
            else -> {
                purchaseContinuation?.invoke(
                    PurchaseResult.Error(
                        "Purchase failed",
                        billingResult.responseCode.toString()
                    )
                )
                purchaseContinuation = null
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            // Acknowledge the purchase if it hasn't been acknowledged yet
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()

                billingClient?.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _productState.value = ProductState.Purchased
                        purchaseContinuation?.invoke(PurchaseResult.Success)
                        purchaseContinuation = null
                    } else {
                        purchaseContinuation?.invoke(
                            PurchaseResult.Error(
                                "Failed to acknowledge purchase",
                                billingResult.responseCode.toString()
                            )
                        )
                        purchaseContinuation = null
                    }
                }
            } else {
                _productState.value = ProductState.Purchased
                purchaseContinuation?.invoke(PurchaseResult.Success)
                purchaseContinuation = null
            }
        } else if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
            purchaseContinuation?.invoke(PurchaseResult.PendingApproval)
            purchaseContinuation = null
        }
    }

    override suspend fun restorePurchases(): Boolean {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        return suspendCancellableCoroutine { continuation ->
            billingClient?.queryPurchasesAsync(params) { billingResult, purchases ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    val hasPremium = purchases.any {
                        it.products.contains(productId) && it.purchaseState == Purchase.PurchaseState.PURCHASED
                    }
                    if (hasPremium) {
                        _productState.value = ProductState.Purchased
                    }
                    continuation.resume(hasPremium)
                } else {
                    continuation.resume(false)
                }
            }
        }
    }

    override fun dispose() {
        billingClient?.endConnection()
        billingClient = null
        purchaseContinuation = null
    }
}

@Composable
actual fun rememberPurchaseManager(): PurchaseManager {
    val context = LocalContext.current
    return remember { AndroidPurchaseManager(context.findActivity()) }
}
