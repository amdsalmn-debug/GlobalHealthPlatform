package com.salman.health.mobile.health

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RunTrackingSnapshot(
    val isTracking: Boolean = false,
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0,
    val startedAtEpochMs: Long? = null,
) {
    /** Dakika/km. Mesafe çok azsa (ör. henüz başlangıç) null döner. */
    val averagePaceMinPerKm: Double?
        get() = if (distanceMeters < 50.0) null else (durationSeconds / 60.0) / (distanceMeters / 1000.0)
}

/**
 * RunTrackingService ile bunu gözlemleyen Compose ekranı arasındaki, aynı süreç (process)
 * içinde paylaşılan tek kaynak. Bir bound-service/AIDL/BroadcastReceiver katmanı kurmak yerine,
 * ikisi de aynı uygulama sürecinde çalıştığı için en basit çözüm budur.
 */
object RunTrackingState {
    private val _snapshot = MutableStateFlow(RunTrackingSnapshot())
    val snapshot = _snapshot.asStateFlow()

    fun update(transform: (RunTrackingSnapshot) -> RunTrackingSnapshot) {
        _snapshot.value = transform(_snapshot.value)
    }

    fun reset() {
        _snapshot.value = RunTrackingSnapshot()
    }
}
