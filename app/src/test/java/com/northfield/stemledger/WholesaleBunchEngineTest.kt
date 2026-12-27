package com.northfield.stemledger

import com.northfield.stemledger.domain.ArrangementRecipe
import com.northfield.stemledger.domain.RecipeStemLine
import com.northfield.stemledger.domain.StemColorTone
import com.northfield.stemledger.domain.StemVariety
import com.northfield.stemledger.domain.WeddingEvent
import com.northfield.stemledger.domain.WholesaleBunchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WholesaleBunchEngineTest {

    private val baseEvent = WeddingEvent(
        id = 1L,
        name = "Test Garden Wedding",
        clientName = "Alice & Ben",
        eventDateLabel = "Jun 14",
        wasteShrinkagePct = 10.0,
        floralMarkupMultiplier = 3.5,
        hardgoodsMarkupMultiplier = 2.0,
        laborPct = 25.0,
        strikeFee = 200.0,
    )

    private val rose = StemVariety(
        id = 10L,
        name = "Juliet Garden Rose",
        colorTone = StemColorTone.BLUSH,
        bunchSize = 12,
        wholesaleBunchCost = 30.0,
        isPacked = false,
    )

    private val ruscus = StemVariety(
        id = 11L,
        name = "Italian Ruscus",
        colorTone = StemColorTone.EUCALYPTUS,
        bunchSize = 25,
        wholesaleBunchCost = 20.0,
        isPacked = true,
    )

    @Test
    fun calculatesBunchRoundingSurplusAndRetailQuote() {
        val bridal = ArrangementRecipe(
            id = 1L,
            eventId = 1L,
            title = "Bridal Bouquet",
            category = "Bridal",
            quantity = 1,
            hardgoodsCostPerUnit = 10.0,
        )
        val centerpieces = ArrangementRecipe(
            id = 2L,
            eventId = 1L,
            title = "Centerpiece",
            category = "Table",
            quantity = 5,
            hardgoodsCostPerUnit = 20.0,
        )
        val lines = listOf(
            RecipeStemLine(1L, recipeId = 1L, varietyId = 10L, stemsPerUnit = 8),
            RecipeStemLine(2L, recipeId = 2L, varietyId = 10L, stemsPerUnit = 4),
            RecipeStemLine(3L, recipeId = 2L, varietyId = 11L, stemsPerUnit = 10),
        )

        val summary = WholesaleBunchEngine.calculateEventQuote(
            event = baseEvent,
            recipes = listOf(bridal, centerpieces),
            lines = lines,
            varieties = listOf(rose, ruscus),
        )

        // Rose: net = 8 + (5 * 4) = 28. With 10% waste = ceil(30.8) = 31.
        // Bunch size 12 -> 3 bunches = 36 stems -> surplus = 36 - 31 = 5.
        val roseAlloc = summary.allocations.first { it.variety.id == 10L }
        assertEquals(28, roseAlloc.netStems)
        assertEquals(3, roseAlloc.wasteBufferStems)
        assertEquals(31, roseAlloc.requiredWithWasteStems)
        assertEquals(3, roseAlloc.bunchesNeeded)
        assertEquals(36, roseAlloc.purchasedStems)
        assertEquals(5, roseAlloc.surplusStems)
        assertEquals(90.0, roseAlloc.wholesaleCost, 0.001)

        // Ruscus: net = 50. With 10% waste = 55. Bunch size 25 -> 3 bunches = 75 stems -> surplus = 20.
        val ruscusAlloc = summary.allocations.first { it.variety.id == 11L }
        assertEquals(50, ruscusAlloc.netStems)
        assertEquals(3, ruscusAlloc.bunchesNeeded)
        assertEquals(75, ruscusAlloc.purchasedStems)
        assertEquals(20, ruscusAlloc.surplusStems)
        assertEquals(60.0, ruscusAlloc.wholesaleCost, 0.001)

        // Totals: stemWholesale = 150, hardgoods = 10 + 100 = 110
        // floralRetail = 150 * 3.5 = 525, hardgoodsRetail = 110 * 2.0 = 220
        // labor = (525 + 220) * 0.25 = 186.25, strike = 200 -> grandTotal = 1131.25
        assertEquals(150.0, summary.stemWholesaleCost, 0.001)
        assertEquals(110.0, summary.hardgoodsWholesaleCost, 0.001)
        assertEquals(525.0, summary.floralRetailSubtotal, 0.001)
        assertEquals(220.0, summary.hardgoodsRetailSubtotal, 0.001)
        assertEquals(186.25, summary.laborFee, 0.001)
        assertEquals(1131.25, summary.grandRetailTotal, 0.001)
        assertEquals(6, summary.totalBunches)
        assertEquals(3, summary.packedBunches)
    }

    @Test
    fun additiveIdentityHoldsAndZeroBunchSizeIsGuarded() {
        val weirdVariety = rose.copy(id = 99L, bunchSize = 0)
        val recipe = ArrangementRecipe(1L, 1L, "Test", "Test", quantity = 2, hardgoodsCostPerUnit = 0.0)
        val lines = listOf(RecipeStemLine(1L, 1L, 99L, stemsPerUnit = 3))

        val summary = WholesaleBunchEngine.calculateEventQuote(
            event = baseEvent.copy(wasteShrinkagePct = 0.0, strikeFee = 0.0),
            recipes = listOf(recipe),
            lines = lines,
            varieties = listOf(weirdVariety),
        )
        val alloc = summary.allocations.single()
        assertEquals(
            alloc.purchasedStems,
            alloc.netStems + alloc.wasteBufferStems + alloc.surplusStems,
        )
        assertTrue(alloc.bunchesNeeded >= 1)
    }

    @Test
    fun coolerGroupsSortUnpackedTonesFirst() {
        val recipe = ArrangementRecipe(1L, 1L, "Table", "Table", quantity = 2, hardgoodsCostPerUnit = 0.0)
        val lines = listOf(
            RecipeStemLine(1L, 1L, 10L, 5),
            RecipeStemLine(2L, 1L, 11L, 5),
        )
        val summary = WholesaleBunchEngine.calculateEventQuote(
            event = baseEvent,
            recipes = listOf(recipe),
            lines = lines,
            varieties = listOf(rose, ruscus),
        )
        val groups = WholesaleBunchEngine.groupCoolerPullByTone(summary.allocations)
        assertEquals(StemColorTone.BLUSH, groups.first().colorTone)
        assertEquals(StemColorTone.EUCALYPTUS, groups.last().colorTone)
    }
}
