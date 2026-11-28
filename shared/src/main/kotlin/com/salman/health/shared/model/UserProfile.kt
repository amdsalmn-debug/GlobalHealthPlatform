package com.salman.health.shared.model

enum class Gender { MALE, FEMALE }

enum class ActivityLevel(val factor: Double) {
    SEDENTARY(1.2),
    LIGHT(1.375),
    MODERATE(1.55),
    ACTIVE(1.725),
    VERY_ACTIVE(1.9),
}

enum class Goal { LOSE_WEIGHT, MAINTAIN, GAIN_MUSCLE }

data class UserProfile(
    val heightCm: Double,
    val weightKg: Double,
    val ageYears: Int,
    val gender: Gender,
    val activityLevel: ActivityLevel,
    val goal: Goal,
)
