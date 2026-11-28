package com.salman.health.shared.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class BmiCalculatorTest {

    @Test
    fun `calculates bmi correctly`() {
        // 70kg, 175cm -> 70 / 1.75^2 = 22.857...
        val bmi = BmiCalculator.calculate(weightKg = 70.0, heightCm = 175.0)
        assertEquals(22.857, bmi, 0.001)
    }

    @Test
    fun `categorizes normal weight`() {
        assertEquals(BmiCategory.NORMAL, BmiCalculator.category(22.0))
    }

    @Test
    fun `categorizes underweight`() {
        assertEquals(BmiCategory.UNDERWEIGHT, BmiCalculator.category(17.0))
    }

    @Test
    fun `categorizes overweight`() {
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.category(27.0))
    }

    @Test
    fun `categorizes obese`() {
        assertEquals(BmiCategory.OBESE, BmiCalculator.category(32.0))
    }
}
