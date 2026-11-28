package com.salman.health.mobile.health

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class WearHeartRateSample(val bpm: Int, val receivedAtEpochMs: Long)

/** Wear OS'ten gelen en güncel senkronize nabız; WearMessageListenerService tarafından güncellenir. */
object WearSyncState {
    private val _latestHeartRate = MutableStateFlow<WearHeartRateSample?>(null)
    val latestHeartRate = _latestHeartRate.asStateFlow()

    fun update(sample: WearHeartRateSample) {
        _latestHeartRate.value = sample
    }
}
