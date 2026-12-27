package com.northfield.stemledger

import com.northfield.stemledger.data.export.BackupJsonManager
import com.northfield.stemledger.domain.ArrangementRecipe
import com.northfield.stemledger.domain.CsvSanitizer
import com.northfield.stemledger.domain.RecipeStemLine
import com.northfield.stemledger.domain.StemColorTone
import com.northfield.stemledger.domain.StemVariety
import com.northfield.stemledger.domain.WeddingEvent
import com.northfield.stemledger.domain.WholesaleBunchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvAndBackupTest {

    @Test
    fun csvSanitizerNeutralizesFormulaInjectionAndQuotesCommas() {
        assertEquals("'=CMD|'/C calc'!A0", CsvSanitizer.escapeCell("=CMD|'/C calc'!A0"))
        assertEquals("'+123", CsvSanitizer.escapeCell("+123"))
        assertEquals("'-5", CsvSanitizer.escapeCell("-5"))
        assertEquals("'@SUM(A1)", CsvSanitizer.escapeCell("@SUM(A1)"))
        assertEquals("\"Rose, Garden \"\"Juliet\"\"\"", CsvSanitizer.escapeCell("Rose, Garden \"Juliet\""))
    }

    @Test
    fun csvAndWholesalerOrderTextIncludeExpectedRows() {
        val event = WeddingEvent(1L, "=MaliciousEvent", "Bob", "May 1")
        val variety = StemVariety(1L, "Ranunculus", StemColorTone.BLUSH, 10, 25.0)
        val recipe = ArrangementRecipe(1L, 1L, "Bouquet", "Bridal", 2, 10.0)
        val line = RecipeStemLine(1L, 1L, 1L, 5)
        val summary = WholesaleBunchEngine.calculateEventQuote(
            event,
            listOf(recipe),
            listOf(line),
            listOf(variety),
        )

        val csv = CsvSanitizer.buildEventCostCsv(event, listOf(recipe), summary)
        assertTrue(csv.contains("'=MaliciousEvent"))
        assertTrue(csv.contains("Ranunculus"))

        val order = CsvSanitizer.buildWholesalerOrderText(event, summary)
        assertTrue(order.contains("WHOLESALE FLOWER ORDER"))
        assertTrue(order.contains("Ranunculus"))
    }

    @Test
    fun backupRoundTripAndRejectsOversizedImport() {
        val event = WeddingEvent(1L, "Autumn Wedding", "Client", "Oct 12")
        val jsonPayload = BackupJsonManager.exportBackup(
            events = listOf(event),
            varieties = emptyList(),
            recipes = emptyList(),
            lines = emptyList(),
        )
        val parsed = BackupJsonManager.parseBackup(jsonPayload.toByteArray())
        assertTrue(parsed.isSuccess)
        assertEquals("Autumn Wedding", parsed.getOrThrow().events.single().name)

        val oversized = ByteArray(BackupJsonManager.MAX_IMPORT_BYTES + 1)
        val rejected = BackupJsonManager.parseBackup(oversized)
        assertTrue(rejected.isFailure)
    }
}
