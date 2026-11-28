package com.salman.health.shared.calc

/** Calories burned from a MET value: kcal = MET * weight(kg) * duration(hours). */
object MetCalculator {

    fun caloriesBurned(metValue: Double, weightKg: Double, durationMinutes: Double): Double {
        require(metValue > 0) { "metValue must be > 0" }
        require(weightKg > 0) { "weightKg must be > 0" }
        require(durationMinutes >= 0) { "durationMinutes must be >= 0" }
        val durationHours = durationMinutes / 60.0
        return metValue * weightKg * durationHours
    }
}
