package com.salman.health.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salman.health.shared.settings.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RootViewModel @Inject constructor(
    private val appPreferences: AppPreferences,
) : ViewModel() {

    val isMedicalDisclaimerAccepted: StateFlow<Boolean?> = appPreferences.isMedicalDisclaimerAccepted
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun acceptMedicalDisclaimer() {
        viewModelScope.launch { appPreferences.setMedicalDisclaimerAccepted(true) }
    }
}
