package com.salman.health.wear.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HeartRateUiState(
    val bpm: Int? = null,
    val availability: HeartRateAvailability = HeartRateAvailability.UNAVAILABLE,
    val isSyncing: Boolean = false,
    val lastSyncedAtEpochMs: Long? = null,
)

@HiltViewModel
class HeartRateViewModel @Inject constructor(
    private val heartRateMonitor: HeartRateMonitor,
    private val wearPhoneSync: WearPhoneSync,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HeartRateUiState())
    val uiState: StateFlow<HeartRateUiState> = _uiState.asStateFlow()

    private var monitoringJob: kotlinx.coroutines.Job? = null

    init {
        startMonitoring()
    }

    private fun startMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = viewModelScope.launch {
            heartRateMonitor.heartRateUpdates().collect { update ->
                when (update) {
                    is HeartRateUpdate.Reading -> {
                        _uiState.value = _uiState.value.copy(bpm = update.bpm, availability = HeartRateAvailability.AVAILABLE)
                        if (_uiState.value.isSyncing) {
                            wearPhoneSync.sendHeartRate(update.bpm)
                            _uiState.value = _uiState.value.copy(lastSyncedAtEpochMs = System.currentTimeMillis())
                        }
                    }
                    is HeartRateUpdate.AvailabilityChanged -> {
                        _uiState.value = _uiState.value.copy(availability = update.availability)
                    }
                }
            }
        }
    }

    fun toggleSync() {
        _uiState.value = _uiState.value.copy(isSyncing = !_uiState.value.isSyncing)
    }
}
