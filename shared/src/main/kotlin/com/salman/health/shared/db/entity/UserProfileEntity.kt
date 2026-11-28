package com.salman.health.shared.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1, // single local user, no multi-account support in Phase 1
    val heightCm: Double,
    val weightKg: Double,
    val ageYears: Int,
    val gender: String, // Gender.name
    val activityLevel: String, // ActivityLevel.name
    val goal: String, // Goal.name
    val updatedAtEpochMs: Long,
)
