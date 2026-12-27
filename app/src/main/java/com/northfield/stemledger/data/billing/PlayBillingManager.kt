package com.northfield.stemledger.data.billing

import android.app.Activity
import android.content.Context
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
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.stemledger.BuildConfig
import com.northfield.stemledger.data.preferences.StudioPreferencesRepository
import com.northfield.stemledger.domain.AppTier
import com.northfield.stemledger.domain.BillingProductIds
import com.northfield.stemledger.domain.BillingProductOffer
import com.northfield.stemledger.domain.BillingState
import com.northfield.stemledger.domain.EntitlementSource
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayBillingManager(
    context: Context,
    private val prefsRepo: StudioPreferencesRepository,
    private val isDebugBuild: Boolean = BuildConfig.DEBUG,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _billingState = MutableStateFlow(
        BillingState(isDebugPreviewAvailable = isDebugBuild),
    )
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    private val productDetailsCache = ConcurrentHashMap<String, ProductDetails>()
    private var hasPlayEntitlement = false
    private var activePlayProductId: String? = null
    private var debugPreviewEnabled = false

    private val pendingParams = PendingPurchasesParams.newBuilder()
        .enableOneTimeProducts()
        .enablePrepaidPlans()
        .build()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(pendingParams)
        .build()

    init {
        scope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                debugPreviewEnabled = prefs.debugProPreview
                recomputeEntitlement()
            }
        }
        connectAndQuery()
    }

    fun connectAndQuery() {
        if (billingClient.isReady) {
            refreshAllBillingState()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _billingState.update { it.copy(isPlayBillingConnected = true, statusMessage = null) }
                        refreshAllBillingState()
                    } else {
                        _billingState.update {
                            it.copy(
                                isPlayBillingConnected = false,
                                statusMessage = result.debugMessage.takeIf { msg -> msg.isNotBlank() },
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _billingState.update { it.copy(isPlayBillingConnected = false) }
                }
            },
        )
    }

    fun refreshPurchasesOnResume() {
        if (billingClient.isReady) {
            scope.launch { queryOwnedPurchases() }
        } else {
            connectAndQuery()
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            connectAndQuery()
            return
        }
        scope.launch {
            queryOwnedPurchases()
            _billingState.update { state ->
                state.copy(
                    statusMessage = if (hasPlayEntitlement) {
                        "Pro purchase restored from Google Play."
                    } else {
                        "No active Google Play purchases found."
                    },
                )
            }
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        scope.launch {
            prefsRepo.setDebugProPreview(enabled)
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsCache[productId]
        if (!billingClient.isReady || details == null) {
            _billingState.update {
                it.copy(statusMessage = "Play Store offer is unavailable offline or on unlinked test devices.")
            }
            connectAndQuery()
            return
        }

        val offerToken = if (details.productType == BillingClient.ProductType.SUBS) {
            details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (!offerToken.isNullOrBlank()) {
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _billingState.update {
                it.copy(statusMessage = launchResult.debugMessage.ifBlank { "Unable to open Google Play checkout." })
            }
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                scope.launch { handlePurchases(purchases.orEmpty()) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingState.update { it.copy(statusMessage = "Purchase cancelled.") }
            }
            else -> {
                _billingState.update {
                    val msg = result.debugMessage.ifBlank {
                        "Play Billing error (${result.responseCode})."
                    }
                    it.copy(statusMessage = msg)
                }
            }
        }
    }

    private fun refreshAllBillingState() {
        queryCatalogDetails()
        scope.launch { queryOwnedPurchases() }
    }

    private fun queryCatalogDetails() {
        val subsProducts = BillingProductIds.SUBSCRIPTION_IDS.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inAppProducts = BillingProductIds.ONE_TIME_IDS.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        queryGroupDetails(subsProducts)
        queryGroupDetails(inAppProducts)
    }

    private fun queryGroupDetails(products: List<QueryProductDetailsParams.Product>) {
        if (products.isEmpty()) return
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = queryResult.productDetailsList
                list.forEach { details -> productDetailsCache[details.productId] = details }
                updateOffersFromCache()
            }
        }
    }

    private suspend fun queryOwnedPurchases() {
        val subsPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
        )
        val inAppPurchases = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )
        val combined = mutableListOf<Purchase>()
        if (subsPurchases.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            combined.addAll(subsPurchases.purchasesList)
        }
        if (inAppPurchases.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            combined.addAll(inAppPurchases.purchasesList)
        }
        handlePurchases(combined)
    }

    private suspend fun handlePurchases(purchases: List<Purchase>) {
        var foundPurchasedId: String? = null
        var hasPending = false

        for (purchase in purchases) {
            val matchingProduct = findMatchingProductId(purchase) ?: continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    if (ensureAcknowledged(purchase)) {
                        foundPurchasedId = matchingProduct
                    }
                }
                Purchase.PurchaseState.PENDING -> hasPending = true
                else -> Unit
            }
        }

        hasPlayEntitlement = foundPurchasedId != null
        activePlayProductId = foundPurchasedId
        _billingState.update { it.copy(isPendingPurchase = hasPending) }
        recomputeEntitlement()
    }

    private fun findMatchingProductId(purchase: Purchase): String? {
        return purchase.products.firstOrNull { productId ->
            productId in BillingProductIds.SUBSCRIPTION_IDS ||
                productId in BillingProductIds.ONE_TIME_IDS
        }
    }

    private suspend fun ensureAcknowledged(purchase: Purchase): Boolean {
        if (purchase.isAcknowledged) return true
        val ackParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        return billingClient.acknowledgePurchase(ackParams).responseCode ==
            BillingClient.BillingResponseCode.OK
    }

    private fun updateOffersFromCache() {
        val merged = BillingState.defaultOffers().map { fallback ->
            val details = productDetailsCache[fallback.productId] ?: return@map fallback
            val livePrice = if (details.productType == BillingClient.ProductType.SUBS) {
                details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
            } else {
                details.oneTimePurchaseOfferDetails?.formattedPrice
                    ?: details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice
            }
            BillingProductOffer(
                productId = fallback.productId,
                title = details.name.ifBlank { fallback.title },
                formattedPrice = livePrice ?: fallback.formattedPrice,
                isSubscription = fallback.isSubscription,
                isHighlighted = fallback.isHighlighted,
            )
        }
        _billingState.update { it.copy(offers = merged) }
    }

    fun close() {
        scope.cancel()
        runCatching { billingClient.endConnection() }
    }

    private fun recomputeEntitlement() {
        val (tier, source) = when {
            hasPlayEntitlement -> AppTier.PRO to EntitlementSource.PLAY_BILLING
            debugPreviewEnabled -> AppTier.PRO to EntitlementSource.DEBUG_PREVIEW
            else -> AppTier.FREE to EntitlementSource.NONE
        }
        _billingState.update { state ->
            state.copy(
                tier = tier,
                source = source,
                activeProductId = activePlayProductId,
            )
        }
    }
}
