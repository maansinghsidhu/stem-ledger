package com.northfield.stemledger.domain

enum class AppTier {
    FREE,
    PRO,
}

enum class EntitlementSource {
    NONE,
    PLAY_BILLING,
    DEBUG_PREVIEW,
}

object BillingProductIds {
    const val PRO_MONTHLY = "stemledger_pro_monthly"
    const val PRO_YEARLY = "stemledger_pro_yearly"
    const val PRO_LIFETIME = "stemledger_pro_lifetime"

    val SUBSCRIPTION_IDS = listOf(PRO_MONTHLY, PRO_YEARLY)
    val ONE_TIME_IDS = listOf(PRO_LIFETIME)
}

data class BillingProductOffer(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val isSubscription: Boolean,
    val isHighlighted: Boolean = false,
)

data class BillingState(
    val tier: AppTier = AppTier.FREE,
    val source: EntitlementSource = EntitlementSource.NONE,
    val activeProductId: String? = null,
    val isPendingPurchase: Boolean = false,
    val isPlayBillingConnected: Boolean = false,
    val isDebugPreviewAvailable: Boolean = false,
    val statusMessage: String? = null,
    val offers: List<BillingProductOffer> = defaultOffers(),
) {
    val isPro: Boolean get() = tier == AppTier.PRO

    companion object {
        fun defaultOffers(): List<BillingProductOffer> = listOf(
            BillingProductOffer(
                productId = BillingProductIds.PRO_YEARLY,
                title = "Annual Studio Pro",
                formattedPrice = "$39.99/yr",
                isSubscription = true,
                isHighlighted = true,
            ),
            BillingProductOffer(
                productId = BillingProductIds.PRO_MONTHLY,
                title = "Monthly Studio Pro",
                formattedPrice = "$5.99/mo",
                isSubscription = true,
            ),
            BillingProductOffer(
                productId = BillingProductIds.PRO_LIFETIME,
                title = "Lifetime Studio Unlock",
                formattedPrice = "$64.99",
                isSubscription = false,
            ),
        )
    }
}
