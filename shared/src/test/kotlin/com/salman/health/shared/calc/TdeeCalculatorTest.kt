package com.salman.health.shared.calc

import com.salman.health.shared.model.ActivityLevel
import com.salman.health.shared.model.Goal
import org.junit.Assert.assertEquals
import org.junit.Test

class TdeeCalculatorTest {

    @Test
    fun `maintenance calories applies activity factor`() {
        val result = TdeeCalculator.maintenanceCalories(bmr = 1700.0, activityLevel = ActivityLevel.MODERATE)
        assertEquals(1700.0 * 1.55, result, 0.001)
    }

    @Test
    fun `lose weight goal applies 20 percent deficit`() {
        val result = TdeeCalculator.targetCalories(1700.0, ActivityLevel.SEDENTARY, Goal.LOSE_WEIGHT)
        assertEquals(1700.0 * 1.2 * 0.80, result, 0.001)
    }

    @Test
    fun `gain muscle goal applies 10 percent surplus`() {
        val result = TdeeCalculator.targetCalories(1700.0, ActivityLevel.SEDENTARY, Goal.GAIN_MUSCLE)
        assertEquals(1700.0 * 1.2 * 1.10, result, 0.001)
    }
}
