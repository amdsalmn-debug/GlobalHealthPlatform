package com.salman.health.mobile.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salman.health.shared.repository.RunningConditionReport
import com.salman.health.shared.repository.WeatherRepository
import com.salman.health.shared.repository.WeatherResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data class Loaded(val report: RunningConditionReport) : WeatherUiState
    data class Failed(val message: String) : WeatherUiState
}

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun loadConditionsFor(latitude: Double, longitude: Double) {
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            when (val result = weatherRepository.getRunningConditionReport(latitude, longitude)) {
                is WeatherResult.Success -> _uiState.value = WeatherUiState.Loaded(result.report)
                is WeatherResult.Error -> _uiState.value = WeatherUiState.Failed(result.message)
            }
        }
    }
}
