package com.salman.health.shared.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClothingAdvisorTest {

    @Test
    fun `hot clear weather recommends light clothing and sunscreen`() {
        val advice = ClothingAdvisor.recommend(apparentTemperatureC = 28.0, windSpeedKmh = 5.0, weatherCode = 0)
        assertEquals(2, advice.size)
        assertTrue(advice[0].contains("tişört"))
        assertTrue(advice.any { it.contains("Güneş kremi") })
    }

    @Test
    fun `cold windy snowy weather recommends layers windproof and waterproof gear`() {
        val advice = ClothingAdvisor.recommend(apparentTemperatureC = -5.0, windSpeedKmh = 25.0, weatherCode = 71)
        assertEquals(3, advice.size)
        assertTrue(advice[0].contains("termal"))
        assertTrue(advice.any { it.contains("Rüzgar kesici") })
        assertTrue(advice.any { it.contains("Su geçirmez") })
    }
}
