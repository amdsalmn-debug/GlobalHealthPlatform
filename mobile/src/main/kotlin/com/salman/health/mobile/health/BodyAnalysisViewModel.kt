package com.salman.health.mobile.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salman.health.shared.calc.BmiCalculator
import com.salman.health.shared.calc.BmrCalculator
import com.salman.health.shared.calc.TdeeCalculator
import com.salman.health.shared.calc.WaterIntakeCalculator
import com.salman.health.shared.db.dao.UserProfileDao
import com.salman.health.shared.db.entity.UserProfileEntity
import com.salman.health.shared.health.HealthConnectManager
import com.salman.health.shared.model.ActivityLevel
import com.salman.health.shared.model.Gender
import com.salman.health.shared.model.Goal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BodyAnalysisFormState(
    val heightCm: String = "",
    val weightKg: String = "",
    val ageYears: String = "",
    val gender: Gender = Gender.MALE,
    val activityLevel: ActivityLevel = ActivityLevel.LIGHT,
    val goal: Goal = Goal.MAINTAIN,
    val saved: Boolean = false,
)

data class BodyAnalysisResult(
    val bmi: Double,
    val bmiCategory: String,
    val bmr: Double,
    val maintenanceCalories: Double,
    val targetCalories: Double,
    val dailyWaterMl: Double,
)

@HiltViewModel
class BodyAnalysisViewModel @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val healthConnectManager: HealthConnectManager,
) : ViewModel() {

    private val _formState = MutableStateFlow(BodyAnalysisFormState())
    val formState: StateFlow<BodyAnalysisFormState> = _formState.asStateFlow()

    init {
        viewModelScope.launch {
            userProfileDao.get()?.let { profile ->
                _formState.value = BodyAnalysisFormState(
                    heightCm = profile.heightCm.toString(),
                    weightKg = profile.weightKg.toString(),
                    ageYears = profile.ageYears.toString(),
                    gender = Gender.valueOf(profile.gender),
                    activityLevel = ActivityLevel.valueOf(profile.activityLevel),
                    goal = Goal.valueOf(profile.goal),
                )
            }
        }
    }

    fun onHeightChange(value: String) = updateForm { it.copy(heightCm = value.filterNumeric(), saved = false) }
    fun onWeightChange(value: String) = updateForm { it.copy(weightKg = value.filterNumeric(), saved = false) }
    fun onAgeChange(value: String) = updateForm { it.copy(ageYears = value.filter(Char::isDigit), saved = false) }
    fun onGenderChange(value: Gender) = updateForm { it.copy(gender = value, saved = false) }
    fun onActivityLevelChange(value: ActivityLevel) = updateForm { it.copy(activityLevel = value, saved = false) }
    fun onGoalChange(value: Goal) = updateForm { it.copy(goal = value, saved = false) }

    private fun updateForm(transform: (BodyAnalysisFormState) -> BodyAnalysisFormState) {
        _formState.value = transform(_formState.value)
    }

    private fun String.filterNumeric(): String = filterIndexed { index, c -> c.isDigit() || (c == '.' && !take(index).contains('.')) }

    fun computeResult(): BodyAnalysisResult? {
        val heightCm = formState.value.heightCm.toDoubleOrNull() ?: return null
        val weightKg = formState.value.weightKg.toDoubleOrNull() ?: return null
        val ageYears = formState.value.ageYears.toIntOrNull() ?: return null

        val bmi = BmiCalculator.calculate(weightKg, heightCm)
        val bmr = BmrCalculator.calculate(weightKg, heightCm, ageYears, formState.value.gender)
        val maintenance = TdeeCalculator.maintenanceCalories(bmr, formState.value.activityLevel)
        val target = TdeeCalculator.targetCalories(bmr, formState.value.activityLevel, formState.value.goal)
        val water = WaterIntakeCalculator.dailyTargetMl(weightKg)

        return BodyAnalysisResult(
            bmi = bmi,
            bmiCategory = BmiCalculator.category(bmi).name,
            bmr = bmr,
            maintenanceCalories = maintenance,
            targetCalories = target,
            dailyWaterMl = water,
        )
    }

    fun save() {
        val heightCm = formState.value.heightCm.toDoubleOrNull() ?: return
        val weightKg = formState.value.weightKg.toDoubleOrNull() ?: return
        val ageYears = formState.value.ageYears.toIntOrNull() ?: return

        viewModelScope.launch {
            userProfileDao.upsert(
                UserProfileEntity(
                    heightCm = heightCm,
                    weightKg = weightKg,
                    ageYears = ageYears,
                    gender = formState.value.gender.name,
                    activityLevel = formState.value.activityLevel.name,
                    goal = formState.value.goal.name,
                    updatedAtEpochMs = System.currentTimeMillis(),
                ),
            )
            // Health Connect izni verilmişse kilo kaydını da oraya aynalar (best-effort; izin
            // yoksa veya Health Connect kurulu değilse sessizce atlanır).
            runCatching { healthConnectManager.writeWeight(weightKg) }
            _formState.value = _formState.value.copy(saved = true)
        }
    }
}
