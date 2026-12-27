package com.northfield.stemledger.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StemLedgerDao {

    @Query("SELECT * FROM wedding_events ORDER BY isArchived ASC, id ASC LIMIT 200")
    fun observeEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM wedding_events ORDER BY id ASC LIMIT 200")
    suspend fun getAllEvents(): List<EventEntity>

    @Query("SELECT COUNT(*) FROM wedding_events")
    suspend fun countEvents(): Int

    @Upsert
    suspend fun upsertEvent(event: EventEntity): Long

    @Query("DELETE FROM wedding_events WHERE id = :eventId")
    suspend fun deleteEventById(eventId: Long)

    @Query("SELECT * FROM stem_varieties ORDER BY name ASC LIMIT 500")
    fun observeVarieties(): Flow<List<StemVarietyEntity>>

    @Query("SELECT * FROM stem_varieties ORDER BY id ASC LIMIT 500")
    suspend fun getAllVarieties(): List<StemVarietyEntity>

    @Upsert
    suspend fun upsertVariety(variety: StemVarietyEntity): Long

    @Query("UPDATE stem_varieties SET isPacked = :packed WHERE id = :varietyId")
    suspend fun updateVarietyPacked(varietyId: Long, packed: Boolean)

    @Query("UPDATE stem_varieties SET isPacked = 0")
    suspend fun clearAllPackedFlags()

    @Query("DELETE FROM stem_varieties WHERE id = :varietyId")
    suspend fun deleteVarietyById(varietyId: Long)

    @Query("SELECT * FROM arrangement_recipes ORDER BY sortOrder ASC, id ASC LIMIT 500")
    fun observeRecipes(): Flow<List<ArrangementRecipeEntity>>

    @Query("SELECT * FROM arrangement_recipes WHERE id = :recipeId LIMIT 1")
    suspend fun getRecipeById(recipeId: Long): ArrangementRecipeEntity?

    @Query("SELECT * FROM arrangement_recipes ORDER BY id ASC LIMIT 500")
    suspend fun getAllRecipes(): List<ArrangementRecipeEntity>

    @Upsert
    suspend fun upsertRecipe(recipe: ArrangementRecipeEntity): Long

    @Query("UPDATE arrangement_recipes SET isExpanded = :expanded WHERE id = :recipeId")
    suspend fun updateRecipeExpanded(recipeId: Long, expanded: Boolean)

    @Query("DELETE FROM arrangement_recipes WHERE id = :recipeId")
    suspend fun deleteRecipeById(recipeId: Long)

    @Query("SELECT * FROM recipe_stem_lines ORDER BY id ASC LIMIT 2000")
    fun observeLines(): Flow<List<RecipeStemLineEntity>>

    @Query("SELECT * FROM recipe_stem_lines WHERE id = :lineId LIMIT 1")
    suspend fun getLineById(lineId: Long): RecipeStemLineEntity?

    @Query("SELECT * FROM recipe_stem_lines WHERE recipeId = :recipeId AND varietyId = :varietyId LIMIT 1")
    suspend fun findLine(recipeId: Long, varietyId: Long): RecipeStemLineEntity?

    @Query("SELECT * FROM recipe_stem_lines ORDER BY id ASC LIMIT 2000")
    suspend fun getAllLines(): List<RecipeStemLineEntity>

    @Upsert
    suspend fun upsertLine(line: RecipeStemLineEntity): Long

    @Query("DELETE FROM recipe_stem_lines WHERE id = :lineId")
    suspend fun deleteLineById(lineId: Long)

    @Query("SELECT * FROM price_history ORDER BY recordedAtEpochMs DESC LIMIT 200")
    fun observePriceHistory(): Flow<List<PriceHistoryEntity>>

    @Upsert
    suspend fun upsertPriceHistory(entry: PriceHistoryEntity): Long

    @Query("SELECT * FROM ai_history ORDER BY createdAtEpochMs DESC LIMIT 50")
    fun observeAiHistory(): Flow<List<AiHistoryEntity>>

    @Upsert
    suspend fun upsertAiHistory(entry: AiHistoryEntity): Long
}
