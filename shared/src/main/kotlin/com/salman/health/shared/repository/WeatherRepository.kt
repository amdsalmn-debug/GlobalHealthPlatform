package com.salman.health.shared.repository

import com.salman.health.shared.network.weather.OpenMeteoApi
import com.salman.health.shared.weather.ClothingAdvisor
import com.salman.health.shared.weather.RunningConditionCategory
import com.salman.health.shared.weather.RunningConditionScorer
import com.salman.health.shared.weather.WmoWeatherCode
import com.salman.health.shared.workout.HomeWorkoutLibrary
import com.salman.health.shared.workout.HomeWorkoutPlan
import javax.inject.Inject

data class RunningConditionReport(
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val windSpeedKmh: Double,
    val humidityPercent: Double,
    val weatherDescription: String,
    val score: Int,
    val category: RunningConditionCategory,
    val reasons: List<String>,
    val clothingAdvice: List<String>,
    /** Hava koşulları MODERATE/POOR/UNSAFE olduğunda otomatik önerilen ev antrenmanı. */
    val homeWorkoutFallback: HomeWorkoutPlan?,
)

sealed interface WeatherResult {
    data class Success(val report: RunningConditionReport) : WeatherResult
    data class Error(val message: String) : WeatherResult
}

class WeatherRepository @Inject constructor(
    private val api: OpenMeteoApi,
) {
    suspend fun getRunningConditionReport(latitude: Double, longitude: Double): WeatherResult {
        return try {
            val response = api.getCurrentWeather(latitude = latitude, longitude = longitude)
            val current = response.current
                ?: return WeatherResult.Error("Hava durumu verisi alınamadı.")

            val temperature = current.temperature_2m ?: 0.0
            val apparentTemperature = current.apparent_temperature ?: temperature
            val wind = current.wind_speed_10m ?: 0.0
            val humidity = current.relative_humidity_2m ?: 50.0
            val weatherCode = current.weather_code

            val result = RunningConditionScorer.score(
                apparentTemperatureC = apparentTemperature,
                windSpeedKmh = wind,
                relativeHumidityPercent = humidity,
                weatherCode = weatherCode,
            )

            WeatherResult.Success(
                RunningConditionReport(
                    temperatureC = temperature,
                    apparentTemperatureC = apparentTemperature,
                    windSpeedKmh = wind,
                    humidityPercent = humidity,
                    weatherDescription = WmoWeatherCode.description(weatherCode),
                    score = result.score,
                    category = result.category,
                    reasons = result.reasons,
                    clothingAdvice = ClothingAdvisor.recommend(apparentTemperature, wind, weatherCode),
                    homeWorkoutFallback = if (result.category == RunningConditionCategory.GOOD) {
                        null
                    } else {
                        HomeWorkoutLibrary.defaultFallbackPlan()
                    },
                ),
            )
        } catch (e: Exception) {
            WeatherResult.Error(e.message ?: "Hava durumu alınamadı.")
        }
    }
}
