package com.salman.health.shared.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A single vitals sample: heart rate and/or step/sleep aggregate, synced from Health Connect. */
@Entity(tableName = "vitals_record")
data class VitalsRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val heartRateBpm: Int? = null,
    val steps: Int? = null,
    val sleepMinutes: Int? = null,
    val caloriesBurned: Double? = null,
    val source: String, // "HEALTH_CONNECT" | "WEAR_OS"
    val recordedAtEpochMs: Long,
)
