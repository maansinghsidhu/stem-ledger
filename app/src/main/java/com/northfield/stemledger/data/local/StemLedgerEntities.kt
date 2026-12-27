package com.northfield.stemledger.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.stemledger.domain.ArrangementRecipe
import com.northfield.stemledger.domain.RecipeStemLine
import com.northfield.stemledger.domain.StemColorTone
import com.northfield.stemledger.domain.StemVariety
import com.northfield.stemledger.domain.WeddingEvent

@Entity(tableName = "wedding_events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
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

@Entity(tableName = "stem_varieties")
data class StemVarietyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val colorTone: String,
    val bunchSize: Int,
    val wholesaleBunchCost: Double,
    val notes: String = "",
    val isPacked: Boolean = false,
)

@Entity(
    tableName = "arrangement_recipes",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("eventId")],
)
data class ArrangementRecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventId: Long,
    val title: String,
    val category: String,
    val quantity: Int,
    val hardgoodsCostPerUnit: Double,
    val isExpanded: Boolean = false,
    val sortOrder: Int = 0,
)

@Entity(
    tableName = "recipe_stem_lines",
    foreignKeys = [
        ForeignKey(
            entity = ArrangementRecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = StemVarietyEntity::class,
            parentColumns = ["id"],
            childColumns = ["varietyId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId"), Index("varietyId")],
)
data class RecipeStemLineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recipeId: Long,
    val varietyId: Long,
    val stemsPerUnit: Int,
)

@Entity(
    tableName = "price_history",
    indices = [Index("varietyName")],
)
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val varietyName: String,
    val bunchSize: Int,
    val wholesaleBunchCost: Double,
    val recordedAtEpochMs: Long,
)

@Entity(tableName = "ai_history")
data class AiHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mode: String,
    val summary: String,
    val payloadJson: String,
    val createdAtEpochMs: Long,
)

fun EventEntity.toDomain(): WeddingEvent = WeddingEvent(
    id = id,
    name = name,
    clientName = clientName,
    eventDateLabel = eventDateLabel,
    wasteShrinkagePct = wasteShrinkagePct,
    floralMarkupMultiplier = floralMarkupMultiplier,
    hardgoodsMarkupMultiplier = hardgoodsMarkupMultiplier,
    laborPct = laborPct,
    strikeFee = strikeFee,
    isArchived = isArchived,
)

fun WeddingEvent.toEntity(): EventEntity = EventEntity(
    id = id,
    name = name,
    clientName = clientName,
    eventDateLabel = eventDateLabel,
    wasteShrinkagePct = wasteShrinkagePct,
    floralMarkupMultiplier = floralMarkupMultiplier,
    hardgoodsMarkupMultiplier = hardgoodsMarkupMultiplier,
    laborPct = laborPct,
    strikeFee = strikeFee,
    isArchived = isArchived,
)

fun StemVarietyEntity.toDomain(): StemVariety = StemVariety(
    id = id,
    name = name,
    colorTone = StemColorTone.entries.firstOrNull { it.name == colorTone } ?: StemColorTone.BLUSH,
    bunchSize = bunchSize,
    wholesaleBunchCost = wholesaleBunchCost,
    notes = notes,
    isPacked = isPacked,
)

fun StemVariety.toEntity(): StemVarietyEntity = StemVarietyEntity(
    id = id,
    name = name,
    colorTone = colorTone.name,
    bunchSize = bunchSize,
    wholesaleBunchCost = wholesaleBunchCost,
    notes = notes,
    isPacked = isPacked,
)

fun ArrangementRecipeEntity.toDomain(): ArrangementRecipe = ArrangementRecipe(
    id = id,
    eventId = eventId,
    title = title,
    category = category,
    quantity = quantity,
    hardgoodsCostPerUnit = hardgoodsCostPerUnit,
    isExpanded = isExpanded,
    sortOrder = sortOrder,
)

fun ArrangementRecipe.toEntity(): ArrangementRecipeEntity = ArrangementRecipeEntity(
    id = id,
    eventId = eventId,
    title = title,
    category = category,
    quantity = quantity,
    hardgoodsCostPerUnit = hardgoodsCostPerUnit,
    isExpanded = isExpanded,
    sortOrder = sortOrder,
)

fun RecipeStemLineEntity.toDomain(): RecipeStemLine = RecipeStemLine(
    id = id,
    recipeId = recipeId,
    varietyId = varietyId,
    stemsPerUnit = stemsPerUnit,
)

fun RecipeStemLine.toEntity(): RecipeStemLineEntity = RecipeStemLineEntity(
    id = id,
    recipeId = recipeId,
    varietyId = varietyId,
    stemsPerUnit = stemsPerUnit,
)
