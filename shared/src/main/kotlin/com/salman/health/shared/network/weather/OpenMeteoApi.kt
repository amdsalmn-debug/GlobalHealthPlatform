package com.salman.health.shared.network.weather

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Open-Meteo: anahtarsız, ücretsiz, açık kaynaklı küresel hava durumu API'si. Konum bazlı koşu
 * uygunluğu/kıyafet önerisi motoru yalnızca "current" (anlık) verilere ihtiyaç duyar.
 */
interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = DEFAULT_CURRENT_FIELDS,
        @Query("timezone") timezone: String = "auto",
    ): OpenMeteoResponse

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val DEFAULT_CURRENT_FIELDS =
            "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,precipitation"
    }
}

data class OpenMeteoResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val current: OpenMeteoCurrent? = null,
)

data class OpenMeteoCurrent(
    val time: String? = null,
    val temperature_2m: Double? = null,
    val apparent_temperature: Double? = null,
    val relative_humidity_2m: Double? = null,
    val wind_speed_10m: Double? = null,
    val weather_code: Int? = null,
    val precipitation: Double? = null,
)
