package com.northfield.stemledger.domain

import java.util.Locale

object CsvSanitizer {

    private val formulaTriggers = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val neutralized = if (raw.isNotEmpty() && raw[0] in formulaTriggers) {
            "'$raw"
        } else {
            raw
        }
        val escapedQuotes = neutralized.replace("\"", "\"\"")
        val needsQuotes = escapedQuotes.contains(',') ||
            escapedQuotes.contains('"') ||
            escapedQuotes.contains('\n') ||
            escapedQuotes.contains('\r')
        return if (needsQuotes) "\"$escapedQuotes\"" else escapedQuotes
    }

    fun buildEventCostCsv(
        event: WeddingEvent,
        recipes: List<ArrangementRecipe>,
        summary: EventQuoteSummary,
    ): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Section,Item,Color_Or_Category,Net_Or_Qty,Waste_Buffer," +
                "Bunch_Size,Bunches_To_Order,Surplus_Stems,Wholesale_Cost",
        )
        for (item in summary.allocations) {
            sb.appendLine(
                listOf(
                    "Stem",
                    item.variety.name,
                    item.variety.colorTone.name,
                    item.netStems.toString(),
                    item.wasteBufferStems.toString(),
                    item.variety.bunchSize.toString(),
                    item.bunchesNeeded.toString(),
                    item.surplusStems.toString(),
                    String.format(Locale.US, "%.2f", item.wholesaleCost),
                ).joinToString(",") { escapeCell(it) },
            )
        }
        for (recipe in recipes.filter { it.eventId == event.id }) {
            val hardgoodsTotal = recipe.quantity * recipe.hardgoodsCostPerUnit
            sb.appendLine(
                listOf(
                    "Hardgoods",
                    recipe.title,
                    recipe.category,
                    recipe.quantity.toString(),
                    "0",
                    "1",
                    recipe.quantity.toString(),
                    "0",
                    String.format(Locale.US, "%.2f", hardgoodsTotal),
                ).joinToString(",") { escapeCell(it) },
            )
        }
        sb.appendLine(
            listOf(
                "Summary",
                event.name,
                event.clientName,
                summary.totalNetStems.toString(),
                summary.totalWasteBufferStems.toString(),
                "-",
                summary.totalBunches.toString(),
                summary.totalSurplusStems.toString(),
                String.format(Locale.US, "%.2f", summary.grandRetailTotal),
            ).joinToString(",") { escapeCell(it) },
        )
        return sb.toString()
    }

    fun buildWholesalerOrderText(
        event: WeddingEvent,
        summary: EventQuoteSummary,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("WHOLESALE FLOWER ORDER — ${event.name}")
        sb.appendLine("Client: ${event.clientName} | Date: ${event.eventDateLabel}")
        sb.appendLine("Waste Buffer: ${String.format(Locale.US, "%.0f", event.wasteShrinkagePct)}%")
        sb.appendLine("----------------------------------------")
        for (item in summary.allocations) {
            sb.appendLine(
                "• ${item.bunchesNeeded}x bunches (${item.variety.bunchSize}/bunch = ${item.purchasedStems} stems) — " +
                    "${item.variety.name} [${item.variety.colorTone.name.lowercase()}] " +
                    "(Est. $${String.format(Locale.US, "%.2f", item.wholesaleCost)})",
            )
        }
        sb.appendLine("----------------------------------------")
        sb.appendLine("Total Bunches: ${summary.totalBunches} | Total Stems: ${summary.totalPurchasedStems}")
        sb.appendLine("Est. Stem Wholesale: $${String.format(Locale.US, "%.2f", summary.stemWholesaleCost)}")
        return sb.toString()
    }
}
