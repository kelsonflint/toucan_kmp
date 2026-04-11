package com.kelson.toucan.domain.purchase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import platform.StoreKit.*
import platform.darwin.NSObject
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
class IOSPurchaseManager : PurchaseManager {

    private val _productState = MutableStateFlow<ProductState>(ProductState.Loading)
    override val productState: StateFlow<ProductState> = _productState

    private val productId = "com.kelson.toucan.premium_unlock"
    private var product: SKProduct? = null
    private var paymentQueue: SKPaymentQueue = SKPaymentQueue.defaultQueue()

    // Delegates for handling requests
    private var productRequestDelegate: ProductRequestDelegate? = null
    private var transactionObserver: TransactionObserver? = null

    // Continuations
    private var productRequestContinuation: ((Unit) -> Unit)? = null
    private var purchaseContinuation: ((PurchaseResult) -> Unit)? = null
    private var restoreContinuation: ((Boolean) -> Unit)? = null

    override suspend fun initialize() {
        try {
            println("🦜 [IAP] Initializing PurchaseManager...")

            // Set up transaction observer
            transactionObserver = TransactionObserver(
                onPurchaseSuccess = { handlePurchaseSuccess() },
                onPurchaseFailure = { error -> handlePurchaseFailure(error) },
                onRestoreComplete = { success -> handleRestoreComplete(success) }
            )
            paymentQueue.addTransactionObserver(transactionObserver!!)
            println("🦜 [IAP] Transaction observer added")

            // Query product details
            queryProduct()

            // Check existing purchases
            checkExistingPurchases()

        } catch (e: Exception) {
            println("🦜 [IAP] ❌ Initialize failed: ${e.message}")
            _productState.value = ProductState.Unavailable
        }
    }

    private suspend fun queryProduct() {
        println("🦜 [IAP] Querying product: $productId")

        productRequestDelegate = ProductRequestDelegate(
            onProductsReceived = { products ->
                println("🦜 [IAP] Products received: ${products.size} products")
                product = products.firstOrNull() as? SKProduct
                product?.let { prod ->
                    println("🦜 [IAP] ✅ Product found: ${prod.productIdentifier}")
                    val formatter = prod.priceLocale?.let { locale ->
                        platform.Foundation.NSNumberFormatter().apply {
                            numberStyle = platform.Foundation.NSNumberFormatterCurrencyStyle
                            this.locale = locale
                        }
                    }
                    val price = formatter?.stringFromNumber(prod.price) ?: "$4.99"
                    println("🦜 [IAP] Price: $price")
                    _productState.value = ProductState.Available(price)
                } ?: run {
                    println("🦜 [IAP] ❌ No products found in response")
                    _productState.value = ProductState.Unavailable
                }
                productRequestContinuation?.invoke(Unit)
                productRequestContinuation = null
            },
            onRequestFailed = { error ->
                println("🦜 [IAP] ❌ Product request failed: ${error?.localizedDescription}")
                _productState.value = ProductState.Unavailable
                productRequestContinuation?.invoke(Unit)
                productRequestContinuation = null
            }
        )

        suspendCancellableCoroutine { continuation ->
            productRequestContinuation = { continuation.resume(Unit) }

            println("🦜 [IAP] Creating product request for: $productId")
            val productRequest = SKProductsRequest(setOf(productId))
            productRequest.delegate = productRequestDelegate
            println("🦜 [IAP] Starting product request...")
            productRequest.start()
        }
    }

    private fun checkExistingPurchases() {
        println("🦜 [IAP] Checking for existing purchases...")
        val transactions = paymentQueue.transactions() as? List<*> ?: emptyList<Any?>()
        println("🦜 [IAP] Found ${transactions.size} transactions in queue")
        val hasPremium = transactions.any { transaction ->
            (transaction as? SKPaymentTransaction)?.let {
                it.payment.productIdentifier == productId &&
                        it.transactionState == SKPaymentTransactionState.SKPaymentTransactionStatePurchased
            } ?: false
        }

        if (hasPremium) {
            println("🦜 [IAP] ✅ Existing purchase found!")
            _productState.value = ProductState.Purchased
        } else {
            println("🦜 [IAP] No existing purchases")
        }
    }

    override suspend fun purchasePremium(): PurchaseResult {
        val prod = product ?: return PurchaseResult.Error("Product not available")

        return suspendCancellableCoroutine { continuation ->
            purchaseContinuation = { result ->
                continuation.resume(result)
            }

            val payment = SKPayment.paymentWithProduct(prod)
            paymentQueue.addPayment(payment)
        }
    }

