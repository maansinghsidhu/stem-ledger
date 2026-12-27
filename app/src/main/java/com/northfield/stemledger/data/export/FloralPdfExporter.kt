package com.northfield.stemledger.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.stemledger.domain.ArrangementRecipe
import com.northfield.stemledger.domain.EventQuoteSummary
import com.northfield.stemledger.domain.WeddingEvent
import com.northfield.stemledger.domain.WholesaleBunchEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object FloralPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 42f

    suspend fun exportClientProposalPdf(
        context: Context,
        event: WeddingEvent,
        recipes: List<ArrangementRecipe>,
        summary: EventQuoteSummary,
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        drawClientProposal(page.canvas, event, recipes, summary)
        doc.finishPage(page)

        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(outDir, "stemledger_proposal_${event.id}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }

    suspend fun exportCoolerPullPdf(
        context: Context,
        event: WeddingEvent,
        summary: EventQuoteSummary,
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        drawCoolerPullSheet(page.canvas, event, summary)
        doc.finishPage(page)

        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(outDir, "stemledger_cooler_pull_${event.id}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }

    private fun drawClientProposal(
        canvas: Canvas,
        event: WeddingEvent,
        recipes: List<ArrangementRecipe>,
        summary: EventQuoteSummary,
    ) {
        val titlePaint = Paint().apply {
            color = Color.rgb(140, 59, 74)
            textSize = 22f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(29, 33, 30)
            textSize = 11.5f
        }
        val boldPaint = Paint().apply {
            color = Color.rgb(29, 33, 30)
            textSize = 12f
            isFakeBoldText = true
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(74, 82, 76)
            textSize = 10f
        }

        var y = 58f
        canvas.drawText("STEMLEDGER FLORAL PROPOSAL", MARGIN, y, titlePaint)
        y += 22f
        val metaLine = "${event.name} • Client: ${event.clientName} • Date: ${event.eventDateLabel}"
        canvas.drawText(metaLine, MARGIN, y, mutedPaint)
        y += 26f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, mutedPaint)
        y += 24f

        canvas.drawText("DESIGNED ARRANGEMENTS", MARGIN, y, boldPaint)
        y += 18f
        for (recipe in recipes.filter { it.eventId == event.id }.take(18)) {
            canvas.drawText(
                "${recipe.quantity}x  ${recipe.title} (${recipe.category})",
                MARGIN,
                y,
                bodyPaint,
            )
            y += 17f
        }

        y += 16f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, mutedPaint)
        y += 22f
        canvas.drawText("INVESTMENT BREAKDOWN", MARGIN, y, boldPaint)
        y += 18f
        val floralLine = "Floral Design & Botanical Stems: $${fmt(summary.floralRetailSubtotal)}"
        canvas.drawText(floralLine, MARGIN, y, bodyPaint)
        y += 17f
        val hardgoodsLine = "Vessels & Hardgoods: $${fmt(summary.hardgoodsRetailSubtotal)}"
        canvas.drawText(hardgoodsLine, MARGIN, y, bodyPaint)
        y += 17f
        val laborLine = "Studio Prep & Design Labor (${fmt(event.laborPct)}%): $${fmt(summary.laborFee)}"
        canvas.drawText(laborLine, MARGIN, y, bodyPaint)
        y += 17f
        canvas.drawText("Delivery, Setup & Strike: $${fmt(summary.strikeFee)}", MARGIN, y, bodyPaint)
        y += 24f
        canvas.drawText("TOTAL FLORAL INVESTMENT: $${fmt(summary.grandRetailTotal)}", MARGIN, y, titlePaint)
    }

    private fun drawCoolerPullSheet(
        canvas: Canvas,
        event: WeddingEvent,
        summary: EventQuoteSummary,
    ) {
        val headerPaint = Paint().apply {
            color = Color.rgb(62, 107, 72)
            textSize = 20f
            isFakeBoldText = true
        }
        val groupPaint = Paint().apply {
            color = Color.rgb(140, 59, 74)
            textSize = 12f
            isFakeBoldText = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(29, 33, 30)
            textSize = 11f
        }

        var y = 56f
        canvas.drawText("STUDIO COOLER PULL & BUNCH SHEET", MARGIN, y, headerPaint)
        y += 20f
        val headerSub = "${event.name} (${event.eventDateLabel}) • " +
            "${summary.totalBunches} Bunches / ${summary.totalPurchasedStems} Stems"
        canvas.drawText(headerSub, MARGIN, y, linePaint)
        y += 24f

        val groups = WholesaleBunchEngine.groupCoolerPullByTone(summary.allocations)
        for (group in groups) {
            if (y > PAGE_HEIGHT - 80f) break
            val toneLine = "${group.colorTone.name} PALETTE " +
                "(${group.packedBunches}/${group.totalBunches} packed)"
            canvas.drawText(toneLine, MARGIN, y, groupPaint)
            y += 16f
            for (item in group.items) {
                if (y > PAGE_HEIGHT - 50f) break
                val check = if (item.variety.isPacked) "[X]" else "[ ]"
                val itemText = "$check ${item.bunchesNeeded}x bn (${item.variety.bunchSize}/bn) — " +
                    "${item.variety.name} (+${item.surplusStems} surplus)"
                canvas.drawText(itemText, MARGIN + 10f, y, linePaint)
                y += 15f
            }
            y += 10f
        }
    }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.2f", value)
}
