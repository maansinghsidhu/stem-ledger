package com.northfield.stemledger.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import com.northfield.stemledger.domain.StemColorTone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        EventEntity::class,
        StemVarietyEntity::class,
        ArrangementRecipeEntity::class,
        RecipeStemLineEntity::class,
        PriceHistoryEntity::class,
        AiHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class StemLedgerDatabase : RoomDatabase() {
    abstract fun dao(): StemLedgerDao

    companion object {
        @Volatile
        private var instance: StemLedgerDatabase? = null

        fun getInstance(context: Context): StemLedgerDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StemLedgerDatabase::class.java,
                    "stem_ledger.db",
                ).build().also { instance = it }
            }
        }
    }
}

object StarterStudioSeeder {

    suspend fun seedIfEmpty(db: StemLedgerDatabase): Long = withContext(Dispatchers.IO) {
        val dao = db.dao()
        if (dao.countEvents() > 0) {
            return@withContext dao.getAllEvents().firstOrNull()?.id ?: 1L
        }

        db.withTransaction {
            if (dao.countEvents() > 0) {
                return@withTransaction dao.getAllEvents().firstOrNull()?.id ?: 1L
            }
            val eventId = dao.upsertEvent(
                EventEntity(
                    name = "Sutton Estate Autumn Wedding",
                    clientName = "Clara & Henrik Sutton",
                    eventDateLabel = "Oct 18",
                    wasteShrinkagePct = 10.0,
                    floralMarkupMultiplier = 3.5,
                    hardgoodsMarkupMultiplier = 2.0,
                    laborPct = 25.0,
                    strikeFee = 275.0,
                ),
            )
            val varietyIds = seedVarieties(dao)
            seedRecipesAndLines(dao, eventId, varietyIds)
            seedPriceHistory(dao)
            eventId
        }
    }

    private suspend fun seedVarieties(dao: StemLedgerDao): SeedVarietyIds {
        val roseId = dao.upsertVariety(
            StemVarietyEntity(
                name = "Garden Rose 'Juliet'",
                colorTone = StemColorTone.BLUSH.name,
                bunchSize = 12,
                wholesaleBunchCost = 34.0,
                notes = "Condition 24h in cool water",
            ),
        )
        val ranunculusId = dao.upsertVariety(
            StemVarietyEntity(
                name = "Ranunculus 'Clooney Blush'",
                colorTone = StemColorTone.BLUSH.name,
                bunchSize = 10,
                wholesaleBunchCost = 28.0,
                notes = "Support delicate necks",
            ),
        )
        val dahliaId = dao.upsertVariety(
            StemVarietyEntity(
                name = "Cafe au Lait Dahlia",
                colorTone = StemColorTone.IVORY.name,
                bunchSize = 10,
                wholesaleBunchCost = 32.0,
                notes = "Hydrate immediately on arrival",
            ),
        )
        val terracottaRoseId = dao.upsertVariety(
            StemVarietyEntity(
                name = "Toffee Rose",
                colorTone = StemColorTone.TERRACOTTA.name,
                bunchSize = 25,
                wholesaleBunchCost = 42.0,
                notes = "Reflex outer guard petals",
            ),
        )
        val eucalyptusId = dao.upsertVariety(
            StemVarietyEntity(
                name = "Silver Dollar Eucalyptus",
                colorTone = StemColorTone.EUCALYPTUS.name,
                bunchSize = 10,
                wholesaleBunchCost = 14.0,
                notes = "Strip lower foliage",
            ),
        )
        val helleboreId = dao.upsertVariety(
            StemVarietyEntity(
                name = "Hellebore 'Ivory Prince'",
                colorTone = StemColorTone.IVORY.name,
                bunchSize = 10,
                wholesaleBunchCost = 26.0,
                notes = "Searing optional if wilting",
            ),
        )
        return SeedVarietyIds(roseId, ranunculusId, dahliaId, terracottaRoseId, eucalyptusId, helleboreId)
    }

    private suspend fun seedRecipesAndLines(
        dao: StemLedgerDao,
        eventId: Long,
        v: SeedVarietyIds,
    ) {
        val bridalId = dao.upsertRecipe(
            ArrangementRecipeEntity(
                eventId = eventId,
                title = "Bridal Garden Bouquet",
                category = "Bridal Bouquet",
                quantity = 1,
                hardgoodsCostPerUnit = 14.0,
                isExpanded = true,
                sortOrder = 0,
            ),
        )
        val centerpieceId = dao.upsertRecipe(
            ArrangementRecipeEntity(
                eventId = eventId,
                title = "Low Compote Centerpiece",
                category = "Centerpiece",
                quantity = 12,
                hardgoodsCostPerUnit = 26.0,
                isExpanded = false,
                sortOrder = 1,
            ),
        )
        val archId = dao.upsertRecipe(
            ArrangementRecipeEntity(
                eventId = eventId,
                title = "Ceremony Meadow Arch",
                category = "Arch Installation",
                quantity = 2,
                hardgoodsCostPerUnit = 85.0,
                isExpanded = false,
                sortOrder = 2,
            ),
        )

        listOf(
            RecipeStemLineEntity(recipeId = bridalId, varietyId = v.roseId, stemsPerUnit = 7),
            RecipeStemLineEntity(recipeId = bridalId, varietyId = v.ranunculusId, stemsPerUnit = 8),
            RecipeStemLineEntity(recipeId = bridalId, varietyId = v.dahliaId, stemsPerUnit = 4),
            RecipeStemLineEntity(recipeId = bridalId, varietyId = v.eucalyptusId, stemsPerUnit = 6),
            RecipeStemLineEntity(recipeId = centerpieceId, varietyId = v.roseId, stemsPerUnit = 4),
            RecipeStemLineEntity(recipeId = centerpieceId, varietyId = v.terracottaRoseId, stemsPerUnit = 5),
            RecipeStemLineEntity(recipeId = centerpieceId, varietyId = v.helleboreId, stemsPerUnit = 3),
            RecipeStemLineEntity(recipeId = centerpieceId, varietyId = v.eucalyptusId, stemsPerUnit = 4),
            RecipeStemLineEntity(recipeId = archId, varietyId = v.dahliaId, stemsPerUnit = 12),
            RecipeStemLineEntity(recipeId = archId, varietyId = v.terracottaRoseId, stemsPerUnit = 15),
            RecipeStemLineEntity(recipeId = archId, varietyId = v.eucalyptusId, stemsPerUnit = 18),
        ).forEach { dao.upsertLine(it) }
    }

    private suspend fun seedPriceHistory(dao: StemLedgerDao) {
        val now = System.currentTimeMillis()
        dao.upsertPriceHistory(
            PriceHistoryEntity(
                varietyName = "Garden Rose 'Juliet'",
                bunchSize = 12,
                wholesaleBunchCost = 34.0,
                recordedAtEpochMs = now,
            ),
        )
        dao.upsertPriceHistory(
            PriceHistoryEntity(
                varietyName = "Toffee Rose",
                bunchSize = 25,
                wholesaleBunchCost = 42.0,
                recordedAtEpochMs = now,
            ),
        )
    }

    private data class SeedVarietyIds(
        val roseId: Long,
        val ranunculusId: Long,
        val dahliaId: Long,
        val terracottaRoseId: Long,
        val eucalyptusId: Long,
        val helleboreId: Long,
    )
}
