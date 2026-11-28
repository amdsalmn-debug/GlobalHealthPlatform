package com.salman.health.mobile.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salman.health.shared.db.dao.BloodPressureRecordDao
import com.salman.health.shared.db.entity.BloodPressureRecordEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

enum class BpTimeOfDay { MORNING, EVENING }
enum class BpArm { LEFT, RIGHT }

data class BloodPressureFormState(
    val systolic: String = "",
    val diastolic: String = "",
    val pulse: String = "",
    val timeOfDay: BpTimeOfDay = BpTimeOfDay.MORNING,
    val arm: BpArm = BpArm.LEFT,
    val note: String = "",
    val saved: Boolean = false,
)

@HiltViewModel
class BloodPressureViewModel @Inject constructor(
    private val bloodPressureRecordDao: BloodPressureRecordDao,
) : ViewModel() {

    private val _formState = MutableStateFlow(BloodPressureFormState())
    val formState: StateFlow<BloodPressureFormState> = _formState.asStateFlow()

    /** Son 90 günlük tansiyon geçmişi; PDF raporu ve listede kullanılır. */
    val history: StateFlow<List<BloodPressureRecordEntity>> = bloodPressureRecordDao
        .observeRange(
            fromEpochMs = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(90),
            toEpochMs = Long.MAX_VALUE,
        )
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun onSystolicChange(value: String) = update { it.copy(systolic = value.filter(Char::isDigit), saved = false) }
    fun onDiastolicChange(value: String) = update { it.copy(diastolic = value.filter(Char::isDigit), saved = false) }
    fun onPulseChange(value: String) = update { it.copy(pulse = value.filter(Char::isDigit), saved = false) }
    fun onTimeOfDayChange(value: BpTimeOfDay) = update { it.copy(timeOfDay = value, saved = false) }
    fun onArmChange(value: BpArm) = update { it.copy(arm = value, saved = false) }
    fun onNoteChange(value: String) = update { it.copy(note = value, saved = false) }

    private fun update(transform: (BloodPressureFormState) -> BloodPressureFormState) {
        _formState.value = transform(_formState.value)
    }

    fun save() {
        val systolic = formState.value.systolic.toIntOrNull() ?: return
        val diastolic = formState.value.diastolic.toIntOrNull() ?: return
        val pulse = formState.value.pulse.toIntOrNull() ?: return

        viewModelScope.launch {
            bloodPressureRecordDao.insert(
                BloodPressureRecordEntity(
                    systolic = systolic,
                    diastolic = diastolic,
                    pulse = pulse,
                    timeOfDay = formState.value.timeOfDay.name,
                    arm = formState.value.arm.name,
                    note = formState.value.note.takeIf { it.isNotBlank() },
                    recordedAtEpochMs = System.currentTimeMillis(),
                ),
            )
            _formState.value = BloodPressureFormState(saved = true)
        }
    }
}
