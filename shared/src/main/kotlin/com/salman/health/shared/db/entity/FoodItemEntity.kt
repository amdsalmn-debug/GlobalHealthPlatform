package com.salman.health.shared.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A reusable food/ingredient reference (from AI vision, barcode lookup, or manual entry). */
@Entity(tableName = "food_item")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val barcode: String? = null,
    val source: String, // "AI_VISION" | "OPEN_FOOD_FACTS" | "USDA" | "MANUAL"
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double,
    val sugarPer100g: Double,
    val sodiumMgPer100g: Double,
)
