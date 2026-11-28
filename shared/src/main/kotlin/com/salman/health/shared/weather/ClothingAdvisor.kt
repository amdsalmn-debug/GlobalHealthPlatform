package com.salman.health.shared.weather

/** Hissedilen sıcaklık ve yağış durumuna göre basit, katman katman kıyafet önerisi üretir. */
object ClothingAdvisor {

    fun recommend(apparentTemperatureC: Double, windSpeedKmh: Double, weatherCode: Int?): List<String> {
        val items = mutableListOf<String>()

        items += when {
            apparentTemperatureC >= 24 -> "Nefes alabilen, hafif ve açık renkli tişört/şort"
            apparentTemperatureC >= 18 -> "Kısa kollu teknik tişört, hafif şort veya tayt"
            apparentTemperatureC >= 10 -> "Uzun kollu teknik tişört + hafif ceket (katmanlı giyin)"
            apparentTemperatureC >= 0 -> "Termal alt katman + yalıtımlı koşu ceketi, eldiven, bere"
            else -> "Çok katmanlı termal giyim, rüzgar/su geçirmez dış katman, eldiven, bere, boyun tüpü"
        }

        if (windSpeedKmh > 20) {
            items += "Rüzgar kesici (windproof) bir dış katman ekleyin."
        }

        if (WmoWeatherCode.isPrecipitating(weatherCode)) {
            items += "Su geçirmez/yağmurluk bir ceket ve su tutmayan ayakkabı tercih edin."
        }

        if (apparentTemperatureC >= 22) {
            items += "Güneş kremi ve şapka/güneş gözlüğü unutmayın."
        }

        return items
    }
}
