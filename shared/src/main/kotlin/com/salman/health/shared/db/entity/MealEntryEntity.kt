package com.salman.health.shared.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** One logged portion of a food item, tied to a meal slot and a day. */
@Entity(
    tableName = "meal_entry",
    foreignKeys = [
        ForeignKey(
            entity = FoodItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["foodItemId"],
        ),
    ],
    indices = [Index("foodItemId"), Index("epochDay")],
)
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodItemId: Long,
    val mealSlot: String, // "BREAKFAST" | "LUNCH" | "DINNER" | "SNACK"
    val grams: Double,
    val epochDay: Long, // LocalDate.toEpochDay()
    val loggedAtEpochMs: Long,
)