    override suspend fun restorePurchases(): Boolean {
        return suspendCancellableCoroutine { continuation ->
            restoreContinuation = { result ->
                continuation.resume(result)
            }

            paymentQueue.restoreCompletedTransactions()
        }
    }

    private fun handlePurchaseSuccess() {
        _productState.value = ProductState.Purchased
        purchaseContinuation?.invoke(PurchaseResult.Success)
        purchaseContinuation = null
    }

    private fun handlePurchaseFailure(error: NSError?) {
        val errorMessage = error?.localizedDescription ?: "Purchase failed"
        purchaseContinuation?.invoke(
            PurchaseResult.Error(errorMessage, error?.code?.toString())
        )
        purchaseContinuation = null
    }

    private fun handleRestoreComplete(success: Boolean) {
        if (success) {
            _productState.value = ProductState.Purchased
        }
        restoreContinuation?.invoke(success)
        restoreContinuation = null
    }

    override fun dispose() {
        transactionObserver?.let {
            paymentQueue.removeTransactionObserver(it)
        }
        transactionObserver = null
        productRequestDelegate = null
        productRequestContinuation = null
        purchaseContinuation = null
        restoreContinuation = null
    }

    // Product request delegate
    private class ProductRequestDelegate(
        val onProductsReceived: (List<Any?>) -> Unit,
        val onRequestFailed: (NSError?) -> Unit
    ) : NSObject(), SKProductsRequestDelegateProtocol {

        override fun productsRequest(request: SKProductsRequest, didReceiveResponse: SKProductsResponse) {
            println("🦜 [IAP] ProductRequestDelegate: didReceiveResponse called")
            val products = didReceiveResponse.products as? List<*> ?: emptyList<Any?>()
            val invalidIds = didReceiveResponse.invalidProductIdentifiers as? List<*> ?: emptyList<Any?>()

            println("🦜 [IAP] Response - Valid products: ${products.size}")
            println("🦜 [IAP] Response - Invalid IDs: ${invalidIds.size}")

            if (invalidIds.isNotEmpty()) {
                println("🦜 [IAP] ⚠️ Invalid product IDs: $invalidIds")
                invalidIds.forEach { id ->
                    println("🦜 [IAP]    - Invalid: $id")
                }
            }

            products.forEach { prod ->
                val skProduct = prod as? SKProduct
                println("🦜 [IAP]    - Valid: ${skProduct?.productIdentifier}")
            }

            onProductsReceived(products)
        }

        override fun request(request: SKRequest, didFailWithError: NSError) {
            println("🦜 [IAP] ProductRequestDelegate: request failed")
            onRequestFailed(didFailWithError)
        }
    }

    // Transaction observer
    private class TransactionObserver(
        val onPurchaseSuccess: () -> Unit,
        val onPurchaseFailure: (NSError?) -> Unit,
        val onRestoreComplete: (Boolean) -> Unit
    ) : NSObject(), SKPaymentTransactionObserverProtocol {

        private var restoredPurchase = false

        override fun paymentQueue(queue: SKPaymentQueue, updatedTransactions: List<*>) {
            updatedTransactions.forEach { transaction ->
                (transaction as? SKPaymentTransaction)?.let { handleTransaction(queue, it) }
            }
        }

        private fun handleTransaction(queue: SKPaymentQueue, transaction: SKPaymentTransaction) {
            when (transaction.transactionState) {
                SKPaymentTransactionState.SKPaymentTransactionStatePurchased -> {
                    queue.finishTransaction(transaction)
                    onPurchaseSuccess()
                }

                SKPaymentTransactionState.SKPaymentTransactionStateRestored -> {
                    queue.finishTransaction(transaction)
                    restoredPurchase = true
                }

                SKPaymentTransactionState.SKPaymentTransactionStateFailed -> {
                    queue.finishTransaction(transaction)
                    onPurchaseFailure(transaction.error)
                }

                SKPaymentTransactionState.SKPaymentTransactionStateDeferred -> {
                    // Parent approval needed - don't finish transaction
                }

                SKPaymentTransactionState.SKPaymentTransactionStatePurchasing -> {
                    // Transaction in progress - don't finish
                }

                else -> {
                    // Unknown state
                }
            }
        }

        override fun paymentQueueRestoreCompletedTransactionsFinished(queue: SKPaymentQueue) {
            onRestoreComplete(restoredPurchase)
            restoredPurchase = false
        }

        override fun paymentQueue(queue: SKPaymentQueue, restoreCompletedTransactionsFailedWithError: NSError) {
            onRestoreComplete(false)
            restoredPurchase = false
        }
    }
}

@Composable
actual fun rememberPurchaseManager(): PurchaseManager {
    return remember { IOSPurchaseManager() }
}
