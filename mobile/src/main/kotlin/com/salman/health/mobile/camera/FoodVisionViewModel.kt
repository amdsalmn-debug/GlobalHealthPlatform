package com.salman.health.mobile.camera

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salman.health.shared.db.dao.MealEntryDao
import com.salman.health.shared.db.entity.MealEntryEntity
import com.salman.health.shared.repository.FoodVisionEntry
import com.salman.health.shared.repository.FoodVisionRepository
import com.salman.health.shared.repository.FoodVisionResult
import com.salman.health.shared.repository.NutritionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed interface FoodVisionUiState {
    data object Idle : FoodVisionUiState
    data object Analyzing : FoodVisionUiState
    data class Detected(val entries: List<FoodVisionEntry>) : FoodVisionUiState
    data class NotConfigured(val message: String) : FoodVisionUiState
    data class Failed(val message: String) : FoodVisionUiState
    data object Saved : FoodVisionUiState
}

@HiltViewModel
class FoodVisionViewModel @Inject constructor(
    private val foodVisionRepository: FoodVisionRepository,
    private val nutritionRepository: NutritionRepository,
    private val mealEntryDao: MealEntryDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow<FoodVisionUiState>(FoodVisionUiState.Idle)
    val uiState: StateFlow<FoodVisionUiState> = _uiState.asStateFlow()

    fun analyzePhoto(jpegBytes: ByteArray) {
        _uiState.value = FoodVisionUiState.Analyzing
        viewModelScope.launch {
            when (val result = foodVisionRepository.analyzePhoto(jpegBytes)) {
                is FoodVisionResult.Success -> _uiState.value = FoodVisionUiState.Detected(result.analysis.items)
                is FoodVisionResult.NotConfigured -> _uiState.value = FoodVisionUiState.NotConfigured(result.message)
                is FoodVisionResult.Error -> _uiState.value = FoodVisionUiState.Failed(result.message)
            }
        }
    }

    /** Saves the (possibly user-edited) detected entries as today's meal entries. */
    fun saveDetectedEntries(entries: List<FoodVisionEntry>, mealSlot: String) {
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            val now = System.currentTimeMillis()
            entries.forEach { entry ->
                val foodItemId = nutritionRepository.saveAiDetectedItem(entry)
                mealEntryDao.insert(
                    MealEntryEntity(
                        foodItemId = foodItemId,
                        mealSlot = mealSlot,
                        grams = entry.estimatedGrams,
                        epochDay = today,
                        loggedAtEpochMs = now,
                    ),
                )
            }
            _uiState.value = FoodVisionUiState.Saved
        }
    }

    fun reset() {
        _uiState.value = FoodVisionUiState.Idle
    }
}
