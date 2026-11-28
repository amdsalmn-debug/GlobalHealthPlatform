package com.salman.health.shared.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RunningConditionScorerTest {

    @Test
    fun `ideal conditions score 100 and are GOOD`() {
        val result = RunningConditionScorer.score(
            apparentTemperatureC = 14.0,
            windSpeedKmh = 10.0,
            relativeHumidityPercent = 50.0,
            weatherCode = 0,
        )
        assertEquals(100, result.score)
        assertEquals(RunningConditionCategory.GOOD, result.category)
    }

    @Test
    fun `cold weather lowers score proportionally to deviation`() {
        // İdeal alt sınır 10°C; -2°C sapma = 12°C, 12 * 3 = 36 puan ceza -> 64
        val result = RunningConditionScorer.score(
            apparentTemperatureC = -2.0,
            windSpeedKmh = 5.0,
            relativeHumidityPercent = 50.0,
            weatherCode = 0,
        )
        assertEquals(64, result.score)
        assertEquals(RunningConditionCategory.MODERATE, result.category)
    }

    @Test
    fun `hot and humid weather applies both temperature and humidity penalty`() {
        // 26°C -> 8°C sapma * 3 = 24 puan; nem %85 (>80) ve sıcaklık >18 -> ek 15 puan ceza
        val result = RunningConditionScorer.score(
            apparentTemperatureC = 26.0,
            windSpeedKmh = 5.0,
            relativeHumidityPercent = 85.0,
            weatherCode = 0,
        )
        assertEquals(61, result.score)
        assertEquals(RunningConditionCategory.MODERATE, result.category)
    }

    @Test
    fun `strong wind penalty is capped at 30 points`() {
        // 40 km/sa -> (40-20) * 1.5 = 30 puan ceza (tavan zaten 30)
        val result = RunningConditionScorer.score(
            apparentTemperatureC = 14.0,
            windSpeedKmh = 40.0,
            relativeHumidityPercent = 50.0,
            weatherCode = 0,
        )
        assertEquals(70, result.score)
        assertEquals(RunningConditionCategory.MODERATE, result.category)
    }

    @Test
    fun `rain applies 35 point penalty`() {
        val result = RunningConditionScorer.score(
            apparentTemperatureC = 14.0,
            windSpeedKmh = 10.0,
            relativeHumidityPercent = 60.0,
            weatherCode = 61, // yağmurlu
        )
        assertEquals(65, result.score)
        assertTrue(result.reasons.any { it.contains("Yağmurlu") })
    }

    @Test
    fun `thunderstorm is always UNSAFE regardless of other conditions`() {
        val result = RunningConditionScorer.score(
            apparentTemperatureC = 14.0,
            windSpeedKmh = 5.0,
            relativeHumidityPercent = 50.0,
            weatherCode = 95,
        )
        assertEquals(0, result.score)
        assertEquals(RunningConditionCategory.UNSAFE, result.category)
    }

    @Test
    fun `very cold weather drops into POOR category`() {
        // -10°C -> 20°C sapma * 3 = 60 puan ceza (tavan) -> 40 puan, POOR
        val result = RunningConditionScorer.score(
            apparentTemperatureC = -10.0,
            windSpeedKmh = 10.0,
            relativeHumidityPercent = 50.0,
            weatherCode = 0,
        )
        assertEquals(40, result.score)
        assertEquals(RunningConditionCategory.POOR, result.category)
    }

    @Test
    fun `score never drops below zero even with multiple severe penalties`() {
        val result = RunningConditionScorer.score(
            apparentTemperatureC = -10.0,
            windSpeedKmh = 50.0,
            relativeHumidityPercent = 50.0,
            weatherCode = 71, // kar
        )
        assertEquals(0, result.score)
        assertEquals(RunningConditionCategory.POOR, result.category)
    }
}
