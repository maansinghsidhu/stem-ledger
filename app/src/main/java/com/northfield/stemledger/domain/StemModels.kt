package com.northfield.stemledger.domain

import kotlinx.serialization.Serializable

@Serializable
enum class StemColorTone(
    val labelKey: String,
    val swatchArgb: Long,
) {
    IVORY("ivory", 0xFFF5F0E1L),
    BLUSH("blush", 0xFFE8B4B8L),
    TERRACOTTA("terracotta", 0xFFB85D43L),
    EUCALYPTUS("eucalyptus", 0xFF5D8468L),
    SAGE("sage", 0xFF8CA68EL),
    BURGUNDY("burgundy", 0xFF7A2638L),
    OCHRE("ochre", 0xFFC59341L),
    PLUM("plum", 0xFF6B425CL),
}

@Serializable
data class StemVariety(
    val id: Long,
    val name: String,
    val colorTone: StemColorTone,
    val bunchSize: Int,
    val wholesaleBunchCost: Double,
    val notes: String = "",
    val isPacked: Boolean = false,
)

@Serializable
data class ArrangementRecipe(
    val id: Long,
    val eventId: Long,
    val title: String,
    val category: String,
    val quantity: Int,
    val hardgoodsCostPerUnit: Double,
    val isExpanded: Boolean = false,
    val sortOrder: Int = 0,
)

@Serializable
data class RecipeStemLine(
    val id: Long,
    val recipeId: Long,
    val varietyId: Long,
    val stemsPerUnit: Int,
)

@Serializable
data class WeddingEvent(
    val id: Long,
    val name: String,
    val clientName: String,
    val eventDateLabel: String,
    val wasteShrinkagePct: Double = 10.0,
    val floralMarkupMultiplier: Double = 3.5,
    val hardgoodsMarkupMultiplier: Double = 2.0,
    val laborPct: Double = 25.0,
    val strikeFee: Double = 250.0,
    val isArchived: Boolean = false,
)

data class RecipeStemShare(
    val recipeId: Long,
    val recipeTitle: String,
    val stemCount: Int,
)

data class StemAllocationSummary(
    val variety: StemVariety,
    val netStems: Int,
    val wasteBufferStems: Int,
    val requiredWithWasteStems: Int,
    val bunchesNeeded: Int,
    val purchasedStems: Int,
    val surplusStems: Int,
    val wholesaleCost: Double,
    val recipeBreakdown: List<RecipeStemShare>,
)

data class CoolerPullGroup(
    val colorTone: StemColorTone,
    val items: List<StemAllocationSummary>,
    val totalBunches: Int,
    val packedBunches: Int,
)

data class EventQuoteSummary(
    val event: WeddingEvent,
    val totalNetStems: Int,
    val totalWasteBufferStems: Int,
    val totalPurchasedStems: Int,
    val totalSurplusStems: Int,
    val totalBunches: Int,
    val packedBunches: Int,
    val packedStems: Int,
    val stemWholesaleCost: Double,
    val hardgoodsWholesaleCost: Double,
    val floralRetailSubtotal: Double,
    val hardgoodsRetailSubtotal: Double,
    val laborFee: Double,
    val strikeFee: Double,
    val grandRetailTotal: Double,
    val grossMarginPct: Double,
    val allocations: List<StemAllocationSummary>,
)
