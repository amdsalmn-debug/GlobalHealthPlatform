package com.salman.health.mobile.meal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salman.health.shared.db.dao.MealEntryDao
import com.salman.health.shared.db.entity.FoodItemEntity
import com.salman.health.shared.db.entity.MealEntryEntity
import com.salman.health.shared.repository.NutritionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ManualMealUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val results: List<FoodItemEntity> = emptyList(),
    val saved: Boolean = false,
)

@HiltViewModel
class ManualMealViewModel @Inject constructor(
    private val nutritionRepository: NutritionRepository,
    private val mealEntryDao: MealEntryDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManualMealUiState())
    val uiState: StateFlow<ManualMealUiState> = _uiState.asStateFlow()

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query, saved = false)
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.isEmpty()) return
        _uiState.value = _uiState.value.copy(isSearching = true)
        viewModelScope.launch {
            val results = if (query.all { it.isDigit() } && query.length in 6..14) {
                listOfNotNull(nutritionRepository.findByBarcode(query))
            } else {
                nutritionRepository.searchByName(query)
            }
            _uiState.value = _uiState.value.copy(isSearching = false, results = results)
        }
    }

    fun addToMeal(item: FoodItemEntity, grams: Double, mealSlot: String) {
        viewModelScope.launch {
            mealEntryDao.insert(
                MealEntryEntity(
                    foodItemId = item.id,
                    mealSlot = mealSlot,
                    grams = grams,
                    epochDay = LocalDate.now().toEpochDay(),
                    loggedAtEpochMs = System.currentTimeMillis(),
                ),
            )
            _uiState.value = _uiState.value.copy(saved = true)
        }
    }
}
