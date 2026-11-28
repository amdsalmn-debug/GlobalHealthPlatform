package com.salman.health.shared.calc

import com.salman.health.shared.model.Gender
import org.junit.Assert.assertEquals
import org.junit.Test

class BmrCalculatorTest {

    @Test
    fun `male Mifflin-St Jeor matches reference value`() {
        // 80kg, 180cm, 30 yaşında erkek -> 10*80 + 6.25*180 - 5*30 + 5 = 1780.0
        val bmr = BmrCalculator.calculate(weightKg = 80.0, heightCm = 180.0, ageYears = 30, gender = Gender.MALE)
        assertEquals(1780.0, bmr, 0.001)
    }

    @Test
    fun `female Mifflin-St Jeor matches reference value`() {
        // 65kg, 165cm, 28 yaşında kadın -> 10*65 + 6.25*165 - 5*28 - 161 = 1502.25
        val bmr = BmrCalculator.calculate(weightKg = 65.0, heightCm = 165.0, ageYears = 28, gender = Gender.FEMALE)
        assertEquals(1502.25, bmr, 0.001)
    }
}
