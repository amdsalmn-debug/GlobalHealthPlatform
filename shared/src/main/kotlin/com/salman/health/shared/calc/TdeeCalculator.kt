package com.salman.health.shared.calc

import com.salman.health.shared.model.ActivityLevel
import com.salman.health.shared.model.Goal

/** Total Daily Energy Expenditure: BMR * activity factor, adjusted for the user's goal. */
object TdeeCalculator {

    private const val LOSE_WEIGHT_DEFICIT = 0.80
    private const val GAIN_MUSCLE_SURPLUS = 1.10

    fun maintenanceCalories(bmr: Double, activityLevel: ActivityLevel): Double =
        bmr * activityLevel.factor

    fun targetCalories(bmr: Double, activityLevel: ActivityLevel, goal: Goal): Double {
        val maintenance = maintenanceCalories(bmr, activityLevel)
        return when (goal) {
            Goal.LOSE_WEIGHT -> maintenance * LOSE_WEIGHT_DEFICIT
            Goal.MAINTAIN -> maintenance
            Goal.GAIN_MUSCLE -> maintenance * GAIN_MUSCLE_SURPLUS
        }
    }
}
