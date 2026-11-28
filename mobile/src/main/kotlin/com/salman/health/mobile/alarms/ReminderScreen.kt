package com.salman.health.mobile.alarms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.salman.health.shared.db.entity.ReminderEntity
import com.salman.health.shared.db.entity.ReminderType

@Composable
fun ReminderScreen(viewModel: ReminderViewModel = hiltViewModel()) {
    val reminders by viewModel.reminders.collectAsState()
    var selectedType by remember { mutableStateOf(ReminderType.WATER) }
    var hourText by remember { mutableStateOf("09") }
    var minuteText by remember { mutableStateOf("00") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Hatırlatıcılar", style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReminderType.entries.forEach { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = type },
                    label = { Text(typeLabel(type)) },
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = hourText,
                onValueChange = { value -> hourText = value.filter(Char::isDigit).take(2) },
                label = { Text("Saat (0-23)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = minuteText,
                onValueChange = { value -> minuteText = value.filter(Char::isDigit).take(2) },
                label = { Text("Dakika (0-59)") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        Button(
            onClick = {
                val hour = (hourText.toIntOrNull() ?: 9).coerceIn(0, 23)
                val minute = (minuteText.toIntOrNull() ?: 0).coerceIn(0, 59)
                viewModel.addReminder(selectedType, hour, minute)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Hatırlatıcı Ekle")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reminders, key = { it.id }) { reminder ->
                ReminderRow(
                    reminder = reminder,
                    onToggle = { enabled -> viewModel.setEnabled(reminder, enabled) },
                    onDelete = { viewModel.delete(reminder) },
                )
            }
        }
    }
}

@Composable
private fun ReminderRow(reminder: ReminderEntity, onToggle: (Boolean) -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(typeLabel(runCatching { ReminderType.valueOf(reminder.type) }.getOrDefault(ReminderType.WATER)))
                Text(
                    "%02d:%02d".format(reminder.hour, reminder.minute),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Row {
                Switch(checked = reminder.enabled, onCheckedChange = onToggle)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Sil")
                }
            }
        }
    }
}

private fun typeLabel(type: ReminderType): String = when (type) {
    ReminderType.WATER -> "Su"
    ReminderType.MEAL -> "Öğün"
    ReminderType.EXERCISE -> "Egzersiz"
    ReminderType.BLOOD_PRESSURE -> "Tansiyon"
}
