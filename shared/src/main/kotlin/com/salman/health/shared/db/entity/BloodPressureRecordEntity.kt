package com.salman.health.shared.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blood_pressure_record")
data class BloodPressureRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val systolic: Int, // "Büyük"
    val diastolic: Int, // "Küçük"
    val pulse: Int,
    val timeOfDay: String, // "MORNING" | "EVENING"
    val arm: String, // "LEFT" | "RIGHT"
    val note: String? = null,
    val recordedAtEpochMs: Long,
)
