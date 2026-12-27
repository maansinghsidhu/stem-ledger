package com.northfield.stemledger.domain

import kotlinx.serialization.Serializable

@Serializable
data class ParsedInvoiceStem(
    val name: String,
    val colorTone: String = "BLUSH",
    val bunchSize: Int = 25,
    val wholesaleBunchCost: Double = 24.0,
    val notes: String = "",
)

@Serializable
data class MoodboardSubstitutionResult(
    val mode: String,
    val summary: String,
    val stems: List<ParsedInvoiceStem>,
    val isOfflinePreview: Boolean = false,
)

enum class AiParseMode {
    WHOLESALER_INVOICE,
    INSPIRATION_MOODBOARD,
}
