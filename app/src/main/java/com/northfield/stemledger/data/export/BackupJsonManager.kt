package com.northfield.stemledger.data.export

import com.northfield.stemledger.domain.ArrangementRecipe
import com.northfield.stemledger.domain.RecipeStemLine
import com.northfield.stemledger.domain.StemVariety
import com.northfield.stemledger.domain.WeddingEvent
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class StudioBackupBundle(
    val schemaVersion: Int = 1,
    val events: List<WeddingEvent>,
    val varieties: List<StemVariety>,
    val recipes: List<ArrangementRecipe>,
    val lines: List<RecipeStemLine>,
)

object BackupJsonManager {

    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    private const val MAX_EVENTS = 100
    private const val MAX_VARIETIES = 500
    private const val MAX_RECIPES = 500
    private const val MAX_LINES = 2000

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun exportBackup(
        events: List<WeddingEvent>,
        varieties: List<StemVariety>,
        recipes: List<ArrangementRecipe>,
        lines: List<RecipeStemLine>,
    ): String {
        val bundle = StudioBackupBundle(
            events = events,
            varieties = varieties,
            recipes = recipes,
            lines = lines,
        )
        return json.encodeToString(bundle)
    }

    fun parseBackup(rawBytes: ByteArray): Result<StudioBackupBundle> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 2 MB safety limit."))
        }
        return runCatching {
            val bundle = json.decodeFromString<StudioBackupBundle>(rawBytes.decodeToString())
            require(bundle.events.size <= MAX_EVENTS) { "Too many events in backup." }
            require(bundle.varieties.size <= MAX_VARIETIES) { "Too many stem varieties in backup." }
            require(bundle.recipes.size <= MAX_RECIPES) { "Too many recipes in backup." }
            require(bundle.lines.size <= MAX_LINES) { "Too many stem lines in backup." }
            bundle
        }
    }
}
