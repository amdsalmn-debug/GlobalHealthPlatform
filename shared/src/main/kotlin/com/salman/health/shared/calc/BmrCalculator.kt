package com.salman.health.shared.calc

import com.salman.health.shared.model.Gender

/** Basal Metabolic Rate via the Mifflin-St Jeor equation (kcal/day). */
object BmrCalculator {

    fun calculate(weightKg: Double, heightCm: Double, ageYears: Int, gender: Gender): Double {
        require(weightKg > 0) { "weightKg must be > 0" }
        require(heightCm > 0) { "heightCm must be > 0" }
        require(ageYears > 0) { "ageYears must be > 0" }

        val base = 10 * weightKg + 6.25 * heightCm - 5 * ageYears
        return when (gender) {
            Gender.MALE -> base + 5
            Gender.FEMALE -> base - 161
        }
    }
}
