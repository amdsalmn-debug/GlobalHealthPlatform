package com.salman.health.shared.weather

/** WMO (Dünya Meteoroloji Örgütü) hava kodu yorumlayıcısı — Open-Meteo bu standart kodları döndürür. */
object WmoWeatherCode {

    /** Yağış (yağmur/kar/sağanak/fırtına) anlamına gelen kodlar. */
    private val precipitationCodes = setOf(
        51, 53, 55, 56, 57, // çisenti
        61, 63, 65, 66, 67, // yağmur
        71, 73, 75, 77, // kar
        80, 81, 82, // sağanak
        85, 86, // kar sağanağı
        95, 96, 99, // gök gürültülü fırtına
    )

    private val thunderstormCodes = setOf(95, 96, 99)

    fun isPrecipitating(code: Int?): Boolean = code != null && code in precipitationCodes

    fun isThunderstorm(code: Int?): Boolean = code != null && code in thunderstormCodes

    fun description(code: Int?): String = when (code) {
        0 -> "Açık"
        1, 2 -> "Parçalı bulutlu"
        3 -> "Kapalı"
        45, 48 -> "Sisli"
        51, 53, 55 -> "Çisenti"
        56, 57 -> "Dondurucu çisenti"
        61, 63, 65 -> "Yağmurlu"
        66, 67 -> "Dondurucu yağmur"
        71, 73, 75, 77 -> "Kar yağışlı"
        80, 81, 82 -> "Sağanak yağmur"
        85, 86 -> "Kar sağanağı"
        95 -> "Gök gürültülü fırtına"
        96, 99 -> "Dolu ile gök gürültülü fırtına"
        else -> "Bilinmeyen hava durumu"
    }
}
