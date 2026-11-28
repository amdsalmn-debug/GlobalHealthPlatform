package com.salman.health.mobile.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salman.health.shared.db.dao.ReminderDao
import com.salman.health.shared.db.entity.ReminderEntity
import com.salman.health.shared.db.entity.ReminderType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val reminderDao: ReminderDao,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    val reminders: StateFlow<List<ReminderEntity>> = reminderDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addReminder(type: ReminderType, hour: Int, minute: Int) {
        viewModelScope.launch {
            val id = reminderDao.upsert(ReminderEntity(type = type.name, hour = hour, minute = minute))
            reminderScheduler.schedule(
                ReminderEntity(id = id, type = type.name, hour = hour, minute = minute, enabled = true),
            )
        }
    }

    fun setEnabled(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = enabled)
            reminderDao.upsert(updated)
            if (enabled) reminderScheduler.schedule(updated) else reminderScheduler.cancel(updated)
        }
    }

    fun delete(reminder: ReminderEntity) {
        viewModelScope.launch {
            reminderScheduler.cancel(reminder)
            reminderDao.delete(reminder)
        }
    }
}
