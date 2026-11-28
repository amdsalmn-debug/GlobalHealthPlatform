package com.salman.health.shared.health

/**
 * Wear OS saati ile telefon arasındaki Wear Data Layer (MessageClient) mesaj yollarını tek bir
 * yerde tutar; hem :wear hem :mobile modülü bu sabitlere :shared üzerinden erişir, böylece yol
 * string'i iki tarafta birbirinden bağımsız yazılıp birbirinden sapamaz.
 */
object WearDataLayerContract {
    const val HEART_RATE_PATH = "/salman-health/heart-rate"
}
