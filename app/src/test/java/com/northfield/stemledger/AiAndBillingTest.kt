package com.northfield.stemledger

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.stemledger.data.ai.FloralAiRepository
import com.northfield.stemledger.domain.AiParseMode
import com.northfield.stemledger.domain.AppTier
import com.northfield.stemledger.domain.BillingProductIds
import com.northfield.stemledger.domain.BillingState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AiAndBillingTest {

    @Test
    fun billingStateDefaultsIncludeAllThreeSkusAndStartFree() {
        val state = BillingState()
        assertEquals(AppTier.FREE, state.tier)
        assertFalse(state.isPro)
        val ids = state.offers.map { it.productId }
        assertTrue(BillingProductIds.PRO_YEARLY in ids)
        assertTrue(BillingProductIds.PRO_MONTHLY in ids)
        assertTrue(BillingProductIds.PRO_LIFETIME in ids)
        assertTrue(state.offers.first { it.productId == BillingProductIds.PRO_YEARLY }.isHighlighted)
    }

    @Test
    fun floralAiOfflinePreviewReturnsDeterministicStemsForBothModes() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repo = FloralAiRepository(context)

        val invoicePreview = repo.buildOfflinePreview(AiParseMode.WHOLESALER_INVOICE)
        assertTrue(invoicePreview.isOfflinePreview)
        assertTrue(invoicePreview.stems.isNotEmpty())
        assertTrue(invoicePreview.stems.all { it.bunchSize > 0 && it.wholesaleBunchCost > 0.0 })

        val moodboardPreview = repo.buildOfflinePreview(AiParseMode.INSPIRATION_MOODBOARD)
        assertTrue(moodboardPreview.isOfflinePreview)
        assertTrue(moodboardPreview.stems.isNotEmpty())
    }
}
