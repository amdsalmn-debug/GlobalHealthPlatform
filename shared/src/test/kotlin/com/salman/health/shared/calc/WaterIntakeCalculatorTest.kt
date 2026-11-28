package com.salman.health.shared.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class WaterIntakeCalculatorTest {

    @Test
    fun `calculates daily water target`() {
        assertEquals(2450.0, WaterIntakeCalculator.dailyTargetMl(weightKg = 70.0), 0.001)
    }
}
