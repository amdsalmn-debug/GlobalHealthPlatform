package com.salman.health.mobile.alarms

import java.util.Calendar

/**
 * Verilen saat/dakika için bir sonraki tetiklenme zamanını (epoch ms) hesaplar. Saat bugün için
 * zaten geçtiyse yarına kurulur. [now] test edilebilirlik için dışarıdan verilebilir;
 * varsayılan olarak gerçek "şu an" kullanılır.
 */
fun nextTriggerTime(hour: Int, minute: Int, now: Calendar = Calendar.getInstance()): Long {
    val next = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
    }
    return next.timeInMillis
}
