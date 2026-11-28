package com.salman.health.mobile.health

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import javax.inject.Inject

@HiltViewModel
class RunViewModel @Inject constructor(
    application: Application,
) : AndroidViewModel(application) {

    val snapshot: StateFlow<RunTrackingSnapshot> = RunTrackingState.snapshot
        .stateIn(viewModelScope, SharingStarted.Eagerly, RunTrackingSnapshot())

    fun startRun() {
        val context = getApplication<Application>()
        val intent = Intent(context, RunTrackingService::class.java).apply { action = RunTrackingService.ACTION_START }
        context.startForegroundService(intent)
    }

    fun stopRun() {
        val context = getApplication<Application>()
        val intent = Intent(context, RunTrackingService::class.java).apply { action = RunTrackingService.ACTION_STOP }
        context.startForegroundService(intent)
    }
}
