package com.northfield.stemledger.domain

import kotlin.math.ceil
import kotlin.math.max

object WholesaleBunchEngine {

    fun calculateEventQuote(
        event: WeddingEvent,
        recipes: List<ArrangementRecipe>,
        lines: List<RecipeStemLine>,
        varieties: List<StemVariety>,
    ): EventQuoteSummary {
        val safeWastePct = event.wasteShrinkagePct.coerceIn(0.0, 100.0)
        val safeFloralMarkup = max(1.0, event.floralMarkupMultiplier)
        val safeHardgoodsMarkup = max(1.0, event.hardgoodsMarkupMultiplier)
        val safeLaborPct = event.laborPct.coerceIn(0.0, 100.0)
        val safeStrikeFee = max(0.0, event.strikeFee)

        val eventRecipes = recipes.filter { it.eventId == event.id }
        val recipeById = eventRecipes.associateBy { it.id }
        val varietyById = varieties.associateBy { it.id }

        val netByVariety = linkedMapOf<Long, Int>()
        val sharesByVariety = linkedMapOf<Long, MutableList<RecipeStemShare>>()

        for (line in lines) {
            val recipe = recipeById[line.recipeId] ?: continue
            if (varietyById[line.varietyId] == null) continue
            val stemCount = max(0, recipe.quantity) * max(0, line.stemsPerUnit)
            if (stemCount == 0) continue

            netByVariety[line.varietyId] = (netByVariety[line.varietyId] ?: 0) + stemCount
            sharesByVariety.getOrPut(line.varietyId) { mutableListOf() }
                .add(RecipeStemShare(recipe.id, recipe.title, stemCount))
        }

        val allocations = netByVariety.entries.mapNotNull { (varietyId, netStems) ->
            val variety = varietyById[varietyId] ?: return@mapNotNull null
            val safeBunchSize = max(1, variety.bunchSize)
            val safeBunchCost = max(0.0, variety.wholesaleBunchCost)
            val requiredWithWaste = ceil(netStems * (1.0 + safeWastePct / 100.0)).toInt()
            val wasteBuffer = max(0, requiredWithWaste - netStems)
            val bunchesNeeded = if (requiredWithWaste == 0) {
                0
            } else {
                ceil(requiredWithWaste.toDouble() / safeBunchSize.toDouble()).toInt()
            }
            val purchasedStems = bunchesNeeded * safeBunchSize
            val surplusStems = max(0, purchasedStems - requiredWithWaste)
            val wholesaleCost = bunchesNeeded * safeBunchCost

            StemAllocationSummary(
                variety = variety,
                netStems = netStems,
                wasteBufferStems = wasteBuffer,
                requiredWithWasteStems = requiredWithWaste,
                bunchesNeeded = bunchesNeeded,
                purchasedStems = purchasedStems,
                surplusStems = surplusStems,
                wholesaleCost = wholesaleCost,
                recipeBreakdown = sharesByVariety[varietyId].orEmpty(),
            )
        }.sortedByDescending { it.purchasedStems }

        val hardgoodsWholesaleCost = eventRecipes.sumOf {
            max(0, it.quantity) * max(0.0, it.hardgoodsCostPerUnit)
        }
        val stemWholesaleCost = allocations.sumOf { it.wholesaleCost }
        val floralRetailSubtotal = stemWholesaleCost * safeFloralMarkup
        val hardgoodsRetailSubtotal = hardgoodsWholesaleCost * safeHardgoodsMarkup
        val laborFee = (floralRetailSubtotal + hardgoodsRetailSubtotal) * (safeLaborPct / 100.0)
        val grandRetailTotal = floralRetailSubtotal + hardgoodsRetailSubtotal + laborFee + safeStrikeFee
        val totalWholesaleOutlay = stemWholesaleCost + hardgoodsWholesaleCost
        val grossMarginPct = if (grandRetailTotal > 0.0) {
            ((grandRetailTotal - totalWholesaleOutlay) / grandRetailTotal) * 100.0
        } else {
            0.0
        }

        return EventQuoteSummary(
            event = event,
            totalNetStems = allocations.sumOf { it.netStems },
            totalWasteBufferStems = allocations.sumOf { it.wasteBufferStems },
            totalPurchasedStems = allocations.sumOf { it.purchasedStems },
            totalSurplusStems = allocations.sumOf { it.surplusStems },
            totalBunches = allocations.sumOf { it.bunchesNeeded },
            packedBunches = allocations.filter { it.variety.isPacked }.sumOf { it.bunchesNeeded },
            packedStems = allocations.filter { it.variety.isPacked }.sumOf { it.purchasedStems },
            stemWholesaleCost = stemWholesaleCost,
            hardgoodsWholesaleCost = hardgoodsWholesaleCost,
            floralRetailSubtotal = floralRetailSubtotal,
            hardgoodsRetailSubtotal = hardgoodsRetailSubtotal,
            laborFee = laborFee,
            strikeFee = safeStrikeFee,
            grandRetailTotal = grandRetailTotal,
            grossMarginPct = grossMarginPct,
            allocations = allocations,
        )
    }

    fun groupCoolerPullByTone(allocations: List<StemAllocationSummary>): List<CoolerPullGroup> {
        return allocations
            .groupBy { it.variety.colorTone }
            .entries
            .map { (tone, items) ->
                val sortedItems = items.sortedWith(
                    compareBy<StemAllocationSummary> { it.variety.isPacked }
                        .thenByDescending { it.bunchesNeeded },
                )
                CoolerPullGroup(
                    colorTone = tone,
                    items = sortedItems,
                    totalBunches = sortedItems.sumOf { it.bunchesNeeded },
                    packedBunches = sortedItems.filter { it.variety.isPacked }.sumOf { it.bunchesNeeded },
                )
            }
            .sortedWith(
                compareBy<CoolerPullGroup> { it.packedBunches >= it.totalBunches }
                    .thenByDescending { it.totalBunches - it.packedBunches },
            )
    }
}
