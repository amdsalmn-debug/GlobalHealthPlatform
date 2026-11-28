package com.salman.health.shared.calc

/** Daily water target in ml: 35 ml per kg of body weight (common clinical rule of thumb). */
object WaterIntakeCalculator {

    private const val ML_PER_KG = 35.0

    fun dailyTargetMl(weightKg: Double): Double {
        require(weightKg > 0) { "weightKg must be > 0" }
        return weightKg * ML_PER_KG
    }
}
