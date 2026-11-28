package com.salman.health.shared.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class MetCalculatorTest {

    @Test
    fun `calculates calories burned from MET value`() {
        // 8 MET (koşu), 75kg, 30 dakika -> 8 * 75 * 0.5 = 300 kcal
        val kcal = MetCalculator.caloriesBurned(metValue = 8.0, weightKg = 75.0, durationMinutes = 30.0)
        assertEquals(300.0, kcal, 0.001)
    }
}
