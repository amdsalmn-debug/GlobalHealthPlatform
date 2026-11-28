package com.salman.health.shared.weather

enum class RunningConditionCategory { GOOD, MODERATE, POOR, UNSAFE }

data class RunningConditionResult(
    val score: Int, // 0-100
    val category: RunningConditionCategory,
    val reasons: List<String>,
)

/**
 * Basit, açıklanabilir bir dışarıda koşu uygunluk puanlama motoru. Hissedilen sıcaklığın
 * 10-18°C arası ideal koşu bandı olduğu kabul edilir; bu banddan her bir derece sapma,
 * aşırı rüzgar ve yağış puanı düşürür. Gök gürültülü fırtına güvenlik nedeniyle puandan
 * bağımsız olarak her zaman UNSAFE olarak işaretlenir (otomatik ev antrenmanına yönlendirme).
 */
object RunningConditionScorer {

    private const val IDEAL_MIN_C = 10.0
    private const val IDEAL_MAX_C = 18.0
    private const val WIND_PENALTY_THRESHOLD_KMH = 20.0
    private const val HUMIDITY_PENALTY_THRESHOLD_PERCENT = 80.0

    fun score(
        apparentTemperatureC: Double,
        windSpeedKmh: Double,
        relativeHumidityPercent: Double,
        weatherCode: Int?,
    ): RunningConditionResult {
        if (WmoWeatherCode.isThunderstorm(weatherCode)) {
            return RunningConditionResult(
                score = 0,
                category = RunningConditionCategory.UNSAFE,
                reasons = listOf("Gök gürültülü fırtına: dışarıda koşmak güvenli değil."),
            )
        }

        var points = 100.0
        val reasons = mutableListOf<String>()

        val tempDeviation = when {
            apparentTemperatureC < IDEAL_MIN_C -> IDEAL_MIN_C - apparentTemperatureC
            apparentTemperatureC > IDEAL_MAX_C -> apparentTemperatureC - IDEAL_MAX_C
            else -> 0.0
        }
        if (tempDeviation > 0) {
            val penalty = (tempDeviation * 3).coerceAtMost(60.0)
            points -= penalty
            reasons += if (apparentTemperatureC < IDEAL_MIN_C) {
                "Hissedilen sıcaklık düşük (${apparentTemperatureC.toInt()}°C)."
            } else {
                "Hissedilen sıcaklık yüksek (${apparentTemperatureC.toInt()}°C)."
            }
        }

        if (windSpeedKmh > WIND_PENALTY_THRESHOLD_KMH) {
            val penalty = ((windSpeedKmh - WIND_PENALTY_THRESHOLD_KMH) * 1.5).coerceAtMost(30.0)
            points -= penalty
            reasons += "Rüzgar kuvvetli (${windSpeedKmh.toInt()} km/sa)."
        }

        if (apparentTemperatureC > IDEAL_MAX_C && relativeHumidityPercent > HUMIDITY_PENALTY_THRESHOLD_PERCENT) {
            points -= 15
            reasons += "Nem oranı yüksek (%${relativeHumidityPercent.toInt()}), sıcakla birlikte bunaltıcı olabilir."
        }

        if (WmoWeatherCode.isPrecipitating(weatherCode)) {
            points -= 35
            reasons += "${WmoWeatherCode.description(weatherCode)} bekleniyor."
        }

        val finalScore = points.coerceIn(0.0, 100.0).toInt()
        val category = when {
            finalScore >= 75 -> RunningConditionCategory.GOOD
            finalScore >= 45 -> RunningConditionCategory.MODERATE
            else -> RunningConditionCategory.POOR
        }
        if (reasons.isEmpty()) reasons += "Koşu için ideal koşullar."

        return RunningConditionResult(finalScore, category, reasons)
    }
}
