package com.lunaparty.shared.core

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.lunaparty.shared.data.CoinPackage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BillingUiState(
    val isReady: Boolean = false,
    val statusMessage: String? = null,
    val productsById: Map<String, ProductDetails> = emptyMap(),
    val lastCompletedPurchase: Pair<String, String>? = null // productId to purchaseToken
)

class GooglePlayBillingManager(
    context: Context,
    private val onVerifiedConsumablePurchase: (productId: String, purchaseToken: String) -> Unit
) {
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase -> handlePurchase(purchase) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.value = _state.value.copy(statusMessage = "Google Play checkout canceled.")
            }
            else -> {
                _state.value = _state.value.copy(
                    statusMessage = "Google Play Billing: ${billingResult.debugMessage.ifBlank { "Code ${billingResult.responseCode}" }}"
                )
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection(packages: List<CoinPackage>) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.value = _state.value.copy(isReady = true, statusMessage = null)
                    queryCoinProducts(packages)
                    queryPendingOrUnconsumedPurchases()
                } else {
                    _state.value = _state.value.copy(
                        isReady = false,
                        statusMessage = "Google Play Billing unavailable (${billingResult.debugMessage})."
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _state.value = _state.value.copy(
                    isReady = false,
                    statusMessage = "Google Play Billing temporarily disconnected."
                )
            }
        })
    }

    fun queryCoinProducts(packages: List<CoinPackage>) {
        val productIds = packages.map { it.googleProductId }.filter { it.isNotBlank() }.distinct()
        if (productIds.isEmpty() || !billingClient.isReady) return

        val productList = productIds.map { sku ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(sku)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val map = queryProductDetailsResult.productDetailsList.associateBy { it.productId }
                _state.value = _state.value.copy(productsById = map)
            }
        }
    }

    fun launchPurchase(activity: Activity, pkg: CoinPackage) {
        if (!billingClient.isReady) {
            _state.value = _state.value.copy(
                statusMessage = "Google Play Billing is not ready on this device. Use Offline Recharge (IBAN / SadaPay) for instant reseller top-ups."
            )
            return
        }
        val details = _state.value.productsById[pkg.googleProductId]
        if (details == null) {
            _state.value = _state.value.copy(
                statusMessage = "Google Play product '${pkg.googleProductId}' is not configured in Play Console yet. Use Offline Recharge (IBAN / SadaPay) for instant manual top-up."
            )
            return
        }
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    fun queryPendingOrUnconsumedPurchases() {
        if (!billingClient.isReady) return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                purchases.forEach { handlePurchase(it) }
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val consumeParams = ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.consumeAsync(consumeParams) { result, _ ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    val productId = purchase.products.firstOrNull().orEmpty()
                    _state.value = _state.value.copy(
                        statusMessage = "Google Play purchase verified & coins credited.",
                        lastCompletedPurchase = productId to purchase.purchaseToken
                    )
                    onVerifiedConsumablePurchase(productId, purchase.purchaseToken)
                }
            }
        } else if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
            _state.value = _state.value.copy(
                statusMessage = "Google Play payment is pending confirmation."
            )
        }
    }

    fun clearStatus() {
        _state.value = _state.value.copy(statusMessage = null)
    }

    fun destroy() {
        runCatching { billingClient.endConnection() }
    }
}
