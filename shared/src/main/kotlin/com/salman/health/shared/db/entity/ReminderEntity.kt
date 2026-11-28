package com.salman.health.shared.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ReminderType { WATER, MEAL, EXERCISE, BLOOD_PRESSURE }

@Entity(tableName = "reminder")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // ReminderType.name
    val hour: Int, // 0-23
    val minute: Int, // 0-59
    val enabled: Boolean = true,
    val label: String? = null,
)
